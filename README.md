# BudgetBuddy

## Project Description
A web application that helps users manage their finances, track expenses and plan their budget efficiently.

## Technology and local startup

The available application artifact is a Spring Boot 3.4.13 executable JAR.
The local profile uses an in-memory H2 database, so its data is reset when the
application stops. Java 21 or later must be installed and available on `PATH`.

On Windows, run `start.bat` from the repository root. It starts the JAR in a
separate command window using the local profile and port 8080. Keep that window
open and visit <http://localhost:8080> after the application has started.

The script expects the built artifact at
`backend/target/budgetbuddy-0.1.0-SNAPSHOT.jar`. The application source and
Maven build files are not present in this checkout, so the JAR must be supplied
or built separately before the script can run.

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
