# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/operations/esm/namespace`

Namespace import root and the fully-qualified-name helper for ESM namespace elements.

| File | Purpose |
| --- | --- |
| `_importNamespace.eol` | Import file for the namespace group. Its only statement imports `namespaceElement.eol`, which defines `namespaceElementFqName` for `NamespaceElement`. |
| `namespaceElement.eol` | Cached `namespaceElementFqName` on `NamespaceElement`. Builds the `::`-joined name from enclosing `Package` containers. |
