package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

/** UI-сценарії входу: TC-001, TC-002, TC-017 зі спринта 3 (docs/ui-scenarios.md). */
@DisplayName("UI · Вхід (F-20)")
class LoginTest extends BaseUiTest {

    @Test
    @DisplayName("TC-001: хибний пароль → «Invalid email or password», адреса лишається /auth/login")
    void wrongPasswordShowsError() {
        driver.get(BASE_URL + "auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")))
            .sendKeys("customer@practicesoftwaretesting.com");
        driver.findElement(By.id("password")).sendKeys("wrongpass1");
        driver.findElement(By.cssSelector("[data-test='login-submit']")).click();

        String error = textOf("login-error");
        assertAll(
            () -> assertEquals("Invalid email or password", error),
            () -> assertTrue(driver.getCurrentUrl().contains("/auth/login")),
            () -> assertEquals("Sign in", textOf("nav-sign-in"))
        );
    }

    @Test
    @DisplayName("TC-002: порожні поля → «Email is required» і «Password is required», форма не надіслана")
    void emptyFieldsShowRequiredMessages() {
        driver.get(BASE_URL + "auth/login");
        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("[data-test='login-submit']"))).click();

        assertAll(
            () -> assertEquals("Email is required", textOf("email-error")),
            () -> assertEquals("Password is required", textOf("password-error")),
            () -> assertTrue(driver.getCurrentUrl().contains("/auth/login"))
        );
    }

    @Test
    @DisplayName("TC-017: /account без входу перенаправляє на /auth/login")
    void accountWithoutLoginRedirectsToLogin() {
        driver.get(BASE_URL + "account");
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }
}
