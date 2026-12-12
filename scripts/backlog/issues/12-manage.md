## User story
As a young adult managing my personal finances, I want to record recurring income and fixed expenses, so that I can plan for regular money coming in and going out.

## Acceptance criteria
- I can create a monthly recurring income or expense with a description, positive amount, category, and next occurrence date.
- Amounts accept at most 17 integer digits and 2 fractional digits. Values with more than 2 decimal places or more than 17 integer digits are rejected and are not saved.
- I can edit, pause, resume, or delete a recurring item.
- Upcoming occurrences are shown as planned and do not change the estimated account balance.
- Updating an item to a next-occurrence date that has already been completed for that item is rejected with HTTP 409, and the item remains unchanged.
- Integration tests cover a success case and an error/validation case for each create, update, pause, resume and delete endpoint in `RecurringItemController`, including not-found and conflict responses where applicable.

## Scope
Monthly recurrence only for the MVP. No bank connection. Marking an occurrence as received or paid is a separate story.

## Dependencies
#11 (opening balance).

## Quality review follow-up
Recurrence validation and endpoint coverage added from [quality review #18](https://github.com/Zerda1/BudgetBuddy-app/issues/18). Split into two stories as recommended in review #16 (INVEST: managing items vs. booking occurrences).
