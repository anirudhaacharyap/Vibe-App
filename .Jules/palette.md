## 2024-06-11 - Add Semantics to icon-only buttons
**Learning:** Flutter's custom neo-brutalist icon-only buttons (like Pass, Super Like, Like, Notifications in Feed screen) built with `GestureDetector` and `Container` lack built-in accessibility labeling. Screen readers won't be able to announce their purpose.
**Action:** Always wrap custom interactive widgets, especially icon-only ones, with `Semantics(button: true, label: '...')` to ensure proper accessibility support for screen reader users.
