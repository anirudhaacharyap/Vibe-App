## 2024-06-03 - Flutter Icon-Only Buttons Accessibility
**Learning:** Custom interactive widgets like `GestureDetector` wrapped around icons in Flutter are not automatically announced by screen readers as buttons or with descriptive text.
**Action:** Always wrap custom icon-only buttons (like those using `GestureDetector`) with `Semantics(button: true, label: 'Descriptive Action')` to ensure keyboard and screen reader accessibility.
