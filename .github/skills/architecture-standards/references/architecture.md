# Architecture: Backend for Frontend

## Why a BFF

- The browser is untrusted. Secrets, authorization and validation must run on
  a server we control.
- Screens need data in the shape they display. The BFF aggregates and trims so
  components stay simple.
- One place for sessions, error handling, logging and rate limits.

There is exactly one BFF for the web frontend. It is not a general-purpose
API for other clients. If a second client appears (for example a mobile app),
it gets its own BFF or the shared logic moves into a service behind both.

## Repository layout

```
apps/
  web/                     # React single-page application
    src/
      pages/               # route-level components, one folder per screen
      features/            # feature components and hooks, grouped by domain
      api/                 # the only place that calls fetch
      ui/                  # presentational components, no data fetching
      lib/                 # small pure helpers
  bff/                     # Backend for Frontend
    src/
      routes/              # HTTP only: parse, validate, call service, respond
      services/            # use cases and business rules, no HTTP, no SQL
      adapters/            # database repositories and external API clients
      config/              # environment parsing and validation
      plugins/             # cross-cutting: auth, error handler, logging
packages/
  contracts/               # Zod schemas and inferred types for /api
```

## Dependency rules

| From | May import | Must not import |
|---|---|---|
| `web/pages` | `features`, `ui`, `lib` | `api` directly, `bff`, `adapters` |
| `web/features` | `api`, `ui`, `lib`, `contracts` | `pages`, `bff` |
| `web/api` | `contracts`, `lib` | `features`, `pages`, `ui` |
| `web/ui` | `lib` | `api`, `features`, `pages` |
| `bff/routes` | `services`, `contracts`, `plugins` | `adapters`, ORM client |
| `bff/services` | adapter interfaces, `contracts` types | `routes`, HTTP objects |
| `bff/adapters` | ORM client, HTTP client, `config` | `routes`, `services` |
| `contracts` | Zod only | anything in `apps/` |

These rules are enforced by dependency-cruiser in CI
(`.dependency-cruiser.cjs`). The skill explains them; the check verifies them.

## Request flow

1. A feature hook calls a function in `web/api`.
2. `web/api` sends the request to `/api/...` with credentials and parses the
   response with the contract schema.
3. The BFF route validates input with the same schema.
4. The route calls one service function with plain, validated data.
5. The service applies business rules and calls adapters.
6. Adapters talk to the database or an external API and map results to
   domain objects.
7. The service returns a view model; the route sends it with the status code.

## BFF endpoint design

- Base path `/api`. Paths in kebab-case, plural nouns for collections:
  `/api/events`, `/api/events/:eventId/registrations`.
- Screen-shaped reads are allowed and encouraged:
  `GET /api/dashboard` may combine several sources.
- JSON properties in camelCase. Dates as ISO 8601 strings in UTC.
- Lists are paginated (`limit`, `cursor`) and never unbounded.
- Errors use Problem Details (RFC 9457): `type`, `title`, `status`, `detail`,
  plus `errors` for field-level validation messages.
- Status codes: 200, 201, 204, 400 validation, 401 not signed in,
  403 not allowed, 404 not found, 409 conflict, 500 unexpected.

## Sessions and authorization

- The BFF keeps the session in a cookie: `HttpOnly`, `Secure`, `SameSite=Lax`.
- Tokens for external systems stay in the BFF. They are never sent to the
  browser and never stored in `localStorage`.
- Authorization is checked in services, per use case. Hiding a button in the
  UI is not authorization.
- State-changing requests require a CSRF protection measure (same-site cookie
  plus an origin check at minimum).

## Frontend rules

- Server data lives in the query cache (TanStack Query), not in global state.
- Components do not call `fetch`. They use feature hooks, which use `web/api`.
- `ui/` components receive data and callbacks through props only.
- Route-level code splitting per page.
- Every screen handles four states: loading, empty, error, success.
