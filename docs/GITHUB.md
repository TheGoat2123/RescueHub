# Инструкция по работе с GitHub

## 1. Создание репозитория

1. Зайди на https://github.com → **New repository**
2. Название: `RescueHub` (или `rescue-hub-mvc`)
3. Public
4. **Не** ставь галочки "Add README / .gitignore / license" (они уже есть в проекте)
5. Create repository

## 2. Первый push

В папке проекта выполни:

```bash
git init
git add .
git commit -m "Initial commit: project structure, MVC, SQLite, matching algorithm"
git branch -M main
git remote add origin https://github.com/<твой-логин>/RescueHub.git
git push -u origin main
```

## 3. Issues (минимум 4)

Создай Issues через веб-интерфейс GitHub:

1. **Issue #1** — «Реализовать модели и схему БД»
2. **Issue #2** — «Реализовать расчёт совпадений (MatchScorer)»
3. **Issue #3** — «Реализовать UI: Dashboard + Каталог + Форма»
4. **Issue #4** — «Транзакция подтверждения совпадения + история»
5. (опционально) Issue #5 — «Написать JUnit-тесты и seed-данные»

## 4. Ветки и Pull Requests (минимум 2 feature-ветки + 2 PR)

Пример рабочего процесса:

```bash
# Ветка 1
git checkout -b feature/matching-algorithm
# ... правки ...
git add .
git commit -m "feat: implement MatchScorer and eligibility rules"
git push -u origin feature/matching-algorithm
```

Потом на GitHub → Create Pull Request → влить в `main`.

```bash
# Ветка 2
git checkout main
git pull
git checkout -b feature/ui-dashboard
# ... правки ...
git commit -m "feat: add DashboardPanel and ReportsPanel"
git push -u origin feature/ui-dashboard
```

Снова Create Pull Request.

**Минимум 6 осмысленных коммитов** (уже будет больше, если делать по фичам).

## 5. Что не коммитить

- Файл `rescue_hub.db` (он в `.gitignore`)
- Папка `target/`
- Личные IDE-файлы

## 6. Для пары

Каждый студент должен быть автором хотя бы одного Pull Request.  
В описании PR кратко напиши, что сделано и как проверял.
