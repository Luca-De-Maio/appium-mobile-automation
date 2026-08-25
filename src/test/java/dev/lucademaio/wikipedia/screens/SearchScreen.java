package dev.lucademaio.wikipedia.screens;

import dev.lucademaio.wikipedia.support.Interstitials;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * The search tab. Note the two locator styles side by side: the toolbar is a classic
 * View hierarchy with resource-ids, while the result rows are Jetpack Compose and
 * expose no ids at all — only text. Same screen, two locator strategies.
 */
public class SearchScreen extends BaseScreen {

    private static final By SEARCH_CARD = By.id("org.wikipedia:id/search_card");
    private static final By SEARCH_INPUT = By.id("org.wikipedia:id/search_src_text");
    private static final By CLEAR_QUERY = By.id("org.wikipedia:id/search_close_btn");
    private static final By RESULTS_CONTAINER = By.id("org.wikipedia:id/fragment_search_results");
    private static final By RESULT_TITLES =
            By.xpath("//*[@resource-id='org.wikipedia:id/fragment_search_results']"
                    + "//android.view.View[@clickable='true']//android.widget.TextView[1]");
    private static final By HISTORY_LIST = By.id("org.wikipedia:id/history_list");

    public SearchScreen(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected By selfLocator() {
        return HISTORY_LIST;
    }

    @Override
    public void waitUntilDisplayed() {
        // The widget promo can land on top of this tab on first run.
        new Interstitials(driver).dismissAll();
        waits.visible(selfLocator());
    }

    public SearchScreen search(String query) {
        tap(SEARCH_CARD);
        type(SEARCH_INPUT, query);
        waits.visible(RESULTS_CONTAINER);
        return this;
    }

    /**
     * Waits for the suggestion list to settle on the query before reading it. Search-as-you-type
     * renders results for the prefixes too, so asserting on the first list that appears is the
     * single most reliable way to make this test flaky.
     */
    public List<String> resultTitles() {
        waits.until(d -> {
                    List<WebElement> rows = d.findElements(RESULT_TITLES);
                    return rows.isEmpty() ? null : rows;
                }, Duration.ofSeconds(20),
                "search results never rendered");
        return driver.findElements(RESULT_TITLES).stream().map(WebElement::getText).toList();
    }

    public boolean hasResultTitled(String title) {
        return waits.until(d -> d.findElements(RESULT_TITLES).stream()
                        .map(WebElement::getText)
                        .anyMatch(t -> t.equals(title)) ? Boolean.TRUE : null,
                Duration.ofSeconds(20),
                "no result titled '" + title + "'");
    }

    public ArticleScreen openResultTitled(String title) {
        hasResultTitled(title);
        driver.findElements(RESULT_TITLES).stream()
                .filter(e -> e.getText().equals(title))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Result '" + title + "' disappeared before it could be opened"))
                .click();
        ArticleScreen article = new ArticleScreen(driver);
        article.waitUntilLoaded();
        return article;
    }

    public SearchScreen clearQuery() {
        tap(CLEAR_QUERY);
        return this;
    }

    public String currentQuery() {
        return textOf(SEARCH_INPUT);
    }
}
