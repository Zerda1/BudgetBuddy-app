---
name: budgetbuddy-presentation
description: "Create or update a German Marp slide deck about the BudgetBuddy project. Use when preparing a project presentation, demo, pitch, status update, or explaining the product, MVP, architecture, team, or roadmap."
---

# BudgetBuddy Presentation

Create a concise, fact-checked presentation of BudgetBuddy as a Marp Markdown
deck. Use
[the fixed slide template](./assets/presentation-template.md) as the starting
point. Keep the slide order and titles fixed; omit a fact rather than inventing
one.

## Workflow

1. Read the fact sources in the map below before drafting. Inspect the current
   source code for implementation status; README plans alone do not prove a
   feature is implemented.
2. Copy the template to the requested output path. If no path is specified,
   write `docs/presentations/budgetbuddy-overview.md`, creating the parent
   directory if needed.
3. Replace every bracketed placeholder with brief German copy. Keep each slide
   focused on one message and use short bullets rather than paragraphs.
4. Add a small source line to every slide with the repository file(s) that
   support its factual claims. Use repository-relative paths and do not cite
   this skill as a project fact.
5. Keep product status explicit: distinguish what is implemented, what is
   planned, and what is out of scope. Do not invent user research, metrics,
   customer quotes, delivery dates, or business outcomes.
6. Preserve the template's Marp frontmatter and slide order. Use `---` only
   between slides after the frontmatter.
7. Check that the deck has all nine slides, valid Marp frontmatter, and no
   remaining bracketed placeholders. Do not change application code when
   creating a presentation.

## Fixed slide structure and fact sources

| # | Slide | Facts to include | Source of truth |
|---|---|---|---|
| 1 | BudgetBuddy | Project name and one-sentence purpose | `README.md` — Project Description and Product scope |
| 2 | Für wen und welches Problem? | Intended audience and the need the app addresses; do not present assumptions as research | `README.md` — Product scope |
| 3 | Die Lösung und ihr Rahmen | Personal monthly budgeting, manual entry, what is included and out of scope | `README.md` — Product scope and One application entry point |
| 4 | So funktioniert der Budget-Überblick | Opening balance, one-time transactions, recurring items, and how the monthly overview combines them | `README.md` — MVP implementation; `backend/src/main/resources/static/index.html`; `backend/src/main/resources/static/app.js` |
| 5 | Was der MVP heute kann | Only implemented interactions and calculations; verify against the page, JavaScript, and API services | `backend/src/main/resources/static/index.html`; `backend/src/main/resources/static/app.js`; `backend/src/main/java/com/budgetbuddy/openingbalance/`; `backend/src/main/java/com/budgetbuddy/recurring/`; `backend/src/main/java/com/budgetbuddy/overview/` |
| 6 | Wie die App aufgebaut ist | Spring Boot serves the static HTML/CSS/JavaScript UI; Java and dependency versions; database options | `backend/pom.xml`; `backend/src/main/java/com/budgetbuddy/BudgetBuddyApplication.java`; `backend/src/main/resources/application.properties`; `backend/src/main/resources/application-local.properties`; `README.md` — Run locally |
| 7 | Was Zahlen bedeuten — und was nicht | Estimated, not live, account balance; manual inputs; local H2 data resets on shutdown; no bank connection | `README.md` — Product scope and Run locally; `backend/src/main/resources/application-local.properties`; `backend/src/main/java/com/budgetbuddy/overview/MonthlyOverviewService.java` |
| 8 | Was als Nächstes geplant ist | Roadmap only, with no invented dates or promises | `README.md` — Next planned features; for additional accepted backlog items, inspect the current GitHub issues only when GitHub access is available |
| 9 | Team und nächster Schritt | Team names/roles and a brief closing or demo prompt | `README.md` — Team Members; describe a next step only if it is explicitly recorded in the README or current backlog |

## Accuracy and presentation rules

- The selected locale is German unless the user asks for another language.
- Do not imply that BudgetBuddy connects to a bank or knows a live account
  balance. Call it a Schätzung based on entered or imported data.
- Do not describe planned CSV/PDF imports, pattern recognition, or savings
  insights as implemented. The README marks these as follow-up work.
- Do not show credentials, environment secrets, or personal financial data.
  Use clearly fictional examples if a demo amount is useful.
- If a referenced source is missing or contradicts another source, report the
  discrepancy to the user and use the current code for implementation claims.
- Keep any speaker-facing explanation brief. The deck itself must remain
  understandable without narration.
