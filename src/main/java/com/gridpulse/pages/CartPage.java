package com.gridpulse.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class CartPage extends BasePage {

    private static final By CART_ITEM_NAMES = By.cssSelector(".cart_item .inventory_item_name");
    private static final By CHECKOUT_BUTTON = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
        waits.visible(CHECKOUT_BUTTON);
    }

    public List<String> itemNames() {
        return waits.allVisible(CART_ITEM_NAMES).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public CheckoutPage proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        waits.urlContains("/checkout-step-one.html");
        return new CheckoutPage(driver);
    }
}
