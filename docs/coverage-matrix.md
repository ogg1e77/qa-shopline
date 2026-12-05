# Матриця покриття BL-вимог — спринт 4

Еталон: SRS 1.1, розділ 5. Вимогу BL-30 вилучено в SRS 1.1 (дублювала BL-20), ідентифікатор не перевикористовується: рядка BL-30 у таблиці немає (виправлено у спринті 5; раніше рядок помилково лишався). Колонка «Рецензент» заповнюється **іншою** особою (автор не рецензує сам себе) — до цього класи не вважаються пройденими review за чек-листом 5.3.

| Вимога | Правило (скорочено) | Метод модуля | Тести (клас.метод) | Дефект | Рецензент |
|---|---|---|---|---|---|
| BL-10 | qty 1..99, ціна > 0, sku непорожній; інакше IAE, кошик не змінюється; ціна HALF_UP | `Cart.addItem` | `CartTest.addItemStoresLine`, `addItemAcceptsQtyInRange`, `addItemRejectsQtyOutOfRange`, `addItemRejectsNonPositivePrice`, `addItemRejectsBlankSku`, `rejectedAddLeavesCartUnchanged`, `priceRoundedHalfUp` | BUG-008 | [ПІБ рецензента — заповнити] |
| BL-20 | повторний sku збільшує кількість; сума ≤ 99 | `Cart.addItem` | `CartTest.repeatedSkuSumsQuantity`, `repeatedSkuUpTo99Allowed`, `repeatedSkuOver99Throws` | BUG-009 | [ПІБ рецензента — заповнити] |
| BL-40 | removeItem, changeQty 1..99, NoSuchElement; subtotal HALF_UP; itemCount; порожній 0.00 / 0 | `Cart.removeItem`, `changeQty`, `subtotal`, `itemCount` | `removeItemDeletesLine`, `removeMissingSkuThrows`, `changeQtySetsNewValue`, `changeQtyRejectsOutOfRange`, `changeQtyMissingSkuThrows`, `subtotalAndItemCount`, `emptyCart` | BUG-008 | [ПІБ рецензента — заповнити] |
| BL-50 | знижка 5 / 10 / 15 % від 2000 / 5000 / 10000; HALF_UP; від'ємна → IAE | `DiscountCalculator.volumeDiscountPercent`, `volumeDiscount` | `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries`, `volumeDiscountAmount`, `negativeSubtotalThrows`, `discountThenShipping` | BUG-010, BUG-011 | [ПІБ рецензента — заповнити] |
| BL-60 | доставка 0.00 від 1500, інакше 120.00; від'ємна → IAE | `DiscountCalculator.shippingFee` | `shippingFeeOnBoundaries`, `negativeShippingBaseThrows`, `discountThenShipping` | — | [ПІБ рецензента — заповнити] |
| BL-70 | довжина 6..10; дата включно; одноразовий не використаний; % 1..50; фікс. > 0 і ≤ підсумку; результат: ознака + причина | `PromoCodeValidator.validate` | `PromoCodeValidatorTest.validCodeHasEmptyReason`, `codeLengthBoundaries`, `expiredYesterdayIsInvalid`, `expiresTodayIsStillValid`, `expiresTomorrowIsValid`, `usedSingleUseCodeIsInvalid`, `unusedSingleUseCodeIsValid`, `reusableCodeIgnoresUsedFlag`, `percentBoundaries`, `fixedBoundaries` | BUG-012, BUG-013 | [ПІБ рецензента — заповнити] |
| BL-80 | apply: % HALF_UP, фікс. = значення; непридатний → IAE з причиною | `PromoCodeValidator.apply` | `applyPercent`, `applyFixed`, `applyInvalidThrowsWithReason` | — | [ПІБ рецензента — заповнити] |

**Не покрито.** Частина BL-80 про перевірку одноразового коду «у жодному іншому інтернет-магазині» — вимога неперевірювана (залежить від сторонніх систем, зафіксовано у спринті 2); модуль її не реалізує, тест не пишеться.

**Припущення, яких SRS не містить.** Модуль перевіряє формат коду як `A–Z0–9` (README модуля), SRS вимагає лише довжину 6..10; тести з нижнім регістром і спецсимволами не написано, щоб не фіксувати непідтверджену поведінку.

## UI-сценарії → тест-кейси спринта 3

| TC | Тест-метод | Рецензент |
|---|---|---|
| TC-001, TC-002, TC-017 | `ui.LoginTest` | [ПІБ рецензента — заповнити] |
| TC-004, TC-005 | `ui.SearchTest` | [ПІБ рецензента — заповнити] |
| TC-008, TC-010 | `ui.CheckoutTest` | [ПІБ рецензента — заповнити] |
