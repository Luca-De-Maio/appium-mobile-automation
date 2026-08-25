package dev.lucademaio.wikipedia.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * The first-run carousel. Written as a state loop rather than "tap Next four times"
 * because the number of pages changes between app versions, and a hard-coded count
 * is a suite that breaks on an app update for no real reason.
 */
public class OnboardingScreen extends BaseScreen {

    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By NEXT = AppiumBy.accessibilityId("Next");
    private static final By SKIP = AppiumBy.androidUIAutomator("new UiSelector().text(\"Skip\")");
    private static final By MAIN_NAV = By.id("org.wikipedia:id/main_nav_tab_layout");

    private static final int MAX_STEPS = 8;

    public OnboardingScreen(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected By selfLocator() {
        return FORWARD;
    }

    /** Walks out of onboarding if it is up, and leaves the app on the main screen. */
    public void skipIfPresent() {
        for (int step = 0; step < MAX_STEPS; step++) {
            if (waits.isPresent(MAIN_NAV, Duration.ofSeconds(3))) {
                return;
            }
            if (clickIfPresent(SKIP) || clickIfPresent(FORWARD) || clickIfPresent(NEXT)) {
                continue;
            }
            break;
        }
        waits.visible(MAIN_NAV);
    }

    private boolean clickIfPresent(By locator) {
        var elements = driver.findElements(locator);
        if (elements.isEmpty()) {
            return false;
        }
        elements.get(0).click();
        return true;
    }
}
