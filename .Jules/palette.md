## 2024-05-18 - Wrapping GestureDetectors with Semantics
**Learning:** In Flutter, using `GestureDetector` to build custom icon-only buttons means they inherently lack the accessibility context provided by standard buttons (like `IconButton`).
**Action:** When creating custom icon buttons with `GestureDetector` (or `InkWell`), always wrap them in a `Semantics` widget with `button: true` and a descriptive `label` so screen readers can correctly identify and read them to users.
