## 2024-07-05 - Missing Semantics on Custom Icon Buttons
**Learning:** Custom icon-only interactive widgets (like those using `GestureDetector` instead of `IconButton`) are completely invisible to screen readers unless manually wrapped with `Semantics(button: true, label: '...')`.
**Action:** When auditing Flutter accessibility, always search for `GestureDetector` containing only an `Icon` and wrap them with `Semantics` to provide a readable label.
