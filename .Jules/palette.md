## 2026-05-24 - Semantics for GestureDetector icons
**Learning:** In the Flutter application, custom icon-only interactive widgets (such as those using GestureDetector) require manual wrapping with Semantics(button: true, label: '...') to ensure they are properly announced and accessible to screen readers.
**Action:** Always wrap custom gesture detectors that act as icon buttons with Semantics labels.
