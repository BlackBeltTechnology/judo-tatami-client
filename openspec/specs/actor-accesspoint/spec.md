# Actor & Access Point Transformation

## Overview

Transforms ESM `ActorType` and `Access` elements into UI `Application`, authentication, navigation, and access pages. This is the top-level transformation that creates the root UI structure.

## ActorType Transformation

**ETL:** `modules/accesspoint/actorType.etl`
**Guard:** `s == actorType` (only the current actor being transformed)

### Rules

| Rule | Output | Purpose |
|------|--------|---------|
| `Application` | `UI!Application` | Root UI application with theme, layout, columns |
| `Theme` | `UI!Theme` | Extracts theme colors from ActorType |
| `Actor` | `UI!ClassType` | ClassType representing the actor (isIsActor=true) |
| `Authentication` | `UI!Authentication` | Authentication realm if principal exists |
| `EmptyDashboardPageDefinition` | `UI!PageDefinition` | Default empty dashboard page |
| `EmptyDashboardPageContainer` | `UI!PageContainer` | Default dashboard container |

### Application Properties

- `name` -- from ActorType name
- `defaultLanguage` -- from ActorType default language
- `logo`, `icon`, `title`, `backgroundImage` -- from ActorType metadata
- `menuLayout` -- from ActorType menuOrientation (HORIZONTAL/VERTICAL)
- `applicationColumns` -- grid columns (default 12, configurable)
- `guestAccess` -- if actor has no principal
- `annotations` -- propagated from ESM

## Access Transformation

**ETL:** `modules/accesspoint/access.etl`
**Guard:** parent is actorType, not query

### Rule: `Access`

- Maps `ESM!Access` to `UI!RelationType` on the Actor `ClassType`
- Sets behaviors based on access capabilities:
  - LIST, CREATE, UPDATE, DELETE, REFRESH
  - VALIDATE_CREATE, VALIDATE_UPDATE
  - GET_TEMPLATE, EXPORT
  - SET, UNSET, ADD, REMOVE (for relations)

## Access Page Transformations

### Access Table (`accessTable.etl`)

Creates table pages for collection accesses:
- `AccessTablePageDefinition` -- main table page
- Filter, refresh, row operations, bulk operations actions
- 12+ rules for various action types

### Access View (`accessView.etl`)

Creates view pages for single-instance accesses.

### Access Form (`accessForm.etl`)

Creates form pages for access entries (create/edit).

## Claims

**ETL:** `modules/accesspoint/claim.etl`

Maps `ESM!Claim` (security claims) to UI representation.

## Data Type Operations

**ETL:** `modules/accesspoint/dataTypeOperation.etl`

Creates static operations on access points callable from the menu.

## Key Files

| File | Purpose |
|------|---------|
| `modules/accesspoint/actorType.etl` | ActorType to Application |
| `modules/accesspoint/access.etl` | Access to RelationType |
| `modules/accesspoint/accessTable.etl` | Collection access pages |
| `modules/accesspoint/accessView.etl` | Singular access pages |
| `modules/accesspoint/accessForm.etl` | Create/edit access pages |
| `modules/accesspoint/claim.etl` | Security claims |
| `modules/accesspoint/navigation.etl` | Menu structure |
| `modules/accesspoint/dataTypeOperation.etl` | Static operations |
| `operations/esm/accesspoint/actorType.eol` | Actor helper operations |
| `operations/esm/accesspoint/access.eol` | Access helper operations |

## Tests

- `Esm2UiApplicationTest` -- tests Application properties (language, extras, model name)
- `Esm2UiAuthenticationTest` -- tests authentication with/without principal
- `EsmAccesspoint2UiApplicationTest` -- tests access point as principal
