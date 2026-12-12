## User story
As a young adult managing my personal finances, I want to delete a one-time income or expense, so that entries I recorded by mistake no longer distort my overview.

## Acceptance criteria
- [ ] Deleting an entry asks for confirmation; only after confirming is the entry removed.
- [ ] If I cancel the confirmation, nothing changes.
- [ ] After deleting, the monthly overview and the estimated balance are updated.
- [ ] Deleting a non-existent entry returns HTTP 404 and changes nothing.

## Scope
- In scope: one-time entries created via #4 and #5.
- Out of scope: undo, deleting recurring items (#12).

## Dependencies
#4, #5.

Split from #6 as recommended in review #16.
