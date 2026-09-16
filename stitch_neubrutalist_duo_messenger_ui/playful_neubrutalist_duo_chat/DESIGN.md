---
name: Playful Neubrutalist Duo Chat
colors:
  surface: '#fcf9f8'
  surface-dim: '#dcd9d9'
  surface-bright: '#fcf9f8'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f6f3f2'
  surface-container: '#f0eded'
  surface-container-high: '#eae7e7'
  surface-container-highest: '#e5e2e1'
  on-surface: '#1c1b1b'
  on-surface-variant: '#514348'
  inverse-surface: '#313030'
  inverse-on-surface: '#f3f0ef'
  outline: '#837378'
  outline-variant: '#d5c1c7'
  surface-tint: '#8a4968'
  primary: '#8a4968'
  on-primary: '#ffffff'
  primary-container: '#f6a6c8'
  on-primary-container: '#753855'
  inverse-primary: '#ffafd1'
  secondary: '#615e5b'
  on-secondary: '#ffffff'
  secondary-container: '#e4dfdb'
  on-secondary-container: '#65625f'
  tertiary: '#a43946'
  on-tertiary: '#ffffff'
  tertiary-container: '#ffa5aa'
  on-tertiary-container: '#8c2735'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffd8e6'
  primary-fixed-dim: '#ffafd1'
  on-primary-fixed: '#390623'
  on-primary-fixed-variant: '#6f3250'
  secondary-fixed: '#e7e1de'
  secondary-fixed-dim: '#cbc5c2'
  on-secondary-fixed: '#1d1b19'
  on-secondary-fixed-variant: '#494644'
  tertiary-fixed: '#ffdada'
  tertiary-fixed-dim: '#ffb2b6'
  on-tertiary-fixed: '#40000d'
  on-tertiary-fixed-variant: '#842130'
  background: '#fcf9f8'
  on-background: '#1c1b1b'
  surface-variant: '#e5e2e1'
typography:
  display-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 40px
    fontWeight: '800'
    lineHeight: 48px
    letterSpacing: -0.03em
  display-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 32px
    fontWeight: '800'
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 26px
    fontWeight: '800'
    lineHeight: 32px
    letterSpacing: -0.02em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 26px
    letterSpacing: -0.01em
  title-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 17px
    fontWeight: '700'
    lineHeight: 22px
    letterSpacing: -0.01em
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '500'
    lineHeight: 24px
    letterSpacing: 0em
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0em
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 13px
    fontWeight: '700'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 11px
    fontWeight: '700'
    lineHeight: 14px
    letterSpacing: 0.04em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system crafts an intimate, hyper-private digital sanctuary tailored exclusively for two people. It rejects the sterile, clinical aesthetic typical of encrypted utility messengers in favor of a warm, tactile, and expressive visual world. 

The aesthetic is built on **Playful Neubrutalism**:
- **Tactile & Physical:** Every card, button, and bubble behaves like a physical paper cutout or wooden token stamped onto the screen. Elements maintain heavy 2.5px solid outlines and zero-blur hard drop shadows.
- **Warm Intimacy:** Dominated by cheerful pastel rose, sun-drenched pale yellow, energetic coral, and rich cream rather than cold technical grays or blues.
- **Intentional Friction & Safety:** Decisive, chunky controls communicate uncompromising security through high-contrast legibility and definitive physical press states.
- **Zero Diffusion:** Strictly no gradients, zero glassmorphism, zero ambient blurs, and zero feathered edges. All color fills are flat, deliberate, and crisp.

## Colors

The color system is calibrated for daytime warmth and high-contrast accessibility. It relies on a flat structural palette with dedicated role assignments:

- **Primary Canvas (`#FFF9F5`):** Warm off-white serving as the foundational background across screens, preventing harsh white eye fatigue while maintaining punchy contrast.
- **Primary Tint (`#F6A6C8`):** Bubblegum pastel pink applied to primary interactive elements, incoming partner highlights, status indicators, and main CTA surfaces.
- **Ink & Boundaries (`#171717`):** Deep near-black used for all structural borders, text, iconography, and zero-blur offset shadow blocks.
- **Accent Coral (`#FF7F8A`):** High-energy punch used for destructive confirmations, unread counters, urgent interaction states, and outgoing audio wave peaks.
- **Accent Pale Yellow (`#FFE59A`):** Sunlight neutralizer used for ephemeral notes, system notices, secret mode cues, and secondary utility badges.
- **Accent Muted Pink (`#E98FB5`):** Pressed/hover variant for primary elements and secondary card groupings.
- **Surface Crisp (`#FFFFFF`):** High-clarity white reserved for chat message bubbles, card surfaces, and text entry fields to ensure effortless readability.

## Typography

Typography establishes an energetic, punchy voice using **Plus Jakarta Sans** uniformly across all functional roles. 

- **Display & Headlines:** Set in ExtraBold (`800`) with tight negative tracking (`-0.02em` to `-0.03em`). Headlines command presence and mimic printed zines or physical signage.
- **Body & Chat Text:** Set in Medium (`500`) at comfortable line heights (`20px` to `24px`) to preserve readability during prolonged message threads against solid backgrounds.
- **Labels & Microcopy:** Rendered in Bold (`700`) with positive tracking (`+0.02em` to `+0.04em`) to ensure timestamps, security verification fingerprints, and status badges remain legible at tiny sizes.

