#!/usr/bin/env bash
# Restructures the GitHub backlog: labels, milestones, epics, rewritten stories.
# Run once from the repository root, e.g. in Codespaces:  bash scripts/backlog/apply.sh
# Needs the GitHub CLI (gh) logged in with write access to the issues.
set -euo pipefail
REPO="${REPO:-Zerda1/BudgetBuddy-app}"
R="repos/$REPO"
D="$(dirname "$0")/issues"

label() { gh api "$R/labels" -f name="$1" -f color="$2" -f description="$3" >/dev/null 2>&1 \
  && echo "label created: $1" || echo "label exists:  $1"; }
label "priority: MVP"   d93f0b "Part of the minimum viable product"
label "priority: later" c5def5 "Planned after the MVP"
label "type: story"     0e8a16 "User story"
label "type: epic"      5319e7 "Epic grouping several user stories"
label "type: tech-debt" fbca04 "Cross-cutting technical improvement"

milestone() {
  local n; n=$(gh api "$R/milestones?state=all&per_page=100" --jq ".[] | select(.title==\"$1\") | .number")
  [ -n "$n" ] || n=$(gh api "$R/milestones" -f title="$1" -f description="$2" --jq .number)
  echo "$n"
}
S1=$(milestone "Sprint 1 – MVP core" "Opening balance, recurring items, one-time income and expenses, monthly overview")
S2=$(milestone "Sprint 2 – Import & quality" "CSV import and fixes from quality review #18")

# create issue unless one with that title exists; prints its number
issue() {
  local title="$1" body="$2"; shift 2
  local n; n=$(gh api "$R/issues?state=all&per_page=100" --jq ".[] | select(.title==\"$title\") | .number" | head -1)
  if [ -z "$n" ]; then
    n=$(gh api "$R/issues" -f title="$title" -F body=@"$body" "$@" --jq .number)
    echo "created #$n $title" >&2
  fi
  echo "$n"
}
# update title/body/labels/milestone of an existing issue
update() { local n="$1"; shift; gh api -X PATCH "$R/issues/$n" "$@" --jq '"updated #\(.number) \(.title)"'; }

EP_IE=$(issue "Epic: Income & expenses"        "$D/epic-income-expenses.md"  -f "labels[]=type: epic")
EP_FP=$(issue "Epic: Financial planning"       "$D/epic-financial-planning.md" -f "labels[]=type: epic")
EP_MO=$(issue "Epic: Monthly overview"         "$D/epic-monthly-overview.md" -f "labels[]=type: epic")
EP_IG=$(issue "Epic: Insights & savings goals" "$D/epic-insights-goals.md"   -f "labels[]=type: epic")
GOAL=$(issue "Set a personal savings goal" "$D/new-savings-goal.md" -f "labels[]=type: story" -f "labels[]=priority: later")

update 4 -f title="Add a one-time expense"            -F body=@"$D/04.md" -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1"
update 5 -f title="Add a one-time income"             -F body=@"$D/05.md" -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1"
update 6 -f title="Edit or delete a one-time entry"   -F body=@"$D/06.md" -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1"
update 7 -f title="Suggest categories automatically"  -F body=@"$D/07.md" -f "labels[]=type: story" -f "labels[]=priority: later"
update 8 -f title="Detect recurring payments and unusual spending" -F body=@"$D/08.md" -f "labels[]=type: story" -f "labels[]=priority: later"
update 9 -f title="Show personal savings tips"        -F body=@"$D/09.md" -f "labels[]=type: story" -f "labels[]=priority: later"

# keep the bodies of #11-#15, only drop the [MVP]/[Later] title prefix and set labels
update 11 -f title="Set an opening balance"                    -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1"
update 12 -f title="Manage recurring income and fixed expenses" -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1"
update 13 -f title="View a monthly financial overview"         -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S1"
update 14 -f title="Import transactions from a CSV file"       -f "labels[]=type: story" -f "labels[]=priority: MVP" -F milestone="$S2"
update 15 -f title="Import transactions from a PDF statement"  -f "labels[]=type: story" -f "labels[]=priority: later"
update 19 -f title="Standardize API errors, test reporting, and database migrations" -f "labels[]=type: tech-debt" -F milestone="$S2"

# link stories to their epics as sub-issues (ignored if already linked)
sub() { local epic="$1"; shift; for s in "$@"; do
  local id; id=$(gh api "$R/issues/$s" --jq .id)
  gh api "$R/issues/$epic/sub_issues" -F sub_issue_id="$id" >/dev/null 2>&1 && echo "linked #$s -> epic #$epic" || echo "skip  #$s -> epic #$epic"
done; }
sub "$EP_IE" 4 5 6 14 15
sub "$EP_FP" 11 12
sub "$EP_MO" 13
sub "$EP_IG" 7 8 9 "$GOAL"
echo "Done."
