# Phase 2: Domain services (implemented)

Plan: [phase-2-domain-services.md](../plan/phases/phase-2-domain-services.md). Every rule of the [domain rules contract](../plan/contracts/domain-rules.md) lives in a service and is proven by an integration test. The only controller is `GET /api/me`; the REST API is Phase 3.

| Plan task | Result | Details |
|---|---|---|
| 1 Entity adjustments | Done | [persistence](phase-2-persistence.md) |
| 2 Repositories | Done | [persistence](phase-2-persistence.md) |
| 3 NumberingService | Done | [persistence](phase-2-persistence.md) |
| 4 StockProvider | Done | [persistence](phase-2-persistence.md) |
| 5 IndentCommandService | Done | [services](phase-2-services.md) |
| 6 IndentQueryService | Done | [services](phase-2-services.md) |
| 7 ItemService.search, MetaService | Done | [services](phase-2-services.md) |
| 8 IndentMapper | Done | [services](phase-2-services.md) |
| 9 `GET /api/me` | Done | [services](phase-2-services.md) |
| 10 Tests | Done | [verification](phase-2-verification.md) |
| 11 Docs | Done | `indent-domain.md`, ADR 0016, traceability, strategy |
