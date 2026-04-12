# Design System: Sonic Neo-Brutalism

## 1. Overview & Creative North Star
**Creative North Star: "The Analog Disruptor"**

This design system rejects the "polite" softness of modern SaaS in favor of a high-energy, editorial aesthetic that mirrors the raw physicality of music culture. We are building "Sonic Neo-Brutalism"—a style that takes the unapologetic boldness of 90s zine culture and refines it with a premium, intentional grid.

The goal is to break the "template" feel by using **intentional asymmetry**. Do not center everything; allow elements to "crash" into each other or hang off the grid. Use high-contrast typography scales and hard-edged shadows to create a UI that feels less like a software interface and more like a curated digital record sleeve.

---

## 2. Colors & Surface Architecture
Our palette uses a high-contrast clash between the deep navy `secondary` and the vibrant `primary` orange-red, anchored by a warm, paper-like `background`.

### The Core Palette
- **Primary (`#FF6B35`):** High-energy actions. Use for CTAs that need to "pop" against the navy.
- **Secondary (`#1A1A2E`):** Our "Ink." Used for all borders, hard shadows, and primary text. It provides the structural weight.
- **Accent 1 (`#E8FF58`):** The "Highlight." Use sparingly for discovery features, new notifications, or "Live" music indicators.
- **Accent 2 (`#C77DFF`):** The "Vibe." Use for social features, mood-based tags, and secondary interactive elements.

### Surface Hierarchy & Nesting
Instead of using 1px dividers, we use **Tonal Layering** and **Structural Borders**.
- **The "No-Line" Rule:** Never use a 1px gray line to separate content. Boundaries are defined by the `2-3px solid #1A1A2E` border or a shift in surface color.
- **Nesting:** To create depth, stack `surface-container-lowest` (pure white) cards on a `surface-container` (warm off-white) background. 
- **The "High-Fidelity" Polish:** While the style is brutalist, we introduce "soul" through **Signature Textures**. Apply a 10% opacity noise overlay on large `primary` or `secondary` blocks to mimic the texture of vinyl or risograph printing.

---

## 3. Typography
We utilize a triple-threat font system to balance character with readability.

- **Display & Headlines (Space Grotesk Bold):** This is our "Loud" voice. Use tight letter-spacing (-0.02em) and generous line heights. It should feel architectural and heavy.
- **Body & Titles (Inter Regular/Medium):** The "Utility" voice. Inter provides the necessary legibility for social feeds and long-form bio descriptions.
- **Accent & Stats (Space Mono Bold):** The "Technical" voice. Use this exclusively for timestamps, BPMs, distances, and scores. It adds a "data-driven" aesthetic to the social discovery aspect.

**Scale Highlight:** 
- `display-lg`: 3.5rem (Space Grotesk) — Use for hero "Vibe" titles.
- `label-md`: 0.75rem (Space Mono) — Use for metadata and UI labels.

---

## 4. Elevation & Depth: The Hard Offset
In this system, "Elevation" is not a blur; it is a physical displacement.

- **The Layering Principle:** Depth is achieved by "stacking" blocks. A card doesn't just sit on the background; it is "dropped" onto it, creating a `4-6px solid #1A1A2E` shadow. 
- **Hard Shadows:** All shadows must be 100% opaque. The offset should always be positive (e.g., 6px down, 6px right).
- **The "Ghost Border":** For disabled states or extremely subtle groupings, use the `outline-variant` at 20% opacity. Avoid this for primary content.
- **Interactive Glass:** For floating music players or persistent navigation, use `surface` with a 90% opacity and a `backdrop-filter: blur(10px)`. This creates a premium "frosted" look that prevents the brutalism from feeling too flat or dated.

---

## 5. Components

### Buttons
- **Primary:** `primary` fill, `secondary` 3px border, 6px hard shadow. Text in `on-primary`.
- **Secondary:** `surface` fill, `secondary` 3px border, 4px hard shadow.
- **Interaction:** On hover, the button should shift 2px down and 2px right, while the shadow shrinks by 2px, simulating a physical "press."

### Selection Chips
- Square edges (`0px` radius). 
- Unselected: `surface` with 2px border. 
- Selected: `accent-1` (yellow-green) with 2px border and 3px shadow.

### Input Fields
- Use `surface-container-lowest` for the fill. 
- 3px `secondary` border is mandatory.
- Labels must be in `Space Mono Bold` (all caps) sitting just above the field.

### Music-Forward Cards
- **The Record Card:** Use a square aspect ratio. Forbid the use of divider lines inside cards. Separate "Song Title" and "Artist" using vertical whitespace (16px).
- **Waveform Seekers:** Use `accent-1` for played progress and `secondary` for the remaining duration. No rounded caps on the waveform bars; keep them rectangular.

---

## 6. Do’s and Don’ts

### Do:
- **Do** embrace the `0px` border radius. Every corner must be sharp.
- **Do** use "Vibe Shapes"—circles (vinyl), zig-zags (audio waves), and rectangles—as background decorative elements that break the container edges.
- **Do** use generous white space. Brutalism only works if the "heavy" elements have room to breathe.

### Don’t:
- **Don’t** use standard drop shadows with any blur value. If it’s soft, it’s wrong.
- **Don’t** use 1px borders. They look like mistakes in this system.
- **Don’t** center-align long blocks of body text. Keep it left-aligned to maintain the editorial zine feel.
- **Don’t** use gradients as a primary fill. Solid colors provide the "flat-punch" required for this aesthetic.