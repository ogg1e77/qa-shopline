# Протокол запуску (Surefire) — спринт 4

## 1. Юніт-набір

| Поле | Значення |
|---|---|
| Дата і час | 02.12.2026, 02:42 (+02:00) |
| Виконав / машина | Ягельський Денис; Windows 10 (amd64); Apache Maven 3.9.9; Java 17.0.21.1 (Eclipse Adoptium) |
| Команда | `mvn clean test` (з кореня проєкту, чиста збірка) |
| Підсумок | `Tests run: 82, Failures: 11, Errors: 0, Skipped: 0` |
| Результат збірки | `BUILD FAILURE` (очікуваний: 11 червоних тестів фіксують закладені дефекти модуля v1) |
| Час | 13,8 с |

### Червоні тести → звіти про дефекти

| Тест (виклик) | Повідомлення Surefire | Дефект |
|---|---|---|
| `CartTest.addItemRejectsQtyOutOfRange` (qty = 100) | Expected IllegalArgumentException to be thrown, but nothing was thrown | BUG-008 |
| `CartTest.changeQtyRejectsOutOfRange` (qty = 100) | Expected IllegalArgumentException to be thrown, but nothing was thrown | BUG-008 |
| `CartTest.repeatedSkuSumsQuantity` | expected: <5> but was: <3> | BUG-009 |
| `CartTest.repeatedSkuUpTo99Allowed` | expected: <99> but was: <39> | BUG-009 |
| `CartTest.repeatedSkuOver99Throws` | Expected IllegalArgumentException to be thrown, but nothing was thrown | BUG-009 |
| `DiscountCalculatorTest.volumeDiscountPercentOnBoundaries` (5000.00) | expected: <10> but was: <5> | BUG-010 |
| `DiscountCalculatorTest.volumeDiscountAmount` (5000.00) | expected: <500.00> but was: <250.00> | BUG-010 |
| `DiscountCalculatorTest.volumeDiscountAmount` (2000.10) | expected: <100.01> but was: <100.00> | BUG-011 |
| `DiscountCalculatorTest.volumeDiscountAmount` (7777.77) | expected: <777.78> but was: <777.77> | BUG-011 |
| `PromoCodeValidatorTest.expiresTodayIsStillValid` | expected: <true> but was: <false> | BUG-012 |
| `PromoCodeValidatorTest.usedSingleUseCodeIsInvalid` | Multiple Failures (2): expected: <false> but was: <true> | BUG-013 |

Решта 71 виклик проходить. Знайдено **6 із 6** закладених дефектів; жоден «червоний» тест не лишився без звіту.

Збіг із попереднім сухим прогоном (`docs/evidence/dry-run-output.txt`, власний мінімальний запускач у середовищі Claude): 82 виклики, 11 червоних, той самий перелік.

## 2. UI-набір

Команда: `mvn test -DexcludedGroups=none` (потрібен Chrome та інтернет).

| Поле | Значення |
|---|---|
| Дата і час | [дд.мм.рррр, гг:хх — заповнити] |
| Підсумок | `Tests run: [N], Failures: [F]` — [вставити рядок із консолі] |
| Примітка | [повторний запуск для перевірки стабільності: так / ні — заповнити] |
