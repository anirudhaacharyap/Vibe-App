## 2024-07-26 - Neo-Brutalist Icon Buttons Lack Inherent Accessibility
**Learning:** In this neo-brutalist Flutter app, standard `IconButton`s are frequently bypassed in favor of custom `GestureDetector`s wrapping `Icon`s (e.g., password visibility toggles, notification buttons). These custom elements lack inherent semantic meaning for screen readers.
**Action:** Always wrap the child of these custom icon `GestureDetector`s with `Semantics(button: true, label: '...')` to ensure accessibility for visually impaired users.
