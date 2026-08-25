package dev.lucademaio.wikipedia.support;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.TimeoutException;

import java.time.Duration;
import java.util.function.Function;

/**
 * Runs a block of code against the app's WebView instead of its native views.
 *
 * This app is hybrid: a native shell around a WebView that renders the article from
 * Wikipedia's mobile-html endpoint. Article content therefore has two possible readings,
 * and they are not equivalent:
 *
 *  - the native accessibility tree, which Chromium publishes lazily and was measured
 *    holding nothing but the title on a page that was fully rendered on screen;
 *  - the DOM, over the WEBVIEW context, which is what the page actually is.
 *
 * The DOM is the source of truth, so content assertions go through here. The cost is a
 * chromedriver matching the device's WebView; the Appium server is started with
 * uiautomator2:chromedriver_autodownload so it fetches the right one itself.
 *
 * Every path restores NATIVE_APP. A test that leaves the driver in web context fails on
 * its next native locator with an error that says nothing about the real cause.
 */
public final class HybridContext {

    public static final String NATIVE = "NATIVE_APP";
    public static final String WEB_VIEW_PREFIX = "WEBVIEW";

    private final AndroidDriver driver;

    public HybridContext(AndroidDriver driver) {
        this.driver = driver;
    }

    public <T> T inWebView(Function<AndroidDriver, T> action) {
        String webView = awaitWebViewContext();
        try {
            driver.context(webView);
            return action.apply(driver);
        } finally {
            driver.context(NATIVE);
        }
    }

    /** The WebView context appears only once the WebView is attached, a beat after the screen. */
    private String awaitWebViewContext() {
        Duration timeout = Duration.ofSeconds(30);
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        do {
            var webView = driver.getContextHandles().stream()
                    .map(Object::toString)
                    .filter(c -> c.startsWith(WEB_VIEW_PREFIX))
                    .findFirst();
            if (webView.isPresent()) {
                return webView.get();
            }
        } while (System.currentTimeMillis() < deadline);
        throw new TimeoutException("No WEBVIEW context after " + timeout.toSeconds()
                + "s; contexts were " + driver.getContextHandles());
    }
}
