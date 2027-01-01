# AGENTS.md — `judo-tatami-esm2ui-etl/src/main/epsilon/transformations/ui/modules/namespace`

Epsilon (ETL) rules that map ESM namespace elements (annotations, MIME types) to UI data objects on the `Application` actor type. The rules use `actorType` and `equivalent(...)`, which these files do not declare.

| File | Purpose |
| --- | --- |
| `annotation.etl` | Rule `Annotation` (`ESM!esm::namespace::Annotation` to `UI!ui::data::Annotation`). Copies `name` and adds to `availableAnnotations` of `equivalent("Application")`. Sets the id from `actorType.name` and `s.getId()`. |
| `mimeType.etl` | Rule `MimeType` (`ESM!esm::namespace::MimeType` to `UI!ui::data::MimeType`). Copies `type` and `subType`, adds to `mimeTypes` of `equivalent("Application")`. |
