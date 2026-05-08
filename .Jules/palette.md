## 2024-05-08 - Adding Accessibility to Icon-Only Widgets
**Learning:** In Flutter, custom interactive widgets like `GestureDetector` acting as icon-only buttons need manual `Semantics(button: true, label: '...')` wrapping. Otherwise, screen readers will not announce them appropriately.
**Action:** Always verify if a custom `GestureDetector` acts as a button and wrap it with `Semantics` if it only contains an icon.
