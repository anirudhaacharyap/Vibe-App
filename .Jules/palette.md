## 2026-05-29 - Semantics Wrappers for Custom Icon Buttons
**Learning:** In Flutter, standard buttons like `IconButton` come with accessibility support, but custom interactive widgets built with `GestureDetector` acting as icon-only buttons do not. These elements remain invisible or unhelpful to screen readers unless explicitly annotated.
**Action:** Always wrap custom icon-only `GestureDetector` widgets with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible to assistive technologies.
