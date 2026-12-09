# 0016. The write lock re-reads the row instead of refreshing it
- Status: Accepted
- Date: 2026-12-09

## Context
Every write locks the indent (`SELECT … FOR UPDATE`) and then checks status and version. The indent is first loaded to authorize the action, so its state may be stale by the time the lock is held. `EntityManager.refresh(entity, PESSIMISTIC_WRITE)` was the obvious fix, but Hibernate 7 throws a `NullPointerException` when it refreshes an entity whose associations load through batch fetching (`default_batch_fetch_size`, needed to avoid N+1 queries on list pages).

## Decision
`IndentLock.lockForWrite(loaded, version)` detaches the loaded entity, loads it again with `IndentRepository.findByIdForUpdate`, checks `NOT_EDITABLE` then `VERSION_CONFLICT` on the fresh row, and returns it. Callers continue with the returned entity.

## Consequences
- The checks always see committed state, and the row stays locked until the transaction ends.
- One extra query per write; the first copy is only used for authorization.
- Callers must not use the entity they passed in.
