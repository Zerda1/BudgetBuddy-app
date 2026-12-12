# Architecture: Backend for Frontend

## Why a BFF

A separate Backend for Frontend is not used. The Spring Boot application serves
the frontend and its REST API from one application. The browser uses that API
for application data; persistence and feature operations remain on the server.

## Repository layout

```
backend/
  pom.xml                  # Maven build, Spring Boot parent and dependencies
  src/main/java/com/budgetbuddy/
    openingbalance/         # opening-balance feature
    overview/               # monthly-overview feature
    recurring/              # recurring items and transactions
    *Controller.java        # HTTP endpoints under /api
    *Service.java           # feature operations
    *Repository.java        # Spring Data JPA persistence
    *Request.java           # request data records
    *Response.java          # response data records
  src/main/resources/
    application*.properties # database and runtime configuration
    static/                 # HTML, CSS and JavaScript served by Spring Boot
  src/test/
    java/                   # integration tests
    resources/              # test configuration
.github/workflows/maven.yml # Maven verification in GitHub Actions
```

## Dependency rules

| From | May depend on | Responsibility |
|---|---|---|
| `static/app.js` | REST endpoints under `/api` | Browser-side interactions and rendering |
| `*Controller` | matching feature service | HTTP request mapping and response |
| `*Service` | matching Spring Data repository | Feature operations and persistence coordination |
| `*Repository` | Spring Data JPA | Entity persistence |
| Request/response records | Java types and Bean Validation annotations where needed | API input and output data |

This is the layering followed by the existing application. No separate
architecture-rule checker is configured in the repository.

## Request flow

1. A user interacts with the static HTML interface.
2. `backend/src/main/resources/static/app.js` calls an `/api/...` endpoint with
   `fetch`.
3. A Spring MVC controller receives the request. Request bodies use
   `@Valid` where validation is required.
4. The controller delegates feature work to a service.
5. The service uses a Spring Data JPA repository to read or persist data.
6. The controller returns a response record to the browser.

## BFF endpoint design

- API base path: `/api`. Existing resources include `/api/opening-balance`,
  `/api/recurring-items`, `/api/transactions` and `/api/overview`.
- Controllers use Spring MVC mapping annotations and return feature response
  records.
- Request validation uses Jakarta Bean Validation annotations and Spring's
  `@Valid` at controller boundaries.
- Keep endpoint paths, HTTP methods, payloads and status codes consistent
  with the existing controller and integration-test patterns.

## Sessions and authorization

No session or authorization layer is configured in the current application
dependencies and source. Do not describe the application as providing
authentication or authorization unless that implementation is added and
verified.

## Frontend rules

- The frontend consists of static HTML, CSS and JavaScript under
  `backend/src/main/resources/static/`.
- Spring Boot serves these files from the same application as the API.
- JavaScript uses `fetch` to call `/api`; show request failures through the
  existing user-facing message handling.
- Build on the existing DOM and form patterns rather than introducing an
  unconfigured frontend framework or build system.
