## 2026-06-17 - Semantics for Custom Icon-Only Interactive Widgets
**Learning:** Custom icon-only interactive widgets in Flutter, such as those using GestureDetector for styling, are not automatically recognized as buttons by screen readers and lack descriptive text.
**Action:** Always wrap custom icon-only GesturesDetectors with Semantics(button: true, label: '[Action]') to ensure they are properly announced and accessible.
