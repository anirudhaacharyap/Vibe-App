## $(date +%Y-%m-%d) - Semantics for Neo-brutalist Custom Buttons
**Learning:** Neo-brutalist `GestureDetector` buttons wrapping `Icon`s lack inherent accessibility and are ignored by screen readers, unlike standard `IconButton`s.
**Action:** Always wrap custom icon-only `GestureDetector` buttons with `Semantics(button: true, label: '[Action]')` to ensure screen reader support.
