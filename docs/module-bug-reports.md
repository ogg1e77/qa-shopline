# Звіти про дефекти модуля v1 — спринт 4

Продукт: П1 «ШопЛайн», модуль бізнес-логіки `shopline-module` **v1.0.0**. Еталон — SRS 1.1, розділ 5. Мітка в трекері: `module`. Стан усіх звітів: New. Поле Reviewer заповнюється іншою особою за чек-листом (7 правил) — до цього звіти не вважаються рецензованими.

**Як відтворити кожен звіт:** `mvn clean test` — відповідні тести падають; або `mvn test -Dtest=<Клас>#<метод>`. Нумерація продовжує BUG-001…BUG-007 зі спринта 3 (дефекти demo).

**Походження даних «Actual result»:** значення отримано запуском вихідного коду v1 окремою Java-програмою (JDK 21, середовище Claude) і сухим прогоном тестів власним мінімальним запускачем; вивід — `docs/evidence/`. Протокол `mvn test` на машині власника — у `docs/surefire-summary.md` (заповнюється після запуску).

| Bug ID | Severity | Priority | Вимога | Клас.метод | Тест, що фіксує дефект | Заголовок |
|---|---|---|---|---|---|---|
| BUG-008 | Major | P2 | BL-10, BL-40 | `Cart.addItem, Cart.changeQty` | `CartTest.addItemRejectsQtyOutOfRange[qty=100], CartTest.changeQtyRejectsOutOfRange[qty=100]` | Cart: кількість 100 в одному рядку приймається, хоча допустимо 1..99 (BL-10, BL-40) |
| BUG-009 | Critical | P1 | BL-20 (і BL-30) | `Cart.addItem` | `CartTest.repeatedSkuSumsQuantity, CartTest.repeatedSkuUpTo99Allowed, CartTest.repeatedSkuOver99Throws` | Cart: повторне додавання того самого sku замінює кількість замість того, щоб додати до наявної (BL-20) |
| BUG-010 | Major | P2 | BL-50 | `DiscountCalculator.volumeDiscountPercent, volumeDiscount` | `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries[5000.00], DiscountCalculatorTest.volumeDiscountAmount[5000.00]` | DiscountCalculator: на рівно 5000.00 грн застосовується знижка 5 % замість 10 % (BL-50) |
| BUG-011 | Normal | P3 | BL-50 | `DiscountCalculator.volumeDiscount` | `DiscountCalculatorTest.volumeDiscountAmount[2000.10], DiscountCalculatorTest.volumeDiscountAmount[7777.77]` | DiscountCalculator: сума знижки округлюється вниз, а не за правилом HALF_UP (BL-50) |
| BUG-012 | Major | P2 | BL-70 | `PromoCodeValidator.validate` | `PromoCodeValidatorTest.expiresTodayIsStillValid` | PromoCodeValidator: у день закінчення промокод вважається простроченим, хоча дата закінчення включно (BL-70) |
| BUG-013 | Major | P2 | BL-70 | `PromoCodeValidator.validate` | `PromoCodeValidatorTest.usedSingleUseCodeIsInvalid` | PromoCodeValidator: використаний одноразовий промокод визнається придатним (BL-70) |

## BUG-008

**Title:** Cart: кількість 100 в одному рядку приймається, хоча допустимо 1..99 (BL-10, BL-40)  
**Severity:** Major  **Priority:** P2  
**Linked:** requirement BL-10, BL-40; test `CartTest.addItemRejectsQtyOutOfRange[qty=100], CartTest.changeQtyRejectsOutOfRange[qty=100]`; label `module`  

### Description

BL-10 і BL-40 обмежують кількість у рядку діапазоном 1..99 включно. У класі `Cart` константа `MAX_QTY` дорівнює 100, тому верхню межу зсунуто на одиницю: `addItem` і `changeQty` приймають 100. Нижня межа (0, −1) і значення 101 відхиляються правильно. Severity Major: контроль найважливішої межі кошика не працює, але замовлення з допустимою кількістю формуються правильно. Priority P2: впливає на всі розрахунки суми для рядків із кількістю 100.

### Steps to reproduce

Версія модуля 1.0.0, пакет `ua.kpi.tzyapz.shopline`. Автоматично: `mvn test -Dtest=<Клас>`; вручну (jshell або `main`):

1. Створити `new Cart()`.
2. Викликати `cart.addItem("HAM-010", "Молоток", new BigDecimal("100.00"), 100)`.

### Actual result

Виняток не кидається, у кошику рядок із кількістю 100 (`qtyOf("HAM-010") == 100`). Так само `changeQty("HAM-010", 100)` для наявного рядка проходить без винятку.

