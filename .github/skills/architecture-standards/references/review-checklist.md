# Architecture review checklist

Use this when asked to review code or the project structure. Report findings
only. Do not change code during a review.

## What to check

**Structure**
- Is backend code placed in the appropriate feature package under
  `backend/src/main/java/com/budgetbuddy`?
- Does backend work follow `Controller -> Service -> Repository`?
- Are API request and response data represented by the existing record
  conventions?

**Application boundary**
- Does frontend JavaScript call the backend under `/api`?
- Is the frontend still served from
  `backend/src/main/resources/static/` by Spring Boot?
- Does browser code avoid direct database access?

**Request data and validation**
- Are request and response records consistent with the current feature types?
- Are request bodies validated with Bean Validation and `@Valid` where
  required?
- Do tests cover validation behavior for changed request fields or endpoints?

**Technology**
- Are backend dependencies declared in `backend/pom.xml`?
- Does the change preserve the Spring Boot configuration and the documented
  PostgreSQL, local H2 and test H2 profiles?

**Code quality**
- Does the change follow the naming, error handling, configuration and
  frontend patterns in `coding-guidelines.md`?

**Tests and gates**
- Are integration tests added or updated for changed backend behavior?
- Does `mvn --batch-mode verify` pass locally or in a clearly identified CI
  run?
- The repository configures Maven verification in GitHub Actions; no separate
  lint, formatting, static type or architecture-check gate is documented.

## Severity

| Severity | Meaning |
|---|---|
| Critical | Verified security or data risk with significant user impact |
| Major | Breaks the documented architecture or risks incorrect application behavior |
| Minor | Local quality issue, such as naming or a missing test for an edge case |

## Report format

Start with a three-line summary: overall assessment, number of findings per
severity, and the single most important next step. Then one entry per finding:

```
### <short title>
- Severity: Critical | Major | Minor
- Rule: <rule number from SKILL.md or section of a reference file>
- Evidence: <file path and line, with a short quote of the code>
- Why it matters: <one sentence>
- Suggested fix: <concrete, smallest change>
```

Rules for the report:

- Every finding needs evidence from the repository. If you cannot point to a
  file and line, do not report it.
- Say explicitly what you did not check.
- Distinguish confirmed repository conventions from recommendations; do not
  report differences from an unrelated stack as defects.
- Order findings by severity, then by effort (cheapest fix first).
