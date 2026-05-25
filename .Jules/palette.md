## 2024-05-18 - Add Semantics to icon-only GestureDetectors
**Learning:** Custom icon-only interactive widgets (such as those using `GestureDetector`) are not automatically announced to screen readers in Flutter.
**Action:** Always wrap custom icon-only interactive widgets with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible.
