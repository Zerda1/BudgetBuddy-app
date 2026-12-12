# Component conventions

Base classes for buttons, cards and chips are in `../assets/tokens.css`.
In a component framework, wrap them once in `ui/` and reuse the wrapper.

## Page layout

- **Header bar:** full width, background `--color-surface-dark`, white text,
  height 64px on desktop. App name on the left, main navigation on the right.
  Below `lg` the navigation collapses into a menu button.
- **Main content:** inside `.container`. One `h1` per page using
  `--text-display`. Sections are separated by `--space-12` (mobile) or
  `--space-16` (desktop).
- **Alternating sections:** white and `--color-surface` backgrounds may
  alternate to structure long pages. No other section backgrounds.
- **Footer:** background `--color-surface-dark`, white text in
  `--text-caption`, legal links in one row.

## Buttons

| Variant | Class | Use |
|---|---|---|
| Accent | `.btn .btn-accent` | The single most important action on the screen |
| Primary | `.btn .btn-primary` | Standard actions: save, submit, load more |
| Outline | `.btn .btn-outline` | Secondary actions next to a primary button |
| Text link | `a` | Navigation and low-emphasis actions |

- Labels are short verbs in uppercase via CSS, written in normal case in the
  markup: `Save`, `Register now`.
- Minimum target size 44 by 44 px. Gap between buttons `--space-4`.
- Primary action on the left, secondary to its right. Destructive actions use
  `--color-danger` as background and always ask for confirmation.
- Use `<button>` for actions and `<a>` for navigation. Never a clickable `div`.

## Cards

- Background `--color-surface`, radius `--radius-sm`, padding `--space-6`,
  no border, no shadow.
- Order: optional image (16:9, radius `--radius-sm`), meta line in
  `--text-caption` (date, category), title in `--text-h4`, short text,
  one link or button.
- The whole card may be clickable only if it has exactly one target.
- Card grids use a gap of `--space-6`.

## Chips and tags

- Filter chips: `.chip`, toggled with `aria-pressed`. Selected chips use the
  primary background with white text.
- Category tags are not interactive: same look, rendered as text, not buttons.

## Forms

- One column. Label above the field, always visible. No placeholder-only
  labels.
- Inputs: height at least 44px, border `--border-width` solid
  `--color-border`, radius `--radius-sm`, padding `--space-3`,
  font `--text-body`.
- Focus: border `--color-primary` plus the focus ring.
- Help text below the field in `--text-small`, `--color-text-muted`.
- Errors: message below the field in `--color-danger` with an icon and text,
  field border `--color-danger`, linked with `aria-describedby`.
- Required fields are marked in the label text. Submit button is `.btn-primary`
  or, if it is the main action of the screen, `.btn-accent`.

## Tables and lists

- Header row: `--text-small` bold, bottom border `--color-border`.
- Rows separated by a 1px line; no zebra stripes and no vertical lines.
- Numbers right-aligned, text left-aligned.
- On small screens, switch to a stacked card list instead of horizontal
  scrolling where possible.

## Feedback and states

- Every data view has four states: loading (skeleton or spinner with text),
  empty (short explanation plus next action), error (message plus retry),
  success.
- Inline messages: `--color-surface` background, a status icon, and a 4px
  radius. Status color is used for the icon and title, not for body text.
- Dialogs: white, radius `--radius-sm`, `--shadow-overlay`, max width 560px,
  title in `--text-h3`, actions bottom right.

## Icons and images

- One icon set for the whole application, outline style, 24px, colored with
  `currentColor`.
- Icons accompany text; an icon-only button needs an `aria-label`.
- Photos are optional. If used: natural, uncluttered, 16:9 or 1:1, with a
  meaningful alt text.
