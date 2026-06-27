
## 2024-06-27 - Added Semantics to Icon-only Buttons
**Learning:** In Flutter, icon-only buttons using `GestureDetector` need to be manually wrapped with `Semantics(button: true, label: '...')` to ensure accessibility and correct screen reader behavior.
**Action:** When creating or identifying icon-only interactive widgets with `GestureDetector` or `InkWell`, always ensure they are wrapped with `Semantics` to provide a label for screen readers.
