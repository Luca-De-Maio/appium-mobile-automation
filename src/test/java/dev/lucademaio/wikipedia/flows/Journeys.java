package dev.lucademaio.wikipedia.flows;

import dev.lucademaio.wikipedia.screens.ArticleScreen;
import dev.lucademaio.wikipedia.screens.NavBar;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Step;

/**
 * Multi-screen journeys that several tests need to get to their starting position.
 * Kept out of the page objects so a screen never has to know what comes after it,
 * and out of the tests so a wording change does not touch five test methods.
 */
public final class Journeys {

    private final AndroidDriver driver;

    public Journeys(AndroidDriver driver) {
        this.driver = driver;
    }

    @Step("Search for '{query}' and open the article '{articleTitle}'")
    public ArticleScreen openArticleFromSearch(String query, String articleTitle) {
        return new NavBar(driver)
                .openSearch()
                .search(query)
                .openResultTitled(articleTitle);
    }

    @Step("Search for '{query}', open '{articleTitle}' and save it for offline reading")
    public ArticleScreen saveArticleForOffline(String query, String articleTitle) {
        ArticleScreen article = openArticleFromSearch(query, articleTitle);
        article.save();
        article.saveConfirmation();
        return article;
    }
}
