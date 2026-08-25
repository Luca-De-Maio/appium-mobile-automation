package dev.lucademaio.wikipedia.tests;

import dev.lucademaio.wikipedia.base.BaseTest;
import dev.lucademaio.wikipedia.base.TestData;
import dev.lucademaio.wikipedia.flows.Journeys;
import dev.lucademaio.wikipedia.screens.ArticleScreen;
import io.qameta.allure.Description;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lifecycle and orientation: the two ways Android destroys and rebuilds a screen
 * underneath a user who did nothing wrong. A web suite has no equivalent, and these
 * are where real state-restoration bugs live.
 */
public class AppLifecycleTests extends BaseTest {

    @Test(groups = "regression")
    @Description("An open article survives the app being backgrounded and resumed")
    public void articleSurvivesBackgrounding() {
        ArticleScreen article = new Journeys(driver)
                .openArticleFromSearch(TestData.QUERY, TestData.ARTICLE_TITLE);

        device.background(Duration.ofSeconds(5));

        article.waitUntilLoaded();
        assertThat(article.title())
                .as("same article after resume")
                .isEqualTo(TestData.ARTICLE_TITLE);
    }

    @Test(groups = "regression")
    @Description("An open article survives a rotation to landscape and back")
    public void articleSurvivesRotation() {
        ArticleScreen article = new Journeys(driver)
                .openArticleFromSearch(TestData.QUERY, TestData.ARTICLE_TITLE);

        try {
            device.rotateLandscape();
            article.waitUntilLoaded();
            assertThat(article.title())
                    .as("article still rendered in landscape")
                    .isEqualTo(TestData.ARTICLE_TITLE);
        } finally {
            // Orientation is device state: leaving it landscape breaks every later test.
            device.rotatePortrait();
        }
    }
}
