## 2024-05-18 - Semantics for icon-only custom widgets in Flutter
**Learning:** Custom interactive widgets (like GestureDetector) used for icon-only buttons need to be manually wrapped with Semantics(button: true, label: '...') to ensure they are properly announced and accessible to screen readers, as they lack built-in accessibility features found in standard IconButton widgets.
**Action:** Always wrap custom gesture detectors containing only icons with Semantics when implementing custom UI buttons.
