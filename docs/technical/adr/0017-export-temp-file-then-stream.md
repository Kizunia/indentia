# 0017. Export: write a temp file first, then stream it
- Status: Accepted
- Date: 2026-12-09

## Context
The export must handle thousands of lines without holding them in memory, and a failure halfway must not hand the user a broken `.xlsx` with a 200 status (an error after the first byte cannot change the status).

## Decision
`ExportService` runs in a read-only transaction, loads indents in batches of 500 ids (clearing the persistence context between batches) and writes them with `SXSSFWorkbook` to a temp file. Only when the file is complete does the controller return `ResponseEntity<StreamingResponseBody>`; `ExportFile#writeTo` copies it to the response and always deletes it. Any failure before that discards the file and returns `EXPORT_FAILED` (500, ProblemDetail). The request is validated first, an explicit selection that resolves to no visible indent is `NOT_FOUND`.

## Consequences
- A client either gets a complete file or a clear error.
- Memory is bounded by the batch size and the SXSSF row window, not by the result size.
- The file is written to the temp directory, so it needs disk space for the largest export.
