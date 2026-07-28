## 2024-07-28 - Custom Icon Buttons Accessibility in Flutter
**Learning:** The Flutter frontend uses a 'neo-brutalist' design pattern with `GestureDetector` wrapping an `Icon` or `Container` for custom buttons, rather than using standard `IconButton`. These custom tap targets inherently lack screen reader accessibility support.
**Action:** Always wrap these custom `GestureDetector` icon buttons in a `Semantics(button: true, label: '...')` widget to ensure screen readers announce them properly.
