---
name: Gestion des stages
description: Internship follow-up for admin staff, supervising teachers and interns; one stylesheet skins both the SSR and the CSR interface.
colors:
  night: "#12070c"
  night-glow: "#4a1428"
  merlot-100: "#f6e7ec"
  merlot-200: "#ecc9d5"
  merlot-400: "#b8476f"
  merlot-500: "#8e2b4d"
  merlot-600: "#7a1d3d"
  merlot-700: "#5c1530"
  merlot-800: "#3a0d1f"
  merlot-900: "#24091a"
  peach: "#f2a65a"
  peach-soft: "#fde9d4"
  sheet: "#fbf7f8"
  panel: "#ffffff"
  ink: "#2a1620"
  ink-soft: "#6c5763"
  line: "#ecdfe4"
  line-strong: "#d9c6ce"
  rail-text: "#f7e6ec"
  success: "#23704c"
  success-soft: "#e2f2e9"
  warning: "#95560a"
  warning-soft: "#fcefd9"
  danger: "#b3263e"
  danger-soft: "#fbe5e9"
  neutral-soft: "#f1eaed"
  status-planned: "#c98a2e"
  status-progress: "#8e2b4d"
  status-done: "#23704c"
  status-cancelled: "#9b8c93"
typography:
  display:
    fontFamily: "Bricolage Grotesque, Onest, system-ui, sans-serif"
    fontSize: "clamp(2.2rem, 3.4vw, 3.4rem)"
    fontWeight: 700
    lineHeight: 1.05
    letterSpacing: "-0.035em"
  figure:
    fontFamily: "Bricolage Grotesque, Onest, system-ui, sans-serif"
    fontSize: "2.5rem"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "-0.03em"
    fontFeature: "tnum"
  headline:
    fontFamily: "Bricolage Grotesque, Onest, system-ui, sans-serif"
    fontSize: "1.9rem"
    fontWeight: 700
    lineHeight: 1.15
    letterSpacing: "-0.02em"
  title:
    fontFamily: "Bricolage Grotesque, Onest, system-ui, sans-serif"
    fontSize: "1.25rem"
    fontWeight: 650
    lineHeight: 1.3
    letterSpacing: "-0.01em"
  body:
    fontFamily: "Onest, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: 1.55
  control:
    fontFamily: "Onest, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "0.9rem"
    fontWeight: 600
    lineHeight: 1.2
  label:
    fontFamily: "Onest, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "0.8rem"
    fontWeight: 600
    letterSpacing: "0.06em"
rounded:
  xl: "28px"
  band: "22px"
  lg: "18px"
  md: "14px"
  base: "12px"
  control: "11px"
  sm: "9px"
  pill: "999px"
spacing:
  rail-inset: "16px"
  gap: "20px"
  card: "24px"
  sheet-top: "36px"
  sheet-x: "44px"
  rail-w: "72px"
  rail-open: "272px"
components:
  button-primary:
    backgroundColor: "{colors.merlot-600}"
    textColor: "{colors.panel}"
    typography: "{typography.control}"
    rounded: "{rounded.control}"
    padding: "0.5rem 1.05rem"
    height: "40px"
  button-secondary:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.ink}"
    typography: "{typography.control}"
    rounded: "{rounded.control}"
    padding: "0.5rem 1.05rem"
    height: "40px"
  button-secondary-hover:
    backgroundColor: "{colors.sheet}"
  button-success:
    backgroundColor: "{colors.success}"
    textColor: "{colors.panel}"
    rounded: "{rounded.control}"
  button-danger:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.danger}"
    rounded: "{rounded.control}"
  button-danger-hover:
    backgroundColor: "{colors.danger-soft}"
  button-sm:
    rounded: "{rounded.sm}"
    padding: "0.3rem 0.7rem"
    height: "32px"
  input:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sm}"
    padding: "0.55rem 0.8rem"
    height: "42px"
  card:
    backgroundColor: "{colors.panel}"
    rounded: "{rounded.lg}"
    padding: "{spacing.card}"
  sheet:
    backgroundColor: "{colors.sheet}"
    rounded: "{rounded.xl}"
    padding: "36px 44px 56px"
  nav-item:
    textColor: "{colors.rail-text}"
    rounded: "{rounded.md}"
    padding: "0 12px"
    height: "44px"
  nav-item-active:
    backgroundColor: "{colors.sheet}"
    textColor: "{colors.merlot-700}"
    rounded: "{rounded.md}"
    height: "44px"
  badge:
    backgroundColor: "{colors.neutral-soft}"
    textColor: "{colors.ink-soft}"
    rounded: "{rounded.pill}"
    padding: "0.15rem 0.6rem"
  avatar:
    backgroundColor: "{colors.peach}"
    rounded: "{rounded.pill}"
    size: "38px"
