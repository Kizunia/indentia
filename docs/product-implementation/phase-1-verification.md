# Phase 1: verification, deviations, how to run

## Verified
- `./mvnw -Pquality verify`: **409 tests, 0 failures**, ArchUnit and Spotless clean.
- `AccessPolicyTest` covers the full matrix (304 cases); `IndentScopeSpecsIntegrationTest` covers scope queries against PostgreSQL.
- Real dev start (Docker Compose PostgreSQL): seeded twice with no duplicates (5 departments, 4 types, 28 items, 28 stock, 6 users, 18 Indents, 34 lines). Login returned 200 for all six users with the expected claims. Dev session works, and is 404 under `prod`. Error shape and `X-Request-Id` checked over real HTTP.

## Deviations and limitations
- The plan names one `SampleDataSeeder`; three ordered seeders were used (the plan allowed ordering). See [ADR 0015](../technical/adr/0015-ordered-seeders-and-department-directory.md).
- Indent idempotency key is date + time + creator (a superset of the plan's key).
- `Indent.createdAt` uses `@CreationTimestamp`, so sample Indents' `created_at` is the seeding time, not the prototype's. Phase 2 may refine it.
- `BusinessRuleException` / `ResourceNotFoundException` stayed until Phase 2, which removed them.
- The permission matrix is provisional (open decision 11).

## How to run
```bash
cd backend
./mvnw -Pquality verify      # needs JDK 25 and Docker (Testcontainers)
./mvnw spring-boot:run       # dev profile starts PostgreSQL via compose.yaml
```
Cloud-container notes: JDK 25 was installed via apt, `dockerd` was started by hand, and the Docker Hub rate limit blocked the Adminer image, so only `docker compose up -d postgres` was used.
