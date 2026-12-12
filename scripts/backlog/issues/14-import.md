## User story
As a young adult managing my personal finances, I want to import transactions from a CSV file, so that I can add several income and expense entries without typing them one by one.

## Acceptance criteria
- I can choose a CSV file and map its columns to date, description, and amount; category and transaction type can also be mapped when present.
- Before saving, I see a preview of the transactions to be imported and can cancel without changing my data.
- I can review and correct the category or transaction type in the preview.
- Invalid rows are identified with a reason and are not silently imported.
- Only the rows I confirm are saved, and the app reports how many were imported or skipped.
- The app provides a clear error for unsupported or unreadable files.

## Scope
- Out of scope: detecting duplicates of existing entries (see "Flag possible duplicates during CSV import", priority later).
