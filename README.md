# BudgetBuddy

## Project Description
A web application that helps users manage their finances, track expenses and plan their budget efficiently.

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

The interface labels the balance as an estimate, not a live bank balance.
Completed transactions currently come from confirmed recurring occurrences;
individual expense entry is tracked separately in [#4](https://github.com/Zerda1/BudgetBuddy-app/issues/4).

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

## Team Members

| Name | Project Role |
| :--- | :--- |
| Habiba Abdalla | Developer |
| Nehad Elnagar | Requirements Engineer |
| Florentina Hajdini | Scrum Master |
| Zerda Öztürk | Product Owner |

## Planned Features
- Expense Tracking
- Budget Planning
- Financial Analytics
- Category Management
