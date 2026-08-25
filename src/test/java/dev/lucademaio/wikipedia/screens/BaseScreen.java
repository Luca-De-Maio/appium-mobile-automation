package dev.lucademaio.wikipedia.screens;

import dev.lucademaio.wikipedia.support.Waits;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.Map;

public abstract class BaseScreen {

    protected final AndroidDriver driver;
    protected final Waits waits;

    protected BaseScreen(AndroidDriver driver) {
        this.driver = driver;
        this.waits = new Waits(driver);
    }

    /** Every screen states how to recognise itself, so navigation can be asserted. */
    protected abstract By selfLocator();

    public boolean isDisplayed() {
        return waits.isPresent(selfLocator(), Duration.ofSeconds(10));
    }

    public void waitUntilDisplayed() {
        waits.visible(selfLocator());
    }

    protected WebElement tap(By locator) {
        WebElement element = waits.clickable(locator);
        element.click();
        return element;
    }

    protected void type(By locator, String text) {
        WebElement field = waits.visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /**
     * Scrolling by resource-id via UiAutomator instead of coordinate swipes: a fixed
     * swipe distance is the classic mobile flake, because it depends on screen size,
     * density and content length.
     */
    protected WebElement scrollToTextContaining(String text) {
        return driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollTextIntoView(\"" + text + "\")"));
    }

    protected void swipeUp() {
        Dimension size = driver.manage().window().getSize();
        driver.executeScript("mobile: swipeGesture", Map.of(
                "left", (int) (size.width * 0.5),
                "top", (int) (size.height * 0.7),
                "width", 10,
                "height", (int) (size.height * 0.4),
                "direction", "up",
                "percent", 0.75));
    }

    protected String textOf(By locator) {
        return waits.visible(locator).getText();
    }
}
