# Functional requirements

Status: ✅ done and verified (Phase 5 parity audit) · ➖ not applicable

Evidence per row: [traceability](traceability.md) and the [parity audit](../audits/2026-12-09-prototype-parity.md).

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-01 | Create Indent | High | ✅ |
| FR-02 | Generate Indent Number `IND-YYYYMMDD-####` | High | ✅ |
| FR-03 | Capture Type, Date, Time, Department, Created By, Remark | High | ✅ |
| FR-04 | Add Item | High | ✅ |
| FR-05 | Several items per Indent; duplicates blocked by default, configurable (BR-09, PROVISIONAL) | High | ✅ |
| FR-06 | Generate Item Code `ITM-#####` | High | ➖ new-item mode removed (plan change 02); items come from the master |
| FR-07 | Retrieve Current Stock by Item Code | High | ✅ |
| FR-08 | Refuse to save an Indent with no items | High | ✅ |
| FR-09 | Save Draft | High | ✅ |
| FR-10 | Submit Indent | High | ✅ |
| FR-11 | View Indent list and details | High | ✅ |
| FR-12 | Search by Indent Number (partial, case-insensitive) | High | ✅ |
| FR-13 | Filter by Type, Department, Status, Created By, date range | High | ✅ |
| FR-14 | Open details from a list row | High | ✅ |
| FR-15 | 10 per page by default; the user can choose 20 or 50 | Medium | ✅ |
| FR-16 | Edit item fields of a Draft | Medium | ✅ |
| FR-17 | Delete an item from a Draft (not the last one) | Medium | ✅ |
| FR-18 | Delete Indent | Medium | ✅ |
| FR-19 | Excel export (one / selected / all filtered) | Medium | ✅ |
| FR-20 | Print | Medium | ✅ |
| FR-21 | Confirmation dialogs | High | ✅ |
| FR-22 | Readable error messages | High | ✅ |
| FR-23 | Item search, up to 20 suggestions | High | ✅ |
| FR-24 | Auto-fill Item details | Medium | ✅ |
| FR-25 | Remove an item before save | Medium | ✅ |
| FR-26 | Row selection | Medium | ✅ |
| FR-27 | Clear filters | Low | ✅ |
| FR-28 | Newest first | Low | ✅ |
| FR-29 | Status badge | Low | ✅ |
| FR-30 | Form defaults | Low | ✅ |
| FR-31 | Navigation | Low | ✅ |
| FR-32 | View states | Low | ✅ |
| FR-33 | HTTP API | Medium | ✅ |

## Added after SRS v2.0
| ID | Requirement | Status |
|---|---|---|
| FR-A01 | Sign in with email and password, get a JWT | ✅ |
| FR-A02 | Each user has one role: ADMIN, USER, APPROVER or STORE_KEEPER | ✅ |
| FR-A03 | Get the current user's profile | ✅ |
| FR-A04 | Role-based access to API routes | ✅ (pattern in place) |
| FR-A05 | Health endpoint for operations | ✅ |
| FR-A06 | Interactive API documentation (OpenAPI / Swagger UI) | ✅ |
