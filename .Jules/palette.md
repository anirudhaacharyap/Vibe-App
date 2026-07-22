
## 2024-05-24 - Accessibility for Neo-brutalist custom icon buttons
**Learning:** This app's neo-brutalist design pattern frequently uses raw `GestureDetector` wrapped around `Icon` widgets instead of standard accessible `IconButton`s (e.g., in password inputs, nav bars, action buttons). These custom buttons lack inherent accessibility.
**Action:** When working on this app's UI, always explicitly check interactive `GestureDetector` + `Icon` combinations and wrap them in `Semantics(button: true, label: '...')` to ensure screen reader support.
