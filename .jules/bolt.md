## 2023-10-27 - Fix N+1 loop
**Learning:** Extract entity IDs and replace N loops with a single batch query and O(1) Map lookup.
**Action:** Use IN queries combined with maps.
