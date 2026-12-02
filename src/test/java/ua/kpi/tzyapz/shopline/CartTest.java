package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести класу Cart. Очікувані значення взято з SRS-1.1, розділ 5 (BL-10, BL-20, BL-40),
 * а не з поведінки коду. «Червоні» тести мають у коментарі ID звіту про дефект (docs/module-bug-reports.md).
 */
@DisplayName("Cart · BL-10, BL-20, BL-40")
class CartTest {

    private static final BigDecimal PRICE = new BigDecimal("100.00");
    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    // ---------- BL-10: addItem ----------

    @Test
    @DisplayName("BL-10: допустимий виклик додає рядок із заданою кількістю")
    void addItemStoresLine() {
        cart.addItem("HAM-010", "Молоток", PRICE, 2);
        assertAll(
            () -> assertEquals(2, cart.qtyOf("HAM-010")),
            () -> assertEquals(1, cart.items().size())
        );
    }

    @ParameterizedTest(name = "BL-10: qty={0} допустима")
    @DisplayName("BL-10: межі допустимої кількості 1 і 99 приймаються")
    @ValueSource(ints = {1, 2, 98, 99})
    void addItemAcceptsQtyInRange(int qty) {
        assertDoesNotThrow(() -> cart.addItem("HAM-010", "Молоток", PRICE, qty));
        assertEquals(qty, cart.qtyOf("HAM-010"));
    }

    // BUG-008: v1 приймає qty = 100 (MAX_QTY = 100 замість 99)
    @ParameterizedTest(name = "BL-10: qty={0} відхиляється")
    @DisplayName("BL-10: кількість поза 1..99 → IllegalArgumentException")
    @ValueSource(ints = {-1, 0, 100, 101})
    void addItemRejectsQtyOutOfRange(int qty) {
        assertThrows(IllegalArgumentException.class,
            () -> cart.addItem("HAM-010", "Молоток", PRICE, qty));
    }

    @ParameterizedTest(name = "BL-10: ціна {0} відхиляється")
    @DisplayName("BL-10: ціна ≤ 0 → IllegalArgumentException")
    @ValueSource(strings = {"0", "0.00", "-0.01", "-100"})
    void addItemRejectsNonPositivePrice(String price) {
        assertThrows(IllegalArgumentException.class,
            () -> cart.addItem("HAM-010", "Молоток", new BigDecimal(price), 1));
    }

