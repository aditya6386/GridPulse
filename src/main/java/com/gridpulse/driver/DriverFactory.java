package com.gridpulse.driver;

import com.gridpulse.config.TestConfig;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.logging.Level;

public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<String> BROWSER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void initDriver(String browserName) {
        String resolvedBrowser = (browserName == null || browserName.isBlank())
                ? TestConfig.defaultBrowser()
                : browserName.trim().toLowerCase();

        boolean headless = TestConfig.isHeadless();
        String gridUrl = TestConfig.gridUrl();

        WebDriver webDriver = createDriver(resolvedBrowser, headless, gridUrl);
        webDriver.manage().timeouts().implicitlyWait(Duration.ZERO);
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        DRIVER.set(webDriver);
        BROWSER.set(resolvedBrowser);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver is not initialized for the current thread.");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static String getBrowserName() {
        String browser = BROWSER.get();
        return browser != null ? browser : TestConfig.defaultBrowser();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
                BROWSER.remove();
            }
        }
    }

    private static WebDriver createDriver(String browser, boolean headless, String gridUrl) {
        Capabilities capabilities = buildOptions(browser, headless);
        if (gridUrl != null) {
            try {
                URL hubUrl = URI.create(gridUrl).toURL();
                return new RemoteWebDriver(hubUrl, capabilities);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid Selenium Grid URL: " + gridUrl, e);
            }
        }

        return switch (browser) {
            case "chrome" -> new ChromeDriver((ChromeOptions) capabilities);
            case "firefox" -> new FirefoxDriver((FirefoxOptions) capabilities);
            case "edge" -> new EdgeDriver((EdgeOptions) capabilities);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static Capabilities buildOptions(String browser, boolean headless) {
        LoggingPreferences logPrefs = new LoggingPreferences();
        logPrefs.enable(LogType.BROWSER, Level.ALL);

        return switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080", "--guest");
                options.setExperimentalOption("prefs", Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false
                ));
                options.setCapability("goog:loggingPrefs", logPrefs);
                yield options;
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                options.addArguments("--width=1920", "--height=1080");
                yield options;
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
                options.setCapability("ms:loggingPrefs", logPrefs);
                yield options;
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }
}
