# Validation rules

| Where | Rule |
|---|---|
| Indent | Indent Type, Indent Date, Department and Created By are required. At least one item. |
| Indent Item | Item Name, Unit, Department and Required Date are required. Required Quantity > 0. |
| Item picking | Items are chosen from the Item Master; inline item creation is not supported. Units come from the item master. |
| Delete item | The last item of an Indent cannot be deleted. |
| Request body | Unknown JSON fields are rejected (`This field is not allowed.`). Errors use the [closed code catalogue](../../technical/api/error-handling.md). |
| Login | Email must be a valid address. Password is required. |

## Server-side gaps to close (from the SRS, §24.1)
- Validate quantities and dates when items are edited
- Check that the Indent Type, Department and status exist
- Enforce status rules (no edit or delete after submission) in the API, not only in the UI