### Expected result

`IllegalArgumentException`; вміст кошика не змінюється (BL-10). Для `changeQty` — `IllegalArgumentException` (BL-40).

### Environment

Модуль `shopline-module` 1.0.0 (v1); JDK 17 за `pom.xml` (відтворення вихідного коду виконано на JDK 21); тест-фреймворк JUnit 5.10.2.

### Attachments

`docs/evidence/probe-output.txt`, рядок(и) D1, D1b.

## BUG-009

**Title:** Cart: повторне додавання того самого sku замінює кількість замість того, щоб додати до наявної (BL-20)  
**Severity:** Critical  **Priority:** P1  
**Linked:** requirement BL-20 (і BL-30); test `CartTest.repeatedSkuSumsQuantity, CartTest.repeatedSkuUpTo99Allowed, CartTest.repeatedSkuOver99Throws`; label `module`  

### Description

BL-20 вимагає, щоб повторне додавання позиції з тим самим sku збільшувало кількість наявного рядка на `qty`, а сума не перевищувала 99 (інакше `IllegalArgumentException`). `addItem` натомість записує новий рядок поверх старого (`items.put`), тому попередня кількість губиться, а перевірка сумарного ліміту 99 не виконується. Severity Critical: покупець мовчки втрачає частину замовлених одиниць, сума замовлення занижується, і дефект спрацьовує в основному сценарії «додати товар ще раз». Priority P1: впливає на кожне повторне додавання.

### Steps to reproduce

Версія модуля 1.0.0, пакет `ua.kpi.tzyapz.shopline`. Автоматично: `mvn test -Dtest=<Клас>`; вручну (jshell або `main`):

1. Створити `new Cart()`.
2. `cart.addItem("HAM-010", "Молоток", new BigDecimal("100.00"), 2)`.
3. `cart.addItem("HAM-010", "Молоток", new BigDecimal("100.00"), 3)`.
4. Прочитати `cart.qtyOf("HAM-010")`.

### Actual result

`qtyOf` = 3 (друге додавання замінило перше). Для 60 + 40 виняток не кидається, у кошику 40; для 60 + 39 у кошику 39.

### Expected result

`qtyOf` = 5, один рядок. Для 60 + 40 — `IllegalArgumentException`, у кошику лишається 60; для 60 + 39 — 99.

### Environment

Модуль `shopline-module` 1.0.0 (v1); JDK 17 за `pom.xml` (відтворення вихідного коду виконано на JDK 21); тест-фреймворк JUnit 5.10.2.

### Attachments

`docs/evidence/probe-output.txt`, рядок(и) D2, D2b.

## BUG-010

**Title:** DiscountCalculator: на рівно 5000.00 грн застосовується знижка 5 % замість 10 % (BL-50)  
**Severity:** Major  **Priority:** P2  
**Linked:** requirement BL-50; test `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries[5000.00], DiscountCalculatorTest.volumeDiscountAmount[5000.00]`; label `module`  

### Description

BL-50: «від 5000 грн — 10 %», тобто межа включно. У `volumeDiscountPercent` для рівня 10 % використано строге порівняння («>» замість «≥»), тому суми рівно 5000.00 потрапляють у нижчий рівень. Значення 4999.99 і 5000.01 обробляються правильно. Severity Major: покупець із підсумком рівно 5000.00 недоотримує 250.00 грн знижки; сума замовлення завищена. Priority P2: стосується конкретної межі, а не всіх сум.

### Steps to reproduce

Версія модуля 1.0.0, пакет `ua.kpi.tzyapz.shopline`. Автоматично: `mvn test -Dtest=<Клас>`; вручну (jshell або `main`):

1. Створити `new DiscountCalculator()`.
2. Викликати `volumeDiscountPercent(new BigDecimal("5000.00"))` і `volumeDiscount(new BigDecimal("5000.00"))`.

### Actual result

Відсоток 5, знижка 250.00.

### Expected result

Відсоток 10, знижка 500.00 (5000.00 × 10 / 100).

### Environment

Модуль `shopline-module` 1.0.0 (v1); JDK 17 за `pom.xml` (відтворення вихідного коду виконано на JDK 21); тест-фреймворк JUnit 5.10.2.

### Attachments

`docs/evidence/probe-output.txt`, рядок(и) D3.

## BUG-011

**Title:** DiscountCalculator: сума знижки округлюється вниз, а не за правилом HALF_UP (BL-50)  
**Severity:** Normal  **Priority:** P3  
**Linked:** requirement BL-50; test `DiscountCalculatorTest.volumeDiscountAmount[2000.10], DiscountCalculatorTest.volumeDiscountAmount[7777.77]`; label `module`  

