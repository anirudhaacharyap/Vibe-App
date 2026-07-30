## 2024-07-30 - Add Semantics to Neo-Brutalist Buttons
**Learning:** Flutter's neo-brutalist custom buttons built with `GestureDetector` wrapped around `Icon` lack inherent accessibility compared to `IconButton`.
**Action:** Always wrap these custom interactive elements with `Semantics(button: true, label: '...')` to ensure screen readers can navigate and interpret them.
