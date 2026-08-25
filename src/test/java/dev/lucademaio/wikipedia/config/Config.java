package dev.lucademaio.wikipedia.config;

import java.time.Duration;

/**
 * Single place where the suite reads its environment. Everything is a system property
 * with a local-friendly default, so the same jar runs on a laptop and on CI without
 * code changes (CI only overrides -Dudid / -DappiumUrl).
 */
public final class Config {

    private Config() {
    }

    public static final String APP_PACKAGE = "org.wikipedia";
    public static final String APP_ACTIVITY = "org.wikipedia.main.MainActivity";

    public static String appiumUrl() {
        return System.getProperty("appiumUrl", "http://127.0.0.1:4723");
    }

    /** Absolute path to the APK. Empty means "the app is already installed on the device". */
    public static String appPath() {
        return System.getProperty("appPath", "");
    }

    public static String platformVersion() {
        return System.getProperty("platformVersion", "");
    }

    /** Keep app data between tests. False (the default) gives every test a clean install state. */
    public static boolean noReset() {
        return Boolean.parseBoolean(System.getProperty("noReset", "false"));
    }

    public static Duration explicitTimeout() {
        return Duration.ofSeconds(Long.parseLong(System.getProperty("timeoutSeconds", "20")));
    }

    public static Duration pollInterval() {
        return Duration.ofMillis(Long.parseLong(System.getProperty("pollMillis", "250")));
    }
}
