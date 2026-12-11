# Engineering skills

Agent Skills for this repository (format: https://agentskills.io/specification).
GitHub Copilot in VS Code discovers project skills in `.github/skills/`.

| Skill | Purpose |
|---|---|
| `architecture-standards` | Backend-for-Frontend architecture, prescribed technology stack, coding guidelines, review checklist |
| `ui-design-system` | Look and feel modelled on the Hochschule Campus Wien website: tokens, components, accessibility |
| `mvp-pitch-deck` | Create an evidence-based German Marp presentation of the BudgetBuddy MVP |

## Install

1. Copy the `.github/skills/` folder into the root of your repository.
2. Commit it on your feature branch.
3. Open a new chat in agent mode and type `/`. The skills must be listed.

## Try it

```
Review the existing architecture against the architecture-standards skill.
List each violation with file, rule and a suggested fix.
Do not change any code yet.
```

```
Apply the ui-design-system skill to the main screens. Use only the defined
design tokens and list every file you change.
```

```
Create the BudgetBuddy MVP pitch deck using the mvp-pitch-deck skill.
Verify every implementation and test claim against the current branch.
```

## Adapt

- Technology decisions: `architecture-standards/references/tech-stack.md`.
- Colors, type and spacing: `ui-design-system/assets/tokens.css` and
  `ui-design-system/references/design-tokens.md` (keep both in sync).

The UI skill reproduces a visual style only. It is not an official corporate
design and does not include the university's logo or licensed typeface.
