## 2024-05-24 - Custom icon-only buttons need Semantics
**Learning:** Custom `GestureDetector`-based icon buttons need `Semantics(button: true, label: '...')` to ensure accessibility and screen reader support.
**Action:** Always wrap custom interactive icon widgets in `Semantics` when building UI components.
