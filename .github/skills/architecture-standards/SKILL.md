---
name: architecture-standards
description: Applies the team's Backend-for-Frontend (BFF) architecture, prescribed technology stack and coding standards. Use when creating, changing or reviewing application code, project structure, API endpoints, data access, configuration or dependencies, and when asked for an architecture or code review.
metadata:
  version: "1.0"
  owner: software-engineering-course
---

# Architecture Standards

The application is a single-page frontend plus one Backend for Frontend (BFF).
The browser talks only to the BFF. The BFF owns validation, sessions, data
access and every call to external systems.

```
Browser (apps/web)  --/api-->  BFF (apps/bff)  -->  database, external APIs
        \____ shared request/response schemas (packages/contracts) ____/
```

## Non-negotiable rules

1. **One way in.** Frontend code calls only the BFF under `/api`. No direct
   calls from the browser to databases, third-party APIs or other services.
2. **No secrets in the frontend.** API keys, tokens and connection strings
   live in BFF environment variables only. Nothing secret in `apps/web`,
   in `VITE_*` variables or in the repository.
3. **Layers point inward.** In the BFF: `routes -> services -> adapters`.
   In the frontend: `pages -> features -> api`. Never import against that
   direction, and never skip a layer (a route must not call an adapter).
4. **Contracts are shared, not duplicated.** Every request and response has a
   Zod schema in `packages/contracts`. Both sides import it. No hand-written
   duplicate types.
5. **Validate at the boundary.** The BFF validates params, query, body and
   environment variables with the contract schemas before any logic runs.
6. **The BFF serves screens.** Endpoints return view models shaped for one
   screen or interaction. Aggregate and trim in the BFF, not in components.
7. **New logic ships with tests.** Services get unit tests; every route gets
   at least one success and one validation-failure test.
8. **Dependencies are deliberate.** Use the stack in
   `references/tech-stack.md`. Adding a library that is not listed requires a
   one-line justification in the pull request and an exact pinned version.

## How to work

When **writing or changing code**:

1. Read `references/architecture.md` to find the layer and folder the change
   belongs to.
2. Check `references/tech-stack.md` before choosing a library or tool.
3. Follow `references/coding-guidelines.md` for naming, errors, configuration
   and tests.
4. Start with the contract schema, then the BFF route and service, then the
   frontend API function and UI.
5. Before finishing, run lint, type check and tests, and say which you ran.

When **reviewing code**: follow `references/review-checklist.md` and use its
report format. Report findings only; do not change code unless asked.

## Existing code that deviates

Do not rewrite or migrate an existing project on your own initiative. If the
project uses a different framework, structure or language:

- list the deviations with file paths and the rule they break,
- propose the smallest sensible steps, ordered by risk and value,
- wait for a decision before replacing a framework or moving many files.

Apply the rules strictly to new and changed code.
