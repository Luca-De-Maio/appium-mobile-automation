# Wikipedia Android — Appium automation

An Appium + Java UI automation suite for the [Wikipedia Android app](https://github.com/wikimedia/apps-android-wikipedia),
built as a personal project by [Luca De Maio](https://github.com/Luca-De-Maio) to work hands-on
with the parts of mobile testing that have no web equivalent.

I have several years of automation experience on web and API — Java/Selenium, Playwright,
REST Assured, Cucumber, CI pipelines — and no professional Appium. This repository is where I
closed that gap in practice rather than in a course. It is a personal project, not client work.

**Status:** 9 tests, all green.

| Run | Result | Wall time |
|---|---|---|
| `regression`, one emulator | 9 passed | 303 s |
| `parallel`, smoke on two emulators | 6 passed (3 × 2 devices) | 546 s |

The parallel run is not faster, and that is expected: two emulators on one laptop contend for
CPU under software rendering. What it demonstrates is session isolation — two drivers, two
devices, no shared state — which is what matters when the same suite runs on a device grid or
across a CI matrix.

---

## Why this app

Picking a calculator or a demo APK would have made a suite that proves nothing. The Wikipedia
app is a real product and happens to sit on top of three different UI technologies at once:

| Layer | How you locate things | Where it shows up |
|---|---|---|
| Classic Android View hierarchy | `resource-id` | toolbars, bottom navigation, reading lists |
| Jetpack Compose | text and content-desc only, **no ids at all** | onboarding, search results, the feed |
| WebView (Chromium) | CSS selectors, over the `WEBVIEW` context | the article body itself |

It also has a feature that is genuinely mobile: **save an article, turn the network off, read
it anyway.** That is the flagship test here, and it is the one a browser suite cannot express.

The app under test is pinned by version code (`50600`) and fetched from F-Droid by
`scripts/fetch-app.sh`. A suite that silently follows "latest" breaks for reasons that have
nothing to do with its own code.

## What it covers

```
SearchTests
  searchSurfacesTheExpectedArticle          search-as-you-type returns the right suggestion
  clearingTheQueryEmptiesTheSearchField     clear resets the field, stays on screen

ArticleTests
  articleOpensFromSearchResult              the DOM really is the article that was tapped
  readerActionsAreAvailable                 native actions present alongside web content

OfflineReadingTests
  savedArticleIsReadableWithNoNetwork       save → wifi and data off → article still renders
  readingListReportsOfflineAvailability     "1 of 1 article available offline"
  searchRecoversAfterConnectivityReturns    a network round trip works again after reconnect

AppLifecycleTests
  articleSurvivesBackgrounding              backgrounded 5s and resumed, state intact
  articleSurvivesRotation                   landscape and back, article still rendered
```

## Running it

Requirements: JDK 21+, Maven, Node 20+, and the Android SDK command-line tools.

```bash
# one-time: create and boot the emulator the suite expects
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
./scripts/setup-emulator.sh

npm install -g appium
appium driver install uiautomator2

# fetches the APK, starts Appium if needed, runs the suite
./scripts/run-suite.sh smoke
./scripts/run-suite.sh regression
```

Two emulators, in parallel:

```bash
AVD_NAME=Pixel7_API35_2 EMULATOR_PORT=5556 ./scripts/setup-emulator.sh
mvn test -Dsuite=testng-parallel.xml -DappPath=$PWD/apps/org.wikipedia_50600.apk
```

The Appium server needs two insecure features enabled — `run-suite.sh` does this for you:

```bash
appium server --allow-insecure='uiautomator2:chromedriver_autodownload,uiautomator2:adb_shell'
```

`chromedriver_autodownload` because article content is asserted against the DOM over the
`WEBVIEW` context, and `adb_shell` because restoring connectivity is verified against
Android's own network validation. Both are explained below.

## How it is built

```
src/test/java/dev/lucademaio/wikipedia/
├── config/Config.java              every setting is a -D property with a local default
├── driver/DriverFactory.java       ThreadLocal AndroidDriver, one per test thread
├── base/BaseTest.java              fresh session per test; restores device state in teardown
├── screens/                        page objects, one per screen + NavBar as a component
├── flows/Journeys.java             multi-screen journeys shared by several tests
└── support/
    ├── Waits.java                  all synchronisation; no implicit waits anywhere
    ├── Device.java                 connectivity, lifecycle, rotation, back stack
    ├── HybridContext.java          runs a block against the WebView, always restores native
    ├── Interstitials.java          dismisses first-run promos as a cross-cutting concern
    └── TestArtifactListener.java   screenshot + UI hierarchy + logcat on failure
```

A few decisions worth stating, because they are the ones that took thought:

**No implicit waits, at all.** Mixing implicit and explicit waits means every negative check
silently pays the implicit timeout. All synchronisation goes through `Waits`, which is a
`FluentWait` that ignores `StaleElementReferenceException` — on Android views get re-inflated
constantly, so a stale reference is normal, not a failure.

**A fresh driver session per test method.** Slower than per-class, but on Android the state
that leaks between tests — granted permissions, onboarding flags, saved reading lists — is
exactly what these tests assert on.

**`ThreadLocal` driver.** That is what makes `testng-parallel.xml` safe: each `<test>` block
gets its own thread and its own `udid`, and no test can reach another one's session.

**Scroll by selector, not by coordinates.** `UiScrollable.scrollTextIntoView` instead of a
fixed swipe distance, which depends on screen size, density and content length — the classic
mobile flake.

**Interstitials are handled outside the page objects.** This app raises four different
first-run promos, on four different screens, none of them part of any feature under test.
Folding them into individual flows is how a suite ends up with retry loops everywhere.

## What I learned the hard way

These are the failures that actually happened while building this, and what each one changed.
They are the interesting part of the repository.

**The WebView's accessibility tree is not a source of truth.** My first content assertion read
the article body out of the native accessibility tree, and it passed online and failed offline.
The failure screenshot settled it — the page was fully rendered on screen while the tree held
nothing but the title:

![Saved article rendered with no network](docs/offline-article-rendered.png)

That image was captured automatically by `TestArtifactListener` at the moment the assertion
failed, with wifi and mobile data both off. The feature worked; the way the test was looking at
it did not. Chromium publishes that tree lazily and it was measured going missing on
a page that was completely painted — so a test built on it is a coin flip. The fix was to stop
reading it: `HybridContext` switches to the `WEBVIEW` context and asserts against the DOM,
which is what the page actually is. The native tree is still used for everything native.

**Restoring device state is asynchronous.** An offline test restored connectivity in teardown
and the *next* test failed on an empty search result list. The radios come back instantly; wifi
reassociation and DNS take seconds. `Device.goOnline()` now waits for
`NetworkCapabilities.VALIDATED` — Android's own statement that it probed the network and got a
response — rather than trusting the toggle. The same class of bug applies to orientation, which
is why the rotation test restores portrait in a `finally`.

**Back navigation is asynchronous too, and its depth is not a constant.** "Press back twice"
is an assumption about how the user got to a screen. `Device.backUntilVisible` presses until a
target screen appears, and waits for the transition after each press instead of checking
instantly.

**The app's own UI can lie about state.** After a successful save, this build leaves the Save
button labelled "Save". A test asserting on that label would report a bug that does not exist.
The assertion is on the snackbar for immediate feedback, and on the reading list plus an actual
offline read for the durable claim.

**Two screens can reuse the same `resource-id`.** `search_src_text` is both the main search
field and the find-in-article field, so it has to be scoped by its container. Unscoped ids are
fine right up until they are not.

## CI

`.github/workflows/android-e2e.yml` boots an emulator on a Linux runner with KVM enabled,
installs Appium and the UiAutomator2 driver, runs the suite and uploads the Allure report plus
`target/surefire-reports` and the Appium log. Artifacts are uploaded on failure too — the
screenshot and UI hierarchy captured at the moment of failure are the only way to diagnose a
red mobile run after the fact.

## Not in scope

Stated plainly, because a portfolio repo that implies more than it does is worse than a small
honest one:

- **iOS / XCUITest.** The framework is Android-only. The driver layer would need a real
  abstraction to add it, not just a second options class.
- **Real devices and device clouds.** Emulators only.
- **Visual regression, accessibility auditing, performance.** Out of scope here.
- **Testing an app I own.** Locators here follow a third-party app, so a `testTag` /
  accessibility-id strategy agreed with developers — the thing I would push for on a real
  team — is not something this repo can demonstrate.
