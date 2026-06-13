## 2025-05-18 - Accessibility for Custom Icon Buttons
**Learning:** In Flutter applications, using `GestureDetector` or `InkWell` for custom icon-only buttons creates accessibility barriers because screen readers won't announce their function without explicit semantics.
**Action:** Always wrap custom interactive widgets, especially icon-only buttons, with `Semantics(button: true, label: '[Action Name]')` to ensure full accessibility for screen reader users.