---

# Design System: Gestion des stages

## Overview

**Creative North Star: "The Sheet in the Night Frame"**

A pale, rose-tinted working sheet sits inside a night-merlot frame. The frame is a near-black ground with a faint starfield and a wine glow; on its left floats a translucent wine-glass rail. The destination you are on is not a highlighted pill inside the rail: it is a tab of the sheet itself, pulled out into the rail with concave corners, so navigation and content read as one continuous surface.

Density is that of an operating tool: one shell, a 1240px content measure, white panels on the sheet, tables, steppers and progress tracks. Drama lives only in the frame (night ground, glass rail, the merlot overview band and the login art panel); everything on the sheet stays quiet, legible and tabular. The same stylesheet skins the server-rendered pages and the browser-rendered app, so both interfaces must look like one product.

The system rejects the category default it replaced: a flat top bar over a grey page of equal cards.

**Key Characteristics:**
- Night frame, wine-glass rail, pale sheet: three layers, always in that order.
- The active nav item is a sheet-coloured tab bridging rail and sheet.
- Bricolage Grotesque for headings, figures and brand; Onest for all UI text.
- Merlot is the single accent on the sheet; peach appears only inside the frame.
- Authored 24px line icons (1.75 stroke, round caps), never glyphs or emoji.
- Motion is limited to the rail opening on hover, the tab glide between pages and hover tints.

## Colors

A wine-and-ink palette: deep merlot and near-black for the frame, a rose-white sheet, and one warm peach spark.

### Primary
- **Merlot** (merlot-500 to merlot-600): primary buttons (a 500-to-600 vertical gradient), focus border on fields, declared-progress fill, ranked bars (500 to 400), and the "in progress" status. Merlot-600 is also the link colour and the caret.
- **Merlot Depths** (merlot-700 to merlot-900): the rail gradient, the overview band and the login art panel. Merlot-700 is the text colour of the active nav tab.
- **Merlot Blush** (merlot-100, merlot-200): pending / in-progress badge ground, info alerts, state-card icon tile, selection highlight, unvalidated step-marker ring.

### Secondary
- **Ember Peach** (peach, peach-soft): small accents inside the frame only: the avatar disc, the "Interface CSR" switch (dashed peach border, peach icon), overview-band label icons and the login role icons.

### Neutral
- **Night** (night, night-glow): the page ground behind everything, with a fixed starfield of 1px white dots and two radial glows.
- **Rose Sheet** (sheet): the working sheet, the active nav tab, table header ground, step feedback ground.
- **Panel White** (panel): cards, inputs, secondary buttons, popover panels.
- **Wine Ink** (ink): body text and headings. **Dusk Ink** (ink-soft): secondary text, subtitles, table headers, hints.
- **Rose Hairline** (line, line-strong): card borders and row dividers; line-strong for field borders and dashed form-section rules.
- **Rail Text** (rail-text): text on the rail and the login art, used at 0.82 opacity for inactive nav, 0.6 for secondary meta.

### Semantic
- **Success** (success / success-soft): validated milestones, completed status, validated-progress fill, success alerts and the success button.
- **Warning** (warning / warning-soft): attention rows on the dashboard, recommendation badges.
- **Danger** (danger / danger-soft): rejected milestones, error alerts, field errors, the outlined danger button.
- **Status series** (status-planned, status-progress, status-done, status-cancelled): the four internship states, used identically in the distribution bar, legend swatches and badges.

### Named Rules
**The Peach Stays in the Frame Rule.** Peach marks people and switches inside the rail, band and login art. It never becomes a button, link or fill on the sheet.

**The One Status Series Rule.** An internship status has one colour everywhere it appears: badge, bar segment, legend swatch. Add a status by adding a series token, not a one-off fill.

## Typography

**Display Font:** Bricolage Grotesque (fallback Onest, system-ui), self-hosted variable woff2, weights 200 to 800.
**Body Font:** Onest (fallback system-ui, Segoe UI), self-hosted variable woff2, weights 100 to 900.

**Character:** Bricolage brings a slightly quirky, inky grotesque voice to titles and big numbers; Onest keeps every control and table cell calm and neutral.

