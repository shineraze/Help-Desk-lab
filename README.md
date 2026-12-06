# Help Desk — учебный проект по ООП и реляционным БД (Java 17)

Две связанные практические работы: консольная система поддержки пользователей,
развитая от объектной модели в памяти до серверной базы PostgreSQL.

| Практика | Тема | Стек |
|---|---|---|
| [`practice1/`](practice1/README.md) | ООП: инкапсуляция, наследование, полиморфизм, абстракция, enum, коллекции | Java 17, javac, самописные unit-тесты |
| [`practice2/`](practice2/README.md) | Серверная БД: JDBC, SQL, транзакции, JOIN, репозитории | Java 17, PostgreSQL 16+, pgJDBC 42.7.13, Maven |

## Что умеет система

- Жизненный цикл заявки `NEW → IN_PROGRESS → RESOLVED → CLOSED` (+ `CANCELLED`);
  допустимость переходов контролирует сам объект `Ticket`, а не вызывающий код.
- Роли пользователей: клиент, специалист поддержки, администратор (абстрактный
  `User`, полиморфный `performAction()`).
- Уведомления через интерфейс `NotificationService`: консоль / email / Telegram —
  замена реализации не меняет сервисный слой.
- Хранение: in-memory репозиторий (практика №1) и PostgreSQL через JDBC (практика №2).
- Категории обращений, приоритеты и SLA-сроки, история статусов, комментарии
  (клиентские и внутренние), audit-журнал, просроченные заявки.
- Транзакционная смена статуса в БД: `SELECT ... FOR UPDATE`, `commit`/`rollback`,
  запись истории статусов атомарна.
- База знаний: статьи, связываемые с решёнными заявками (вариант A).

## Быстрый старт

### Практика №1 — без внешних зависимостей

```bat
cd practice1
build.cmd    :: компиляция
run.cmd      :: запуск сценария
test.cmd     :: 5 unit-тестов модели Ticket
```

### Практика №2 — PostgreSQL + JDBC

```bat
cd practice2
:: 1) развернуть PostgreSQL и применить sql/schema.sql, sql/data.sql, sql/knowledge_base.sql
:: 2) задать переменные окружения:
set DB_PASSWORD=<пароль роли helpdesk_app>
set DB_URL=jdbc:postgresql://localhost:5432/helpdesk_db
:: 3) собрать и запустить:
mvn clean package
java -cp "target\classes;<путь>\postgresql-42.7.13.jar" ru.example.helpdesk.Main
```

Подробные инструкции — в README каждой практики.

## Структура репозитория

```
├── practice1/          ООП на Java 17 (без библиотек)
│   ├── src/main/java/helpdesk/     model / service / repository / console
│   ├── src/test/java/              5 unit-тестов
│   └── build.cmd run.cmd test.cmd
├── practice2/          PostgreSQL + JDBC (Maven)
│   ├── sql/            схема, тестовые данные, база знаний
│   └── src/main/java/ru/example/helpdesk/
│       ├── config/     подключение (пароль из переменной окружения)
│       ├── model/      сущности и enum, синхронные с типами PostgreSQL
│       ├── repository/ интерфейсы + jdbc/ реализации
│       └── service/    бизнес-правила
```

## Принципы, продемонстрированные кодом

- **Инкапсуляция** — закрытые поля; статус заявки меняется только бизнес-методами с проверкой переходов.
- **Наследование** — `Customer`, `SupportAgent`, `Administrator` extends `User` (отношение IS-A).
- **Полиморфизм** — `List<User>` и вызов `performAction()`; интерфейсы уведомлений и репозиториев.
- **Абстракция** — абстрактный `User`; контракты `NotificationService`, `TicketRepository`, `PriorityCalculator`.
- **Разделение ответственности** — model / service / repository / console; SQL не выходит за пределы JDBC-репозиториев; пароль БД не хранится в коде.

## Тестирование

- `practice1/test.cmd` — 5 unit-тестов жизненного цикла заявки и запрещённых переходов (PASS 5/5).
- `practice2` — обязательный сценарий из 14 шагов, включая доказательство сохранности данных в БД после перезапуска JVM.
