# Where each prototype behaviour lives

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


| Behaviour | File in `indent-edi/client/` |
|---|---|
| Create / edit / submit / delete rules, locking, list with exact-first | `lib/services/indents.ts` |
| Item search, stock lookup | `lib/services/items.ts`, `lib/services/stock-provider.ts` |
| Scope filters | `lib/services/scope.ts` |
| DTO mapping, permission flags | `lib/services/mappers.ts` |
| Export selection and batches | `lib/services/export.ts`, `lib/server/export/indents-xlsx.ts` |
| Matrix, can/authorize, dev users | `lib/server/auth/permission-matrix.ts`, `authorize.ts`, `dev-users.ts` |
| Messages and codes | `lib/shared/messages.ts` |
| Schemas and limits | `lib/shared/schemas/*.ts` |
| Dates and time zones | `lib/shared/datetime.ts`, `lib/shared/format.ts` |
| List page and filters | `app/indents/page.tsx`, `components/indents/FilterBar.tsx`, `DateRangePicker.tsx`, `components/ui/calendar.tsx` |
| List table, expand, select, export, delete | `components/indents/IndentListTable.tsx`, `ItemGrid.tsx`, `components/ui/Pagination.tsx` |
| Create form | `app/indents/new/page.tsx`, `components/indents/NewIndentForm.tsx`, `ItemEntryForm.tsx`, `ItemCombobox.tsx`, `CurrentItemList.tsx`, `draft.ts` |
| Detail page | `app/indents/[indentNumber]/page.tsx`, `components/indents/IndentDetailView.tsx` |
| Dialogs and fields | `components/ui/ConfirmDialog.tsx`, `ErrorDialog.tsx`, `Modal.tsx`, `Field.tsx`, `StatusBadge.tsx` |
| Layout and switcher | `app/layout.tsx`, `components/layout/AppNav.tsx`, `SideNav.tsx`, `DevUserSwitcher.tsx` |
| Styles, print and design tokens | `app/globals.css` |
| Sample data | `prisma/seed.ts`, `seed-lib.ts`, `seed-sample.ts` |
