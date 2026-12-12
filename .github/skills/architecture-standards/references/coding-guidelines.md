# Coding guidelines

## Naming

| Thing | Convention | Example |
|---|---|---|
| Java packages | Lowercase, grouped by feature | `com.budgetbuddy.openingbalance` |
| Java classes and records | PascalCase, descriptive type names | `OpeningBalanceService` |
| Methods and fields | camelCase | `getOpeningBalance` |
| API request records | Feature name with `Request` suffix | `OpeningBalanceRequest` |
| API response records | Feature name with `Response` suffix | `OpeningBalanceResponse` |
| Static frontend files | Descriptive filenames in `static/` | `app.js`, `styles.css` |
| Tests | Test class named for the feature or production type | `OpeningBalanceIntegrationTest` |

## Functions and modules

- Keep backend classes within their feature package and preserve the
  `Controller -> Service -> Repository` flow.
- Use constructor injection, as in the existing controllers and services.
- Use Java records for API request and response data, following the existing
  `*Request` and `*Response` types.
- Keep static frontend behavior in the existing HTML, CSS and JavaScript
  resources.

## Errors

- Follow the existing Spring MVC and service error-handling behavior; do not
  introduce a separate error response format without updating its callers and
  tests.
- Frontend API calls use `fetch`, check `response.ok`, and surface returned
  error details through the page's message element.

## Configuration and secrets

- Runtime database settings are in
  `backend/src/main/resources/application.properties`; environment variables
  can override the default PostgreSQL connection values.
- The `local` profile configures an in-memory H2 database. Test resources and
  test properties also configure H2.
- Keep profile-specific settings in the existing Spring configuration files.

## Input validation and security

- Apply Jakarta Bean Validation annotations to request record fields where
  validation is required, and use `@Valid` on controller request bodies.
- Follow existing validation constraints and their tests when changing
  request data.
- The static frontend renders user-provided values with DOM text APIs in
  existing rendering code; preserve that safe rendering pattern.

## Tests

- Backend tests use JUnit 5, `@SpringBootTest`, MockMvc and an in-memory H2
  database.
- Follow the existing integration-test style for endpoint success, validation
  failures and feature behavior.
- Run `mvn --batch-mode verify` from `backend`; this is the configured CI
  verification command.

## Git

No additional repository-specific commit message convention is documented.
