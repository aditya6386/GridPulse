package com.gridpulse.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");
    private static final By ERROR_BANNER = By.cssSelector("[data-test='error']");
    private static final By TOTAL_LABEL = By.cssSelector(".summary_total_label");
    private static final By FINISH_BUTTON = By.id("finish");
    private static final By COMPLETE_HEADER = By.cssSelector(".complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
        waits.visible(FIRST_NAME);
    }

    public CheckoutPage fillCustomerDetails(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        return this;
    }

    public CheckoutPage submitStepOne() {
        click(CONTINUE_BUTTON);
        return this;
    }

    public String stepOneError() {
        return text(ERROR_BANNER);
    }

    public String orderTotalLabel() {
        waits.urlContains("/checkout-step-two.html");
        return text(TOTAL_LABEL);
    }

    public CheckoutPage finishOrder() {
        click(FINISH_BUTTON);
        waits.urlContains("/checkout-complete.html");
        return this;
    }

    public String completionHeading() {
        return text(COMPLETE_HEADER);
    }
}
