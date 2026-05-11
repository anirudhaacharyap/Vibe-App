## 2024-05-18 - Wrapping Icon-Only Interactive Widgets in Semantics
**Learning:** In Flutter, custom icon-only interactive widgets (like those using `GestureDetector`) are not automatically announced as interactive buttons by screen readers. They require explicit wrapping with `Semantics(button: true, label: '...')` to ensure they are accessible.
**Action:** When implementing icon-only buttons using `GestureDetector` instead of standard Flutter buttons (like `IconButton`), always wrap them in `Semantics` to provide appropriate accessible labels and declare their role as a button.
