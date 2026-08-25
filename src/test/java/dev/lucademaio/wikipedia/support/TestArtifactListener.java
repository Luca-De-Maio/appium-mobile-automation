package dev.lucademaio.wikipedia.support;

import dev.lucademaio.wikipedia.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * A mobile failure is almost never diagnosable from the stack trace alone: the
 * question is always "what was on screen". Screenshot + XML hierarchy + logcat get
 * attached to the report at the moment of failure, before teardown destroys the state.
 */
public class TestArtifactListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        if (!DriverFactory.hasDriver()) {
            return;
        }
        var driver = DriverFactory.get();
        try {
            Allure.addAttachment("Screen at failure", "image/png",
                    new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)), ".png");
        } catch (Exception ignored) {
            // never let artifact collection mask the real failure
        }
        try {
            Allure.addAttachment("UI hierarchy", "text/xml",
                    new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)), ".xml");
        } catch (Exception ignored) {
        }
        try {
            String logcat = String.join(System.lineSeparator(),
                    driver.manage().logs().get("logcat").getAll().stream()
                            .map(Object::toString)
                            .toList());
            Allure.addAttachment("logcat", "text/plain", logcat, ".log");
        } catch (Exception ignored) {
        }
    }
}
