# 0013. Excel export with Apache POI
- Status: Accepted
- Date: 2026-12-09

## Context
The prototype streams a 20-column workbook with ExcelJS; the backend is Java.

## Decision
Apache POI `SXSSFWorkbook`, same sheet, columns, formats and formula-injection guard ([export](../../plan/contracts/export.md)). Built in a temp file, failures before streaming return EXPORT_FAILED.

## Consequences
No partial file is ever offered.
