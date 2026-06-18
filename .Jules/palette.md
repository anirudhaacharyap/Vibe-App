## 2026-06-18 - Add Semantics to icon-only feed buttons
**Learning:** In Flutter, custom interactive icon-only widgets (like `GestureDetector` with an `Icon`) need explicit wrapping with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible to screen readers.
**Action:** Always verify custom icon buttons and wrap them in `Semantics` during UI development.
