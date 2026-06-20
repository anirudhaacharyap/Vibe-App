## 2024-06-20 - Add Semantics to GestureDetector icon buttons
**Learning:** Custom interactive icon-only widgets using `GestureDetector` lack inherent semantic meaning for screen readers.
**Action:** Always wrap custom gesture-based icon buttons in `Semantics(button: true, label: '...')` to ensure they are properly announced to assistive technologies.
