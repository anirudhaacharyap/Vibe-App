## 2024-05-18 - Screen Reader Accessibility for Custom GestureDetectors
**Learning:** The neo-brutalist design pattern replaces standard IconButtons with GestureDetectors wrapped around Icon widgets. These custom buttons lack inherent accessibility and fail to announce their purpose to screen readers.
**Action:** Explicitly wrap these custom GestureDetectors in `Semantics(button: true, label: '...')` to ensure proper screen reader support.
