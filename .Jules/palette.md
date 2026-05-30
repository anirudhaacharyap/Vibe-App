## 2025-02-12 - Wrap Custom Icon Buttons in Semantics
**Learning:** In Flutter, custom icon-only interactive widgets (like those using `GestureDetector`) are not automatically announced to screen readers. They require manual wrapping with `Semantics(button: true, label: '...')` to ensure accessibility.
**Action:** When creating or modifying custom icon-only buttons in Flutter, always verify screen reader accessibility and explicitly add a `Semantics` widget if the base widget doesn't inherently support it.
