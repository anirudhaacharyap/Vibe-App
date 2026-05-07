## 2026-05-07 - Semantics for icon-only GestureDetectors
**Learning:** Custom interactive widgets (like icon-only GestureDetector) don't automatically announce their purpose to screen readers in Flutter.
**Action:** Always wrap custom icon-only interactive widgets with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible to screen readers.
