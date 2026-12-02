package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** UI-сценарії пошуку: TC-004, TC-005 зі спринта 3 (docs/ui-scenarios.md). */
@DisplayName("UI · Пошук (F-60)")
class SearchTest extends BaseUiTest {

    private void search(String query) {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("[data-test='search-query']"))).sendKeys(query);
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
    }

    @Test
    @DisplayName("TC-004: пошук «hammer» → у списку лише товари з «hammer» у назві (без урахування регістру)")
    void searchHammerReturnsOnlyHammers() {
        search("hammer");
        // Чекаємо на сам стан списку, а не на підпис «Searched for» (він з'являється раніше за оновлення списку).
        List<WebElement> names = wait.until(d -> {
            List<WebElement> found = d.findElements(By.cssSelector("[data-test='product-name']"));
            boolean ready = !found.isEmpty()
                && found.stream().allMatch(e -> e.getText().toLowerCase().contains("hammer"));
            return ready ? found : null;
        });
        assertAll(
            () -> assertEquals("Searched for: hammer", textOf("search-caption")),
            () -> assertFalse(names.isEmpty()),
            () -> assertTrue(names.size() <= 9, "Результатів на одній сторінці не більше 9: " + names.size())
        );
    }

    @Test
    @DisplayName("TC-005: пошук без збігів → «There are no products found.», карток немає")
    void searchWithoutMatchesShowsNoProducts() {
        search("zzzqqq");
        String message = textOf("no-results");
        assertAll(
            () -> assertEquals("There are no products found.", message),
            () -> assertEquals("Searched for: zzzqqq", textOf("search-caption")),
            () -> assertTrue(driver.findElements(By.cssSelector("[data-test='product-name']")).isEmpty())
        );
    }
}
