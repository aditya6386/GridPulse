package com.gridpulse.pages;

import com.gridpulse.support.WaitHelper;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitHelper waits;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new WaitHelper(driver);
    }

    protected void click(By locator) {
        waits.clickable(locator).click();
    }

    protected void type(By locator, String value) {
        WebElement element = waits.visible(locator);
        element.clear();
        element.sendKeys(value);
    }

    protected String text(By locator) {
        return waits.visible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waits.visible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
