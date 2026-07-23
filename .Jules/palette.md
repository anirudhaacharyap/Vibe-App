## 2025-01-20 - Flutter IconButton Alternatives
**Learning:** In Flutter, developers often use `GestureDetector` wrapped around `Container` with an `Icon` child instead of the standard `IconButton` to achieve custom styling (like neo-brutalism). These custom buttons do not inherently provide accessibility features like semantic labels for screen readers.
**Action:** Always wrap such custom interactive elements with a `Semantics` widget, setting `button: true` and providing an appropriate `label`.
