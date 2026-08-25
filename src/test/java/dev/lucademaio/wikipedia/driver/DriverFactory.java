package dev.lucademaio.wikipedia.driver;

import dev.lucademaio.wikipedia.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

/**
 * One driver per test thread. The ThreadLocal is what makes the parallel suite
 * (one thread per emulator) safe: no test can ever reach another test's session.
 */
public final class DriverFactory {

    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static AndroidDriver get() {
        AndroidDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No driver on thread " + Thread.currentThread().getName()
                    + " — createDriver() must run in a @BeforeMethod");
        }
        return driver;
    }

    public static AndroidDriver createDriver(String udid) {
        UiAutomator2Options options = new UiAutomator2Options()
                .setAutomationName("UiAutomator2")
                .setPlatformName("Android")
                .setAppPackage(Config.APP_PACKAGE)
                .setAppActivity(Config.APP_ACTIVITY)
                .setNoReset(Config.noReset())
                .setAutoGrantPermissions(true)
                // A session that outlives a hung test leaks an emulator slot on CI.
                .setNewCommandTimeout(Duration.ofSeconds(120))
                // uiautomator2 dies on some ROMs; without this a whole class fails on one hiccup.
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(90))
                .setAdbExecTimeout(Duration.ofSeconds(60));

        if (udid != null && !udid.isBlank()) {
            options.setUdid(udid);
        }
        if (!Config.platformVersion().isBlank()) {
            options.setPlatformVersion(Config.platformVersion());
        }
        if (!Config.appPath().isBlank()) {
            options.setApp(Config.appPath());
        }

        AndroidDriver driver = new AndroidDriver(url(), options);
        DRIVER.set(driver);
        return driver;
    }

    public static void quitDriver() {
        AndroidDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    private static URL url() {
        try {
            return URI.create(Config.appiumUrl()).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Bad appiumUrl: " + Config.appiumUrl(), e);
        }
    }
}
