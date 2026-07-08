## 2024-07-08 - Icon-only buttons lack Semantics in Flutter App
**Learning:** Found several icon-only buttons (using `GestureDetector` or raw `Icon`) missing accessibility labels (`Semantics`). Screen readers won't be able to announce their purpose, which breaks accessibility.
**Action:** When working on the Flutter app, wrap icon-only buttons with `Semantics` providing a clear `label`.
