# BudgetBuddy

## Project Description
A web application that helps users manage their finances, track expenses and plan their budget efficiently.

- Repository: <https://github.com/Zerda1/BudgetBuddy-app>
- Project board: <https://github.com/users/Zerda1/projects/1/views/1>

## Product scope

BudgetBuddy is a personal monthly-budget app for young adults. Users enter
transactions and recurring items themselves; the estimated balance is not a
live bank balance. Bank connections and shared household budgets are outside
the current MVP scope.

The MVP combines one-time income and expenses, recurring income and fixed
expenses, an opening balance, and a monthly overview in one application.
Planned follow-up work includes CSV import, with PDF import and spending
insights as later enhancements.

## One application entry point

The Spring Boot application is the sole app to run. Its frontend lives in
`backend/src/main/resources/static/` and is served at `http://localhost:8080`.
There is no separate root-level HTML app to launch.

## Branch model

Use `main` as the shared integration branch and create short-lived
`feature/<name>` branches for individual changes. Merge reviewed work back to
`main` through pull requests. The `features` branch currently contains the
Spring Boot MVP; `feature/monthly-budget-mvp` contains the same implementation.
After the MVP is merged into `main`, avoid keeping both as parallel,
long-lived integration branches.

## MVP implementation

The backend uses Java 21, Spring Boot 3.4, and Maven. Its static HTML, CSS, and
vanilla JavaScript frontend is served directly from Spring Boot. PostgreSQL is
the default runtime database; integration tests use an in-memory H2 database.

The application covers:

- [#11: Set an opening balance](https://github.com/Zerda1/BudgetBuddy-app/issues/11):
  one opening balance with the date it applies from. From that date on, the
  balance is calculated continuously: the end balance of a month is the start
  balance of the next, also across years. Nothing is stored per month.
- [#4](https://github.com/Zerda1/BudgetBuddy-app/issues/4),
  [#5](https://github.com/Zerda1/BudgetBuddy-app/issues/5),
  [#6](https://github.com/Zerda1/BudgetBuddy-app/issues/6),
  [#26](https://github.com/Zerda1/BudgetBuddy-app/issues/26): one-time income
  and expenses with fixed category lists, editing and deleting.
- [#12: Recurring income and fixed expenses](https://github.com/Zerda1/BudgetBuddy-app/issues/12)
  and [#27: marking an occurrence as received or paid](https://github.com/Zerda1/BudgetBuddy-app/issues/27).
  A paid occurrence becomes a booking and appears in the booking list; the
  latest one can be undone. Deleting a recurring item keeps its paid months as
  normal bookings, so past balances do not change.
- [#13: Overview](https://github.com/Zerda1/BudgetBuddy-app/issues/13) for a
  month, several months, a year or any range of days: booked and still open
  income and expenses, the estimated balance at the end of the period, the
  projected balance once all open occurrences are booked, expenses per
  category (including fixed costs) and a balance history per month.
- [#25: Savings goals](https://github.com/Zerda1/BudgetBuddy-app/issues/25)
  with progress, the monthly amount needed and a correctable saved amount.
- [#14: CSV import](https://github.com/Zerda1/BudgetBuddy-app/issues/14) with
  column mapping, preview, category suggestions
  ([#7](https://github.com/Zerda1/BudgetBuddy-app/issues/7)) and automatic
  recognition of Raiffeisen and Bank Austria exports.

All values are estimates based on the user's own entries, not a live bank
balance. Spring Boot serves the only application UI from
`backend/src/main/resources/static`.

### Code structure

Each feature has its own package under `backend/src/main/java/com/budgetbuddy`
(`openingbalance`, `recurring`, `overview`, `savingsgoal`, `csvimport`,
`category`) with the layers controller → service → repository. Shared rules
(money and description limits, periods, error answers) are in `common`. All
API errors are RFC 9457 problem details with a German `detail` text and, for
invalid fields, an `errors` map that the frontend shows next to each field.
User accounts are not part of this phase; all data belongs to one person.

### Run locally

With Java 21 and Maven, start the local H2 profile:

```sh
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Open `http://localhost:8080`. The local profile keeps its H2 database in the
folder `~/.budgetbuddy` in your home directory, so your entries are still there
after a restart. Delete that folder to start with an empty app.

Without the local profile, the application uses PostgreSQL at
`jdbc:postgresql://localhost:5432/budgetbuddy` with username and password
`budgetbuddy`. Override `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
and `SPRING_DATASOURCE_PASSWORD` to use another database.

Run backend integration tests with:

```sh
cd backend
mvn verify
```

### Windows startup script

On Windows, after building the JAR with `mvn package` in `backend`, run
`start.bat` from the repository root. It starts
`backend/target/budgetbuddy-0.1.0-SNAPSHOT.jar` with the local H2 profile on
port 8080 in a separate command window. Keep that window open and visit
<http://localhost:8080> after the application has started.

## Team Members

| Name | Project Role |
| :--- | :--- |
| Habiba Abdalla | Developer |
| Nehad Elnagar | Requirements Engineer |
| Florentina Hajdini | Scrum Master |
| Zerda Öztürk | Product Owner |

## Next planned features
- User accounts (registration, login) and a database per user (next phase)
- PDF statement import (later)
- Spending pattern recognition and savings insights (later)
