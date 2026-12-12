# Coding guidelines

## Naming

| Thing | Convention | Example |
|---|---|---|
| Files and folders | kebab-case | `event-list.tsx`, `event-service.ts` |
| React components | PascalCase, file named after the component | `EventCard` in `event-card.tsx` |
| Hooks | `use` prefix | `useEventList` |
| Functions and variables | camelCase, verbs for functions | `createRegistration` |
| Types and interfaces | PascalCase, no `I` prefix | `EventSummary` |
| Constants | UPPER_SNAKE_CASE | `MAX_PAGE_SIZE` |
| Booleans | `is`, `has`, `can`, `should` prefix | `isPublished` |
| BFF files by layer | suffix names the layer | `events.routes.ts`, `event.service.ts`, `event.repository.ts` |
| Tests | next to the code, `.test.ts` | `event.service.test.ts` |
| Environment variables | UPPER_SNAKE_CASE | `DATABASE_URL` |

Names describe intent, not type. No abbreviations except common ones
(`id`, `url`, `api`).

## Functions and modules

- One responsibility per function. If it needs "and" to describe it, split it.
- Prefer pure functions in services; pass dependencies in as parameters.
- No default exports, except where a framework requires them.
- No commented-out code and no `TODO` without an issue reference.
- Maximum of about 200 lines per file and 40 lines per function. Longer code
  is a signal to extract, not a hard failure.

## Errors

- Services throw typed domain errors (`NotFoundError`, `ConflictError`,
  `ForbiddenError`, `ValidationError`).
- One central BFF error handler maps them to Problem Details responses.
- Never return stack traces, SQL or internal identifiers to the client.
- Never swallow an error. Catch only to add context or to map it.
- The frontend shows a human-readable message and a way to retry.

## Configuration and secrets

- All configuration comes from environment variables, parsed and validated in
  `apps/bff/src/config/` at startup. The process exits if a value is missing.
- `.env` is in `.gitignore`. `.env.example` lists every variable with a
  harmless placeholder.
- Frontend build variables (`VITE_*`) are public. Never put a secret there.
- No credentials, tokens or personal data in code, tests, logs or commits.

## Input validation and security

- Validate every external input with a Zod schema: body, params, query,
  headers you rely on, environment variables, responses of external APIs.
- Reject unknown properties (`.strict()`), limit string lengths and array
  sizes, and coerce types explicitly.
- Use ORM parameters, never string-built queries.
- Do not render user input as HTML. No `dangerouslySetInnerHTML`.
- Log events, not personal data. Never log secrets or session identifiers.

## Tests

- Services: unit tests for the main path, each business rule and each error.
- Routes: with `fastify.inject()`, at least one success case and one
  validation failure per endpoint.
- Frontend: test behavior through the rendered UI (roles and labels), not
  implementation details.
- Test names state behavior: `returns 409 when the event is fully booked`.
- Tests are deterministic: no real network, fixed clock, isolated database.

## Git

- Small commits, one concern each, imperative subject:
  `Add registration limit to event service`.
- Work on feature branches; `main` is always runnable.
- A pull request states what changed, why, and how it was tested.