## Layout & Spacing

The layout is built for native Android single-window mobile interaction:

- **Vertical Rhythm:** Rooted in an absolute 4px/8px modular scale. Spacers transition strictly across `space-xs` (4px), `space-sm` (8px), `space-md` (16px), `space-lg` (24px), and `space-xl` (32px).
- **Margins & Safe Zones:** A uniform horizontal margin of `16px` (`margin`) isolates conversational modules from edge borders. Top headers respect Android camera cutouts with 12px vertical padding above status chips; bottom composition docks account for gesture bars with 16px bottom standoffs.
- **Message Thread Spacing:** Bubbles from the same sender cluster at `4px` (`space-xs`) vertical proximity, while alternating turns trigger a `12px` to `16px` (`space-md`) gap.

## Elevation & Depth

Visual hierarchy abandons realistic diffusion in favor of hard-edged, dimensional neubrutalism:

- **Structural Borders:** All active interfaces, cards, chips, dialogs, and bubbles carry a mandatory `2.5px solid #171717` boundary.
- **Zero-Blur Hard Drop Shadows:** Depth is produced via rigid directional offsets:
  - **Cards & Banners:** `box-shadow: 4px 4px 0px #171717`
  - **Interactive Action Buttons & Floating Controls:** `box-shadow: 3px 3px 0px #171717`
  - **Pill Badges & Tiny Chips:** `box-shadow: 2px 2px 0px #171717`
- **Tactile Kinetic State:** When pressed, buttons and interactive controls translate `+2px` horizontally and `+2px` vertically (`transform: translate(2px, 2px)`), reducing the shadow depth to `1px 1px 0px #171717` or `0px 0px 0px #171717` to mimic a mechanical keyboard switch or physical stamp.
- **Layers:** Floating modals and bottom sheets use a stark `4px 4px 0px #171717` offset paired with a solid 30% `#171717` scrim overlay with no background blur.

## Shapes

The geometric personality balances brutalist hard-edge drop shadows with soft, friendly radii:

- **Base Radius (`0.5rem` / 8px):** Applied to compact inputs, secondary action cards, and timestamp chips.
- **Large Radius (`1rem` / 16px):** Standard curvature for main card surfaces, dialog boxes, and floating sheets.
- **Chat Bubble Geometry:** Message bubbles leverage asymmetric curves: standard corners are `1.25rem` (20px), while the originating anchor corner sits at `0.25rem` (4px) to indicate directionality.
- **Capsule / Pill (`9999px`):** Used universally for filter chips, security badges, avatar rings, audio player tracks, and primary call-to-action buttons.

## Components

### Buttons
- **Primary CTA:** Background `#F6A6C8`, border `2.5px solid #171717`, shadow `3px 3px 0px #171717`, font `label-lg`, text `#171717`. Full capsule or `12px` rounded corner. On press: translates `translate(2px, 2px)` with shadow collapsing to `1px 1px 0px #171717`.
- **Destructive/Alert:** Background `#FF7F8A`, border `2.5px solid #171717`, shadow `3px 3px 0px #171717`.
- **Secondary Utility:** Background `#FFFFFF` or `#FFE59A`, border `2.5px solid #171717`, shadow `3px 3px 0px #171717`.

### Chat Bubbles
- **Incoming (Partner):** Background `#FFFFFF`, text `#171717`, border `2.5px solid #171717`, shadow `3px 3px 0px #171717`. Anchored top-left corner (`4px` radius) with `18px` radii on remaining corners.
- **Outgoing (You):** Background `#F6A6C8`, text `#171717`, border `2.5px solid #171717`, shadow `3px 3px 0px #171717`. Anchored top-right corner (`4px` radius) with `18px` radii on remaining corners.
- **Secret/Expiring Mode:** Background `#FFE59A` with alternating striped top-tag or lock badge.

### Input Fields & Dock
- **Chat Bar:** Docked horizontally with background `#FFF9F5` and top border `2.5px solid #171717`.
- **Text Input Box:** Background `#FFFFFF`, border `2.5px solid #171717`, rounded `1rem`, inner padding `12px 16px`, shadow `2px 2px 0px #171717`. Placeholder styled in `#171717` with 50% opacity.
- **Media / Mic Trigger:** Round circular buttons (`44px x 44px`), border `2.5px solid #171717`, shadow `2px 2px 0px #171717`, background `#FFE59A` (mic) and `#FFFFFF` (plus icon).

### Badges & Chips
- **Presence & State:** Pill shape, border `2px solid #171717`, background `#FFE59A` or `#FFFFFF`, shadow `2px 2px 0px #171717`. Includes tactile status indicators (e.g. green circle `#171717` border dot for "Both Online").
- **Playful Stamps:** Floating geometric icons (stars, smileys, capsules) featuring `2px` black borders placed over images or reactions.

### Cards & Drawers
- **Vault/Media Cards:** Background `#FFFFFF`, border `2.5px solid #171717`, shadow `4px 4px 0px #171717`, corner radius `16px`.
- **Android Bottom Sheets:** Canvas background `#FFF9F5`, top border `2.5px solid #171717`, flat mechanical drag handle (`40px x 5px`, `#171717`, pill radius).