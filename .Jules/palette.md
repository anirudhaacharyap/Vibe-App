## 2024-06-25 - Wrap interactive icon buttons in Semantics
**Learning:** Custom interactive icon buttons (using `GestureDetector`) in Flutter need explicit semantic wrapping for screen readers.
**Action:** When adding accessibility to Flutter apps, ensure to wrap `GestureDetector` instances that function as buttons with `Semantics(button: true, label: '...`, child: ...)` to convey meaning to screen readers.
