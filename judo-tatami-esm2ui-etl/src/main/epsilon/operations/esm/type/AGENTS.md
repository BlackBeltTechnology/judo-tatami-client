# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/esm/type`

ESM type helpers. Only the `Primitive` fully-qualified name is defined here.

| File | Purpose |
| --- | --- |
| `_importType.eol` | Import file for the type group. Its only statement imports `primitive.eol`, which defines `fqName` for `Primitive`. |
| `primitive.eol` | Cached `Primitive.fqName`. Prefixes the enclosing `NamespaceElement` fqName when the container is one, otherwise returns the bare name. |
