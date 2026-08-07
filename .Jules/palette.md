## 2024-08-07 - Add Semantics to Neo-Brutalist Icon Buttons
**Learning:** The Flutter frontend utilizes a "neo-brutalist" design pattern that frequently uses `GestureDetector` wrapped around `Icon` widgets instead of standard `IconButton`s. These custom buttons lack inherent accessibility and must be explicitly wrapped in `Semantics(button: true, label: '...')` to support screen readers.
**Action:** When working with custom gesture-based buttons in this codebase, always wrap them in `Semantics` to ensure they are accessible.
