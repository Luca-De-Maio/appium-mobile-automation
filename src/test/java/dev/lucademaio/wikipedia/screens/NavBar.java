package dev.lucademaio.wikipedia.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

/** The bottom navigation. A component, not a screen — it is present across screens. */
public class NavBar extends BaseScreen {

    private static final By ROOT = By.id("org.wikipedia:id/main_nav_tab_layout");
    private static final By HOME = By.id("org.wikipedia:id/nav_tab_home");
    private static final By SAVED = By.id("org.wikipedia:id/nav_tab_reading_lists");
    private static final By SEARCH = By.id("org.wikipedia:id/nav_tab_search");

    public NavBar(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected By selfLocator() {
        return ROOT;
    }

    public SearchScreen openSearch() {
        tap(SEARCH);
        SearchScreen screen = new SearchScreen(driver);
        screen.waitUntilDisplayed();
        return screen;
    }

    public SavedScreen openSaved() {
        tap(SAVED);
        SavedScreen screen = new SavedScreen(driver);
        screen.waitUntilDisplayed();
        return screen;
    }

    public void openHome() {
        tap(HOME);
    }
}
