package com.gridpulse.listeners;

import com.gridpulse.driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TestFailureListener implements IInvokedMethodListener, ITestListener {

    private static final Logger LOG = LoggerFactory.getLogger(TestFailureListener.class);
    private static final String ARTIFACTS_CAPTURED_ATTR = "gridpulse.artifactsCaptured";
    private static final DateTimeFormatter TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS").withZone(ZoneOffset.UTC);

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE) {
            captureArtifacts(result);
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        captureArtifacts(result);
    }

    private void captureArtifacts(ITestResult result) {
        if (Boolean.TRUE.equals(result.getAttribute(ARTIFACTS_CAPTURED_ATTR)) || !DriverFactory.hasDriver()) {
            return;
        }
        result.setAttribute(ARTIFACTS_CAPTURED_ATTR, Boolean.TRUE);

        WebDriver driver = DriverFactory.getDriver();
        String browser = DriverFactory.getBrowserName();
        String testId = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName();
        String stamp = TS_FORMAT.format(Instant.now());
        String baseName = browser + "_" + testId + "_" + stamp;

        String currentUrl = safeCurrentUrl(driver);
        LOG.error("Test failed: {} [browser={}, url={}]", testId, browser, currentUrl);
        Reporter.log("Failure URL [" + browser + "]: " + currentUrl);

        captureScreenshot(driver, baseName);
        captureBrowserLogs(driver, baseName);
    }

    private static String safeCurrentUrl(WebDriver driver) {
        try {
            return driver.getCurrentUrl();
        } catch (WebDriverException e) {
            return "<unavailable>";
        }
    }

    private static void captureScreenshot(WebDriver driver, String baseName) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return;
        }
        try {
            byte[] png = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            Path outDir = Paths.get("target", "artifacts", "screenshots");
            Files.createDirectories(outDir);
            Path dest = outDir.resolve(baseName + ".png");
            Files.write(dest, png);
            LOG.info("Saved failure screenshot: {}", dest);
            Reporter.log("Screenshot: " + dest);
        } catch (IOException | WebDriverException e) {
            LOG.warn("Unable to capture screenshot for {}: {}", baseName, e.getMessage());
        }
    }

    private static void captureBrowserLogs(WebDriver driver, String baseName) {
        try {
            LogEntries entries = driver.manage().logs().get(LogType.BROWSER);
            List<String> lines = new ArrayList<>();
            for (LogEntry entry : entries) {
                lines.add(String.format("[%s] %s %s",
                        Instant.ofEpochMilli(entry.getTimestamp()),
                        entry.getLevel(),
                        entry.getMessage()));
            }
            if (lines.isEmpty()) {
                lines.add("No browser console entries recorded.");
            }
            Path outDir = Paths.get("target", "artifacts", "logs");
            Files.createDirectories(outDir);
            Path dest = outDir.resolve(baseName + ".log");
            Files.write(dest, lines, StandardCharsets.UTF_8);
            LOG.info("Saved browser console logs: {}", dest);
            Reporter.log("Browser logs: " + dest);
        } catch (IOException | WebDriverException e) {
            LOG.debug("Browser console log capture unavailable for {}: {}", baseName, e.getMessage());
        }
    }
}
