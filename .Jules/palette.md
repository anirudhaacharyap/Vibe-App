## 2024-05-18 - Accessibility on Custom Interactive Icons
**Learning:** In Flutter, using `GestureDetector` for icon-only buttons (like password visibility toggles) strips them of vital accessibility context. Without explicit semantics, screen readers have no way of interpreting their function or current state.
**Action:** When implementing custom interactive icons in this project's widgets (especially inputs or navigation), always wrap the `GestureDetector` in a `Semantics` widget, specify `button: true`, and provide an accurate, dynamic `label` that reflects the current state.
