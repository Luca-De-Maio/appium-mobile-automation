package dev.lucademaio.wikipedia.support;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.ScreenOrientation;

import java.time.Duration;
import java.util.Map;

/**
 * Device-level actions that have no equivalent on the web: connectivity, app
 * lifecycle, the hardware back key. These are the reason a mobile suite cannot be
 * a copy of a Selenium suite.
 */
public final class Device {

    private final AndroidDriver driver;

    public Device(AndroidDriver driver) {
        this.driver = driver;
    }

    /** Cuts wifi and mobile data. Used to prove that saved articles really read offline. */
    public void goOffline() {
        setConnectivity(false, false);
    }

    /**
     * Restores connectivity and waits until the device can actually reach the internet.
     *
     * Flipping the radios back on returns immediately, but wifi reassociation and DNS take
     * seconds — so the switch reads "on" while nothing routes yet. That gap cost a real
     * failure here: an offline test restored the network in teardown, the next test started
     * against a device that was still not connected, and it failed on an empty search
     * result list with no hint that connectivity was the cause.
     *
     * The signal used is Android's own network validation (NetworkCapabilities.VALIDATED),
     * which means the platform probed the network and got a response — a stronger claim
     * than "the wifi toggle is on".
     */
    public void goOnline() {
        setConnectivity(true, true);
        awaitValidatedNetwork(Duration.ofSeconds(60));
    }

    private void awaitValidatedNetwork(Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        do {
            if (shell("dumpsys", "connectivity").contains("IS_VALIDATED")) {
                return;
            }
        } while (System.currentTimeMillis() < deadline);
        throw new IllegalStateException(
                "Device still has no validated network " + timeout.toSeconds() + "s after going online");
    }

    /** Requires the Appium server to allow uiautomator2:adb_shell. */
    private String shell(String command, String... args) {
        Object out = driver.executeScript("mobile: shell",
                Map.of("command", command, "args", java.util.List.of(args)));
        return out == null ? "" : out.toString();
    }

    private void setConnectivity(boolean wifi, boolean data) {
        driver.executeScript("mobile: setConnectivity", Map.of("wifi", wifi, "data", data));
    }

    public boolean isWifiOn() {
        Object state = driver.executeScript("mobile: getConnectivity", Map.of("services", java.util.List.of("wifi")));
        return state instanceof Map<?, ?> m && Boolean.TRUE.equals(m.get("wifi"));
    }

    /**
     * Presses back until a target screen shows up.
     *
     * Two things this guards against. Android's back stack depth is not a constant — how
     * deep the article sits depends on how the user got there — so "press back twice" is
     * an assumption. And back is asynchronous: the press returns long before the next
     * screen is laid out, so checking for the target immediately after pressing reports
     * "not there yet" on a transition that was about to succeed.
     */
    public void backUntilVisible(org.openqa.selenium.By locator, int maxPresses) {
        for (int i = 0; i < maxPresses; i++) {
            if (isVisible(locator, Duration.ofSeconds(3))) {
                return;
            }
            pressBack();
        }
        if (!isVisible(locator, Duration.ofSeconds(5))) {
            throw new IllegalStateException(
                    "Still not at " + locator + " after " + maxPresses + " back presses");
        }
    }

    private boolean isVisible(org.openqa.selenium.By locator, Duration timeout) {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        do {
            if (!driver.findElements(locator).isEmpty()) {
                return true;
            }
        } while (System.currentTimeMillis() < deadline);
        return false;
    }

    public void pressBack() {
        driver.executeScript("mobile: pressKey", Map.of("keycode", AndroidKey.BACK.getCode()));
    }

    public void pressEnter() {
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
    }

    /** Sends the app to the background for a while and brings it back — process-death territory. */
    public void background(Duration duration) {
        driver.runAppInBackground(duration);
    }

    // Rotation goes through the driver's own orientation API rather than a "mobile:"
    // extension script: uiautomator2 does not ship a setOrientation extension, and the
    // failure it gives back is an UnsupportedCommandException, not a missing element.
    public void rotateLandscape() {
        driver.rotate(ScreenOrientation.LANDSCAPE);
    }

    public void rotatePortrait() {
        driver.rotate(ScreenOrientation.PORTRAIT);
    }

    public ScreenOrientation orientation() {
        return driver.getOrientation();
    }
}
