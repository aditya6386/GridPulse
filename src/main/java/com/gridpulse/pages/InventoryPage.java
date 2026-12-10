package com.gridpulse.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.gridpulse.config.TestConfig;

import java.time.Duration;
import java.util.List;

public class InventoryPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector(".title");
    private static final By INVENTORY_ITEMS = By.cssSelector(".inventory_item");
    private static final By ITEM_NAME = By.cssSelector(".inventory_item_name");
    private static final By ITEM_PRICE = By.cssSelector(".inventory_item_price");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector("button.btn_inventory");
    private static final By SORT_SELECT = By.cssSelector(".product_sort_container");
    private static final By CART_LINK = By.cssSelector(".shopping_cart_link");
    private static final By CART_BADGE = By.cssSelector(".shopping_cart_badge");

    public InventoryPage(WebDriver driver) {
        super(driver);
        waits.visible(PAGE_TITLE);
    }

    public String heading() {
        return text(PAGE_TITLE);
    }

    public int itemCount() {
        return waits.allVisible(INVENTORY_ITEMS).size();
    }

    public List<Double> itemPrices() {
        return waits.allVisible(ITEM_PRICE).stream()
                .map(el -> Double.parseDouble(el.getText().replace("$", "").trim()))
                .toList();
    }

    public InventoryPage sortByValue(String optionValue) {
        WebElement dropdown = waits.visible(SORT_SELECT);
        new Select(dropdown).selectByValue(optionValue);
        return this;
    }

    public InventoryPage addProductToCart(String productName) {
        List<WebElement> items = waits.allVisible(INVENTORY_ITEMS);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.explicitWaitSeconds()));
        for (WebElement item : items) {
            String title = item.findElement(ITEM_NAME).getText().trim();
            if (title.equalsIgnoreCase(productName)) {
                WebElement button = wait.until(ExpectedConditions.elementToBeClickable(item.findElement(ADD_TO_CART_BUTTON)));
                button.click();
                wait.until(d -> "Remove".equalsIgnoreCase(item.findElement(ADD_TO_CART_BUTTON).getText().trim()));
                return this;
            }
        }
        throw new IllegalArgumentException("Product not found in inventory: " + productName);
    }

    public int cartBadgeCount() {
        if (!isDisplayed(CART_BADGE)) {
            return 0;
        }
        return Integer.parseInt(text(CART_BADGE));
    }

    public CartPage openCart() {
        click(CART_LINK);
        waits.urlContains("/cart.html");
        return new CartPage(driver);
    }
}
