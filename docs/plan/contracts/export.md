# Excel export

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


One sheet `Indents`, one row per line, the header row bold and frozen with an autofilter, sorted `indent_date DESC, id DESC`, then by line number. The 20 columns, in order: Indent Number, Indent Type, Date (date), Time (time), Department (header), Created By (display name), Remark, Status (name), Line No. (number), Item Code, Item Name, Specification, Drawing Number, Department (line), Purpose, Current Stock (number `#,##0.000`, empty when unknown), Stock Checked At (date-time, `reference/schema-mapping.md`), Required Quantity (number `#,##0.000`), Unit, Required Date (date). Text cells starting with `=`, `+`, `-`, `@`, a tab or a CR get a leading `'`. Load indents in batches of 500 ids. Write to a temp file with `SXSSFWorkbook`, then stream it; if anything fails **before** streaming, return `EXPORT_FAILED`, so no partial file is offered. File name time is in the business zone. Scope and filters are the same as the list; a selection that resolves to no visible indent → `NOT_FOUND`.

