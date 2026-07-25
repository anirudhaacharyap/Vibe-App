## 2024-11-20 - Neo-brutalist custom icon buttons lack semantic support
**Learning:** The frontend uses `GestureDetector` wrapped around `Icon` widgets for buttons like Pass, Like, and Super Like in `FeedScreen` due to neo-brutalist styling requirements. These lack inherent accessibility compared to `IconButton`.
**Action:** Always wrap custom `GestureDetector`-based icon buttons in `Semantics(button: true, label: "...")` to make them screen-reader accessible without affecting visual styling.
