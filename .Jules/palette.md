## 2026-07-24 - Adding Semantics to icon-only buttons in FeedScreen
**Learning:** Found that custom neo-brutalist icon buttons using GestureDetector around Icons in the Flutter app often lack semantic labels for screen readers.
**Action:** Always wrap `GestureDetector` that act as icon-only buttons with `Semantics(button: true, label: '...')` to ensure accessibility is maintained for non-visual interactions.
