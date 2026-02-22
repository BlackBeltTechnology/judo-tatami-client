# Navigation

## Overview

Transforms ESM menu items and actor structure into UI navigation hierarchy (NavigationController, NavigationItems, menu groups).

## Navigation Transformation

**ETL:** `modules/accesspoint/navigation.etl`

### Rules (13+ rules)

| Rule | Output | Purpose |
|------|--------|---------|
| `NavigationController` | `UI!NavigationController` | Root navigation element |
| `AccessMenuNavigationItem` | @abstract | Base for access menu items |
| `AccessMenuNavigationItemTable` | `UI!NavigationItem` | Links to table pages |
| `AccessMenuNavigationItemView` | `UI!NavigationItem` | Links to view pages |
| `MenuItemGroupIcon` | `UI!Icon` | Group icon extraction |
| `MenuItemGroup` | `UI!NavigationItem` | Navigation groups |
| `MenuItemOperation` | `UI!NavigationItem` | Links to operation pages |
| Various selector rules | Various | Menu operation selectors |

## Navigation Structure

```
Application
  └─ navigationController: NavigationController
       └─ items: List<NavigationItem>
            ├─ NavigationItem (table link)
            ├─ NavigationItem (view link)
            ├─ NavigationItem (group)
            │   └─ items: List<NavigationItem>
            └─ NavigationItem (operation)
```

## Menu Layout

From ActorType `menuOrientation`:
- `HORIZONTAL` -- horizontal menu bar
- `VERTICAL` -- vertical sidebar menu

Mapped via `asMenuLayout()` operation.

## Icon Handling

### Post-Processing: `addMissingIcons()`

- Defined in `operations/ui/navigationController.eol`
- Recursive operation ensuring all NavigationItems have consistent icons
- Runs in the `post {}` block of `esmToUi.etl`

## Navigation Sorting

- Navigation items sorted by `__pos` position in `post {}` block
- Position determined by ESM menu item ordering

## Static Operations in Menu

**ETL:** `modules/accesspoint/dataTypeOperation.etl`

- Creates menu items for static operations callable from the navigation
- Added in JNG-6228 (call static operations from menu)

## Key Files

| File | Purpose |
|------|---------|
| `modules/accesspoint/navigation.etl` | Navigation transformation |
| `modules/accesspoint/dataTypeOperation.etl` | Static operation menu items |
| `operations/ui/navigationController.eol` | Icon resolution helpers |

## Tests

- `Northwind2UiApplicationTest` -- full navigation structure
- `SimpleOrder2UiApplicationTest` -- navigation with operations
- `Esm2UiApplicationTest` -- menu layout
