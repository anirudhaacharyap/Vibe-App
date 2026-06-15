## 2024-06-15 - Semantics Wrapper for Icon Buttons in Flutter
**Learning:** Icon-only interactive widgets (like `GestureDetector` or `Container` wrapping an `Icon`) in Flutter do not provide accessibility labels by default. For screen reader support, they must be wrapped in a `Semantics` widget.
**Action:** Always wrap icon-only gesture detectors with `Semantics(button: true, label: '...')` to ensure they are properly announced to screen readers.
