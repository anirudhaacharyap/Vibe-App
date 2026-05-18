## 2024-05-15 - Interactive Icon Accessibility
**Learning:** Custom icon-only interactive widgets (like `GestureDetector` wrapping an `Icon` or a container with an `Icon`) lack semantics, meaning screen readers won't announce what they do.
**Action:** Always wrap custom icon-only interactive elements in `Semantics(button: true, label: "...")` so they are accessible.
