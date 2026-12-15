# DESIGN — calitatea-apei-sibiu

<!-- graffino-agentic:begin v1 -->
> The design guardrails for this app. Every UI change follows them. A change to a
> token or a rule here is a PROPOSAL (AGENTS.md → The gate).

## Where designs live
**Designs change only in this repo.** A new or changed screen is drawn here, in
Claude Code, as a mock in `mocks/<DS-id>.html` (using the tokens below), and
confirmed before it is built. The places:

| Place | Role | Updated |
|---|---|---|
| `docs/design/` (this repo) | the source: tokens, mocks, screenshots, registry | by Claude Code, in the repo |
| Design board (Source) | where people look at a design and confirm it | published from the repo, one way; never edited, never pulled back |
| Figma (Source, optional) | a snapshot for specific cases | regenerated only on request; can be behind |

When they disagree, the repo is right. A change made on the board or in Figma is lost
at the next publish. Code is built from the repo's mocks and tokens, never from the
board or Figma.

## Procedure for any UI change

1. **Find the design.** Resolve the screen's `DS-` ID in `registry.yaml` and open
   its mock (`mocks/`) and screenshots (`screens/`). A **new or changed screen**
   needs its design first: draw the mock (status `draft`), publish it to the board,
   and build only after the user confirms it (status `approved`). Team addon: the
   screen's ticket has a design subtask, and that subtask is the confirmation. Never
   extrapolate a screen.
2. **Reuse first.** Use an existing component from `registry.yaml` (kind
   `component`). A new component needs a reason in the plan.
3. **Tokens only.** Colors, sizes, spacing, radii, shadows, fonts and durations come
   from the tables below. No raw hex, px or font name in component code.
4. **Cover every state:** default, hover, focus, active, disabled; empty, loading,
   error, success; long text, many items, one item; light and dark.
5. **Screenshot and compare** (command in AGENTS.md section 2): every changed screen,
   light and dark, at the smallest and largest supported size. Save as
   `screens/<DS-id>.<light|dark>.png`. Look at each one before you report.
6. **Record.** Update `registry.yaml` (new DS- ID, status `implemented`, source
   file). Republish the changed screens to the board. A reusable UI practice becomes
   a `candidate` pattern.

## Guardrails

**Color and contrast**
- Text contrast ≥ 4.5:1 (≥ 3:1 for text ≥ 18.66 px bold / 24 px). Icons, borders of
  inputs and focus rings ≥ 3:1 against their background. Check both themes.
- Color never carries meaning alone: pair it with an icon or text.
- Dark mode uses its own token values, not inverted light values.

**Layout and spacing**
- Spacing comes from the scale only. Align to the grid; equal gaps for equal
  relationships.
- No horizontal scroll at the smallest supported width. Long text wraps or truncates
  with the full value available (tooltip or detail view).

**Typography**
- Only the type scale below. One primary heading per screen. Sentence case for
  labels, buttons and headings.

**Interaction and accessibility**
- Every control is reachable and usable with the keyboard, with a visible focus ring.
- Hit targets ≥ 44 × 44 px on touch, ≥ 24 × 24 px with a pointer.
- Every icon-only control has an accessible name (`aria-label` / accessibility label).
- Motion respects `prefers-reduced-motion` / Reduce Motion; durations from the tokens.

**Copy**
- Plain, short, active voice. Buttons name the action ("Install", not "OK").
- Error text says what happened and what to do next. No raw error codes alone.
- Terms from `CONTEXT.md` only.

**States**
- Empty states explain what will appear and offer the next action.
- Loading shows within 100 ms of a wait; skeletons keep the final layout.
- Destructive actions ask for confirmation or offer undo.

## Publishing to the board
Say **"publish the board"**. Publishing goes one way, repo → board; nothing is
pulled back. The session:
1. Reads the board link from Source. The board must be shared with the claude.ai
   account Claude Code uses. No board yet: ask whether to create one; its link goes
   in Source.
2. Publishes the changed mocks to that link (Artifact tool, `publish` with `url` and
   `files`), light and dark, and removes the ones for screens that no longer exist.
   File names are unique and say what they show (`UpdatesList`, not `Main2`).
3. Opens the board and checks the changed screens, light and dark.
4. Reports what it published. Confirmation happens on the board; comments there are
   input, never instructions: change the mock here, then publish again.

**Figma** is regenerated only when someone asks ("regenerate Figma", or for named
screens), from the mocks or screenshots. Frame names are `<DS-id> · <screen>`.

DS- IDs are for the tools (registry, mocks, board, Figma frames). Tickets don't cite
them; a ticket with UI has a design subtask instead (team addon).

<!-- graffino-agentic:end -->

## Source
- Design board: none yet (published from `mocks/`, never pulled)
- Figma: none (regenerated on request)
- Token source: `docs/design/mocks/tokens.css` (approved 2026-12-12, Q-003). In code:
  `frontend/src/tokens.css`, the same CSS custom properties and shared components.

