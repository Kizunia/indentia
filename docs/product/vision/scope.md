# Scope

## In scope (SRS v2.0)
- **Indent management:** create, save as Draft, submit, view, edit the items of a Draft, delete
- **Item management:** search the Item Master, create new Items, several items per Indent
- **Current Stock:** look up stock and record it when an item is entered
- **Listing:** search, filters, pagination, row selection
- **Output:** Excel export and print

## Added beyond SRS v2.0
- **Authentication and roles (demo):** users with email, password and role. See [features/authentication](../features/authentication.md).

## Out of scope (for now)
- The approval workflow itself. Indentia stops at *Submitted*.
- ERP or external database integration
- Purchase orders, goods receipt, suppliers and payments
- Changing stock levels (inventory management)

## Future phases (candidates)
- Approval workflow using the APPROVER role
- Stock and Item Master maintenance using the STORE_KEEPER role
- User administration using the ADMIN role
