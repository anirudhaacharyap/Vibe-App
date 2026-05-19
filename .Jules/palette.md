## 2024-05-19 - Password Visibility Toggle Accessibility in Flutter
**Learning:** In Flutter, icon-only buttons using `GestureDetector` (like the password visibility toggle in `vibe_input_field.dart`) require explicit wrapping with a `Semantics` widget to be accessible to screen readers. The `label` must dynamically update based on the state (e.g., 'Show password' vs 'Hide password'), and `button: true` should be set.
**Action:** Always check custom interactive widgets (like `GestureDetector` or `InkWell` around `Icon`s) for missing `Semantics` wrappers, especially for stateful toggles.
