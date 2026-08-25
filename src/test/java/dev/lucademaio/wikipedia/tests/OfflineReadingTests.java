package dev.lucademaio.wikipedia.tests;

import dev.lucademaio.wikipedia.base.BaseTest;
import dev.lucademaio.wikipedia.base.TestData;
import dev.lucademaio.wikipedia.flows.Journeys;
import dev.lucademaio.wikipedia.screens.ArticleScreen;
import dev.lucademaio.wikipedia.screens.NavBar;
import dev.lucademaio.wikipedia.screens.ReadingListScreen;
import dev.lucademaio.wikipedia.screens.SavedScreen;
import io.qameta.allure.Description;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The reason this suite exists. Offline reading is the feature with no web equivalent:
 * it can only be verified by taking the device's network away and asking the app to
 * serve content it already stored. Everything else here — search, navigation — is a
 * mobile skin over behaviour a browser suite could also check.
 */
public class OfflineReadingTests extends BaseTest {

    private static final By MAIN_NAV = By.id("org.wikipedia:id/main_nav_tab_layout");

    @Test(groups = "smoke")
    @Description("A saved article opens and renders with wifi and mobile data both off")
    public void savedArticleIsReadableWithNoNetwork() {
        new Journeys(driver).saveArticleForOffline(TestData.QUERY, TestData.ARTICLE_TITLE);
        device.backUntilVisible(MAIN_NAV, 5);

        ReadingListScreen list = new NavBar(driver).openSaved().openDefaultList();
        assertThat(list.articleTitles()).contains(TestData.ARTICLE_TITLE);

        device.goOffline();
        assertThat(device.isWifiOn()).as("device really is offline").isFalse();

        ArticleScreen article = list.openArticle(TestData.ARTICLE_TITLE);

        assertThat(article.title())
                .as("article served from local storage")
                .isEqualTo(TestData.ARTICLE_TITLE);
        assertThat(article.containsText(TestData.ARTICLE_DESCRIPTION))
                .as("body content rendered offline, not just the shell")
                .isTrue();
    }

    @Test(groups = "regression")
    @Description("The reading list reports the saved article as available offline")
    public void readingListReportsOfflineAvailability() {
        new Journeys(driver).saveArticleForOffline(TestData.QUERY, TestData.ARTICLE_TITLE);
        device.backUntilVisible(MAIN_NAV, 5);

        SavedScreen saved = new NavBar(driver).openSaved();
        assertThat(saved.defaultListSummary())
                .as("list summary on the Saved tab")
                .contains("1 article");

        ReadingListScreen list = saved.openDefaultList();
        assertThat(list.offlineSummary())
                .as("the app's own offline-availability report")
                .contains("1 of 1 article available offline");
    }

    @Test(groups = "regression")
    @Description("Going offline and back online leaves search working again")
    public void searchRecoversAfterConnectivityReturns() {
        device.goOffline();
        device.goOnline();

        // The app caches nothing for a query it has never seen, so a result here proves
        // the network round trip really came back — not that a stale list is still on screen.
        var results = new NavBar(driver).openSearch().search(TestData.QUERY).resultTitles();

        assertThat(results).contains(TestData.ARTICLE_TITLE);
    }
}
