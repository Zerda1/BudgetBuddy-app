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

The current vertical slice covers:

- [#11: Set an opening balance](https://github.com/Zerda1/BudgetBuddy-app/issues/11):
  stores one personal opening balance and its effective date.
- [#12: Manage recurring income and fixed expenses](https://github.com/Zerda1/BudgetBuddy-app/issues/12):
  supports monthly items, editing, pausing, resuming, deleting, and confirming
  an occurrence as received or paid. A confirmed occurrence is recorded once;
  monthly dates preserve the intended day where possible.
- [#13: View a monthly financial overview](https://github.com/Zerda1/BudgetBuddy-app/issues/13):
  shows completed and planned totals for the selected month, plus the estimated
  balance based on the opening balance and completed transactions.
- One-time income and expense entries can be created, edited, and deleted in
  the same Spring Boot application. They are included in the monthly overview
  and estimated balance.

The interface labels the balance as an estimate, not a live bank balance.
Recurring occurrences and one-time transactions are shown separately so
recurring entries cannot accidentally be edited as independent bookings.
Spring Boot serves the only application UI from
`backend/src/main/resources/static`; run that application to use BudgetBuddy.

### Run locally

With Java 21 and Maven, start the local H2 profile:

```sh
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Open `http://localhost:8080`. The local H2 database is in memory and resets when
the application stops. By default, the application uses PostgreSQL at
`jdbc:postgresql://localhost:5432/budgetbuddy` with username and password
`budgetbuddy`. Override `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
and `SPRING_DATASOURCE_PASSWORD` to use another database.

Run backend integration tests with:

```sh
cd backend
mvn verify
```

### Local Docker deployment

Docker Desktop or Docker Engine is required. From the repository root, build
the image and run the app with its file-based H2 database in a named volume:

```sh
docker build -t budgetbuddy:1.0 .

docker run --detach \
  --name budgetbuddy \
  --publish 127.0.0.1:8080:8080 \
  --mount type=volume,source=budgetbuddy-data,target=/data \
  --env SERVER_ADDRESS=0.0.0.0 \
  --env SPRING_DATASOURCE_URL='jdbc:h2:file:/data/budgetbuddy;DB_CLOSE_ON_EXIT=FALSE' \
  --env SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.h2.Driver \
  --env SPRING_DATASOURCE_USERNAME=sa \
  --env SPRING_DATASOURCE_PASSWORD= \
  --env SPRING_JPA_HIBERNATE_DDL_AUTO=update \
  budgetbuddy:1.0
```

Open <http://127.0.0.1:8080>. The database configuration is supplied through
Spring environment variables; the application code and default PostgreSQL
configuration are unchanged. The local container uses H2 with an empty
password and is intended only for loopback access, not production or shared
hosting.

Inspect the health status and logs with:

```sh
docker inspect --format '{{.State.Health.Status}}' budgetbuddy
docker logs --tail 100 budgetbuddy
```

Restart without losing data using:

```sh
docker stop budgetbuddy
docker start budgetbuddy
```

The `budgetbuddy-data` volume holds the H2 database and survives container
stops and replacements. Keep the volume to retain data; removing it deletes
the database.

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
- CSV transaction import
- PDF statement import (later)
- Spending pattern recognition and savings insights (later)
