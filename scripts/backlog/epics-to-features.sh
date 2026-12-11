#!/usr/bin/env bash
# Turns the epics into 3 features, as required by the Unit 3 exercise ("2-3 features as issues").
# Run from the repository root:  bash scripts/backlog/epics-to-features.sh   (safe to run again)
set -euo pipefail
REPO="${REPO:-Zerda1/BudgetBuddy-app}"
R="repos/$REPO"
D="$(dirname "$0")/issues"

# rename the label (keeps it on all issues); skip if already renamed
gh api -X PATCH "$R/labels/type:%20epic" -f new_name="type: feature" -f description="Coherent capability of the product, groups user stories" >/dev/null 2>&1 \
  && echo "label renamed: type: epic -> type: feature" || echo "label already renamed"

gh api -X PATCH "$R/issues/21" -f title="Feature: Income & expenses"                      -F body=@"$D/feature-income-expenses.md"   --jq '"updated #\(.number) \(.title)"'
gh api -X PATCH "$R/issues/22" -f title="Feature: Financial planning & monthly overview"  -F body=@"$D/feature-planning-overview.md" --jq '"updated #\(.number) \(.title)"'
gh api -X PATCH "$R/issues/24" -f title="Feature: Savings goals & insights"               -F body=@"$D/feature-goals-insights.md"    --jq '"updated #\(.number) \(.title)"'

# move #13 from #23 to #22
ID13=$(gh api "$R/issues/13" --jq .id)
gh api -X DELETE "$R/issues/23/sub_issue" -F sub_issue_id="$ID13" >/dev/null 2>&1 && echo "unlinked #13 from #23" || echo "#13 not linked to #23"
gh api "$R/issues/22/sub_issues" -F sub_issue_id="$ID13" >/dev/null 2>&1 && echo "linked #13 -> #22" || echo "#13 already linked to #22"

# close #23 with a note
if [ "$(gh api "$R/issues/23" --jq .state)" = "open" ]; then
  gh api "$R/issues/23/comments" -f body="Merged into #22 (Feature: Financial planning & monthly overview). #13 is now a sub-issue of #22." >/dev/null
  gh api -X PATCH "$R/issues/23" -f state=closed -f state_reason=not_planned --jq '"closed #\(.number)"'
fi
echo "Done."
