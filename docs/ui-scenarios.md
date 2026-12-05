# UI-сценарії WebDriver — спринт 4

Demo: https://practicesoftwaretesting.com. Кожен сценарій — один тест-метод, що відповідає тест-кейсу спринта 3 (`docs/sprint3/test-cases.xlsx` у репозиторії команди). Усі UI-тести мають `@Tag("ui")`, очікування — лише `WebDriverWait` (без `Thread.sleep` і `implicitlyWait`), тайм-аут 15 с, браузер `--headless=new --window-size=1280,900`. Локатори перевірено на живому demo 02.12.2026 читанням DOM (атрибути `data-test`). **Зміна 05.12.2026:** demo перезасівалось, ідентифікатори товарів у URL змінились; сценарії TC-010 і TC-008 тепер знаходять товар за назвою через пошук (`BaseUiTest.openProductByName`), а не за прямою адресою `/product/<ID>`.

| TC | Вимога | Тест-метод | Кроки (дія → локатор) | Очікування перед перевіркою | Перевірка |
|---|---|---|---|---|---|
| TC-001 | F-20, GUI-60 | `LoginTest.wrongPasswordShowsError` | `/auth/login` → `#email` ← customer@practicesoftwaretesting.com → `#password` ← wrongpass1 → `[data-test='login-submit']` | видимість `[data-test='login-error']` | текст «Invalid email or password»; URL містить `/auth/login`; `[data-test='nav-sign-in']` = «Sign in» |
| TC-002 | F-20, GUI-50 | `LoginTest.emptyFieldsShowRequiredMessages` | `/auth/login` → `[data-test='login-submit']` без заповнення | видимість `email-error`, `password-error` | «Email is required», «Password is required»; URL лишається `/auth/login` |
| TC-017 | S-20 | `LoginTest.accountWithoutLoginRedirectsToLogin` | `/account` без входу | `urlContains("/auth/login")` | адреса містить `/auth/login` |
| TC-004 | F-60 | `SearchTest.searchHammerReturnsOnlyHammers` | `/` → `[data-test='search-query']` ← hammer → `[data-test='search-submit']` | умова-лямбда: список `[data-test='product-name']` непорожній і кожна назва містить «hammer» | `search-caption` = «Searched for: hammer»; 1..9 результатів |
| TC-005 | F-60 | `SearchTest.searchWithoutMatchesShowsNoProducts` | пошук `zzzqqq` | видимість `[data-test='no-results']` | «There are no products found.»; карток `product-name` немає |
| TC-010 | GUI-30 | `CheckoutTest.quantity100IsClampedTo99` | товар Combination Pliers → `[data-test='quantity']` ← 100 → `[data-test='add-to-cart']` | `attributeToBe(value, "99")`; серед `.toast-message` є потрібний текст | поле = 99; тост «You can order at most 99 of this product.» |
| TC-008 | F-80 | `CheckoutTest.outOfStockDisablesAddToCart` | товар Long Nose Pliers | видимість `[data-test='out-of-stock']` | «Out of stock»; `add-to-cart` неактивна, `add-to-favorites` активна |

**Не автоматизовано і чому.** TC-012…TC-014 (кошик): demo має відомі дефекти BUG-001…BUG-003; тест, що фіксує правильну поведінку, був би «червоним» і залежав би від стану demo — це справа спринта 5. TC-003, TC-024, TC-025 потребують входу з обліковими даними покупця — паролі в коді не зберігаються. TC-015 (порожній кошик): локатор повідомлення не підтверджено повторним читанням DOM 02.12.2026, тому сценарій у набір не включено.

**Нестабільність.** Пошук (TC-004) чекає на стан списку, а не на підпис «Searched for» — див. README методички, п. 4.15. Demo може відповідати повільно; у разі `TimeoutException` перезапустіть без `-Dheadless=false`, щоб побачити сторінку.
