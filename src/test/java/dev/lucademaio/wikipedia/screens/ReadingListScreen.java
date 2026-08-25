package dev.lucademaio.wikipedia.screens;

import dev.lucademaio.wikipedia.support.Interstitials;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Inside one reading list: the saved articles and their offline-availability header. */
public class ReadingListScreen extends BaseScreen {

    private static final By ROOT = By.id("org.wikipedia:id/reading_list_recycler_view");
    private static final By OFFLINE_SUMMARY = By.id("org.wikipedia:id/item_reading_list_statistical_description");
    private static final By ARTICLE_TITLES = By.id("org.wikipedia:id/page_list_item_title");

    public ReadingListScreen(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected By selfLocator() {
        return ROOT;
    }

    @Override
    public void waitUntilDisplayed() {
        new Interstitials(driver).dismissAll();
        waits.visible(selfLocator());
    }

    /** e.g. "1 of 1 article available offline, 0.24 MB" — the app stating what it can serve offline. */
    public String offlineSummary() {
        return textOf(OFFLINE_SUMMARY);
    }

    public List<String> articleTitles() {
        return waits.atLeastOne(ARTICLE_TITLES).stream().map(WebElement::getText).toList();
    }

    public ArticleScreen openArticle(String title) {
        driver.findElements(ARTICLE_TITLES).stream()
                .filter(e -> e.getText().equals(title))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "'" + title + "' is not in the reading list. Present: " + articleTitles()))
                .click();
        ArticleScreen article = new ArticleScreen(driver);
        article.waitUntilLoaded();
        return article;
    }
}
