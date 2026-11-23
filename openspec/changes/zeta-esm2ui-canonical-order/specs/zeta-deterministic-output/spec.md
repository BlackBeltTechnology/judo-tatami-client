## ADDED Requirements

### Requirement: Byte-identical output across runs
Zeta esm2ui SHALL NOT let hash-ordered iteration or JVM-run dependent discovery order reach the UI model: producers
of exposed classes, operations and relations SHALL return insertion-ordered collections, root-level collections
filled from them SHALL be insertion-ordered, and `Application.dataTypes` SHALL be sorted by name, class and
rule-based id. Two transformations of the same ESM model in separate JVMs SHALL produce byte-identical `-ui.model`
XMI.

#### Scenario: Two forked JVM runs
- **WHEN** the same serialized ESM model is transformed by Zeta esm2ui in two separate JVM processes
- **THEN** the two saved UI model XMI documents are byte-identical

#### Scenario: Referrer operation form buttons
- **WHEN** a form's transfer object is the input of several operations with operation forms
- **THEN** the call buttons of the form's button group are in the same order in every run
