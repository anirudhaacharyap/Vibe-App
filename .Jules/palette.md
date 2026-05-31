## 2026-05-31 - Add Semantics to Icon-only Buttons
**Learning:** In Flutter, custom icon-only interactive widgets (like those using GestureDetector) are not automatically announced as buttons by screen readers.
**Action:** Always wrap custom icon-only buttons in a Semantics widget with button: true and a descriptive label.
