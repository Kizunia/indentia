# Item management

> **Status:** specified in SRS v2.0, not yet implemented in the Spring backend.

## Capabilities
- Add items to an Indent; duplicates are blocked by default (FR-04, FR-05)
- Search the Item Master by name or code: exact match first, then partial; limit `app.indent.item-search-limit` (FR-23)
- Picking a suggestion auto-fills code, specification, drawing number and unit (FR-24)
- No inline item creation: only master items can be added
- Remove an item before the Indent is saved (FR-25)

Related: [master data](../domain/master-data.md), [validation rules](../rules/validation-rules.md).
