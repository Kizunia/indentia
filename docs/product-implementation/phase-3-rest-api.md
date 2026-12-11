# Phase 3: REST API and export

Plan: [phase-3-rest-api](../plan/phases/phase-3-rest-api.md). Contract: [api](../plan/contracts/api.md), [export](../plan/contracts/export.md). Verification: [phase-3-verification](phase-3-verification.md).

## What was built
| Piece | Where |
|---|---|
| Controllers (package-private, thin: resolve `CurrentUser`, call one service method, return a DTO) | `indent.web`: `IndentController` (list, creators, next-number, create, get, remark, lines, submit, delete, export), `ItemController` (`/api/items`, `/api/stock`), `MetaController` (`/api/meta`); `MeController` stays in `indent` |
| Shared OpenAPI error docs | `indent.web.ApiErrors` (400/401/403/404/409 as ProblemDetail) |
| Export | `indent.export`: `ExportService`, `IndentWorkbookWriter`, `ExportFile`; request `indent.dto.ExportRequest` |
| Batch loading for export | `IndentRepository#findAllByIdIn` (entity graph), `IndentRepositoryCustom#findIdsNewestFirst`, `IndentFilterSpecs#numberIn`, `IndentMapper#toDetails` (one names lookup per batch) |
| Security | `SecurityConfig`: `/api/**` authenticated except login, docs, health and dev session; the `/api/demo/*` rules are gone |
| Removed | `demo` package, `docs/technical/api/demo.md` |

## Decisions
- No `@Valid` on request bodies: the services validate through `BeanValidator`, so every caller gets the same field paths (`items.0.requiredQuantity`).
- `version` on DELETE is a query parameter; a missing or blank version (submit, delete, delete line) is `400 VALIDATION_FAILED` (`requireVersion` in `IndentCommandService`).
- `IndentListQuery` is bound as a record (`@ParameterObject @ModelAttribute`); the export reuses it for `mode: "filtered"`, so list and export share scope and filters.
- Export fails before streaming: `ExportService` builds the whole file first, then the controller streams it and deletes it. See [ADR 0017](../technical/adr/0017-export-temp-file-then-stream.md).
- Header names follow the prototype: `Department (header)` and `Department (line)`. Number format is `#,##0.000` (contract; the prototype used four decimals).
- `GET /api/indents/next-number` needs the create permission (it only previews the next number).

## Deviations
- The plan's `roleGating` move: the test is now `indent.web.RoleGatingIntegrationTest` (Purchase `POST /api/indents` gives 403, Admin 201). It lives in the isolated API context because it creates an indent.
- No `403` export test: every role that can view can also export, so no seeded role lacks the action. The `FORBIDDEN` path is covered by `AccessPolicyTest`.
