package com.gridpulse.config;

public final class TestConfig {

    private static final String DEFAULT_BASE_URL = "https://www.saucedemo.com";
    private static final String DEFAULT_BROWSER = "chrome";
    private static final int DEFAULT_WAIT_SECONDS = 10;
    private static final int DEFAULT_RETRY_MAX = 1;

    private TestConfig() {
    }

    public static String baseUrl() {
        return read("base.url", "BASE_URL", DEFAULT_BASE_URL);
    }

    public static String defaultBrowser() {
        return read("browser", "BROWSER", DEFAULT_BROWSER).toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(read("headless", "HEADLESS", "true"));
    }

    public static String gridUrl() {
        String value = read("grid.url", "GRID_URL", "");
        return value.isBlank() ? null : value.trim();
    }

    public static int explicitWaitSeconds() {
        return Integer.parseInt(read("wait.seconds", "WAIT_SECONDS", String.valueOf(DEFAULT_WAIT_SECONDS)));
    }

    public static int maxRetries() {
        return Integer.parseInt(read("retry.max", "RETRY_MAX", String.valueOf(DEFAULT_RETRY_MAX)));
    }

    private static String read(String sysProp, String envVar, String fallback) {
        String propVal = System.getProperty(sysProp);
        if (propVal != null && !propVal.isBlank() && !propVal.startsWith("${")) {
            return propVal.trim();
        }
        String envVal = System.getenv(envVar);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        return fallback;
    }
}
