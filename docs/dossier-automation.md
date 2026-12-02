# Досьє якості v4 — розділ «Автоматизація»

Продукт П1 «ШопЛайн» · спринт 4 · команда з однієї особи (Ягельський Денис, ФБ46) · репозиторій `qa-shopline` · дата: [дд.мм — заповнити]

## Норматив (команда 3 особи) — план / факт

| Норматив | План | Факт |
|---|---|---|
| Юніт-тестів JUnit 5 (параметризований метод = 1) | ≥ 12 | 36 методів (Cart 17, DiscountCalculator 6, PromoCodeValidator 13) |
| UI-сценаріїв WebDriver | ≥ 4 | 7 (TC-001, 002, 017, 004, 005, 010, 008) |
| Знайдених дефектів модуля із 6 | ≥ 3 | 6 (BUG-008…BUG-013) |
| Сценаріїв Selenium IDE | 1–2 | 2 (TC-001, TC-004) |
| Юніт-тестів на члена команди | ≥ 3 | автор єдиний; зважте при оцінюванні: історія комітів показуватиме одного автора |

## Матриця покриття BL
Див. `docs/coverage-matrix.md`: BL-10, 20, 30, 40, 50, 60, 70, 80 покрито; не покрито — перевірку одноразового коду «в інших магазинах» (BL-80, неперевірювана вимога).

## UI-сценарії
Див. `docs/ui-scenarios.md`.

## Підсумок Surefire
`mvn clean test`, 02.12.2026 02:42, Maven 3.9.9, Java 17.0.21.1, Windows 10: **Tests run: 82, Failures: 11, Errors: 0, Skipped: 0**, BUILD FAILURE (очікуваний). 11 червоних викликів відповідають 6 звітам про дефекти; решта 71 проходить. Повний перелік — `docs/surefire-summary.md`. UI-набір (`-DexcludedGroups=none`, 02.12.2026 02:46): **Tests run: 7, Failures: 0**, BUILD SUCCESS.

## Дефекти модуля v1

| ID | Вимога | Тест | Severity |
|---|---|---|---|
| BUG-008 | BL-10, BL-40 | `CartTest.addItemRejectsQtyOutOfRange`, `changeQtyRejectsOutOfRange` | Major |
| BUG-009 | BL-20 | `CartTest.repeatedSkuSumsQuantity` (+2) | Critical |
| BUG-010 | BL-50 | `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries`, `volumeDiscountAmount` | Major |
| BUG-011 | BL-50 | `DiscountCalculatorTest.volumeDiscountAmount` | Normal |
| BUG-012 | BL-70 | `PromoCodeValidatorTest.expiresTodayIsStillValid` | Major |
| BUG-013 | BL-70 | `PromoCodeValidatorTest.usedSingleUseCodeIsInvalid` | Major |

## Висновок про стан модуля v1
Модуль v1 для випуску не готовий: порушено 5 із 8 перевірених правил BL (BL-10/40, BL-20, BL-50, BL-70). Найнебезпечніші: BUG-009 (втрата кількості при повторному додаванні, Critical) і BUG-013 (повторне використання одноразового промокоду). BL-60 і BL-80 (apply) відповідають SRS у перевірених значеннях. Рішення «чи випускати» — за замовником; повторний прогін на v2 — спринт 5.
