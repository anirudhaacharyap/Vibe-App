## 2025-02-12 - Semantic Wrapping for Neo-Brutalist Icon Buttons
**Learning:** The Flutter frontend uses a neo-brutalist design pattern where custom `GestureDetector` wrappers around `Icon` widgets are used instead of standard `IconButton`s. These custom buttons lack inherent accessibility and must be explicitly wrapped in `Semantics(button: true, label: '...')` to support screen readers.
**Action:** Always wrap custom `GestureDetector` based icon buttons with `Semantics(button: true, label: '...')` to ensure screen reader compatibility when building or modifying custom UI components.
