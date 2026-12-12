---
name: architecture-standards
description: Applies the BudgetBuddy Java and Spring Boot architecture and repository conventions. Use when creating, changing or reviewing application code, project structure, API endpoints, data access, configuration or dependencies, and when asked for an architecture or code review.
metadata:
  version: "1.0"
---

# Architecture Standards

BudgetBuddy is one Spring Boot application. It serves the static HTML, CSS and
JavaScript frontend and exposes the REST API used by that frontend. The browser
calls the application under `/api`; backend features use controllers, services
and Spring Data repositories.

```
Browser (static resources) --/api--> Spring Boot controllers
                                       -> services -> repositories -> database
```

## Non-negotiable rules

1. **One application boundary.** Frontend requests use the Spring Boot REST
    API under `/api`; browser code does not access the database directly.
2. **Use the feature packages.** Backend code belongs to its feature package
    under `backend/src/main/java/com/budgetbuddy`.
3. **Keep the backend layers.** Follow `Controller -> Service -> Repository`.
    Controllers handle HTTP, services contain feature operations, and
    repositories use Spring Data JPA.
4. **Use request and response records.** Follow the existing `*Request` and
    `*Response` Java record conventions for API data.
5. **Validate request bodies.** Apply Bean Validation to request records and
    trigger it at controller boundaries with `@Valid`, following existing
    feature code.
6. **Keep the frontend simple.** Static HTML, CSS and JavaScript are served by
    Spring Boot; JavaScript calls `/api` with `fetch`.
7. **Test backend behavior.** Follow the integration-test pattern using JUnit
    5, `@SpringBootTest`, MockMvc and H2.
8. **Use the existing build.** Consult `references/tech-stack.md`; backend
    dependencies and build configuration belong in `backend/pom.xml`.

## How to work

When **writing or changing code**:

1. Read `references/architecture.md` to find the layer and folder the change
   belongs to.
2. Check `references/tech-stack.md` before choosing a library or tool.
3. Follow `references/coding-guidelines.md` for naming, errors, configuration
   and tests.
4. Follow the feature package's existing request/response, controller,
    service, repository and static frontend patterns as applicable.
5. Before finishing, run `mvn --batch-mode verify` from `backend` and report
    the result. GitHub Actions runs this same Maven verification command.

When **reviewing code**: follow `references/review-checklist.md` and use its
report format. Report findings only; do not change code unless asked.

Do not introduce a different framework or architecture on your own initiative.
When the repository does not establish a convention, describe the gap instead
of inventing a mandatory tool or rule.
