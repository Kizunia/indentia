# Validation rules

| Where | Rule |
|---|---|
| Indent | Indent Type, Indent Date, Department and Created By are required. At least one item. |
| Indent Item | Item Name, Unit, Department and Required Date are required. Required Quantity > 0. |
| New Item | Item Name and Unit are required. |
| Delete item | The last item of an Indent cannot be deleted. |
| Login | Email must be a valid address. Password is required. |

## Server-side gaps to close (from the SRS, §24.1)
- Validate quantities and dates when items are edited
- Check that the Indent Type, Department and status exist
- Enforce status rules (no edit or delete after submission) in the API, not only in the UI
