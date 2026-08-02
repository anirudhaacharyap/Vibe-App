## 2023-10-27 - Icon Accessibility in Custom Widgets
**Learning:** The Flutter frontend utilizes a "neo-brutalist" design pattern that frequently uses `GestureDetector` wrapped around `Icon` widgets instead of standard `IconButton`s. These custom buttons lack inherent accessibility and must be explicitly wrapped in `Semantics(button: true, label: '...')` to support screen readers.
**Action:** Always wrap `GestureDetector`s that contain icons in `Semantics(button: true, label: '...')` to ensure they are accessible.
