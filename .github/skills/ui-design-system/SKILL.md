---
name: ui-design-system
description: Applies the shared look and feel modelled on the Hochschule Campus Wien website - colors, typography, spacing, components, responsive behavior and accessibility. Use when creating, changing or reviewing user interface code, pages, components, forms, CSS or styles, and when asked to make the application look consistent.
metadata:
  version: "1.0"
  owner: software-engineering-course
---

# UI Design System

A calm, institutional look: slate blue on white, dark gray text, light
blue-gray surfaces, one bright yellow accent for the primary call to action.
Corners are almost square. Typography is a condensed sans-serif with generous
line height.

## Non-negotiable rules

1. **Tokens only.** Every color, font size, spacing value, radius and shadow
   comes from a CSS custom property in `assets/tokens.css`. No hex values,
   pixel font sizes or ad-hoc spacing in components.
2. **One primary action per view.** The yellow accent button is used at most
   once per screen. Everything else is primary blue, outline or a text link.
3. **Slate blue is the brand color.** Use `--color-primary` for links,
   headings that need emphasis, active states and standard buttons.
4. **Reuse components.** Use the components in `references/components.md`
   before creating a new one. A new variant needs a reason.
5. **Accessible by default.** Meet WCAG 2.2 AA: contrast, keyboard operation,
   visible focus, labels and alt texts. See `references/accessibility.md`.
6. **Mobile first.** Build for the narrow layout first, then add breakpoints.
7. **No brand assets.** Do not use the Hochschule Campus Wien logo, name or
   photos in the application. This skill reproduces a visual style only.

## How to work

When **building or changing UI**:

1. Make sure `assets/tokens.css` is imported once at the application root.
   If the project has no token file yet, copy it to the frontend source
   folder and import it there.
2. Pick values from `references/design-tokens.md`.
3. Build with the patterns in `references/components.md`.
4. Check the result against `references/accessibility.md`.
5. List every file you changed.

When **reviewing UI**: report each deviation with file, the rule it breaks and
a suggested fix. Typical findings: hard-coded colors, more than one accent
button, missing focus styles, text below the minimum size, low contrast,
inconsistent spacing, missing labels.

## Existing UI that deviates

Do not restyle the whole application at once. Convert screen by screen, start
with shared layout (header, page container, buttons), and keep behavior
unchanged. If the project uses a UI kit with its own theme, map the kit's
theme variables to the tokens instead of fighting it with overrides, and say
so in your summary.