### Hierarchy
- **Display** (700, clamp(2.2rem, 3.4vw, 3.4rem), 1.05, max 14ch): the login art headline only.
- **Figure** (700, 2.5rem, 1, tabular): overview-band totals. Smaller figures use the same face: todo figures 1.5rem, CSR stat values 2.1rem, legend and bar counts at 600.
- **Headline** (700, 1.9rem, 1.15): the page title (h1), and the login card title.
- **Title** (650, 1.25rem, 1.3): card and section titles (h2).
- **Body** (400, 15px, 1.55): all running text and table cells.
- **Control** (600, 0.9rem): buttons; labels on fields are 600 at 0.88rem.
- **Label** (600, 0.8rem, 0.06em, uppercase, ink-soft): form-section headings (h3) and, at 0.74rem, table column headers.

### Named Rules
**The Figures Speak Bricolage Rule.** Every count, percentage and total uses the display face with tabular numerals, so numbers line up and carry weight; prose never does.

**The Balanced Heading Rule.** Headings use `text-wrap: balance` and negative tracking that tightens with size (-0.01em title, -0.02em headline, -0.035em display).

## Layout

A fixed two-part shell on every authenticated page. The rail floats 16px from the viewport edges as a 72px icon rail (14px padding around a 44px column, so every 20px icon sits centred). It opens to 272px on hover, after a 90ms intent delay, or whenever keyboard focus is inside; it opens over the sheet, so the page never reflows, and labels fade in 150ms into the opening. While open, a deeper wine tint fades in behind the glass so the pale sheet does not wash it out. Pure CSS, no script. The sheet's left margin follows the closed width. The sheet fills the rest with the same 16px inset and 28px radius, padded 36px top, 44px sides, 56px bottom; its direct children are capped at 1240px and centred.

Inside the sheet: a page header (title and subtitle left, primary action bottom-aligned right), then work areas on a 20px (1.25rem) gap grid. Cards pad 24px. The admin dashboard uses a two-column grid with full-width spans; utility grids of 2, 3 and 4 columns collapse to one below 1100px. Forms use a two-column grid with 1.1rem by 1.4rem gaps. The product is desktop only; the only other breakpoint is the login split collapsing to one column below 960px.

The login page is a split: the night-merlot art panel (1.05fr) and the sheet panel (1fr), separated by the 16px inset.

## Elevation & Depth

Depth comes from the three-layer stack (night, glass, sheet) more than from shadows. The rail is frosted glass: translucent merlot gradient stops over the starfield, a 22px backdrop blur with 140% saturation, an inset 1px white top highlight and a hairline inner edge. The sheet lifts off the night with one very soft, long shadow. On the sheet, panels are nearly flat.

