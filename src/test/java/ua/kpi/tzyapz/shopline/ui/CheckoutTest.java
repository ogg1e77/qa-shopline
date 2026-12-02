package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UI-сценарії сторінки товару та кошика: TC-008, TC-010 зі спринта 3 (docs/ui-scenarios.md).
 * TC-012 (99 + 1 = 100 у кошику) навмисно не автоматизовано як «зелений»: це відомий дефект BUG-001 демо.
 */
@DisplayName("UI · Товар і кошик (F-80, GUI-30)")
class CheckoutTest extends BaseUiTest {

    private static final String COMBINATION_PLIERS = BASE_URL + "product/01M8T0V2A7Q7G6DNPNWQJ8XBPN";
    private static final String LONG_NOSE_PLIERS = BASE_URL + "product/01M8T0V2BB50M3NAAV68JGM8CW";

    @Test
    @DisplayName("TC-010: Quantity = 100 зводиться до 99 з повідомленням «You can order at most 99 of this product.»")
    void quantity100IsClampedTo99() {
        driver.get(COMBINATION_PLIERS);
        WebElement qty = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("[data-test='quantity']")));
        qty.clear();
        qty.sendKeys("100");

        wait.until(ExpectedConditions.attributeToBe(qty, "value", "99"));
        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("[data-test='add-to-cart']"))).click();

        // З'являються два тости («Product added…» і повідомлення про максимум): перевіряємо, що є потрібний.
        boolean maxMessageShown = wait.until(d -> d.findElements(By.cssSelector(".toast-message")).stream()
            .anyMatch(t -> t.getText().contains("You can order at most 99 of this product.")));
        assertAll(
            () -> assertTrue(maxMessageShown),
            () -> assertEquals("99", qty.getAttribute("value"))
        );
    }

    @Test
    @DisplayName("TC-008: для товару Out of stock кнопка «Add to cart» неактивна, «Add to favourites» активна")
    void outOfStockDisablesAddToCart() {
        driver.get(LONG_NOSE_PLIERS);
        assertEquals("Out of stock", textOf("out-of-stock"));
        WebElement add = driver.findElement(By.cssSelector("[data-test='add-to-cart']"));
        WebElement favourites = driver.findElement(By.cssSelector("[data-test='add-to-favorites']"));
        assertAll(
            () -> assertFalse(add.isEnabled(), "Add to cart має бути неактивна"),
            () -> assertTrue(favourites.isEnabled(), "Add to favourites має бути активна")
        );
    }
}
