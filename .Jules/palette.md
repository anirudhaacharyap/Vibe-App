## 2026-05-26 - Semantics wrappers for icon-only custom widgets
**Learning:** In the Flutter application, custom icon-only interactive widgets (such as those using GestureDetector) require manual wrapping with Semantics(button: true, label: '...') to ensure they are properly announced and accessible to screen readers.
**Action:** Always verify if custom interactive icon widgets are wrapped in Semantics.