### Shadow Vocabulary
- **Panel** (`0 1px 2px rgba(58,13,31,.05), 0 8px 24px -12px rgba(58,13,31,.14)`): every card at rest.
- **Float** (`0 18px 40px -16px rgba(42,22,32,.35)`): the overview band and open popover panels.
- **Sheet** (`0 30px 80px -40px rgba(0,0,0,.8)`): the sheet against the night.
- **Rail** (`0 24px 60px -24px rgba(0,0,0,.7)` plus inset highlights): the glass rail only.
- **Button** (`inset 0 1px 0 rgba(255,255,255,.18), 0 6px 14px -8px` in the button's hue): filled buttons.

### Named Rules
**The Glass Is the Frame's Rule.** Backdrop blur and translucency belong to the rail. Nothing on the sheet is glass.

## Shapes

Generously rounded, nested radii that shrink as elements get smaller: sheet, rail and login panels at 28px; the overview band at 22px; cards and popovers at 18px; nav items, alerts, brand mark and user card at 14px; todo icon tiles at 12px; buttons and icon buttons at 11px; inputs and small buttons at 9px. Badges, progress tracks, bars and avatars are full pills or circles. Borders are 1px hairlines in rose; dashed rules mark a form section and the CSR switch.

**The Concave Tab Rule.** The active nav item drops its right radius, extends to the rail's edge and grows two 16px concave corners (radial-gradient pseudo-elements in the sheet colour), so it reads as part of the sheet. The tab is the same in the closed and open rail: in both it ends exactly at the rail edge, and the rail's overflow clip never cuts it.

## Components

### Buttons
Confident wine, tactile but small.
- **Shape:** gently rounded (11px), min height 40px; small variant 32px at 9px radius.
- **Primary:** white text on a merlot-500 to merlot-600 vertical gradient, inset top highlight, soft wine drop shadow. Used for the one main action of a page or row group (e.g. "Nouveau stage", "Évaluer").
- **Hover / Active:** gradient lightens at the top; pressing nudges the button down 1px. Focus shows the global 2px merlot-400 outline at 2px offset.
- **Secondary:** ink text on white with a line-strong border; hover goes to the sheet colour.
- **Success:** green gradient, for validating and completing follow-up items.
- **Danger:** outlined, danger text on white with a pink border; fills with danger-soft on hover. Destructive actions are never solid red.

### Badges
- **Style:** pill, 0.78rem 600, a 6px dot in currentColor before the label, soft tinted ground with the matching strong text.
- **State:** one variant per status (planned, in progress, completed or validated, cancelled, rejected) and per feedback type (observation, recommendation).

### Cards / Containers
- **Corner Style:** 18px.
- **Background:** panel white on the sheet.
- **Shadow Strategy:** Panel shadow (see Elevation).
- **Border:** 1px line.
- **Internal Padding:** 24px; card headers pair an h2 with a count or a small secondary button.

### Inputs / Fields
- **Style:** white, 1px line-strong border, 9px radius, min height 42px; textarea 96px, vertical resize.
- **Focus:** border turns merlot-500 with a 4px merlot halo at 14% opacity; no outline.
- **Error / Disabled:** danger border plus a 0.82rem danger message below; disabled fields take the sheet ground and ink-soft text.

### Navigation (the rail)
- **Head:** the two-line brand only, no logo tile, indented 12px to align with the icons; invisible while the rail is closed.
- **Items:** 44px rows, 20px authored icon plus label, rail text at 82% opacity, transparent at rest; hover gives a 10% white wash.
- **Active:** the sheet tab (see The Concave Tab Rule), merlot-700 text at 600.
- **Foot:** the dashed-peach "Interface CSR" switch, then the user card on a 22% black wash: peach avatar disc with initials, name and role, and a 34px icon logout button.
- **CSR parity:** the CSR header has no sprite markup, so its icons, avatar and icon-only logout are drawn by CSS from fixed-colour SVG exports (light, wine, peach and ember variants) keyed to each route; the active route gets `aria-current` from a small script.

### Overview Band (signature)
A merlot gradient band with its own starfield, Float shadow and 22px radius, carrying four totals separated by 14% white hairlines; each total is a 2.5rem Bricolage figure over a peach-iconed label. It is the single place where the frame's drama enters the sheet, and it opens the admin dashboard.

### Follow-up Primitives
- **Stepper:** 36px circular markers joined by a 2px line; validated steps fill success (the line fades from green to hairline), rejected fill danger, pending are white with a merlot-200 ring. Feedback sits in a sheet-ground box.
- **Progress:** 8px pill track with a success fill (validated) or merlot-500 fill (declared), percentage right-aligned in a 4.5ch Bricolage column.
- **Distribution bar and legend:** a 14px stacked pill in the status series, with 10px square swatches, counts and right-aligned shares.
- **Attention list:** hairline-separated rows with a 40px tinted icon tile (success or warning), a figure, text and an optional small secondary button.
- **Timeline:** hairline-separated entries with a muted meta row and pre-line body.

### Motion
Rail width and sheet margin animate over 220ms on the shared ease-out curve, enabled only after first paint. Page navigations use a cross-document view transition: the rail holds still, the active tab glides to its new place (220ms) and the content cross-fades (160ms). Hover tints run 150 to 180ms. Reduced motion removes all transitions and view transitions.

## Do's and Don'ts

### Do:
- **Do** keep every authenticated screen inside the night frame, the 16px-inset glass rail and the 28px sheet.
- **Do** mark the current destination with `aria-current="page"` so it renders as the concave sheet tab, in both SSR and CSR.
- **Do** use one primary merlot button per page header or row group; everything else is secondary, success or outlined danger.
- **Do** set every figure in Bricolage with tabular numerals.
- **Do** draw icons from the authored sprite (24px grid, 1.75 stroke, round caps); for CSS-painted icons, export a fixed-colour SVG from the same glyph.
- **Do** colour internship states only through the status series tokens.
- **Do** separate list rows with 1px hairlines rather than boxing each row.

### Don't:
- **Don't** return to a flat top bar or a grey page of equal cards.
- **Don't** put peach on the sheet as a button, link or fill.
- **Don't** apply glass or backdrop blur to anything on the sheet.
- **Don't** fill destructive buttons with solid red; danger is outlined.
- **Don't** give inactive nav items a resting background; only hover tints them.
- **Don't** animate anything beyond the rail opening, the tab glide, the page cross-fade and hover tints.
- **Don't** load fonts or icons from a CDN; everything is self-hosted.
