package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static ua.kpi.tzyapz.shopline.PromoCode.Type.FIXED;
import static ua.kpi.tzyapz.shopline.PromoCode.Type.PERCENT;

/**
 * Юніт-тести класу PromoCodeValidator. Очікувані значення — з SRS-1.1 (BL-70, BL-80).
 * Умова BL-80 про перевірку коду «в інших магазинах» у модулі не реалізується й не тестується
 * (вимога неперевірювана, див. docs/sprint2 — реєстр дефектів вимог).
 */
@DisplayName("PromoCodeValidator · BL-70, BL-80")
class PromoCodeValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final BigDecimal SUBTOTAL = new BigDecimal("1000.00");
    private final PromoCodeValidator validator = new PromoCodeValidator();

    private static PromoCode percent(String code, int value, LocalDate expires) {
        return new PromoCode(code, PERCENT, BigDecimal.valueOf(value), expires, false, false);
    }

    private static PromoCode fixed(String value) {
        return new PromoCode("SALE500", FIXED, new BigDecimal(value), TODAY.plusDays(5), false, false);
    }

    // ---------- BL-70: validate ----------

    @Test
    @DisplayName("BL-70: коректний код — valid = true, причина порожня")
    void validCodeHasEmptyReason() {
        PromoCodeValidator.ValidationResult r =
            validator.validate(percent("SPRING10", 10, TODAY.plusDays(30)), TODAY, SUBTOTAL);
        assertAll(
            () -> assertTrue(r.valid()),
            () -> assertEquals("", r.reason())
        );
    }

    @ParameterizedTest(name = "BL-70: код «{0}» → valid={1}")
    @DisplayName("BL-70: довжина коду 6..10 (межі з обох боків)")
    @CsvSource({"ABCDE, false", "ABCDEF, true", "ABCDEFGHIJ, true", "ABCDEFGHIJK, false"})
    void codeLengthBoundaries(String code, boolean expectedValid) {
        assertEquals(expectedValid,
            validator.validate(percent(code, 10, TODAY.plusDays(30)), TODAY, SUBTOTAL).valid());
    }

    @Test
    @DisplayName("BL-70: код, що закінчився вчора — не придатний, причина не порожня")
    void expiredYesterdayIsInvalid() {
        PromoCodeValidator.ValidationResult r =
            validator.validate(percent("SPRING10", 10, TODAY.minusDays(1)), TODAY, SUBTOTAL);
        assertAll(
            () -> assertFalse(r.valid()),
            () -> assertFalse(r.reason().isBlank())
        );
    }

    // BUG-012: v1 відхиляє код у день закінчення (isBefore замість !isAfter)
    @Test
    @DisplayName("BL-70: у день закінчення код ще придатний (дата закінчення включно)")
    void expiresTodayIsStillValid() {
        assertTrue(validator.validate(percent("SPRING10", 10, TODAY), TODAY, SUBTOTAL).valid());
    }

    @Test
    @DisplayName("BL-70: код, що діє до завтра — придатний")
    void expiresTomorrowIsValid() {
        assertTrue(validator.validate(percent("SPRING10", 10, TODAY.plusDays(1)), TODAY, SUBTOTAL).valid());
    }

    // BUG-013: v1 не перевіряє ознаку «одноразовий код вже використано»
    @Test
    @DisplayName("BL-70: використаний одноразовий код не придатний, причина не порожня")
    void usedSingleUseCodeIsInvalid() {
        PromoCode used = new PromoCode("ONCE2026", PERCENT, BigDecimal.TEN, TODAY.plusDays(30), true, true);
        PromoCodeValidator.ValidationResult r = validator.validate(used, TODAY, SUBTOTAL);
        assertAll(
            () -> assertFalse(r.valid()),
            () -> assertFalse(r.reason().isBlank())
        );
    }

    @Test
    @DisplayName("BL-70: невикористаний одноразовий код придатний")
    void unusedSingleUseCodeIsValid() {
        PromoCode unused = new PromoCode("ONCE2026", PERCENT, BigDecimal.TEN, TODAY.plusDays(30), true, false);
        assertTrue(validator.validate(unused, TODAY, SUBTOTAL).valid());
    }

    @Test
    @DisplayName("BL-70: багаторазовий код придатний незалежно від ознаки used")
    void reusableCodeIgnoresUsedFlag() {
        PromoCode reusable = new PromoCode("SPRING10", PERCENT, BigDecimal.TEN, TODAY.plusDays(30), false, true);
        assertTrue(validator.validate(reusable, TODAY, SUBTOTAL).valid());
    }

    @ParameterizedTest(name = "BL-70: {0} % → valid={1}")
    @DisplayName("BL-70: відсоток 1..50 (межі з обох боків)")
    @CsvSource({"0, false", "1, true", "50, true", "51, false"})
    void percentBoundaries(int value, boolean expectedValid) {
        assertEquals(expectedValid,
            validator.validate(percent("SPRING10", value, TODAY.plusDays(30)), TODAY, SUBTOTAL).valid());
    }

    @ParameterizedTest(name = "BL-70: фіксована {0} при підсумку 1000.00 → valid={1}")
    @DisplayName("BL-70: фіксована сума > 0 і ≤ підсумку (межі з обох боків)")
    @CsvSource({"0.00, false", "0.01, true", "1000.00, true", "1000.01, false"})
    void fixedBoundaries(String value, boolean expectedValid) {
        assertEquals(expectedValid, validator.validate(fixed(value), TODAY, SUBTOTAL).valid());
    }

    // ---------- BL-80: apply ----------

    @ParameterizedTest(name = "BL-80: {0} % від {1} = {2}")
    @DisplayName("BL-80: знижка для відсоткового коду, HALF_UP до копійок")
    @CsvSource({
        "10, 1000.00, 100.00",
        "10, 333.33,  33.33",
        "5,  10.50,   0.53",
        "50, 0.03,    0.02"
    })
    void applyPercent(int pct, String subtotal, String expected) {
        BigDecimal discount =
            validator.apply(percent("SPRING10", pct, TODAY.plusDays(30)), TODAY, new BigDecimal(subtotal));
        assertEquals(new BigDecimal(expected), discount);
    }

    @Test
    @DisplayName("BL-80: знижка для фіксованого коду дорівнює значенню коду")
    void applyFixed() {
        assertEquals(new BigDecimal("500.00"),
            validator.apply(fixed("500"), TODAY, new BigDecimal("1200.00")));
    }

    @Test
    @DisplayName("BL-80: непридатний код → IllegalArgumentException із причиною")
    void applyInvalidThrowsWithReason() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> validator.apply(percent("SPRING10", 10, TODAY.minusDays(1)), TODAY, SUBTOTAL));
        assertFalse(ex.getMessage() == null || ex.getMessage().isBlank());
    }
}
