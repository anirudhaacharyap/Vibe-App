## 2024-06-14 - Semantics on Icon-Only GestureDetectors in Flutter
**Learning:** Custom interactive widgets (like `GestureDetector` containing only an `Icon`) do not inherently announce themselves as interactive buttons to screen readers.
**Action:** Always wrap custom icon-only interactive widgets (e.g., `GestureDetector` or `InkWell` without text) in a `Semantics(button: true, label: '...')` widget to ensure they are properly announced and accessible.
