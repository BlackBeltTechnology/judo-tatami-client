## ADDED Requirements

### Requirement: Navigation items follow ESM menu order
Zeta esm2ui SHALL order `NavigationController.items` and every `NavigationItem.items` by the 0-based index of the
source ESM menu item in its containing `menuItems` list (the group's list for grouped items, the actor's list
otherwise), with a stable sort, equal to the ETL order.

#### Scenario: Menu groups and items
- **WHEN** an actor has ungrouped menu items and a menu group with nested items in a given order
- **THEN** the navigation controller items and the group's items appear in that order, equal to the ETL output
