# Architecture review checklist

Use this when asked to review code or the project structure. Report findings
only. Do not change code during a review.

## What to check

**Structure**
- Does the repository follow the layout in `architecture.md`?
- Are imports consistent with the dependency rules table?
- Does any route call an adapter or the ORM directly?

**BFF boundary**
- Does frontend code call anything other than `/api`?
- Is `fetch` used outside `apps/web/src/api`?
- Are there secrets, keys or tokens in frontend code or `VITE_*` variables?

**Contracts and validation**
- Does every endpoint have request and response schemas in
  `packages/contracts`?
- Are types duplicated by hand instead of inferred from the schema?
- Is every external input validated before use?

**Technology**
- Are all dependencies listed in `tech-stack.md`? Are versions pinned?
- Is a disallowed tool or pattern in use?

**Code quality**
- Naming, error handling and configuration as in `coding-guidelines.md`?
- Are loading, empty, error and success states handled on each screen?

**Tests and gates**
- Do changed services and routes have tests?
- Are lint, type check, tests and dependency-cruiser configured in CI?

## Severity

| Severity | Meaning |
|---|---|
| Critical | Security or data risk, or a broken non-negotiable rule with user impact (secret in frontend, missing authorization, unvalidated input reaching the database) |
| Major | Breaks an architecture rule or blocks maintainability (layer violation, duplicated contract, unlisted framework) |
| Minor | Local quality issue (naming, missing state handling, missing test for an edge case) |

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
- If the project deviates from the prescribed stack as a whole, report that
  once as a single finding with a migration proposal, not once per file.
- Order findings by severity, then by effort (cheapest fix first).
