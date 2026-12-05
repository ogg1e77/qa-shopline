# qa-shopline — автотести модуля «ШопЛайн» (спринт 4)

Репозиторій автотестів продукту П1 «ШопЛайн»: юніт-тести JUnit 5 для модуля бізнес-логіки v1 і UI-тести Selenium WebDriver для demo https://practicesoftwaretesting.com. Курс «Технології забезпечення якості ПЗ», група ФБ46.

**Автор:** Ягельський Денис (GitHub `ogg1e77`), команда з однієї особи; ролі виконує один виконавець. Частину підготовки (написання коду тестів, документів, звірка очікувань із кодом v1, зчитування локаторів з demo) виконав агент Claude за дорученням автора; запуск `mvn` і перегляд результатів — на машині автора.

## 1. Вимоги

| Що | Версія | Перевірка |
|---|---|---|
| JDK (Temurin) | 17 | `java -version` |
| Apache Maven | 3.9 (3.8 теж) | `mvn -v` → `Java version: 17.…` |
| Google Chrome | актуальний | драйвер не потрібен — його завантажує Selenium Manager |
| Git | будь-яка | `git --version` |

Інтернет потрібен для першої збірки (залежності) і для UI-тестів.

## 2. Збірка і запуск

```bash
mvn clean test                          # юніт-тести (UI-тести з тегом "ui" виключені)
mvn test -DexcludedGroups=none          # юніт + UI (Chrome, headless)
mvn test -DexcludedGroups=none -Dheadless=false -Dtest=LoginTest   # UI з видимим браузером
mvn test -Dtest=CartTest#repeatedSkuSumsQuantity                   # один тест
```

**Очікуваний результат — НЕ «BUILD SUCCESS»: `Tests run: 82, Failures: 11`.** Модуль v1 містить 6 закладених дефектів, тому частина тестів **падає навмисно**: кожен «червоний» тест відповідає звіту в `docs/module-bug-reports.md` (BUG-008…BUG-013; ID також у коментарях над тестами). Тести не підганяли під код. У спринті 5 вихідний код буде замінено на v2, тести лишаться.

Звіти Surefire — `target/surefire-reports/`.

## 3. Структура

```
qa-shopline/
├── pom.xml                  # JDK 17, JUnit 5.10.2, Selenium 4.21.0, Surefire 3.2.5 (група ui виключена)
├── docs/
│   ├── coverage-matrix.md   # BL-вимога → правило → тести → дефект → рецензент
│   ├── ui-scenarios.md      # TC-xx → кроки, локатори, очікування, тест-метод
│   ├── module-bug-reports.md# звіти BUG-008…BUG-013 (мітка module)
│   ├── surefire-summary.md  # протокол запуску (заповнити) + прогноз
│   ├── dossier-automation.md# розділ «Автоматизація» досьє
│   ├── task-board.md, retro.md
│   └── evidence/            # вивід перевірки коду v1 (не Surefire)
├── selenium-ide/
│   ├── shopline.side        # 2 сценарії: TC-001, TC-004
│   └── export/              # довідкова чернетка Java-експорту (.txt, не збирається)
└── src/
    ├── main/java/ua/kpi/tzyapz/shopline/   # модуль v1: Cart, DiscountCalculator, PromoCodeValidator, PromoCode
    └── test/java/ua/kpi/tzyapz/shopline/
        ├── CartTest, DiscountCalculatorTest, PromoCodeValidatorTest   # 36 тест-методів
        └── ui/ BaseUiTest, LoginTest, SearchTest, CheckoutTest        # 7 WebDriver-сценаріїв
```

## 4. Принципи

- Очікувані значення беруться з SRS 1.1 (розділ 5) і обчислені вручну, а не з поведінки коду; межі перевіряються з обох боків.
- `BigDecimal` порівнюється з урахуванням шкали (`new BigDecimal("0.00")`).
- UI-тести: `@Tag("ui")`, лише `WebDriverWait`, локатори `id` / `data-test`; кожен тест сам відкриває й закриває браузер.
- Demo публічне: жодного навантаження, тестові дані вигадані; облікові дані покупця в код не вносяться.

## 5. Selenium IDE

Відкрити `selenium-ide/shopline.side` у розширенні Selenium IDE (Chrome) → Open an existing project. Файл складено за форматом IDE без запису; якщо розширення відхилить його, запишіть ті самі 2 сценарії заново (кроки — у `docs/ui-scenarios.md`, TC-001 і TC-004) і замініть файл.

## 6. Спринт 5 — регресія і звіт про якість

Результати регресії v1 → v2, журнал, матриця простежуваності, звіт про якість і презентація — у `docs/sprint5/` (початок: `docs/sprint5/README.md`). Рішення за критеріями готовності: **no-go** (К3: pass rate 83,6 % < 90 %; К4: відкрито регресійний дефект BUG-014). Статуси дефектів у GitHub Issues оновлено за `docs/sprint5/github-issues-update.md` [відмітити після виконання].
