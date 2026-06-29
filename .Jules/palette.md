## 2024-05-18 - Manual Semantics for Icon Buttons
**Learning:** Custom icon-only interactive widgets (like `GestureDetector`) in Flutter require manual wrapping with `Semantics(button: true, label: '...')` to ensure they are announced and accessible to screen readers, unlike standard button widgets which often handle this natively.
**Action:** Always wrap custom gesture widgets that act as buttons with `Semantics` and provide a descriptive label.
