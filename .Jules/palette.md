## 2024-06-04 - Wrapping GestureDetectors with Semantics
**Learning:** In the Flutter application, custom icon-only interactive widgets (such as those using `GestureDetector`) require manual wrapping with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible to screen readers.
**Action:** Always check if a tap target has a visible text label. If it doesn't (like an icon button), it must be wrapped in a `Semantics` widget with an appropriate `label`.
