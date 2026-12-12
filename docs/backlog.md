# Product backlog

The backlog lives in [GitHub Issues](https://github.com/Zerda1/BudgetBuddy-app/issues).
Priority and type are labels, not title prefixes. Stories are linked to their feature as sub-issues.

| Label | Meaning |
|---|---|
| `type: feature` | Coherent capability of the product, groups user stories |
| `type: story` | User story with acceptance criteria, DoR and DoD |
| `type: tech-debt` | Cross-cutting technical work |
| `priority: MVP` | Part of the minimum viable product |
| `priority: later` | Planned after the MVP |

Target user in all stories: *a young adult managing my personal finances*.

## Features and stories

| Feature | Stories | Priority | Sprint |
|---|---|---|---|
| #21 Income & expenses | #4 Add a one-time expense · #5 Add a one-time income · #6 Edit a one-time entry · #26 Delete a one-time entry | MVP | Sprint 1 |
| | #14 Import transactions from a CSV file | MVP | Sprint 2 |
| | #15 Import transactions from a PDF statement · #28 Flag possible duplicates during CSV import | later | – |
| #22 Financial planning & monthly overview | #11 Set an opening balance · #12 Manage recurring income and fixed expenses · #27 Mark a recurring occurrence as received or paid | MVP | Sprint 1 |
| | #13 View a monthly financial overview | MVP | Sprint 1 |
| #24 Savings goals & insights | #7 Suggest categories automatically · #8 Detect recurring payments and unusual spending · #9 Show personal savings tips · #25 Set a personal savings goal | later | – |
| Tech debt | #19 Standardize API errors, test reporting, and database migrations | – | Sprint 2 |

New stories use the issue template in `.github/ISSUE_TEMPLATE/user_story.md`, which contains the Definition of Ready and Definition of Done.

`scripts/backlog/apply.sh` applies this structure to GitHub (labels, milestones, epics, story texts). `scripts/backlog/split-6-12.sh` splits #6 and #12 as recommended in review #16. `scripts/backlog/split-14.sh` moves duplicate detection out of #14. `scripts/backlog/epics-to-features.sh` turns the epics into 3 features. All scripts are safe to run again.

## Estimates

Story points are labels `SP: 1` … `SP: 21` (modified Fibonacci, Unit 4), set by `scripts/backlog/estimates.sh`.
The team confirms or changes them in Planning Poker by swapping the label.

| SP | Stories |
|---|---|
| 2 | #26, #28 |
| 3 | #4, #5, #6 |
| 5 | #11, #12, #9, #25 |
| 8 | #13, #14, #27, #7, #8, #19 |
| 13 | #15 |

Sprint 1 (MVP core): 37 SP · Sprint 2 (import & quality): 16 SP.
