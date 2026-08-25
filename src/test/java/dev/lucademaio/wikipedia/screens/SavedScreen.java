package dev.lucademaio.wikipedia.screens;

import dev.lucademaio.wikipedia.support.Interstitials;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

/** The Saved tab: the user's reading lists, not the articles themselves. */
public class SavedScreen extends BaseScreen {

    private static final By LISTS = By.id("org.wikipedia:id/recycler_view");
    private static final By LIST_TITLE = By.id("org.wikipedia:id/item_title");
    private static final By LIST_SUMMARY = By.id("org.wikipedia:id/item_reading_list_statistical_description");

    public SavedScreen(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected By selfLocator() {
        return LISTS;
    }

    @Override
    public void waitUntilDisplayed() {
        new Interstitials(driver).dismissAll();
        waits.visible(selfLocator());
    }

    /** e.g. "1 article, 0.24 MB" — the app's own report of what it stored on the device. */
    public String defaultListSummary() {
        return textOf(LIST_SUMMARY);
    }

    public ReadingListScreen openDefaultList() {
        tap(LIST_TITLE);
        ReadingListScreen screen = new ReadingListScreen(driver);
        screen.waitUntilDisplayed();
        return screen;
    }
}
