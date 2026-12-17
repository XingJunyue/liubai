---
version: alpha
name: Cumulus Tile
description: "A devotional iOS style built from two materials: a hand-painted blue sky with cream cumulus clouds, and warm cream paper. A thick cream tile with a tan bottom edge sits tilted on the sky like a ceramic object and carries a brown-and-gold emblem. White serif type floats on the sky; umber serif type sits on paper. One white capsule is the only loud button."
colors:
  primary: "#5E4330"
  accent: "#E6B53A"
  light:
    canvas: "#FBF8F0"
    surface: "#FFFFFF"
    tile: "#FAF6EC"
    tile-edge: "#D8C2A0"
    well: "#F3EDE0"
    hairline: "#E9E0CF"
    ink: "#5E4330"
    text: "#3D2E22"
    secondary: "#8B7A69"
    tertiary: "#B8AB9A"
    gold: "#E6B53A"
    gold-soft: "#F7E7B8"
    sky-top: "#3C7DBE"
    sky-mid: "#4F8FCB"
    sky-deep: "#1F5A99"
    cloud: "#FBF4E2"
    cloud-shade: "#8FB0D4"
  dark:
    canvas: "#17130F"
    surface: "#221C16"
    tile: "#EFE8D8"
    tile-edge: "#B79F7C"
    well: "#2C241C"
    hairline: "#3A3026"
    ink: "#EADCC8"
    text: "#F1E8DA"
    secondary: "#A89886"
    tertiary: "#6F6254"
    gold: "#EBBE4C"
    gold-soft: "#4A3C1A"
    sky-top: "#1E3F66"
    sky-mid: "#28507F"
    sky-deep: "#102A49"
    cloud: "#D9D3C4"
    cloud-shade: "#4A6485"
typography:
  wordmark: { fontFamily: New York, fontSize: 50px, fontWeight: 400, lineHeight: 1.0, letterSpacing: -1px }
  figure: { fontFamily: New York, fontSize: 68px, fontWeight: 400, lineHeight: 1.0, letterSpacing: -2px }
  display: { fontFamily: New York, fontSize: 31px, fontWeight: 500, lineHeight: 1.12, letterSpacing: -0.7px }
  verse: { fontFamily: New York, fontSize: 25px, fontWeight: 400, lineHeight: 1.3, letterSpacing: -0.3px }
  section: { fontFamily: New York, fontSize: 21px, fontWeight: 500, lineHeight: 1.2, letterSpacing: -0.3px }
  row-title: { fontFamily: New York, fontSize: 17px, fontWeight: 500, lineHeight: 1.25, letterSpacing: -0.1px }
  reply: { fontFamily: New York, fontSize: 16.5px, fontWeight: 400, lineHeight: 1.42 }
  button: { fontFamily: SF Pro, fontSize: 17.5px, fontWeight: 500, lineHeight: 1.0 }
  meta: { fontFamily: SF Pro, fontSize: 13.5px, fontWeight: 400, lineHeight: 1.3 }
  eyebrow: { fontFamily: SF Pro, fontSize: 13px, fontWeight: 600, lineHeight: 1.2 }
  tab: { fontFamily: SF Pro, fontSize: 11px, fontWeight: 500, lineHeight: 1.0 }
rounded:
  tile: 23.5%
  mini-tile: 30%
  sky-card: 30px
  card: 26px
  bubble: 22px
  quote: 14px
  pill: 9999px
spacing:
  margin: 20px
  card-padding: 20px
  card-gap: 14px
  section-gap: 30px
  tile-depth: 5.5%
  button-height: 54px
  tab-height: 64px
---

## Project overrides

留白 is an Android app (Kotlin + Jetpack Compose, `com.liubai.guard`). This card is the visual spec; these notes record how it maps and what the product keeps that the card does not cover. The user's brief wins over the card.

