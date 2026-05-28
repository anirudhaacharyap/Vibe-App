## 2026-05-28 - Added Semantics to Password Toggle
**Learning:** Custom icon-only interactive widgets (like GestureDetector) require manual wrapping with Semantics(button: true, label: '...') to ensure they are properly announced and accessible to screen readers.
**Action:** Always wrap custom icon-only Gesturedetectors that act as buttons with Semantics widgets providing proper labels and button roles.
