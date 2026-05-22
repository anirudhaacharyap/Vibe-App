## 2026-05-22 - Manual Semantics for GestureDetector Icon Buttons
**Learning:** Custom icon-only interactive widgets (such as those using `GestureDetector`) require manual wrapping with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible to screen readers.
**Action:** Always verify custom interactive elements have semantic meaning applied when missing built-in accessibility features like those provided by `IconButton`.
