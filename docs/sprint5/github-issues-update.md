# Оновлення GitHub Issues — спринт 5

Для кожного дефекту: поставити мітку статусу та додати коментар (текст нижче). Закриті (Closed verified) — закрити Issue кнопкою «Close with comment». Reopened — повторно відкрити. BUG-014 і BUG-015 — створити новими Issues із файлу `defects-regression.md` (шаблон `bug_report`). Мітки: `module` / `demo`, `regression-v2` для BUG-014. Номери Issues на GitHub можуть відрізнятись від BUG-0NN — звіряйте за заголовком.

| Дефект | Дія | Текст коментаря |
|---|---|---|
| BUG-001 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-012). Виправлення не заявлялось. |
| BUG-002 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-013). Виправлення не заявлялось. |
| BUG-003 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-014). Виправлення не заявлялось. |
| BUG-004 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-011). Виправлення не заявлялось. |
| BUG-005 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-019). Виправлення не заявлялось. |
| BUG-006 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-021). Виправлення не заявлялось. |
| BUG-007 | лишити відкритим, додати коментар | Підтверджено на v2, 03.12.2026 (TC-020). Виправлення не заявлялось. |
| BUG-008 | закрити (Close) | Перевірено на v2 (Surefire, 03.12.2026 13:36): CartTest.addItemRejectsQtyOutOfRange[3]; changeQtyRejectsOutOfRange[3] — Passed (у v1 — Failed). Closed (verified). |
| BUG-009 | закрити (Close) | Перевірено на v2 (Surefire, 03.12.2026 13:36): CartTest.repeatedSkuSumsQuantity; repeatedSkuUpTo99Allowed; repeatedSkuOver99Throws — Passed (у v1 — Failed). Closed (verified). |
| BUG-010 | закрити (Close) | Перевірено на v2 (Surefire, 03.12.2026 13:36): DiscountCalculatorTest.volumeDiscountPercentOnBoundaries[6]; volumeDiscountAmount[5] — Passed (у v1 — Failed). Closed (verified). |
| BUG-011 | повторно відкрити (Reopen) | Перевірено на v2 (03.12.2026): v2: Failed, фактично 100.00 замість 100.01 ([3]) та 777.77 замість 777.78 ([6]); виправлення не діє (03.12.2026). Reopened. |
| BUG-012 | повторно відкрити (Reopen) | Перевірено на v2 (03.12.2026): v2: Failed, expected true but was false (03.12.2026). Reopened. |
| BUG-013 | закрити (Close) | Перевірено на v2 (Surefire, 03.12.2026 13:36): PromoCodeValidatorTest.usedSingleUseCodeIsInvalid — Passed (у v1 — Failed). Closed (verified). |
| BUG-014 | створити Issue | Регресія v2. Деталі — `docs/sprint5/defects-regression.md`. |
| BUG-015 | створити Issue | Знайдено при повторному виконанні TC-015 (03.12.2026). Деталі та знімок — `docs/sprint5/defects-regression.md`, `attachments/BUG-015-1.jpg`. |
