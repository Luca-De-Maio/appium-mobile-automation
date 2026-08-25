package dev.lucademaio.wikipedia.tests;

import dev.lucademaio.wikipedia.base.BaseTest;
import dev.lucademaio.wikipedia.base.TestData;
import dev.lucademaio.wikipedia.flows.Journeys;
import dev.lucademaio.wikipedia.screens.ArticleScreen;
import io.qameta.allure.Description;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ArticleTests extends BaseTest {

    @Test(groups = "smoke")
    @Description("Opening a search result renders that article inside the WebView")
    public void articleOpensFromSearchResult() {
        ArticleScreen article = new Journeys(driver)
                .openArticleFromSearch(TestData.QUERY, TestData.ARTICLE_TITLE);

        assertThat(article.title()).isEqualTo(TestData.ARTICLE_TITLE);
        assertThat(article.containsText(TestData.ARTICLE_DESCRIPTION))
                .as("article subtitle rendered in the WebView")
                .isTrue();
    }

    @Test(groups = "regression")
    @Description("The reader exposes its native actions alongside the WebView content")
    public void readerActionsAreAvailable() {
        ArticleScreen article = new Journeys(driver)
                .openArticleFromSearch(TestData.QUERY, TestData.ARTICLE_TITLE);

        assertThat(article.hasContentsAction()).as("Contents action").isTrue();
        assertThat(article.hasFindInArticleAction()).as("Find in article action").isTrue();
        assertThat(article.openTabsCount()).as("article opened in a tab").isEqualTo("1");
    }
}
