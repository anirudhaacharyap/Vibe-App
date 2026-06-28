## 2024-05-18 - Flutter Icon-Only Buttons Accessibility
**Learning:** Custom interactive widgets like GestureDetector used for icon-only buttons are invisible to screen readers without explicit semantic wrappers.
**Action:** Always wrap custom icon-only interactive widgets (like GestureDetector) with Semantics(button: true, label: 'Action Name') to ensure proper accessibility and announcement to screen readers.
