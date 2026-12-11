## User story
As a young adult managing my personal finances, I want to mark a planned recurring income or expense as received or paid, so that my estimated balance reflects the money that has actually come in or gone out.

## Acceptance criteria
- Marking an occurrence received or paid creates one completed transaction; repeating the action does not create a duplicate.
- Only after marking does the occurrence change the estimated account balance.
- The next occurrence is scheduled for the following month and preserves the intended day where possible (for example, a 31st occurrence falls on the last day of a shorter month).
- A parameterized unit test covers at least 6 recurrence-date cases, including year boundaries, leap years, and intended days 29–31.
- Integration tests cover a success case, a repeated call (no duplicate) and a not-found case for the complete-occurrence endpoint.

## Scope
Monthly recurrence only. No bank connection.

## Dependencies
#12 (recurring items must exist).

Split from #12 as recommended in review #16. Date edge cases and duplicate prevention from [quality review #18](https://github.com/Zerda1/BudgetBuddy-app/issues/18).
