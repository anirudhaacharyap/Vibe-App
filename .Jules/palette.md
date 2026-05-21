## $(date +%Y-%m-%d) - Semantics for custom icon widgets
**Learning:** In Flutter, custom icon-only interactive widgets (such as those using `GestureDetector`) require manual wrapping with `Semantics(button: true, label: '...')` to ensure they are properly announced and accessible to screen readers.
**Action:** Always wrap custom icon-only gesture detectors with Semantics widgets.
