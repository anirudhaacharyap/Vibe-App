
## 2024-05-19 - Added ARIA Semantics to Feed Screen Actions
**Learning:** Flutter `GestureDetector` widgets surrounding icon-only buttons do not have inherent semantics. This means they are invisible or unhelpful to screen readers.
**Action:** Always wrap custom interactive widgets, especially icon-only ones, with `Semantics(button: true, label: '...')` to ensure accessibility without changing visual representation.
