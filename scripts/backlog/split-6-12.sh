#!/usr/bin/env bash
# Splits #6 and #12 into two stories each, as recommended in review #16 (INVEST).
# Run once from the repository root:  bash scripts/backlog/split-6-12.sh   (safe to run again)
set -euo pipefail
REPO="${REPO:-Zerda1/BudgetBuddy-app}"
R="repos/$REPO"
D="$(dirname "$0")/issues"
S1=$(gh api "$R/milestones?state=all&per_page=100" --jq '.[] | select(.title=="Sprint 1 – MVP core") | .number')
num() { gh api "$R/issues?state=all&per_page=100" --jq ".[] | select(.title==\"$1\") | .number" | head -1; }

issue() {
  local title="$1" body="$2" n; n=$(num "$title")
  if [ -z "$n" ]; then
    n=$(gh api "$R/issues" -f title="$title" -F body=@"$body" -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1" --jq .number)
    echo "created #$n $title" >&2
  fi
  echo "$n"
}
sub() { local id; id=$(gh api "$R/issues/$2" --jq .id)
  gh api "$R/issues/$1/sub_issues" -F sub_issue_id="$id" >/dev/null 2>&1 && echo "linked #$2 -> #$1" || echo "skip  #$2 -> #$1"; }

gh api -X PATCH "$R/issues/6"  -f title="Edit a one-time entry" -F body=@"$D/06-edit.md" --jq '"updated #\(.number) \(.title)"'
DEL=$(issue "Delete a one-time entry" "$D/06-delete.md")

gh api -X PATCH "$R/issues/12" -f title="Manage recurring income and fixed expenses" -F body=@"$D/12-manage.md" --jq '"updated #\(.number) \(.title)"'
OCC=$(issue "Mark a recurring occurrence as received or paid" "$D/12-complete.md")

sub "$(num 'Epic: Income & expenses')" "$DEL"
sub "$(num 'Epic: Financial planning')" "$OCC"
echo "Done: #6 + #$DEL, #12 + #$OCC"
