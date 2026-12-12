# Accessibility checklist (WCAG 2.2 AA)

Check every new or changed screen against this list and state the result.

## Color and contrast

- Text contrast at least 4.5:1; large text (24px, or 19px bold) at least 3:1.
- Use only the text and background pairs listed in `design-tokens.md`.
- Interactive element boundaries and focus indicators at least 3:1 against
  their surroundings.
- Never convey information by color alone: add an icon, text or pattern.

## Keyboard and focus

- Everything works with the keyboard: Tab, Shift+Tab, Enter, Space, Escape,
  arrow keys in menus and tab lists.
- Focus order follows the visual order. No positive `tabindex`.
- Focus is always visible. Never remove the outline without a replacement.
- Dialogs trap focus while open and return it to the trigger when closed.
- Provide a "Skip to content" link as the first focusable element.

## Structure and semantics

- Use native elements first: `button`, `a`, `label`, `nav`, `main`, `header`,
  `footer`, `table`.
- One `h1` per page; heading levels are not skipped.
- Landmarks: exactly one `main`; label multiple `nav` elements.
- Set the page language (`<html lang="...">`) and a unique page title.

## Forms

- Every input has a programmatically associated label.
- Error messages say what is wrong and how to fix it, and are linked to the
  field with `aria-describedby`. Invalid fields carry `aria-invalid="true"`.
- After a failed submit, move focus to the first invalid field or to an error
  summary.
- Use the right `type` and `autocomplete` attributes.

## Images and media

- Informative images have an alt text that conveys their purpose.
- Decorative images have `alt=""`.
- Icon-only buttons have an `aria-label`.

## Responsive and zoom

- Usable at 320px width without horizontal scrolling.
- Usable at 200% browser zoom; text can be resized without loss of content.
- Touch targets at least 44 by 44 px, with at least 8px between them.

## Motion and timing

- Respect `prefers-reduced-motion`.
- No content flashes more than three times per second.
- Status changes (saved, error, loading finished) are announced with
  `role="status"` or `role="alert"`.

## How to verify

1. Operate the screen with the keyboard only.
2. Run an automated check (axe DevTools or Lighthouse) and fix all findings.
3. Check contrast for any color pair not in the allowed list.
4. Resize to 320px and zoom to 200%.
5. Report which of these steps you performed and which you could not.
