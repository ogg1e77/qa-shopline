package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести класу DiscountCalculator. Очікувані значення обчислено вручну за SRS-1.1 (BL-50, BL-60).
 */
@DisplayName("DiscountCalculator · BL-50, BL-60")
class DiscountCalculatorTest {

    private DiscountCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new DiscountCalculator();
    }

    // BUG-010: v1 дає 5 % замість 10 % рівно на 5000.00 (умова «>» замість «≥»)
    @ParameterizedTest(name = "BL-50: підсумок {0} → {1} %")
    @DisplayName("BL-50: відсоток знижки на межах порогів 2000 / 5000 / 10000 (з обох боків)")
    @CsvSource({
        "0.00,     0",
        "1999.99,  0",
        "2000.00,  5",
        "2000.01,  5",
        "4999.99,  5",
        "5000.00,  10",
        "5000.01,  10",
        "9999.99,  10",
        "10000.00, 15",
        "10000.01, 15",
        "50000.00, 15"
    })
    void volumeDiscountPercentOnBoundaries(String subtotal, int expectedPercent) {
        assertEquals(expectedPercent, calc.volumeDiscountPercent(new BigDecimal(subtotal)));
    }

    // BUG-010 (рядок 5000.00) і BUG-011 (рядок 2000.10)
    @ParameterizedTest(name = "BL-50: знижка з {0} = {1}")
    @DisplayName("BL-50: сума знижки, округлення HALF_UP до копійок")
    @CsvSource({
        "1999.99,  0.00",
        "2000.00,  100.00",
        "2000.10,  100.01",
        "3000.00,  150.00",
        "5000.00,  500.00",
        "7777.77,  777.78",
        "10000.00, 1500.00"
    })
    void volumeDiscountAmount(String subtotal, String expected) {
        assertEquals(new BigDecimal(expected), calc.volumeDiscount(new BigDecimal(subtotal)));
    }

    @Test
    @DisplayName("BL-50: від'ємна сума → IllegalArgumentException (для обох методів)")
    void negativeSubtotalThrows() {
        BigDecimal negative = new BigDecimal("-0.01");
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> calc.volumeDiscountPercent(negative)),
            () -> assertThrows(IllegalArgumentException.class, () -> calc.volumeDiscount(negative))
        );
    }

    @ParameterizedTest(name = "BL-60: після знижки {0} → доставка {1}")
    @DisplayName("BL-60: доставка 120.00 до 1500, безкоштовна від 1500 (межа з обох боків)")
    @CsvSource({
        "0.00,    120.00",
        "1499.99, 120.00",
        "1500.00, 0.00",
        "1500.01, 0.00",
        "9000.00, 0.00"
    })
    void shippingFeeOnBoundaries(String afterDiscount, String expected) {
        assertEquals(new BigDecimal(expected), calc.shippingFee(new BigDecimal(afterDiscount)));
    }

    @Test
    @DisplayName("BL-60: від'ємна сума → IllegalArgumentException")
    void negativeShippingBaseThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.shippingFee(new BigDecimal("-1")));
    }

    @Test
    @DisplayName("BL-50 + BL-60: 2000.00 → знижка 100.00, сума після знижки 1900.00, доставка безкоштовна")
    void discountThenShipping() {
        BigDecimal subtotal = new BigDecimal("2000.00");
        BigDecimal after = subtotal.subtract(calc.volumeDiscount(subtotal));
        assertAll(
            () -> assertEquals(new BigDecimal("1900.00"), after),
            () -> assertEquals(new BigDecimal("0.00"), calc.shippingFee(after))
        );
    }
}
