#!/usr/bin/env bash
# First story point proposal (modified Fibonacci 1 2 3 5 8 13 21) as labels "SP: n".
# This is only a starting point for Planning Poker: change the label on the issue when the team agrees on another value.
# Run from the repository root:  bash scripts/backlog/estimates.sh   (safe to run again; replaces old SP labels)
set -euo pipefail
REPO="${REPO:-Zerda1/BudgetBuddy-app}"
R="repos/$REPO"
for sp in 1 2 3 5 8 13 21; do
  gh api "$R/labels" -f name="SP: $sp" -f color="bfdadc" -f description="Story points (team estimate)" >/dev/null 2>&1 || true
done
est() { local n="$1" sp="$2"
  for l in $(gh api "$R/issues/$n/labels" --jq '.[] | select(.name|startswith("SP: ")) | .name | @uri'); do
    gh api -X DELETE "$R/issues/$n/labels/$l" >/dev/null
  done
  gh api "$R/issues/$n/labels" -f "labels[]=SP: $sp" >/dev/null && echo "#$n -> $sp SP"; }
# issue  SP     reasoning (team values after first review)
est 5   3    # one-time income: form, validation, overview update
est 4   3    # one-time expense: form, validation, categories
est 6   3    # edit a one-time entry
est 26  2    # delete with confirmation
est 11  5    # opening balance incl. estimate calculation
est 12  5    # recurring items: create, edit, pause, resume, delete
est 27  8    # mark occurrence paid: idempotency and month-end date rules
est 13  8    # monthly overview: several calculations, overdue and empty states
est 14  8    # CSV import: column mapping, preview, invalid rows
est 28  2    # duplicate flag in import preview
est 15  13   # PDF import: parsing unknown bank formats, high uncertainty
est 7   8    # rule-based category suggestions
est 8   8    # pattern detection: thresholds, enough data, dismissing
est 9   5    # savings tips page based on #8
est 25  5    # savings goals with progress
est 19  8    # tech debt: error format, JaCoCo, Flyway
echo "Done."
