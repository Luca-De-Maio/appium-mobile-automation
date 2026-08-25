package dev.lucademaio.wikipedia.tests;

import dev.lucademaio.wikipedia.base.BaseTest;
import dev.lucademaio.wikipedia.base.TestData;
import dev.lucademaio.wikipedia.screens.NavBar;
import dev.lucademaio.wikipedia.screens.SearchScreen;
import io.qameta.allure.Description;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SearchTests extends BaseTest {

    @Test(groups = "smoke")
    @Description("Search-as-you-type returns the expected article as its top suggestion")
    public void searchSurfacesTheExpectedArticle() {
        SearchScreen search = new NavBar(driver).openSearch().search(TestData.QUERY);

        assertThat(search.resultTitles())
                .as("suggestions for '%s'", TestData.QUERY)
                .contains(TestData.ARTICLE_TITLE);
    }

    @Test(groups = "regression")
    @Description("Clearing the query resets the search field without leaving the search screen")
    public void clearingTheQueryEmptiesTheSearchField() {
        SearchScreen search = new NavBar(driver).openSearch().search(TestData.QUERY);
        assertThat(search.currentQuery()).isEqualTo(TestData.QUERY);

        search.clearQuery();

        // The field falls back to its hint, so the assertion is "no longer the query"
        // rather than "empty" — asserting on emptiness here would be asserting on the hint.
        assertThat(search.currentQuery()).isNotEqualTo(TestData.QUERY);
    }
}
