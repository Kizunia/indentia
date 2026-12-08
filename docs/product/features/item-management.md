# Item management

> **Status:** specified in SRS v2.0, not yet implemented in the Spring backend.

## Capabilities
- Add items to an Indent; the same Item can be added more than once (FR-04, FR-05)
- Search the Item Master by name or code, up to 20 suggestions (FR-23)
- Picking a suggestion auto-fills code, specification, drawing number and unit (FR-24)
- Typing a name not in the master creates a new Item with a generated code (FR-06)
- Remove an item before the Indent is saved (FR-25)

Related: [master data](../domain/master-data.md), [validation rules](../rules/validation-rules.md).
