package com.gridpulse.tests;

import com.gridpulse.pages.InventoryPage;
import com.gridpulse.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AuthTests extends BaseTest {

    @Test
    public void validStandardUserLogsInSuccessfully() {
        InventoryPage inventory = new LoginPage(driver())
                .open()
                .loginAs("standard_user", "secret_sauce");

        Assert.assertEquals(inventory.heading(), "Products");
        Assert.assertEquals(inventory.itemCount(), 6);
    }

    @Test
    public void lockedOutUserShowsErrorBanner() {
        LoginPage loginPage = new LoginPage(driver())
                .open()
                .attemptInvalidLogin("locked_out_user", "secret_sauce");

        Assert.assertTrue(
                loginPage.errorMessage().contains("Sorry, this user has been locked out"),
                "Unexpected error message: " + loginPage.errorMessage()
        );
    }

    @Test
    public void invalidPasswordShowsMismatchError() {
        LoginPage loginPage = new LoginPage(driver())
                .open()
                .attemptInvalidLogin("standard_user", "wrong_password");

        Assert.assertTrue(
                loginPage.errorMessage().contains("Username and password do not match"),
                "Unexpected error message: " + loginPage.errorMessage()
        );
    }
}
