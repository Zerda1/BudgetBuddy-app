## User story
As a young adult managing my personal finances, I want to edit a one-time income or expense, so that I can correct mistakes and keep my overview accurate.

## Acceptance criteria
- [ ] I can change amount, date, category and description of a one-time entry; the same validation as when creating it (#4, #5) applies.
- [ ] After saving, the monthly overview and the estimated balance are updated.
- [ ] Editing a non-existent entry returns HTTP 404 and changes nothing.
- [ ] Completed occurrences of recurring items are not edited here; they are managed via #12.

## Scope
- In scope: one-time entries created via #4 and #5.
- Out of scope: deleting entries (see "Delete a one-time entry"), history of changes.

## Dependencies
#4, #5.

Split from the original #6 as recommended in review #16 (INVEST: "edit or delete" are two functions).
