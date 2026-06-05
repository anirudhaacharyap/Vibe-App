## 2026-06-05 - Semantics for Custom Interactive Widgets
**Learning:** In Flutter applications, custom icon-only interactive widgets (such as those using GestureDetector) require manual wrapping with Semantics(button: true, label: '...') to ensure they are properly announced and accessible to screen readers.
**Action:** Always wrap custom interactive widgets without text in a Semantics widget with an appropriate label and button role.
