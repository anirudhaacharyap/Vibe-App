## 2024-08-01 - Add ARIA Labels to Icon-Only Action Buttons
**Learning:** The Flutter neo-brutalist design pattern used heavily relies on bare `GestureDetector` widgets wrapping `Icon`s instead of native `IconButton`s. These custom buttons lack inherent accessibility and screen reader support out of the box.
**Action:** Any custom `GestureDetector` based button must be explicitly wrapped in a `Semantics` widget with `button: true` and an appropriate `label` to maintain accessibility.
