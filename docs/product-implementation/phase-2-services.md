# Phase 2: services

Package `com.indentia.backend.indent.service` unless stated. DTO records are in `indent.dto`. Services return DTOs, never entities.

| Class | Job |
|---|---|
| `IndentCommandService` | `create`, `updateRemark`, `addLine`, `updateLine`, `deleteLine`, `submit`, `delete`. Write order: view scope → authorize → lock → `NOT_EDITABLE` → `VERSION_CONFLICT` → change → touch. |
| `IndentLock` | Takes the row lock by re-reading it `FOR UPDATE` and checks status then version ([ADR 0016](../technical/adr/0016-write-lock-rereads-the-row.md)). |
| `IndentLineFactory`, `MasterLookup` | Build a line from the item master and stock; resolve active masters and units with the prototype's field messages. |
| `IndentQueryService` | `get`, `list` (exact-first paging), `creators`, `expectedNumber`, `listSpecification` (for the export). |
| `IndentMapper` | Entity to DTO: 3-decimal strings, line numbers by position, `submittedAt` and `version`, permission flags, creator names in one batched query. |
| `ItemService` | `search` (starts-with before contains, `field` name/code, limit from config) and `stock` (1 to 200 ids). |
| `MetaService`, `MeService` | Active masters, units, statuses, settings; the `GET /api/me` answer. |
| `common.validation.BeanValidator` | Runs Bean Validation on request records inside the service, so a rule holds for every caller; errors use `items.0.field` paths. |
| `indent.MeController` | `GET /api/me`: `{user:{id,name,roles,departmentId}, actions:[…]}`. |

Request validation is declared once, as annotations on the request records (`CreateIndentRequest`, `CreateLineRequest`, `UpdateRemarkRequest`, `AddLineRequest`, `UpdateLineRequest`, `IndentListQuery`); Phase 3 controllers add `@Valid`.
Business rules that need data (masters exist and are active, units, dates, duplicates) are in the services.

`BusinessRuleException` and `ResourceNotFoundException` are removed; every failure is an `AppException` with an `ErrorCode` (`UserService`, `ItemService` included).