### Description

BL-50 вимагає округлення результату до копійок за правилом HALF_UP. У `volumeDiscount` ділення виконується з `RoundingMode.DOWN`, тому половина копійки відкидається: 2000.10 × 5 % = 100.005 → v1 повертає 100.00 замість 100.01; 7777.77 × 10 % = 777.777 → 777.77 замість 777.78. Severity Normal: розбіжність не більше однієї копійки на замовлення. Priority P3.

### Steps to reproduce

Версія модуля 1.0.0, пакет `ua.kpi.tzyapz.shopline`. Автоматично: `mvn test -Dtest=<Клас>`; вручну (jshell або `main`):

1. Створити `new DiscountCalculator()`.
2. Викликати `volumeDiscount(new BigDecimal("2000.10"))`; потім `volumeDiscount(new BigDecimal("7777.77"))`.

### Actual result

100.00 і 777.77.

### Expected result

100.01 і 777.78 (HALF_UP).

### Environment

Модуль `shopline-module` 1.0.0 (v1); JDK 17 за `pom.xml` (відтворення вихідного коду виконано на JDK 21); тест-фреймворк JUnit 5.10.2.

### Attachments

`docs/evidence/probe-output.txt`, рядок(и) D4.

## BUG-012

**Title:** PromoCodeValidator: у день закінчення промокод вважається простроченим, хоча дата закінчення включно (BL-70)  
**Severity:** Major  **Priority:** P2  
**Linked:** requirement BL-70; test `PromoCodeValidatorTest.expiresTodayIsStillValid`; label `module`  

### Description

BL-70: дата закінчення дії «не раніша за today (день закінчення включно)». Умова в `validate` написана як `!today.isBefore(expiresOn)`, тому коли `today` дорівнює даті закінчення, код відхиляється з причиною «Термін дії промокоду минув». Попередній день (мав би бути відхилений) і наступний день обробляються правильно. Severity Major: покупець не може скористатися чинним кодом в останній день його дії. Priority P2.

### Steps to reproduce

Версія модуля 1.0.0, пакет `ua.kpi.tzyapz.shopline`. Автоматично: `mvn test -Dtest=<Клас>`; вручну (jshell або `main`):

1. Створити `new PromoCodeValidator()`.
2. Створити `PromoCode("SPRING10", PERCENT, 10, 15.12.2026, false, false)`.
3. Викликати `validate(promo, LocalDate.of(2026,12,15), new BigDecimal("1000.00"))`.

### Actual result

`valid = false`, причина «Термін дії промокоду минув».

### Expected result

`valid = true`, причина порожня (день закінчення включно).

### Environment

Модуль `shopline-module` 1.0.0 (v1); JDK 17 за `pom.xml` (відтворення вихідного коду виконано на JDK 21); тест-фреймворк JUnit 5.10.2.

### Attachments

`docs/evidence/probe-output.txt`, рядок(и) D5.

## BUG-013

**Title:** PromoCodeValidator: використаний одноразовий промокод визнається придатним (BL-70)  
**Severity:** Major  **Priority:** P2  
**Linked:** requirement BL-70; test `PromoCodeValidatorTest.usedSingleUseCodeIsInvalid`; label `module`  

### Description

BL-70 вимагає, щоб одноразовий код був ще не використаний. Метод `validate` взагалі не читає ознаки `singleUse` і `used` запису `PromoCode`, тому використаний одноразовий код проходить перевірку, а `apply` повертає для нього знижку. Severity Major: той самий одноразовий код можна застосувати повторно, магазин втрачає гроші на знижках. Priority P2.

### Steps to reproduce

Версія модуля 1.0.0, пакет `ua.kpi.tzyapz.shopline`. Автоматично: `mvn test -Dtest=<Клас>`; вручну (jshell або `main`):

1. Створити `new PromoCodeValidator()`.
2. Створити `PromoCode("ONCE2026", PERCENT, 10, today + 30 днів, singleUse=true, used=true)`.
3. Викликати `validate(promo, today, new BigDecimal("1000.00"))`.

### Actual result

`valid = true`.

### Expected result

`valid = false` із непорожньою причиною.

### Environment

Модуль `shopline-module` 1.0.0 (v1); JDK 17 за `pom.xml` (відтворення вихідного коду виконано на JDK 21); тест-фреймворк JUnit 5.10.2.

### Attachments

`docs/evidence/probe-output.txt`, рядок(и) D6.
