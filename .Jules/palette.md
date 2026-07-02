## 2024-07-02 - Icon-only GestureDetector Accessibility
**Learning:** Custom icon-only interactive widgets using `GestureDetector` instead of `IconButton` are entirely invisible to screen readers by default.
**Action:** Always wrap these custom interactive icons with `Semantics(button: true, label: '...')` to ensure they are properly announced and functional for assistive technologies.
