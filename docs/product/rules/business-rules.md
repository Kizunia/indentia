# Business rules

IDs follow the SRS; gaps in the numbering are rules that were removed in v2.0.

| ID | Rule | Status |
|---|---|---|
| BR-01 | An Indent is not saved without at least one item | Implemented (prototype) |
| BR-02 | The Indent Number is system-generated and read-only | Format provisional |
| BR-03 | The Item Code is system-generated | Format provisional |
| BR-04 | Creating an Indent does not reduce stock | Implemented (prototype) |
| BR-05 | Save as Draft and Submit are separate actions | Implemented (prototype) |
| BR-06 | Indent-level fields cannot be edited after creation | UI only |
| BR-07 | Save, Submit, Update and Delete need confirmation | Implemented (prototype) |
| BR-09 | Duplicate items in one Indent are **blocked** by default (`app.indent.allow-duplicate-items=false`) | Prototype behaviour; configurable |
| BR-10 | Items can be removed before save | Prototype behaviour |
| BR-11 | Purpose, Quantity, Required Date, Unit **and Department** can be edited in Draft | Prototype behaviour |
| BR-12 | No field edits after submission (nothing is editable once Submitted) | Prototype behaviour |
| BR-13 | Item search is exact-match first, then partial, case-insensitive | Prototype behaviour |
| BR-14 | A stock warning is shown when quantity exceeds current stock; it never blocks saving | Prototype behaviour |
| BR-15 | An Indent always keeps at least one item | Implemented (prototype) |
| BR-16 | Access is decided by role and scope (own / department / all); out-of-scope Indents are reported as not found | Phase 1 (`AccessPolicy`) |

"Prototype" means the Next.js build the SRS describes. The Spring backend must **enforce these rules on the server**; the prototype did not (see [audit](../../audits/2026-12-08-initial-backend-audit.md)).
