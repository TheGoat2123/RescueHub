# RescueHub
Система поиска потерянных животных
Практическая работа №14 — Java Swing + MVC + SQLite

Описание
Настольное приложение для волонтёрского центра. Позволяет:

создавать и редактировать объявления о потерянных / найденных животных;
автоматически находить возможные совпадения по прозрачному алгоритму баллов;
подтверждать или отклонять совпадения;
вести историю успешных воссоединений.
Технологии
Java 17+
Java Swing
SQLite (через JDBC)
Архитектура MVC
Maven
JUnit 5
Структура проекта
ru.rescuehub
├── model          — Report, Match, перечисления
├── repository     — ReportRepository, MatchRepository, SQLiteConnection
├── service        — ReportService, MatchService, MatchScorer
├── controller     — ReportController, MatchController
├── view           — MainFrame, DashboardPanel, ReportsPanel, ReportForm, MatchesPanel
└── util           — UIConstants
Алгоритм совпадений
Признак	Баллы
Совпадает район	35
Совпадает окрас	30
Дата ≤ 7 дней	20
Совпадает размер	15
Максимум	100
Пары с баллом ≥ 50 становятся кандидатами.

Дополнительные условия допуска:

только LOST + FOUND
одинаковый вид животного
дата нахождения ≥ даты пропажи
Запуск
Требования
JDK 17 или выше
Maven 3.8+
Команды
# Клонировать
git clone <ваш-репозиторий>
cd RescueHub

# Собрать
mvn clean package

# Запустить
java -jar target/rescue-hub-1.0.0.jar
Либо из IDE: запустить класс ru.rescuehub.App.

При первом запуске автоматически создаётся rescue_hub.db и наполняется данными из sql/seed.sql (30 объявлений).

Тесты
mvn test

Покрыты:

полный матч (100 баллов)
пример из задания (85 баллов)
граничные случаи дат (7/8 дней)
разные виды и «дата нахождения раньше» → исключение
порог 50 баллов
