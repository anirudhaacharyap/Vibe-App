## 2024-07-29 - Neo-brutalist buttons accessibility
**Learning:** The Flutter app's neo-brutalist design pattern often uses `GestureDetector` wrapped around `Icon` widgets instead of standard `IconButton`s. These custom buttons lack inherent accessibility.
**Action:** Explicitly wrap these `GestureDetector` icon buttons in `Semantics(button: true, label: 'Button Action')` to support screen readers.
