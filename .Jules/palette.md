## 2023-10-27 - Added Semantics to Icon-only Action Buttons
**Learning:** In the Flutter frontend, the "neo-brutalist" design pattern frequently uses `GestureDetector` wrapped around `Icon` widgets instead of standard `IconButton`s. These custom buttons lack inherent accessibility and must be explicitly wrapped in `Semantics(button: true, label: '...')` to support screen readers.
**Action:** Always wrap custom `GestureDetector` icon buttons with `Semantics` widgets to ensure they are accessible.
