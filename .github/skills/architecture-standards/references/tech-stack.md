# Technology stack

This file records the technology verified in the repository. The Maven
dependency manifest and application configuration are the source of truth.

## Language and build

| Area | Prescribed | Notes |
|---|---|---|
| Language | Java 21 | Configured by `java.version` in `backend/pom.xml` |
| Framework | Spring Boot 3.4.x | Parent version is declared in `backend/pom.xml` |
| Build | Maven | Backend manifest: `backend/pom.xml` |

## Frontend (static resources)

| Area | Used | Notes |
|---|---|---|
| Delivery | Spring Boot static resources | Files are under `backend/src/main/resources/static` |
| Markup and styles | HTML and CSS | Served by the Spring Boot application |
| Behavior | Plain JavaScript | Calls the REST API under `/api` with `fetch` |
| Frontend build | No separate frontend build is configured | Static files are served directly |

## Backend (Spring Boot)

| Area | Used | Notes |
|---|---|---|
| HTTP and static resources | `spring-boot-starter-web` | Spring MVC controllers expose `/api` endpoints |
| Persistence | `spring-boot-starter-data-jpa` | Spring Data JPA repositories |
| Request validation | `spring-boot-starter-validation` | Bean Validation on request records |
| Default database | PostgreSQL | Configured in `application.properties`; connection values can be overridden with environment variables |
| Local database | H2 in memory | Configured by the `local` profile |
| Test database | H2 in memory | Configured in test resources and test application properties |
| Test dependencies | `spring-boot-starter-test` | Includes the test framework and Spring test support |

## Quality gates

The repository configures Maven verification in GitHub Actions for pushes and
pull requests that change `backend/**` or the workflow file.

| Gate | Tool | Command |
|---|---|---|
| Build and tests | Maven | `mvn --batch-mode verify` from `backend` |

## Adding a dependency

Declare backend dependencies in `backend/pom.xml`. The Spring Boot parent
manages versions for the dependencies in the current manifest.
