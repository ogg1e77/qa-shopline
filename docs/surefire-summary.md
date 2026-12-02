# Протокол запуску (Surefire) — спринт 4

> **Статус: ПОТРІБНО ЗАПОВНИТИ власнику репозиторію.** Команда `mvn clean test` потребує Maven Central, а середовище, де готувався проєкт (Claude), не має доступу до `repo.maven.apache.org`. Тому реального виводу Surefire тут **немає й вигаданим не підміняється**. Нижче — місце для нього і окремо підписаний прогноз.

## 1. Фактичний прогін (заповнити після запуску)

| Поле | Значення |
|---|---|
| Дата і час | [дд.мм.рррр, гг:хх — заповнити] |
| Виконав / машина | [ПІБ, ОС, `mvn -v`: Java 17.x — заповнити] |
| Команда | `mvn clean test` |
| Підсумок | `Tests run: [N], Failures: [F], Errors: [E], Skipped: [S]` — вставити рядок із консолі |
| Failed-тести → дефекти | [вставити перелік із `target/surefire-reports/*.txt`] |

UI-набір: `mvn test -DexcludedGroups=none` → `Tests run: [N], Failures: [F]` — [заповнити; потрібні Chrome та інтернет].

## 2. Прогноз (НЕ результат Surefire)

Сухий прогін тестів власним мінімальним запускачем проти вихідного коду v1 (JDK 21, середовище Claude, 02.12.2026; повний вивід — `docs/evidence/dry-run-output.txt`) дав **82 виклики, 11 червоних** — рівно ті, що відповідають закладеним дефектам. Якщо ваш `mvn clean test` покаже інше число викликів або інший перелік червоних, довіряйте Surefire, а розбіжність перевірте.

| Червоний виклик | Дефект |
|---|---|
| `CartTest.addItemRejectsQtyOutOfRange` [qty=100] | BUG-008 |
| `CartTest.changeQtyRejectsOutOfRange` [qty=100] | BUG-008 |
| `CartTest.repeatedSkuSumsQuantity` | BUG-009 |
| `CartTest.repeatedSkuUpTo99Allowed` | BUG-009 |
| `CartTest.repeatedSkuOver99Throws` | BUG-009 |
| `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries` [5000.00 → 10] | BUG-010 |
| `DiscountCalculatorTest.volumeDiscountAmount` [5000.00] | BUG-010 |
| `DiscountCalculatorTest.volumeDiscountAmount` [2000.10] | BUG-011 |
| `DiscountCalculatorTest.volumeDiscountAmount` [7777.77] | BUG-011 |
| `PromoCodeValidatorTest.expiresTodayIsStillValid` | BUG-012 |
| `PromoCodeValidatorTest.usedSingleUseCodeIsInvalid` | BUG-013 |

Решта юніт-викликів (71) проходять. Знайдено **6 із 6** закладених дефектів.