- **Tokens live in one file:** `app/src/main/java/com/liubai/guard/Tokens.kt` (`Tk`). iOS pt map 1:1 to dp/sp. The legacy `C.*` names in `Ui.kt` are aliases onto `Tk` so every screen reads the same palette; `MaterialTheme` gets `Tk.Type` and a colour scheme built from `Tk`.
- **Fonts:** New York → Android system serif (`FontFamily.Serif`, Noto Serif); SF Pro → system sans. Chinese has no serif glyphs in most system fonts, so CJK falls back to the system sans and hierarchy comes from size and weight (titles 31/21/17 sp Medium vs 13.5–15 sp Regular). No negative letter-spacing on CJK text.
- **Light only for now:** the dark palette is defined in `Tk.Dark` but not switched on; 留白 has never had a dark theme and its block / pause pages, widgets and the 外观 page are tuned for light.
- **Sky usage:** the painted sky (gradient + brush streaks + cumulus clouds, drawn in Compose without blur APIs) is used for the home allowance card (`SkyCard`, 30 dp radius) and full-screen on the block (BlockActivity) and pause (PauseActivity) pages, which play the role of the card's cover. All other screens are cream paper with white hairline cards. The block window background (`block_bg.xml`) is the same sky gradient so the hand-off has no seam.
- **Primary button:** umber capsule with cream label on paper; white capsule with black label on sky. Height 54 dp, capsule radius.
- **Kept product controls (dressed in card tokens):** the 外观 page still lets the user override background (default / colour / image + dim), card opacity, home-key position / size / colours / labels, and big-button colour / radius / height / font size. Card values are only the defaults; a user's saved values win. Its colour swatches now start with Cumulus colours.
- **Text roles:** the app's "faint" helper text uses `secondary` (#8B7A69) instead of `tertiary` so body copy keeps ≥4.5:1 contrast; `tertiary` is used only for placeholders and empty check rings.
- **Ready status green:** `Tk.Ready` (#4E7A5D) is the one colour outside the card, used only for the 「已开启」 status in settings, because the settings copy tells the user green means ready.
- **Semantic colours kept:** timetable course blocks keep their 12-colour pastel palette (needed to tell courses apart); course level tags map to well / sky-deep wash / gold-soft. Focus phases: work = umber, short break = sky top, long break = sky deep.
- **Not covered by the card, kept as is:** drawer navigation (selected item in a Well capsule, like the card's tab capsule), bottom sheets, sliders, switches, text fields, the in-app WebView for 教务 import, and home-screen widgets (RemoteViews; recoloured to paper / umber / gold, no sky).
- **Brand emblem:** 留白's own sprout mark is redrawn in the card's two inks (umber + gold) and sits on the tilted slab tile (`SlabTile`) on the block page, the drawer header and tutorial cards. The reference app's sun emblem and copy are not used.

# Design System: Cumulus Tile (iOS)

All dimensions are iOS points (front matter writes `px`; 1px = 1pt). Reference device: iPhone 17 Pro, 402pt wide. The sample product is a fictional daily scripture companion called **Stillwater**.

## 1. Visual Theme & Atmosphere

Cumulus Tile is a morning window and a writing desk. The window is a **painted sky**: a blue that runs from `#3C7DBE` through `#4F8FCB` down to a deeper `#1F5A99`, crossed by faint horizontal brush streaks and populated with soft cream cumulus clouds that have lit crowns and blue-grey undersides. The desk is **cream paper** (`#FBF8F0`) holding white hairline cards.

The signature object is **the tile**: a cream rounded square with a visible tan bottom edge (`#D8C2A0`), rotated about nine degrees, casting a deep blue shadow. It reads as a small ceramic slab resting on the sky. On it sits the emblem, drawn in exactly two inks: umber brown (`#5E4330`) for the solid form and gold (`#E6B53A`) for short radiating dashes. It shrinks to a 30pt chat avatar and a 44pt row icon, always keeping its edge.

**Key Characteristics:**
- Painted sky gradient `#3C7DBE → #4F8FCB → #1F5A99` with brush streaks and cream clouds (`#FBF4E2`) shaded `#8FB0D4`
- Cream slab tile `#FAF6EC`, corner radius 23.5% of its side, tan edge offset 5.5% down, tilted −9°
- White New York wordmark at 50pt regular on sky; umber New York headlines on paper
- Cream paper canvas `#FBF8F0`; white cards, 26pt radius, 0.5pt `#E9E0CF` hairline

## 2. Color Palette & Roles

### Sky
- **Sky top** `#3C7DBE`, **Sky mid** `#4F8FCB`, **Sky deep** `#1F5A99`: the three gradient stops, running slightly diagonally top-left to bottom-right.
- **Cloud** `#FBF4E2` at 94% for bodies, pure white at 75% for lit crowns, **Cloud shade** `#8FB0D4` at 55% for the underside.

### Paper
- **Canvas** `#FBF8F0`: every non-sky background.
- **Surface** `#FFFFFF`: cards, capsules, tab bar, guide bubbles.
- **Well** `#F3EDE0`: bar tracks, selected tab, empty calendar dots.
- **Hairline** `#E9E0CF` at 0.5pt: card and capsule borders, row separators.

### Ink and light
- **Umber** `#5E4330`: emblem, figures, the user bubble, the send button, today's bar and today's date.
- **Text** `#3D2E22`: headlines and reading copy. **Secondary** `#8B7A69`: metadata. **Tertiary** `#B8AB9A`: placeholders, future days.
- **Gold** `#E6B53A`: rays, completed checks, bars, the quote rule. **Gold soft** `#F7E7B8`: completed-day fills and highlight tags.

Contrast: Text on Canvas 12.6:1; Umber on Surface 9.3:1; white on Sky deep 7.1:1; Secondary on Surface 4.1:1 (metadata only, 13pt and above).

## 3. Typography & Hierarchy

| Role | Font | Size | Weight | Tracking | Use |
|---|---|---|---|---|---|
| Wordmark | New York | 50pt | 400 | −1.0 | Product name on the cover sky |
| Figure | New York | 68pt | 400 | −2.0 | Streak numeral on the sky card |
| Display | New York | 31pt | 500 | −0.7 | Screen greeting and title |
| Verse | New York | 24–25pt | 400 | −0.3 | Scripture on sky or paper, line spacing 4–5 |
| Section | New York | 21pt | 500 | −0.3 | Group heads, sentence case |
| Reply | New York | 16.5pt | 400 | 0 | Guide answers, line spacing 4.5 |
| Button | SF Pro | 17.5pt | 500 | 0 | White capsule label |
| Meta / Eyebrow | SF Pro | 13.5 / 13pt | 400 / 600 | 0 | Durations, card labels |

Principles: the guide and the scripture speak in serif; the person and the system speak in sans. Sentence case throughout, no all-caps. Row numerals use `.monospacedDigit()`.

## 4. Component & Surface Craft

- **Slab tile**: two stacked continuous rounded squares, the tan one offset down by 5.5% of the side. Rotation −9° on the cover, +8° when it sits on the right of a card. Shadow `#123A68` 28%, radius 12% of side, y 9%.
- **Emblem**: half-disc in umber on a horizon line, eleven gold dashes alternating long and short across the upper semicircle, three umber wave strokes of decreasing width below. All strokes round-capped.
- **White capsule button**: 54pt tall, 28pt side margins, black glyph and label, shadow `#0E2F57` 25% / r14 / y8.
- **Sky card**: 30pt radius, 262pt tall for the verse, 176pt for the streak. Eyebrow top-left, content anchored bottom-left, clouds are kept to the top-right and bottom-right so the text block sits on open sky; white text and glyphs also carry a soft sky-deep shadow.
- **Paper card**: white, 26pt radius, 0.5pt hairline, shadow umber 5% / r16 / y6, 20pt padding.
- **Bubbles**: user = umber fill, cream sans text, right aligned; guide = white with hairline, serif text, 30pt tilted tile avatar to its left. 22pt radius, no tails.
- **Tab capsule**: floating, 22pt side margins, 6pt inner padding, four items, selected item in a Well capsule with umber glyph and label.

## 5. Layout, Spacing & Rhythm

- Screen margin 20pt; card gap 14pt; section gap 30pt; headline to first card 20–22pt.
- On the detail screen the sky band is 236pt tall and bleeds under the status bar; the passage card overlaps it by 54pt.
- Bottom inset at least 120pt on tabbed screens and 180pt above the composer. The composer (chips + input) sits on a canvas scrim that is fully opaque behind the chips and fades out over its top 24pt, so bubbles never show through.
- On the cover, clouds leave a clear band of sky behind the wordmark and tagline.

## 6. Data, Media & Interactive States

- **Week strip**: seven 34pt circles. Done = gold-soft fill with umber check; today = umber fill with cream date; upcoming = 1pt hairline ring with tertiary date.
- **Bars**: 22pt capsules on 132pt Well tracks; past days gold, today umber; value above, weekday below.
- **Month grid**: 26pt dots in a 7 by 5 lattice. Well = missed, gold soft = read, gold = read and prayed, umber = today, hairline ring = upcoming. A two-item legend sits beneath.
- **Clouds**: nine overlapping ellipses under a sine envelope plus a base slab, in three blurred passes (shade, body, crown) with a wispy tail; positions are seeded.

## 7. Do's & Don'ts

**Do**
- Keep the tile tilted and thick; the tan edge must always be visible.
- Let clouds pass behind tiles, buttons and card edges, but keep white text on open blue; cream cloud behind white type kills contrast.
- Reserve gold for light and progress: rays, checks, bars, highlights.

**Don't**
- Don't use a flat blue or a photo for the sky, and don't put sky behind an entire paper screen.
- Don't add a third emblem colour or outline the tile.
- Don't colour buttons: the primary is white on sky, umber on paper.
- Don't set scripture or guide replies in sans, or use all-caps labels.
