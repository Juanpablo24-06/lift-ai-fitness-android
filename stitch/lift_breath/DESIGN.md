# Design System Specification: The Breathable Ritual

## 1. Overview & Creative North Star
**Creative North Star: "The Restorative Gallery"**

This design system rejects the "hustle-culture" aesthetic of aggressive fitness apps. Instead, it treats exercise as a curated, meditative experience. We move beyond the "app-as-a-tool" template by adopting an editorial layout—think high-end wellness journals. 

By utilizing **intentional asymmetry** (e.g., large-scale headers offset against condensed data points) and **expansive negative space**, we provide cognitive relief for users who are physically and mentally fatigued. This is not a flat interface; it is a series of soft, breathable layers that guide the eye through tonal shifts rather than rigid structural lines.

---

## 2. Colors & Surface Philosophy
The palette is rooted in a calming sage (`primary`) and a sophisticated slate (`on-surface`), set against an airy, blue-tinted white (`background`).

### The "No-Line" Rule
To maintain a premium, seamless aesthetic, **1px solid borders are prohibited for sectioning.** 
*   **Method:** Define boundaries through background color shifts. For example, a workout summary block should use `surface-container-low` (`#e7f6fe`) to sit subtly against the `surface` (`#f3faff`) background. 
*   **Intent:** This reduces visual noise and creates a "boundless" feel that is easier on tired eyes.

### Surface Hierarchy & Nesting
Treat the UI as a physical stack of fine paper. 
1.  **Base Layer:** `surface` (`#f3faff`) for the main canvas.
2.  **Secondary Content:** `surface-container-low` (`#e7f6fe`) for secondary modules or grouped inputs.
3.  **Active Elements:** `surface-container-lowest` (`#ffffff`) for cards that need to "pop" or feel interactive.

### The "Glass & Gradient" Rule
Floating navigation bars or high-priority modals should utilize **Glassmorphism**. Use `surface_variant` at 60% opacity with a `20px` backdrop-blur. 
*   **Signature Texture:** Main CTAs (like "Start Workout") must not be flat. Use a subtle linear gradient from `primary` (`#486558`) to `primary_dim` (`#3d594d`) at a 135-degree angle to provide a velvet-like depth.

---

## 3. Typography
We use a high-contrast pairing: **Manrope** for editorial authority and **Inter** for functional clarity.

*   **Display & Headlines (Manrope):** Use `display-lg` (3.5rem) for motivational stats (e.g., total calories) and `headline-md` (1.75rem) for workout titles. These should feel bold and spacious.
*   **Body & Titles (Inter):** Use `title-md` (1.125rem) for instructional text. Inter’s tall x-height ensures legibility when the user’s phone is vibrating or at arm's length.
*   **Labels (Inter):** `label-md` (0.75rem) should be used for metadata (e.g., "Set 1 of 3") in `on_surface_variant` (`#4d626c`) to create a clear hierarchy.

---

## 4. Elevation & Depth
Depth is achieved through **Tonal Layering** rather than traditional drop shadows.

*   **The Layering Principle:** To lift a card, place a `surface-container-lowest` card on a `surface-container-high` section. The change in hex value creates a soft, natural lift.
*   **Ambient Shadows:** If a floating action button (FAB) requires a shadow, use a blur of `40px` with an opacity of `6%` using the `on-surface` color. This mimics natural light rather than a digital effect.
*   **The "Ghost Border" Fallback:** If a container sits on an identical background color, use the `outline-variant` (`#9fb5c1`) at **15% opacity**. This creates a "suggestion" of a boundary without cluttering the interface.

---

## 5. Components

### Buttons
*   **Primary:** Rounded `full` (9999px), using the Signature Gradient. Text is `on_primary`. 
*   **Secondary:** `surface-container-highest` background with `on_surface` text. No border.
*   **Tertiary:** Transparent background, `primary` text, weight `600`.

### Input Fields
*   **Styling:** Large `xl` (1.5rem) rounded corners. Use `surface-container-low` as the fill. 
*   **Focus State:** Shift the background to `surface-container-high` and add a `2px` ghost border of `primary`.
*   **Error:** Use `error` color (`#a83836`) for text and a subtle `error_container` (`#fa746f`) at 10% opacity for the field background.

### Cards & Exercise Lists
*   **Rule:** **No divider lines.** Use vertical white space from the spacing scale (e.g., `spacing.6` or `2rem`) to separate list items.
*   **Interaction:** Use a slight scale-down effect (98%) on press to simulate a "soft touch" physical button.

### Progress Gauges (Signature Component)
Instead of standard thin bars, use thick, `lg` (1rem) rounded tracks. The track should be `surface-container-highest` and the progress fill should be a gradient of `primary` to `tertiary`.

---

## 6. Do's and Don'ts

### Do:
*   **Do** use asymmetrical padding. A header might have `spacing.16` (5.5rem) top padding but only `spacing.4` (1.4rem) bottom padding to create an editorial "weight."
*   **Do** use thin-line icons (1px or 1.5px stroke) in `on_surface_variant`.
*   **Do** prioritize "Big Touch Targets." Even if an icon is small, the hit state must be at least `44x44px`.

### Don't:
*   **Don't** use pure black (`#000000`). Always use `on_surface` (`#20353e`) for text to maintain the soft, premium feel.
*   **Don't** use `DEFAULT` roundedness for large containers. Use `xl` (1.5rem) or `full` to maintain the "friendly/organic" brand pillar.
*   **Don't** cram information. If a screen feels busy, increase the background `spacing` rather than shrinking the typography.