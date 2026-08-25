package dev.lucademaio.wikipedia.screens;

import dev.lucademaio.wikipedia.support.HybridContext;
import dev.lucademaio.wikipedia.support.Interstitials;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * The article reader: a native toolbar and action bar wrapped around a WebView that
 * renders the article itself.
 */
public class ArticleScreen extends BaseScreen {

    private static final By WEB_VIEW = By.className("android.webkit.WebView");
    private static final By ACTIONS_BAR = By.id("org.wikipedia:id/page_actions_tab_layout");
    private static final By SAVE = By.id("org.wikipedia:id/page_save");
    private static final By CONTENTS = By.id("org.wikipedia:id/page_contents");
    private static final By FIND_IN_ARTICLE = By.id("org.wikipedia:id/page_find_in_article");
    private static final By TABS_COUNT = By.id("org.wikipedia:id/tabsCountText");
    private static final By SNACKBAR_TEXT = By.id("org.wikipedia:id/snackbar_text");

    public ArticleScreen(AndroidDriver driver) {
        super(driver);
    }

    @Override
    protected By selfLocator() {
        return ACTIONS_BAR;
    }

    /**
     * The reader is open and the WebView is attached.
     *
     * Deliberately does NOT wait for text inside the WebView. Chromium publishes its
     * accessibility tree to UiAutomator only when it feels like it, and it was measured
     * going missing on a fully rendered article — the failure screenshot showed the whole
     * page while the tree held nothing but the title. Any wait built on that tree is a
     * coin flip, so every assertion here reads a native view instead.
     */
    public void waitUntilLoaded() {
        Interstitials interstitials = new Interstitials(driver);
        for (int attempt = 0; attempt < 3; attempt++) {
            interstitials.dismissAll();
            if (waits.isPresent(ACTIONS_BAR, Duration.ofSeconds(10))) {
                break;
            }
        }
        waits.visible(ACTIONS_BAR);
        waits.visible(WEB_VIEW);
    }

    /** The article's own heading, read from the DOM rather than the accessibility tree. */
    public String title() {
        return new HybridContext(driver).inWebView(
                web -> web.findElement(By.cssSelector("h1")).getText().trim());
    }

    /** The URL the reader actually loaded — proves which article is on screen, and from where. */
    public String loadedUrl() {
        return new HybridContext(driver).inWebView(AndroidDriver::getCurrentUrl);
    }

    /** Whether the rendered document contains this text, anywhere — not just on screen. */
    public boolean containsText(String needle) {
        return new HybridContext(driver).inWebView(
                web -> web.findElement(By.tagName("body")).getText().contains(needle));
    }

    public ArticleScreen save() {
        tap(SAVE);
        return this;
    }

    /**
     * The snackbar the app raises right after saving.
     *
     * Worth noting why the assertion is not on the Save button: in this build its label
     * stays "Save" after a successful save, so the button is not a source of truth and a
     * test asserting on it would report a bug that is not there.
     */
    public String saveConfirmation() {
        return waits.visible(SNACKBAR_TEXT, Duration.ofSeconds(15)).getText();
    }

    public String openTabsCount() {
        return textOf(TABS_COUNT);
    }

    public boolean hasContentsAction() {
        return waits.isPresent(CONTENTS, Duration.ofSeconds(5));
    }

    public boolean hasFindInArticleAction() {
        return waits.isPresent(FIND_IN_ARTICLE, Duration.ofSeconds(5));
    }

}
