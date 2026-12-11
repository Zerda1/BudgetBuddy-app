# Product backlog

The backlog lives in [GitHub Issues](https://github.com/Zerda1/BudgetBuddy-app/issues).
Priority and type are labels, not title prefixes. Stories are linked to their epic as sub-issues.

| Label | Meaning |
|---|---|
| `type: epic` | Groups several user stories |
| `type: story` | User story with acceptance criteria, DoR and DoD |
| `type: tech-debt` | Cross-cutting technical work |
| `priority: MVP` | Part of the minimum viable product |
| `priority: later` | Planned after the MVP |

Target user in all stories: *a young adult managing my personal finances*.

## Epics and stories

| Epic | Stories | Priority | Sprint |
|---|---|---|---|
| Income & expenses | #4 Add a one-time expense · #5 Add a one-time income · #6 Edit a one-time entry · Delete a one-time entry (new) | MVP | Sprint 1 |
| | #14 Import transactions from a CSV file | MVP | Sprint 2 |
| | #15 Import transactions from a PDF statement · Flag possible duplicates during CSV import (new) | later | – |
| Financial planning | #11 Set an opening balance · #12 Manage recurring income and fixed expenses · Mark a recurring occurrence as received or paid (new) | MVP | Sprint 1 |
| Monthly overview | #13 View a monthly financial overview | MVP | Sprint 1 |
| Insights & savings goals | #7 Suggest categories automatically · #8 Detect recurring payments and unusual spending · #9 Show personal savings tips · Set a personal savings goal (new) | later | – |
| Tech debt | #19 Standardize API errors, test reporting, and database migrations | – | Sprint 2 |

New stories use the issue template in `.github/ISSUE_TEMPLATE/user_story.md`, which contains the Definition of Ready and Definition of Done.

`scripts/backlog/apply.sh` applies this structure to GitHub (labels, milestones, epics, story texts). `scripts/backlog/split-6-12.sh` splits #6 and #12 as recommended in review #16. `scripts/backlog/split-14.sh` moves duplicate detection out of #14. All scripts are safe to run again.
