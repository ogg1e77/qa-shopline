# Порівняння Surefire v1 і v2 по кожному тесту — спринт 5

Джерело: `surefire-v1/` і `surefire-v2/` (TEST-*.xml), прогін `run.bat` 03.12.2026 13:36, виконав автор (Maven 3.9.9, Java 17.0.21.1, Windows 10). Порівняно **за назвою тесту й номером виклику**, а не за підсумковими числами: набори однакові (82 виклики = 36 методів з параметрами).

| Показник | v1 | v2 |
|---|---|---|
| Викликів | 82 | 82 |
| Failed | 11 | 4 |
| Passed | 71 | 78 |

Підсумкові числа показують «стало краще на 7», але склад невдалих різний: 8 викликів виправлено, 3 не виправлено, 1 з'явився знову (регресія). Тому за підсумками судити не можна.

## Викликів, результат яких змінився

| № | Тест (клас.метод[виклик]) | v1 → v2 | Дефект | Повідомлення Surefire |
|---|---|---|---|---|
| 1 | `CartTest.addItemRejectsQtyOutOfRange(int)[3]` | Failed → Passed | BUG-008 | Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown. |
| 2 | `CartTest.repeatedSkuUpTo99Allowed` | Failed → Passed | BUG-009 | expected: <99> but was: <39> |
| 3 | `CartTest.changeQtyRejectsOutOfRange(int)[3]` | Failed → Passed | BUG-008 | Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown. |
| 4 | `CartTest.repeatedSkuSumsQuantity` | Failed → Passed | BUG-009 | Multiple Failures (1 failure)  org.opentest4j.AssertionFailedError: expected: <5> but was: <3> |
| 5 | `CartTest.repeatedSkuOver99Throws` | Failed → Passed | BUG-009 | Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown. |
| 6 | `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries(String, int)[6]` | Failed → Passed | BUG-010 | expected: <10> but was: <5> |
| 7 | `DiscountCalculatorTest.shippingFeeOnBoundaries(String, String)[3]` | Passed → Failed (регресія) | BUG-014 | expected: <0.00> but was: <120.00> |
| 8 | `DiscountCalculatorTest.volumeDiscountAmount(String, String)[5]` | Failed → Passed | BUG-010 | expected: <500.00> but was: <250.00> |
| 9 | `PromoCodeValidatorTest.usedSingleUseCodeIsInvalid` | Failed → Passed | BUG-013 | Multiple Failures (2 failures)  org.opentest4j.AssertionFailedError: expected: <false> but was: <true>  org.op |

## Викликів, що лишились Failed у v1 і v2

| № | Тест | Дефект | Фактично у v2 |
|---|---|---|---|
| 1 | `DiscountCalculatorTest.volumeDiscountAmount(String, String)[3]` | BUG-011 | expected: <100.01> but was: <100.00> |
| 2 | `DiscountCalculatorTest.volumeDiscountAmount(String, String)[6]` | BUG-011 | expected: <777.78> but was: <777.77> |
| 3 | `PromoCodeValidatorTest.expiresTodayIsStillValid` | BUG-012 | expected: <true> but was: <false> |

## Пояснення розбіжностей

- **Failed → Passed (8 викликів, 7 методів):** BUG-008 (`addItemRejectsQtyOutOfRange[3]`, `changeQtyRejectsOutOfRange[3]`), BUG-009 (три методи), BUG-010 (`volumeDiscountPercentOnBoundaries[6]`, `volumeDiscountAmount[5]`), BUG-013 (`usedSingleUseCodeIsInvalid`). Виправлення підтверджено, дефекти закрито (verified).
- **Failed → Failed (3 виклики):** `volumeDiscountAmount[3]` і `[6]` (BUG-011: округлення вниз замість HALF_UP, 100.00 замість 100.01 і 777.77 замість 777.78) і `expiresTodayIsStillValid` (BUG-012: день закінчення не включно). Обидва дефекти повторно відкрито, у коментар внесено фактичний результат v2.
- **Passed → Failed (1 виклик):** `DiscountCalculatorTest.shippingFeeOnBoundaries(String, String)[3]` (дані 1500.00 / 0.00): у v1 проходить, у v2 повертає 120.00. Це регресія, дефект BUG-014 (`defects-regression.md`).
