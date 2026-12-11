# Export API

## `POST /api/indents/export`
Needs view and export. Returns an `.xlsx` attachment, `indents-YYYYMMDD-HHmm.xlsx` (time in the business zone).

Request, one of:
```json
{ "indentNumbers": [ "IND-20261209-0001", "IND-20261209-0002" ] }
{ "mode": "filtered", "filters": { "status": "SUBMITTED", "createdBy": "amit.patil@ex.com", "dateFrom": "2026-12-01" } }
```
`filters` take the same fields as `GET /api/indents` and the same scope. Mixing `indentNumbers` with `mode:"filtered"`, an empty selection or an unknown field is `400 VALIDATION_FAILED`. An explicit selection that resolves to no visible indent is `404 NOT_FOUND`; a filtered export with no match is an empty workbook (header only). A failure before streaming is `500 EXPORT_FAILED`, so a partial file is never offered.

## Workbook
Sheet `Indents`, one row per line, bold frozen header with an autofilter, sorted `indent_date DESC, id DESC`, then line number. Columns:

| # | Header | Cell |
|---|---|---|
| 1-2 | Indent Number, Indent Type | text |
| 3-4 | Date, Time | date, time |
| 5-8 | Department (header), Created By (name), Remark, Status (name) | text |
| 9 | Line No. | number |
| 10-13 | Item Code, Item Name, Specification, Drawing Number | text |
| 14-15 | Department (line), Purpose | text |
| 16 | Current Stock | number `#,##0.000` (empty when unknown) |
| 17 | Stock Checked At | date-time (submission time for Submitted indents) |
| 18 | Required Quantity | number `#,##0.000` |
| 19-20 | Unit, Required Date | text, date |

Text starting with `=`, `+`, `-`, `@`, a tab or CR gets a leading `'` so a spreadsheet never runs it as a formula.

## How it streams
`ExportService` loads indents in batches of 500 ids (clearing the persistence context between batches), writes them with `SXSSFWorkbook` (100 rows in memory) to a temp file, and the controller streams that file as `StreamingResponseBody`. The temp file is deleted after streaming and on any failure.

## Try it
```bash
curl -s -X POST localhost:8080/api/indents/export -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"mode":"filtered","filters":{}}' -OJ
```
