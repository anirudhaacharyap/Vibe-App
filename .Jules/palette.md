## 2024-08-03 - Flutter Neo-brutalist buttons accessibility
**Learning:** The Flutter frontend utilizes a "neo-brutalist" design pattern that frequently uses `GestureDetector` wrapped around custom containers instead of standard `IconButton`s. These custom buttons lack inherent accessibility and must be explicitly wrapped in `Semantics(button: true, label: '...')` to support screen readers.
**Action:** When adding or updating `GestureDetector`-based buttons, always wrap them in `Semantics` to ensure screen reader compatibility.
