# Звіти про дефекти, знайдені у спринті 5

Продукт: П1 «ШопЛайн». Еталон — SRS 1.1. Стан обох звітів: New. Поле Reviewer заповнює інша особа за чек-листом (7 правил).

| Bug ID | Severity | Priority | Вимога | Джерело | Заголовок |
|---|---|---|---|---|---|
| BUG-014 | Major | P2 | BL-60 | **регресія v2**, модуль | Регресія v2: `shippingFee(1500.00)` повертає 120.00 замість 0.00 |
| BUG-015 | Normal | P3 | GUI-70 | demo, повторне виконання TC-015 | Крок «Cart» у новій сесії показує порожню сторінку без повідомлення про порожній кошик |

## BUG-014

**Title:** Регресія v2: `DiscountCalculator.shippingFee` на рівно 1500.00 грн повертає 120.00 замість 0.00 (BL-60)  
**Severity:** Major  **Priority:** P2  
**Linked:** requirement BL-60; test `DiscountCalculatorTest.shippingFeeOnBoundaries` (виклик [1500.00, 0.00]); label `module`, `regression-v2`  

### Description

BL-60: доставка безкоштовна, якщо сума після знижки **не менша** за 1500 грн (межа включно). У версії 1 цей тест проходив; у версії 2 він упав уперше. Порівняння вихідних кодів показує причину: у `shippingFee` умову «≥ 1500» замінено на «> 1500» (`compareTo(...) >= 0` → `> 0`), тож рівно 1500.00 потрапляє у платну доставку. Значення 1499.99 і 1500.01 обробляються правильно. Дефект не пов'язаний із жодним із шести дефектів v1 — розробники зачепили метод, де помилки не було. Severity Major: покупець із сумою рівно 1500.00 переплачує 120.00 грн, правило бізнесу порушено на межі; Priority P2: блокує перевірку межі BL-60.

### Steps to reproduce

1. Взяти модуль `shopline-module` 2.0.0, пакет `ua.kpi.tzyapz.shopline`.
2. Виконати `new DiscountCalculator().shippingFee(new BigDecimal("1500.00"))`.
3. Автоматично: `mvn test -Dtest=DiscountCalculatorTest` у `v2`.

### Actual result

Повертається `120.00`. Surefire v2: `DiscountCalculatorTest.shippingFeeOnBoundaries(String, String)[3]` — `expected: <0.00> but was: <120.00>`.

### Expected result

`0.00` (BL-60: від 1500 грн включно доставка безкоштовна).

### Result of the same test on v1

**Passed** — `shippingFee(1500.00)` = `0.00` (Surefire v1, `docs/sprint5/surefire-v1/`, тест не у списку Failed).

### Environment

Модуль 2.0.0; Java 17.0.21.1, Maven 3.9.9, Windows 10; прогін `mvn clean test` 03.12.2026 13:36 (автор).

### Attachments

`surefire-v1/`, `surefire-v2/` (TEST-ua.kpi.tzyapz.shopline.DiscountCalculatorTest.xml).

## BUG-015

**Title:** Крок «Cart» у новій сесії показує порожню сторінку без повідомлення про порожній кошик (GUI-70)  
**Severity:** Normal  **Priority:** P3  
**Linked:** test case TC-015; requirement GUI-70 (також F-100)  

### Description

GUI-70: порожній кошик відображає текстове повідомлення замість таблиці. Якщо кошика у сесії ще немає (новий відвідувач, порожнє сховище браузера), сторінка `/checkout` показує лише індикатор кроків 1–4, без таблиці й без тексту. Повідомлення «The cart is empty. Nothing to display.» з'являється лише тоді, коли кошик уже існував і з нього видалено останню позицію. У спринті 3 TC-015 було виконано і пройдено; тепер при чистому сховищі кейс падає. Чи було так раніше, встановити неможливо: у спринті 3 кейс міг виконуватися із наявним (порожнім) кошиком після TC-011, а demo оновлено постачальником (v2.5, Built 2026-11-26) без узгодження. Severity Normal: новий відвідувач бачить порожній екран без пояснення, але оформлення замовлення це не блокує. Priority P3.

### Steps to reproduce

1. Відкрити https://practicesoftwaretesting.com у браузері з порожнім сховищем (вбудований браузер, чисте сховище).
2. Відкрити https://practicesoftwaretesting.com/checkout.
3. Зачекати 5–6 с.

### Actual result

Показано індикатор кроків «Cart / Sign in / Billing Address / Payment» і нижній колонтитул. Таблиці немає, тексту про порожній кошик немає (перевірено читанням DOM і знімком, 03.12.2026).

### Expected result

Таблиці немає, показано текст «The cart is empty. Nothing to display.» (GUI-70).

### Environment

demo v2.5 (Built 2026-11-26), 03.12.2026; Chromium (вбудований браузер Claude desktop), Windows; без входу в обліковий запис.

### Attachments

`attachments/BUG-015-1.jpg` — сторінка `/checkout` у чистій сесії: лише кроки 1–4, без таблиці і без тексту про порожній кошик.
