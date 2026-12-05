package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Спільна основа UI-тестів: кожен тест сам відкриває і закриває браузер (чиста сесія, порожній кошик).
 * Без Thread.sleep і неявних очікувань — лише WebDriverWait. Запуск з видимим браузером:
 * mvn test -DexcludedGroups=none -Dheadless=false
 */
@Tag("ui")
abstract class BaseUiTest {

    protected static final String BASE_URL = "https://practicesoftwaretesting.com/";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Чекає, поки елемент за data-test стане видимим, і повертає його текст. */
    protected String textOf(String dataTest) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("[data-test='" + dataTest + "']"))).getText();
    }

    /**
     * Відкриває сторінку товару за точною назвою через пошук на головній сторінці.
     * Адреси товарів (ID) на demo змінюються після оновлення постачальника, тому не зашиваються в тест.
     */
    protected void openProductByName(String name) {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("[data-test='search-query']"))).sendKeys(name);
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();

        WebElement card = wait.until(d -> {
            try {
                List<WebElement> cards = d.findElements(By.cssSelector("a[data-test^='product-']"));
                return cards.stream()
                    .filter(c -> c.findElement(By.cssSelector("[data-test='product-name']")).getText().equals(name))
                    .findFirst().orElse(null);
            } catch (StaleElementReferenceException e) {
                return null; // список перемалювався — спробувати ще раз
            }
        });
        card.click();
        wait.until(ExpectedConditions.urlContains("/product/"));
        wait.until(d -> name.equals(d.findElement(By.cssSelector("[data-test='product-name']")).getText()));
    }
}
