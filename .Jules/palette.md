## 2024-05-24 - Accessibility for Custom Icon Buttons
**Learning:** In Flutter, using `GestureDetector` around icon-only widgets without explicit labels prevents screen readers from announcing their purpose. This pattern was identified on the chat screen.
**Action:** Always wrap custom interactive widgets like `GestureDetector` with `Semantics(button: true, label: '...')` when they don't contain descriptive text.
