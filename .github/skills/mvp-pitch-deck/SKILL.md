---
name: mvp-pitch-deck
description: "Create a German Marp slide deck presenting the BudgetBuddy MVP. Use when preparing an MVP presentation, product pitch, demo deck, or project review."
---

# BudgetBuddy MVP Pitch Deck

Create a concise, evidence-based Marp status presentation of the BudgetBuddy
MVP. Use the current branch as the source of truth for implementation status.
Do not present planned backlog items as implemented features, and do not
invent user research, usage metrics, test results, or project facts.

## Output

Unless the user specifies another path, create `docs/status.md` and export it
to `docs/status.pdf` with Marp CLI. Start the deck with this Marp frontmatter:

```yaml
---
marp: true
theme: default
paginate: true
---
```

Write slides in German unless the user asks for another language. Keep each
slide focused on one message. Add a short `Quelle:` line to each factual slide,
using the source map below. If a value cannot be verified, write exactly
`not available`; do not replace it with a guess, silently omit a required
value, or translate that phrase.

## Fixed slide structure

Keep these eight slides, in this order:

1. **Titel** — BudgetBuddy, „MVP“, presentation date only if provided or
   verifiable, and presenter/team only if requested and confirmed.
2. **Problem & Zielgruppe** — The user need and persona stated in the MVP
   stories; do not imply user interviews or validation unless documented.
3. **MVP-Ziel & Umfang** — Summarize the agreed MVP stories and distinguish
   implemented scope from planned scope.
4. **Startsaldo** — Explain the opening balance, effective date, and estimate
   behavior that are supported by the selected branch.
5. **Wiederkehrende Positionen** — Show the recurring income/fixed-expense
   workflow, including planned versus completed occurrences when supported.
6. **Monatsübersicht** — Explain the selected-month totals and estimated or
   planned amounts that are supported by the selected branch.
7. **Technology Stack & Architecture** — State the verified languages,
   frameworks, database, and high-level architecture.
8. **Testing, KPIs & nächste Schritte** — Report verified test/CI status,
   observed KPI values (or `not available`), proposed but uninstrumented KPIs,
   known limitations, and planned next steps.

Do not add, remove, or reorder slides. If a section has no verified content,
keep its heading and state `not available`.

## Fact source map

Check the current branch first, then use these sources for the corresponding
facts:

| Fact | Source |
|---|---|
| Project name, description, team, setup | `README.md`; team details in `team/*.md` |
| User need, persona, acceptance criteria for opening balance | GitHub issue [#11](https://github.com/Zerda1/BudgetBuddy-app/issues/11) |
| User need and acceptance criteria for recurring income and fixed expenses | GitHub issue [#12](https://github.com/Zerda1/BudgetBuddy-app/issues/12) |
| Monthly overview requirements and calculations | GitHub issue [#13](https://github.com/Zerda1/BudgetBuddy-app/issues/13) |
| CSV import requirements and planned scope | GitHub issue [#14](https://github.com/Zerda1/BudgetBuddy-app/issues/14) |
| Implemented MVP scope and files changed in the MVP delivery | GitHub PR [#17](https://github.com/Zerda1/BudgetBuddy-app/pull/17); verify against the current branch |
| Current backend/frontend behavior | `backend/src/main/**`, especially `openingbalance/`, `recurring/`, `overview/`, and `resources/static/`; only inspect source on the selected branch |
| Runtime, database and setup configuration | `backend/pom.xml`, `backend/src/main/resources/application*.properties`, and `README.md` |
| Test coverage and CI | `backend/src/test/**` and `.github/workflows/**`; report results only from a fresh run or a clearly identified CI run |
| Later features and backlog | GitHub issues [#4–#9](https://github.com/Zerda1/BudgetBuddy-app/issues) and [#15](https://github.com/Zerda1/BudgetBuddy-app/issues/15); check their current status |

If a referenced local path is absent, do not infer its contents from compiled
artifacts under `backend/target/`. Use the linked issue/PR as historical
context, and label unavailable facts `not available` unless the current branch
or a clearly identified CI run confirms them. Always state when an
implementation exists on a different branch than the current checkout.

## Verification and comparison

Before writing the deck:

1. Select at least three numeric claims that will appear in the deck (for
   example, language/runtime versions, number of test cases, or a dated CI
   result). Verify each independently by hand against its primary source.
   Count actual test methods, not setup/teardown methods. For each number,
   record the value, source path or URL, and how it was checked in the final
   response. If fewer than three numeric claims can be verified, use
   `not available` for the others.
2. Check the CI run's exact commit, branch, conclusion, and date. Never imply
   that a result from another branch is a fresh test of the current checkout.
3. If asked to compare with and without this skill, create a temporary control
   draft using only the user's task and the same verified sources, without
   applying this skill's structure or source-map instructions. Do not commit
   the control draft. Compare both outputs against the same criteria:
   factual accuracy, branch clarity, required-section coverage, source
   traceability, explicit `not available` values, and numeric verification.
   Summarize concrete differences; do not claim the skill improved quality
   unless the comparison demonstrates it.

## Before finishing

1. Confirm all eight slides are present and in order.
2. Check that the first lines contain valid Marp frontmatter with `marp: true`.
3. Confirm the required technology, architecture, testing, and KPI sections.
4. Check every implementation, metric, test, and roadmap claim against its
   source; mark planned work explicitly and render unavailable values as
   `not available`.
5. Export the PDF with Marp CLI. Verify the PDF exists, has exactly eight pages,
   and that its rendered text contains all slide titles and key facts without
   clipping. Fix layout problems and export again if necessary.
6. Report the generated file paths, the three manually verified numbers and
   their checks, unavailable facts, and A/B comparison results when requested.
