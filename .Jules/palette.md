## 2026-06-02 - Add Semantics to icon-only buttons
**Learning:** In Flutter, custom icon-only interactive widgets like `GestureDetector` require manual wrapping with `Semantics(button: true, label: '...')` to be accessible to screen readers.
**Action:** Always verify icon-only buttons are wrapped with `Semantics` during code reviews and new implementations.
