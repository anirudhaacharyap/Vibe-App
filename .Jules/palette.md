## 2024-05-18 - Added Semantics to Icon Buttons
**Learning:** Icon-only interactive widgets (like GestureDetector) in the Flutter app lack semantic labels, making them inaccessible to screen readers.
**Action:** Always wrap icon-only buttons with `Semantics(button: true, label: "...")` to ensure accessibility.
