## 2024-05-15 - Semantics for Icon-Only Buttons
**Learning:** Flutter`s `GestureDetector` with an `Icon` inside does not automatically get read by screen readers.
**Action:** Wrap custom icon-only interactive widgets (like those using `GestureDetector`) with `Semantics(button: true, label: "...")` to ensure they are accessible to screen readers.
