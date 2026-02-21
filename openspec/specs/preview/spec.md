# Preview Transformation

## Overview

Lightweight single-element preview transformation for IDE integration. Transforms a single ESM VisualElement into a minimal UI model without full application context.

## Architecture

**ETL Entry Point:** `transformations/preview/esmToUiPreview.etl`
**Java Class:** `Esm2UiPreview`

### Differences from Full Transformation

| Aspect | Full Transform | Preview |
|--------|---------------|---------|
| Scope | All ActorTypes, all elements | Single VisualElement |
| Application | From ActorType | Blank placeholder |
| Post-processing | Full sort, validation | None |
| Output | Complete UI model | Single PageDefinition |

## Preview ETL

### `esmToUiPreview.etl`

- `createBlankApplicationForPreview()` -- creates minimal UI Application
- `pre {}` block: validates preview element, creates blank application
- No `post {}` processing

### `pageDefinitionForPreview.etl`

- Creates preview PageDefinition from the target VisualElement
- Minimal action set

## Java API

### `Esm2UiPreview` Class

**Methods:**
- `executeEsm2UiTransformation(EsmModel, VisualElement, applicationType, applicationColumns, UiModel)` -- 5 overloads
- `exportPageDefinitionToJson(PageDefinition)` -- serializes to JSON using Jackson
- `getXMIID(EObject)` -- extracts XMI IDs from resources

### JSON Export

Uses Jackson with custom EMFModule:
- Reference serializer for DataElement types
- Reference serializer for ActionDefinition types
- Produces clean JSON for IDE consumption

## Key Files

| File | Purpose |
|------|---------|
| `Esm2UiPreview.java` | Java entry point |
| `transformations/preview/esmToUiPreview.etl` | Preview ETL |
| `transformations/preview/pageDefinitionForPreview.etl` | Page generation |

## Tests

- `Esm2UiPreviewTest.testTransformViewForPreview()` -- view preview
- `Esm2UiPreviewTest.testTransformFormForPreview()` -- form preview
- `Esm2UiPreviewTest.testTransformTableForPreview()` -- table preview
