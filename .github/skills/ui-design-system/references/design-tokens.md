# Design tokens

All values are defined as CSS custom properties in `../assets/tokens.css`.
Use the token name, never the raw value.

Colors, body typography, button styling and corner radii were read from
www.hcw.ac.at in November 2026. The heading scale below h2, the spacing scale,
the status colors and the shadows are course additions in the same style.

## Color

| Token | Value | Use |
|---|---|---|
| `--color-primary` | `#36566D` | Brand slate blue: links, buttons, active states, emphasized headings |
| `--color-primary-hover` | `#2B4557` | Hover and pressed state of primary elements |
| `--color-secondary` | `#7897AC` | Decorative only: icons, dividers, large graphics |
| `--color-secondary-light` | `#91AFC4` | Decorative backgrounds, illustrations |
| `--color-accent` | `#FFF55D` | Background of the single primary call to action |
| `--color-text` | `#4B5059` | Body text and standard headings |
| `--color-text-muted` | `#707070` | Secondary text, captions, placeholders |
| `--color-text-inverse` | `#FFFFFF` | Text on primary or dark backgrounds |
| `--color-bg` | `#FFFFFF` | Page background |
| `--color-surface` | `#F1F4F7` | Cards, panels, alternating sections, chips |
| `--color-surface-dark` | `#4B5059` | Header bar and footer |
| `--color-border` | `#CCCCCC` | Input borders, dividers, table lines |
| `--color-success` | `#1E7B4B` | Success messages |
| `--color-warning` | `#8A5A00` | Warning messages |
| `--color-danger` | `#B3261E` | Errors and destructive actions |

Allowed text and background pairs (all at least 4.5:1):

| Text | Background |
|---|---|
| `--color-text` | `--color-bg`, `--color-surface` |
| `--color-primary` | `--color-bg`, `--color-surface`, `--color-accent` |
| `--color-text-inverse` | `--color-primary`, `--color-surface-dark` |

Never use `--color-secondary` or `--color-secondary-light` for text on white,
and never put white text on `--color-accent`.

## Typography

The website uses the licensed typeface Signa Condensed. It must not be copied
into student projects. The token stack therefore uses Barlow Semi Condensed
(open license) as a stand-in, then Helvetica and Arial as on the website.

| Token | Value | Use |
|---|---|---|
| `--font-family-base` | `"Barlow Semi Condensed", Helvetica, Arial, sans-serif` | Everything |
| `--font-weight-light` | `300` | Not used for text below 18px |
| `--font-weight-regular` | `400` | Body text |
| `--font-weight-medium` | `500` | Headings |
| `--font-weight-bold` | `700` | Emphasis, labels, card titles |

| Token | Size / line height | Use |
|---|---|---|
| `--text-display` | 40px / 48px, medium | Page title, one per page |
| `--text-h2` | 32px / 40px, medium | Section heading |
| `--text-h3` | 24px / 30px, medium | Sub-section heading |
| `--text-h4` | 18px / 22px, bold | Card title, form group title |
| `--text-body` | 18px / 27px, regular | Body text |
| `--text-small` | 16px / 24px, regular | Buttons, chips, table cells, helper text |
| `--text-caption` | 14px / 20px, regular | Footer, captions, meta information |

Rules: sentence case for headings. Uppercase only on buttons. Left-aligned
text. Maximum line length about 75 characters. Never below 14px.

## Spacing

Base unit 4px. Use only these steps.

| Token | Value | Typical use |
|---|---|---|
| `--space-1` | 4px | Icon to label |
| `--space-2` | 8px | Inside chips, between related items |
| `--space-3` | 12px | Button vertical padding |
| `--space-4` | 16px | Form field gap, card grid gap on mobile |
| `--space-6` | 24px | Card padding, button horizontal padding, grid gap |
| `--space-8` | 32px | Between content blocks |
| `--space-12` | 48px | Between page sections on mobile |
| `--space-16` | 64px | Between page sections on desktop |

## Shape and elevation

| Token | Value | Use |
|---|---|---|
| `--radius-sm` | 4px | Buttons, inputs, cards, images |
| `--radius-md` | 6px | Filter chips, tags |
| `--radius-pill` | 30px | Pills, badges, search field |
| `--border-width` | 1px | All borders |
| `--shadow-none` | none | Default: the style is flat |
| `--shadow-overlay` | `0 4px 16px rgba(75, 80, 89, 0.16)` | Menus, dialogs, toasts only |

## Layout and breakpoints

| Token | Value |
|---|---|
| `--container-max` | 1320px, centered, side padding `--space-4` (mobile) or `--space-6` (from md) |
| `--bp-sm` | 576px |
| `--bp-md` | 768px |
| `--bp-lg` | 992px |
| `--bp-xl` | 1200px |

Grid: 1 column below md, 2 columns from md, 3 columns from lg for card lists.
Navigation collapses into a menu button below lg.

## Motion

| Token | Value | Use |
|---|---|---|
| `--duration-fast` | 150ms | Hover, focus, small state changes |
| `--duration-base` | 250ms | Menus, accordions |
| `--easing` | `ease-out` | All transitions |

Respect `prefers-reduced-motion`: disable non-essential transitions.
