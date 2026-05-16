## 2024-05-16 - Require manual Semantics wrapping for custom icon-only interactive widgets in Flutter
**Learning:** Custom icon-only interactive widgets built with `GestureDetector` or `InkWell` in Flutter are not automatically accessible to screen readers, unlike built-in widgets like `IconButton`.
**Action:** When implementing icon-only buttons using custom gesture handlers (e.g. `GestureDetector`), always wrap them in a `Semantics` widget with `button: true` and a descriptive `label` to ensure they are announced properly.
