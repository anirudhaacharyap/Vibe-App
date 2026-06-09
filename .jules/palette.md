## 2024-06-09 - Added Semantics Labels to Feed Action Buttons
**Learning:** In Flutter, icon-only interactive widgets (like `GestureDetector` containing only an `Icon`) lack inherent accessibility semantics. Screen readers will not announce their purpose automatically.
**Action:** Always wrap custom icon-only interactive elements in a `Semantics` widget (with `button: true` and a clear `label`) to ensure they are accessible.
