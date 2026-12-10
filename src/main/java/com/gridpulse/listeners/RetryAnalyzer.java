package com.gridpulse.listeners;

import com.gridpulse.config.TestConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.concurrent.atomic.AtomicInteger;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LoggerFactory.getLogger(RetryAnalyzer.class);
    private final AtomicInteger attempts = new AtomicInteger(0);

    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = TestConfig.maxRetries();
        int current = attempts.incrementAndGet();
        if (current <= maxRetries) {
            LOG.warn("Retrying {} ({}/{})", result.getMethod().getQualifiedName(), current, maxRetries);
            return true;
        }
        return false;
    }
}