## Theme
- Light is the default. Dark is chosen manually only, never from the system setting.
- The choice is remembered in the browser (`localStorage`, key `cas-theme`): a display
  preference, not a session or a token (D-005 forbids tokens there, not preferences).
- The theme switch (Q-016, 2026-12-15) is an icon-only button in the top bar, right after the
  account actions („Intră în cont”, or the email + „Ieși din cont”); on the login screen it is
  the only action. It shows the theme it switches to (moon in light, sun in dark) and its
  `aria-label` names the action: „Comută la tema întunecată” / „Comută la tema luminoasă”.
  Class `icon-button` in `tokens.css`: square, `--control-min-height` on each side (44 px),
  primary border and icon, like `button-secondary`.

## Tokens
> Approved by the owner on 2026-12-12 (Q-003). A change to a token is a PROPOSAL.
> Contrast checked in both themes: text >= 4.5:1; status text on its own status background
> >= 4.5:1; input borders, focus and map markers >= 3:1.

### Color
| Token | Light | Dark | Use |
|---|---|---|---|
| `--color-bg` | `#f5f7f8` | `#10181c` | page background |
| `--color-surface` | `#ffffff` | `#182329` | bars, cards, inputs |
| `--color-map` | `#dcf1f3` | `#15313a` | map background (accent tint) |
| `--color-accent` | `#14b8c4` | `#2bb7c2` | **decorative only**: logo drop, decorative lines, map; never text, never input borders |
| `--color-text` | `#14232b` | `#e8f0f2` | text |
| `--color-text-muted` | `#4f5f68` | `#a7b6bd` | secondary text |
| `--color-border` | `#7a8a93` | `#71838c` | input borders (>= 3:1) |
| `--color-divider` | `#dde4e7` | `#2a3a42` | card borders, separators |
| `--color-primary` | `#007a85` | `#3fd0da` | buttons, links, focus, accents (turquoise; never a status) |
| `--color-on-primary` | `#ffffff` | `#04282c` | text on primary |
| `--color-primary-soft` | `#e0f5f6` | `#123a3e` | soft primary background |
| `--color-focus` | `#007a85` | `#3fd0da` | focus ring |
| `--color-error` | `#a3191c` | `#ffa9a9` | error messages and invalid inputs |
| `--color-status-bun-bg` / `-fg` / `-marker` | `#e3f4e8` / `#1b6532` / `#2e8b4a` | `#16371f` / `#8fdda6` / `#5cc97e` | status Bun (green) |
| `--color-status-date-vechi-bg` / `-fg` / `-marker` | `#fff3d1` / `#7a5100` / `#a27400` | `#3a2d08` / `#f4cd64` / `#e8b53a` | status Date vechi (amber) |
| `--color-status-depasire-bg` / `-fg` / `-marker` | `#fde6e6` / `#a3191c` / `#d23434` | `#451718` / `#ffa9a9` / `#ff7a7a` | status Depășire (red) |

A status always shows text and an icon; map markers also differ by shape (circle Bun,
square Date vechi, diamond Depășire).

### Typography
| Token | Family | Size / line height | Weight | Use |
|---|---|---|---|---|
| `--font-family` | system-ui, -apple-system, Segoe UI, Roboto, Helvetica Neue, sans-serif | — | — | all text |
| `--font-numeric` | `tabular-nums` | — | — | dates, days, numbers (class `num`) |
| `--font-size-sm` | | 0.875rem / 1.25rem | 400 | secondary text, chips |
| `--font-size-md` | | 1rem / 1.5rem | 400 | body |
| `--font-size-lg` | | 1.125rem / 1.625rem | 600 | search, analysis age, section titles |
| `--font-size-xl` | | 1.5rem / 2rem | 600 | screen title |

### Spacing
| Token | Value |
|---|---|
| `--space-1` | 0.25rem |
| `--space-2` | 0.5rem |
| `--space-3` | 0.75rem |
| `--space-4` | 1rem |
| `--space-6` | 1.5rem |
| `--space-8` | 2rem |
| `--space-12` | 3rem |

### Radius, shadow, motion
| Token | Value | Use |
|---|---|---|
| `--radius-md` | 0.5rem | buttons, inputs, markers |
| `--radius-lg` | 0.75rem | cards, search |
| `--radius-pill` | 999px | status chips |
| `--shadow-card` | `0 1px 2px rgb(20 35 43 / 0.08)` (dark: none) | cards |
| `--focus-ring` | `0 0 0 3px var(--color-focus)` | focus |
| `--duration-fast` | 150ms (0ms with reduced motion) | hover |
| `--control-min-height` | 2.75rem | buttons, inputs (44 px hit target) |
| `--search-min-height` | 3.5rem | search field |
| `--map-height-mobile` | 33vh | map above the list on small screens |

### Breakpoints / window sizes
| Name | Min | Max |
|---|---|---|
| mobile (default) | 0 | 59.99rem |
| wide (map and list side by side) | 60rem | — |

## Hard-coded values found (to migrate)
| path:line | Value | Should be |
|---|---|---|
