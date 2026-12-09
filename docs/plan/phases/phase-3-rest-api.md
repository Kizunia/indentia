# Phase 3: REST API, export and API tests

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


**Goal:** the full contract of `contracts/api.md` is served by Spring, documented in Swagger, and tested at route level.

Tasks:

1. Controllers in `indent/web` (package-private, thin: resolve `CurrentUser`, validate, call one service method, return DTO). `@Tag`/`@Operation`/`@ApiResponse` per `technical/api/openapi.md`. Query parameters are bound to a record and validated; `version` on DELETE is a query parameter.
2. **Export:** add `org.apache.poi:poi-ooxml` to the pom (current stable 5.x); `indent/export/IndentWorkbookWriter` + `ExportService` `contracts/export.md`; controller returns `ResponseEntity<StreamingResponseBody>` or `FileSystemResource` with the filename header; the temp file is always deleted.
3. **SecurityConfig:** `/api/**` authenticated except login, docs, health and (dev/test) `/api/dev/session`. Remove `/api/demo/*` rules once `demo/` is deleted. Keep CORS config (the BFF makes it unnecessary for the app, but it is harmless).
4. Delete `demo/` and `docs/technical/api/demo.md`; move `AuthFlowIntegrationTest.roleGating` to real endpoints (for example Purchase → `POST /api/indents` → 403; Admin → 201).
5. API docs: one file per area in `docs/technical/api/` (`indents.md`, `items-and-stock.md`, `meta-and-session.md`, `export.md`), each with request and response examples.
6. **Route-level tests** (MockMvc + Testcontainers): for **every** endpoint, at least: 200/201/204 success; 401 without a token; 403 for a role without the action; 404 for a missing or out-of-scope indent; 400 for an invalid body and for an unknown field (e.g. sending `status` or `createdBy`); 409 for NOT_EDITABLE, VERSION_CONFLICT and DUPLICATE_ITEM where they apply. Assert the ProblemDetail shape (`code`, `detail` = the catalogue message, `requestId` present, no exception text). Export: read the file back with POI (20 headers in order, frozen row, autofilter, numeric and date cell types, one row per line, scope applied, the formula guard, the filename pattern); one large test (e.g. 5,000 lines) proves it completes without loading everything into memory.
7. `ApiDocsIntegrationTest` still passes, and new endpoints appear in `/v3/api-docs`.

**Exit gate:** backend checks green; a curl or Swagger walkthrough of the whole flow works for at least the Admin, Employee and Purchase users; docs updated.