    @ParameterizedTest(name = "BL-10: sku \"{0}\" відхиляється")
    @DisplayName("BL-10: порожній артикул → IllegalArgumentException")
    @ValueSource(strings = {"", "   "})
    void addItemRejectsBlankSku(String sku) {
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(sku, "Молоток", PRICE, 1));
    }

    @Test
    @DisplayName("BL-10: після відхиленого виклику вміст кошика не змінюється")
    void rejectedAddLeavesCartUnchanged() {
        cart.addItem("HAM-010", "Молоток", PRICE, 2);
        assertThrows(IllegalArgumentException.class, () -> cart.addItem("PLR-020", "Плоскогубці", PRICE, 0));
        assertAll(
            () -> assertEquals(1, cart.items().size()),
            () -> assertEquals(2, cart.itemCount()),
            () -> assertEquals(new BigDecimal("200.00"), cart.subtotal())
        );
    }

    @Test
    @DisplayName("BL-10: ціна зберігається з округленням до копійок HALF_UP (10.005 → 10.01)")
    void priceRoundedHalfUp() {
        cart.addItem("HAM-010", "Молоток", new BigDecimal("10.005"), 1);
        assertEquals(new BigDecimal("10.01"), cart.subtotal());
    }

    // ---------- BL-20: повторне додавання ----------

    // BUG-009: v1 замінює кількість замість додавання (після 2 + 3 у кошику 3, а не 5)
    @Test
    @DisplayName("BL-20: повторне додавання того самого sku збільшує кількість: 2 + 3 = 5, один рядок")
    void repeatedSkuSumsQuantity() {
        cart.addItem("HAM-010", "Молоток", PRICE, 2);
        cart.addItem("HAM-010", "Молоток", PRICE, 3);
        assertAll(
            () -> assertEquals(5, cart.qtyOf("HAM-010")),
            () -> assertEquals(1, cart.items().size())
        );
    }

    // BUG-009: v1 не сумує, тому після 60 + 39 у кошику 39, а не 99
    @Test
    @DisplayName("BL-20: сумарно 99 допустимо (60 + 39)")
    void repeatedSkuUpTo99Allowed() {
        cart.addItem("HAM-010", "Молоток", PRICE, 60);
        assertDoesNotThrow(() -> cart.addItem("HAM-010", "Молоток", PRICE, 39));
        assertEquals(99, cart.qtyOf("HAM-010"));
    }

    // BUG-009: v1 не сумує, тому не кидає виняток при сумарно 100
    @Test
    @DisplayName("BL-20: сумарно 100 (60 + 40) → IllegalArgumentException, кошик не змінюється")
    void repeatedSkuOver99Throws() {
        cart.addItem("HAM-010", "Молоток", PRICE, 60);
        assertThrows(IllegalArgumentException.class, () -> cart.addItem("HAM-010", "Молоток", PRICE, 40));
        assertEquals(60, cart.qtyOf("HAM-010"));
    }

    // ---------- BL-40: removeItem / changeQty / subtotal / itemCount ----------

    @Test
    @DisplayName("BL-40: removeItem видаляє рядок")
    void removeItemDeletesLine() {
        cart.addItem("HAM-010", "Молоток", PRICE, 2);
        cart.removeItem("HAM-010");
        assertEquals(0, cart.items().size());
    }

    @Test
    @DisplayName("BL-40: removeItem для відсутнього sku → NoSuchElementException")
    void removeMissingSkuThrows() {
        assertThrows(NoSuchElementException.class, () -> cart.removeItem("NOPE-000"));
    }

    @Test
    @DisplayName("BL-40: changeQty встановлює нову кількість (не додає)")
    void changeQtySetsNewValue() {
        cart.addItem("HAM-010", "Молоток", PRICE, 5);
        cart.changeQty("HAM-010", 7);
        assertEquals(7, cart.qtyOf("HAM-010"));
    }

    // BUG-008: v1 приймає qty = 100 у changeQty
    @ParameterizedTest(name = "BL-40: changeQty qty={0} відхиляється")
    @DisplayName("BL-40: changeQty поза 1..99 → IllegalArgumentException")
    @ValueSource(ints = {-1, 0, 100})
    void changeQtyRejectsOutOfRange(int qty) {
        cart.addItem("HAM-010", "Молоток", PRICE, 5);
        assertThrows(IllegalArgumentException.class, () -> cart.changeQty("HAM-010", qty));
    }

    @Test
    @DisplayName("BL-40: changeQty для відсутнього sku → NoSuchElementException")
    void changeQtyMissingSkuThrows() {
        assertThrows(NoSuchElementException.class, () -> cart.changeQty("NOPE-000", 3));
    }

    @ParameterizedTest(name = "BL-40: {0} × {1} + {2} × {3} = {4}")
    @DisplayName("BL-40: subtotal = сума «ціна × кількість» з HALF_UP; itemCount = сума кількостей")
    @CsvSource({
        "350.00, 2, 199.99, 1, 899.99",
        "0.01,   3, 0.01,   3, 0.06",
        "33.335, 3, 10.00,  1, 110.02"
    })
    void subtotalAndItemCount(String p1, int q1, String p2, int q2, String expected) {
        cart.addItem("A-001", "Товар A", new BigDecimal(p1), q1);
        cart.addItem("B-002", "Товар B", new BigDecimal(p2), q2);
        assertAll(
            () -> assertEquals(new BigDecimal(expected), cart.subtotal()),
            () -> assertEquals(q1 + q2, cart.itemCount())
        );
    }

    @Test
    @DisplayName("BL-40: порожній кошик — subtotal 0.00, itemCount 0")
    void emptyCart() {
        assertAll(
            () -> assertEquals(new BigDecimal("0.00"), cart.subtotal()),
            () -> assertEquals(0, cart.itemCount())
        );
    }
}
