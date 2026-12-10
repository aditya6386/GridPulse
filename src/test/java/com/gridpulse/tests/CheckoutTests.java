package com.gridpulse.tests;

import com.gridpulse.pages.CartPage;
import com.gridpulse.pages.CheckoutPage;
import com.gridpulse.pages.InventoryPage;
import com.gridpulse.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class CheckoutTests extends BaseTest {

    @Test
    public void completeEndToEndCheckoutFlow() {
        InventoryPage inventory = new LoginPage(driver())
                .open()
                .loginAs("standard_user", "secret_sauce")
                .addProductToCart("Sauce Labs Backpack")
                .addProductToCart("Sauce Labs Bike Light");

        Assert.assertEquals(inventory.cartBadgeCount(), 2);

        CartPage cart = inventory.openCart();
        Assert.assertEquals(
                cart.itemNames(),
                List.of("Sauce Labs Backpack", "Sauce Labs Bike Light")
        );

        CheckoutPage checkout = cart.proceedToCheckout()
                .fillCustomerDetails("Aditya", "Patel", "560001")
                .submitStepOne();

        Assert.assertTrue(checkout.orderTotalLabel().startsWith("Total: $"));

        checkout.finishOrder();
        Assert.assertEquals(checkout.completionHeading(), "Thank you for your order!");
    }

    @Test
    public void checkoutValidationRequiresPostalCode() {
        CheckoutPage checkout = new LoginPage(driver())
                .open()
                .loginAs("standard_user", "secret_sauce")
                .addProductToCart("Sauce Labs Backpack")
                .openCart()
                .proceedToCheckout()
                .fillCustomerDetails("Aditya", "Patel", "")
                .submitStepOne();

        Assert.assertTrue(
                checkout.stepOneError().contains("Postal Code is required"),
                "Unexpected validation error: " + checkout.stepOneError()
        );
    }
}
