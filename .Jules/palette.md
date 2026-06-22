## 2024-10-18 - Adding Semantics to Interactive Icons in Flutter
**Learning:** Flutter's GestureDetector doesn't automatically convey semantics like button functionality or labels to screen readers, especially when wrapping icon-only widgets. This leads to a poor accessibility experience.
**Action:** When building interactive icon-only components using GestureDetector, explicitly wrap them in a `Semantics` widget with `button: true` and a descriptive `label` so assistive technologies can properly announce them.
