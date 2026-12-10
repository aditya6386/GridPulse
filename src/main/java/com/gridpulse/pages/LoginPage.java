package com.gridpulse.pages;

import com.gridpulse.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("user-name");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR_BANNER = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(TestConfig.baseUrl());
        waits.visible(USERNAME_INPUT);
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        submitCredentials(username, password);
        waits.urlContains("/inventory.html");
        return new InventoryPage(driver);
    }

    public LoginPage attemptInvalidLogin(String username, String password) {
        submitCredentials(username, password);
        waits.visible(ERROR_BANNER);
        return this;
    }

    public String errorMessage() {
        return text(ERROR_BANNER);
    }

    private void submitCredentials(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }
}
