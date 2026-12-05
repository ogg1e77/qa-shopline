# Статуси дефектів після регресії — спринт 5

Стан на 05.12.2026. Статус змінено лише після реального перевиконання: для дефектів модуля — за звітами Surefire v1 і v2 (прогін 03.12.2026 13:36, виконав автор); для дефектів demo — за повторним виконанням кейса на demo (03.12.2026, агент Claude за дорученням автора).

Життєвий цикл: New / Open → Fixed (заявлено розробниками) → Verified → Closed (verified) або Reopened.

| ID | Severity / Priority | Вимога | Було | Стало | Фактичний результат на v2 | Дата, хто |
|---|---|---|---|---|---|---|
| BUG-001 | Major / P3 | BL-20 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-012): 99 + 1 = 100 | 03.12.2026, агент Claude (demo) |
| BUG-002 | Normal / P3 | F-100 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-013) | 03.12.2026, агент Claude (demo) |
| BUG-003 | Normal / P3 | F-100 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-014) | 03.12.2026, агент Claude (demo) |
| BUG-004 | Normal / P3 | GUI-30 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-011) | 03.12.2026, агент Claude (demo) |
| BUG-005 | Minor / P3 | F-10 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-019) | 03.12.2026, агент Claude (demo) |
| BUG-006 | Minor / P3 | GUI-90 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-021) | 03.12.2026, агент Claude (demo) |
| BUG-007 | Trivial / P3 | F-140 | Open | **Open** | Підтверджено на v2, 03.12.2026 (TC-020) | 03.12.2026, агент Claude (demo) |
| BUG-008 | Major / P2 | BL-10 | Fixed (заявлено розробниками) | **Closed (verified)** | v1: Failed; v2: Passed (Surefire 03.12.2026 13:36) | 03.12.2026, автор (Maven, Surefire) |
| BUG-009 | Critical / P1 | BL-20 | Fixed (заявлено розробниками) | **Closed (verified)** | v1: Failed ×3; v2: Passed ×3 | 03.12.2026, автор (Maven, Surefire) |
| BUG-010 | Major / P2 | BL-50 | Fixed (заявлено розробниками) | **Closed (verified)** | v1: Failed; v2: Passed | 03.12.2026, автор (Maven, Surefire) |
| BUG-011 | Normal / P3 | BL-50 | Fixed (заявлено розробниками) | **Reopened** | v2: Failed, фактично 100.00 замість 100.01 ([3]) та 777.77 замість 777.78 ([6]); виправлення не діє (03.12.2026) | 03.12.2026, автор (Maven, Surefire) |
| BUG-012 | Major / P2 | BL-70 | Fixed (заявлено розробниками) | **Reopened** | v2: Failed, expected true but was false (03.12.2026) | 03.12.2026, автор (Maven, Surefire) |
| BUG-013 | Major / P2 | BL-70 | Fixed (заявлено розробниками) | **Closed (verified)** | v1: Failed; v2: Passed | 03.12.2026, автор (Maven, Surefire) |
| BUG-014 | Major / P2 | BL-60 | — | **New** | v1: Passed; v2: Failed, 120.00 замість 0.00 (03.12.2026). Регресійний дефект | 03.12.2026, автор (Maven, Surefire) |
| BUG-015 | Normal / P3 | GUI-70 | — | **New** | v2: Failed у чистій сесії (03.12.2026); регресія не доведена — v1 виконувався в іншому стані | 03.12.2026, агент Claude (demo) |

## Підсумок (збігається з журналом і матрицею)

- Усього 15; відкриті (Open, New, Reopened) — 11; Closed (verified) — 4.
- Reopened — 2 (BUG-011, BUG-012); регресійних — 1 (BUG-014).
- Відкриті за severity: Major 3 (BUG-001, 012, 014), Normal 5, Minor 2, Trivial 1; Blocker і Critical — 0.
- Відкриті за priority: P2 — 2 (BUG-012, 014), P3 — 9.
