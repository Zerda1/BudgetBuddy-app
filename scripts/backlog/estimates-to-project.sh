#!/usr/bin/env bash
# Copies the story points from the "SP: n" labels into the "Estimate" field of the GitHub Project,
# so they show on the board cards and in the column sums. Issues missing from the project are added.
# Needs a token with the "project" scope. In Codespaces first run:
#   unset GITHUB_TOKEN && gh auth login -s project      (or: gh auth refresh -s project)
# Then from the repository root:  bash scripts/backlog/estimates-to-project.sh   (safe to run again)
set -euo pipefail
OWNER="${OWNER:-Zerda1}"; NAME="${NAME:-BudgetBuddy-app}"
FIELD="${FIELD:-Estimate}"

Q='query($owner:String!,$name:String!,$n:Int!,$field:String!){repository(owner:$owner,name:$name){issue(number:$n){
  id labels(first:30){nodes{name}}
  projectItems(first:10){nodes{id project{id title field(name:$field){... on ProjectV2Field{id}}}}}}}}'

info() { gh api graphql -f query="$Q" -f owner="$OWNER" -f name="$NAME" -F n="$1" -f field="$FIELD"; }

# find the project and its Estimate field via issue #11, which is already on the board
P=$(info 11 | jq -r '.data.repository.issue.projectItems.nodes[] | select(.project.field.id != null) | "\(.project.id) \(.project.field.id) \(.project.title)"' | head -1)
[ -n "$P" ] || { echo "No project with a field \"$FIELD\" found on issue #11."; exit 1; }
read -r PROJECT FIELD_ID TITLE <<<"$P"
echo "Project: $TITLE"

# all open issues with an SP label
for n in $(gh api "repos/$OWNER/$NAME/issues?state=open&per_page=100" --jq '.[] | select(.pull_request|not) | select(any(.labels[]; .name|startswith("SP: "))) | .number'); do
  J=$(info "$n")
  SP=$(jq -r '.data.repository.issue.labels.nodes[].name | select(startswith("SP: ")) | ltrimstr("SP: ")' <<<"$J" | head -1)
  ITEM=$(jq -r --arg p "$PROJECT" '.data.repository.issue.projectItems.nodes[] | select(.project.id==$p) | .id' <<<"$J" | head -1)
  if [ -z "$ITEM" ]; then
    ISSUE_ID=$(jq -r '.data.repository.issue.id' <<<"$J")
    ITEM=$(gh api graphql -f query='mutation($p:ID!,$c:ID!){addProjectV2ItemById(input:{projectId:$p,contentId:$c}){item{id}}}' \
      -f p="$PROJECT" -f c="$ISSUE_ID" --jq '.data.addProjectV2ItemById.item.id')
    echo "#$n added to project"
  fi
  gh api graphql -f query='mutation($p:ID!,$i:ID!,$f:ID!,$v:Float!){updateProjectV2ItemFieldValue(input:{projectId:$p,itemId:$i,fieldId:$f,value:{number:$v}}){projectV2Item{id}}}' \
    -f p="$PROJECT" -f i="$ITEM" -f f="$FIELD_ID" -F v="$SP" >/dev/null
  echo "#$n Estimate = $SP"
done
echo "Done."
