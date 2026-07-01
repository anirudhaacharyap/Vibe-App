## 2024-05-20 - Icon-Only Button Semantics
**Learning:** Custom interactive widgets (like GestureDetector) lacking text content are invisible to screen readers without explicit semantics.
**Action:** Always wrap icon-only interactive widgets in Semantics(button: true, label: '...') to ensure accessibility.
