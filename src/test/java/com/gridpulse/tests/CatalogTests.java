package com.gridpulse.tests;

import com.gridpulse.pages.InventoryPage;
import com.gridpulse.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CatalogTests extends BaseTest {

    @Test
    public void sortProductsLowToHighOrdersPricesAscending() {
        InventoryPage inventory = new LoginPage(driver())
                .open()
                .loginAs("standard_user", "secret_sauce")
                .sortByValue("lohi");

        List<Double> actual = inventory.itemPrices();
        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);

        Assert.assertEquals(actual, expected, "Prices should be sorted low-to-high");
    }

    @Test
    public void sortProductsHighToLowOrdersPricesDescending() {
        InventoryPage inventory = new LoginPage(driver())
                .open()
                .loginAs("standard_user", "secret_sauce")
                .sortByValue("hilo");

        List<Double> actual = inventory.itemPrices();
        List<Double> expected = new ArrayList<>(actual);
        expected.sort(Collections.reverseOrder());

        Assert.assertEquals(actual, expected, "Prices should be sorted high-to-low");
    }
}
