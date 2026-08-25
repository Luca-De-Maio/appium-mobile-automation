package dev.lucademaio.wikipedia.base;

import dev.lucademaio.wikipedia.driver.DriverFactory;
import dev.lucademaio.wikipedia.screens.OnboardingScreen;
import dev.lucademaio.wikipedia.support.Device;
import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class BaseTest {

    protected AndroidDriver driver;
    protected Device device;

    /**
     * A fresh session per test method. Slower than per-class, but it is the only way
     * a failing test cannot poison the next one — and on Android the state that leaks
     * (permissions, onboarding flags, saved lists) is exactly what tests assert on.
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"udid"})
    public void startSession(@Optional("") String udid) {
        driver = DriverFactory.createDriver(udid);
        device = new Device(driver);
        new OnboardingScreen(driver).skipIfPresent();
    }

    /**
     * Connectivity is restored before the session is dropped, on purpose.
     *
     * A device is shared state that outlives the test: an offline test that dies before
     * its last line leaves the emulator with no network, and every later test fails for a
     * reason that has nothing to do with the code under test. Found the hard way — the
     * search suite went red after an offline run and the cause was two tests upstream.
     */
    @AfterMethod(alwaysRun = true)
    public void endSession() {
        try {
            if (device != null) {
                device.goOnline();
            }
        } catch (Exception ignored) {
            // a dead session cannot restore anything; never mask the real failure
        } finally {
            DriverFactory.quitDriver();
        }
    }
}
