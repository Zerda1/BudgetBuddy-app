#!/usr/bin/env bash
# Moves duplicate detection out of #14 into its own later story (review #16: "Story schneiden").
# Run from the repository root:  bash scripts/backlog/split-14.sh   (safe to run again)
set -euo pipefail
REPO="${REPO:-Zerda1/BudgetBuddy-app}"
R="repos/$REPO"
D="$(dirname "$0")/issues"
num() { gh api "$R/issues?state=all&per_page=100" --jq ".[] | select(.title==\"$1\") | .number" | head -1; }
T="Flag possible duplicates during CSV import"
gh api -X PATCH "$R/issues/14" -F body=@"$D/14-import.md" --jq '"updated #\(.number) \(.title)"'
N=$(num "$T")
[ -n "$N" ] || N=$(gh api "$R/issues" -f title="$T" -F body=@"$D/14-duplicates.md" -f "labels[]=type: story" -f "labels[]=priority: later" --jq .number)
ID=$(gh api "$R/issues/$N" --jq .id)
gh api "$R/issues/$(num 'Epic: Income & expenses')/sub_issues" -F sub_issue_id="$ID" >/dev/null 2>&1 || true
echo "Done: #$N $T"
