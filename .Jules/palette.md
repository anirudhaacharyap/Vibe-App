## 2024-05-18 - Accessibility for Icon-only Buttons
**Learning:** Flutter's GestureDetector on icon-only containers does not provide accessibility labels by default, making them invisible or unclear to screen readers.
**Action:** Always wrap interactive icon-only widgets with Semantics(button: true, label: '...') to ensure proper screen reader support.
