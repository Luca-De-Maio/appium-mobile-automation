package dev.lucademaio.wikipedia.support;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.time.Duration;
import java.util.List;

/**
 * Real apps push promos, widget prompts and feature announcements on first run, and
 * they appear on whichever screen the user happened to be on. Treating them as part
 * of a single screen's flow is how a suite ends up with retry loops everywhere, so
 * they are dismissed here as a cross-cutting concern.
 *
 * The alternative — flipping the app's own SharedPreferences over adb before the
 * session starts — is faster and more deterministic, but it couples the suite to the
 * app's internals. Dismissing through the UI keeps the test honest about what a user sees.
 */
public final class Interstitials {

    /**
     * Every promo this app was observed to raise during a normal save-and-read-offline
     * journey. Four of them, on four different screens, none of them part of any feature
     * under test. Order does not matter — only one can be on screen at a time.
     */
    private static final List<By> DISMISSERS = List.of(
            // "Introducing Wikipedia games" full-screen dialog, fires on article open
            By.id("org.wikipedia:id/closeButton"),
            // search-widget promo, a bottom sheet over the Search tab
            AppiumBy.accessibilityId("Close"),
            // "Discover articles picked just for you" card on the Saved tab
            By.id("org.wikipedia:id/negativeButton"),
            // "Share this reading list" balloon tooltip over the reading-list screen
            By.xpath("//*[@resource-id='org.wikipedia:id/balloon_card']"
                    + "//*[@resource-id='org.wikipedia:id/buttonView']")
    );

    private final AndroidDriver driver;
    private final Waits waits;

    public Interstitials(AndroidDriver driver) {
        this.driver = driver;
        this.waits = new Waits(driver);
    }

    /** Clears any promo currently on screen. Safe to call anywhere; does nothing if none is up. */
    public void dismissAll() {
        for (By dismisser : DISMISSERS) {
            var found = driver.findElements(dismisser);
            if (!found.isEmpty() && found.get(0).isDisplayed()) {
                found.get(0).click();
                waits.isGone(dismisser, Duration.ofSeconds(5));
            }
        }
    }
}
