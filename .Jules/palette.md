## 2024-11-20 - Adding Accessibility to Neo-brutalist Input Field
**Learning:** Custom `GestureDetector`-based icon-only buttons (like the password visibility toggle in `VibeInputField`) lack native semantics and are invisible to screen readers, unlike standard `IconButton`s.
**Action:** Always wrap custom icon-only interactive widgets in a `Semantics` widget, setting `button: true` and providing a descriptive, context-aware `label` (e.g., dynamic labels for toggle states like 'Show password' / 'Hide password').
