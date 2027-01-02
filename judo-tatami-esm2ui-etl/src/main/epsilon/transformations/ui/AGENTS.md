# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui`

Entry point of the ESM-to-UI EOL/ETL transformation. It imports the operation files and module files, then runs its `pre` and `post` blocks.

| File | Purpose |
| --- | --- |
| `esmToUi.etl` | ETL transformation `esmToUi`. `pre` builds `__cacheMap`, `__originalMap` and `__pos` (1-based positions of components). `post` adds inherited elements, missing icons, and sorts navigation and container children by `__pos`. It throws "Missing position parameter(s)" when a child has no position. |
