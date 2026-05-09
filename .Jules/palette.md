## 2024-05-13 - Icon-only buttons with GestureDetector in Flutter
**Learning:** In the Flutter frontend, custom icon-only interactive widgets (like those built using `GestureDetector`) lack default accessibility semantics, meaning screen readers will not announce them properly to users.
**Action:** When creating or modifying custom interactive widgets that contain only an icon (or non-text visual element), manually wrap the widget with `Semantics(button: true, label: 'Descriptive Label')` to ensure proper accessibility.
