## 2024-05-18 - [Add Screen Reader Labels to Icon-only Buttons]
**Learning:** Flutter `GestureDetector`s used for custom icon buttons require manual `Semantics(button: true, label: "...")` annotation to be properly announced by screen readers, unlike standard Material buttons like `IconButton`.
**Action:** Always wrap custom icon-only interactive widgets (like neo-brutalist buttons) with explicit `Semantics` to ensure basic accessibility.
