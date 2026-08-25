package dev.lucademaio.wikipedia.support;

import dev.lucademaio.wikipedia.config.Config;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * All synchronisation in the suite goes through here. There is deliberately no
 * implicit wait anywhere: mixing implicit and explicit waits is what turns a mobile
 * suite into a coin flip, because every negative check then pays the implicit timeout.
 */
public final class Waits {

    private final WebDriver driver;

    public Waits(WebDriver driver) {
        this.driver = driver;
    }

    private FluentWait<WebDriver> fluent(Duration timeout) {
        return new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(Config.pollInterval())
                // Android re-inflates views constantly; a stale reference is normal, not a failure.
                .ignoring(NoSuchElementException.class, StaleElementReferenceException.class);
    }

    public WebElement visible(org.openqa.selenium.By locator) {
        return visible(locator, Config.explicitTimeout());
    }

    public WebElement visible(org.openqa.selenium.By locator, Duration timeout) {
        return fluent(timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement clickable(org.openqa.selenium.By locator) {
        return fluent(Config.explicitTimeout())
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public List<WebElement> atLeastOne(org.openqa.selenium.By locator) {
        return fluent(Config.explicitTimeout())
                .until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, 0));
    }

    public boolean isGone(org.openqa.selenium.By locator, Duration timeout) {
        try {
            return fluent(timeout).until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public boolean isPresent(org.openqa.selenium.By locator, Duration timeout) {
        try {
            fluent(timeout).until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public <T> T until(Function<WebDriver, T> condition, Duration timeout, String message) {
        return fluent(timeout).withMessage(message).until(condition);
    }
}
