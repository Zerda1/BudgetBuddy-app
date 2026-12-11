## User story
As a young adult managing my personal finances, I want possible duplicates to be flagged when I import a CSV file, so that transactions I already entered by hand are not counted twice.

## Acceptance criteria
- [ ] Rows that match an existing entry by date, description and amount are flagged as possible duplicates in the import preview.
- [ ] For each flagged row I choose whether to import it; by default it is not imported.
- [ ] The import report shows how many rows were skipped as duplicates.

## Dependencies
#14 (CSV import with preview).

Split from #14 as recommended in review #16. Priority later: not part of the MVP.
