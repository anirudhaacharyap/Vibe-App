## 2024-06-24 - Accessibility for Custom Flutter Buttons
**Learning:** In Flutter, custom components using `GestureDetector` instead of Material elements like `InkWell` or `ElevatedButton` are entirely invisible to screen readers without manual `Semantics` wrappers.
**Action:** Always verify custom hit targets (like those in Neo-brutalist designs) are wrapped in `Semantics(button: true, label: ...)` to ensure keyboard navigation and screen reader functionality.
