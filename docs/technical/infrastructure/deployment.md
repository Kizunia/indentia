# Deployment (placeholder)

Not defined yet. The planned direction:

1. Add a `backend/Dockerfile` (or use `mvnw spring-boot:build-image`).
2. Add `backend` and `frontend` services to `compose.yaml`, with the backend depending on `mysql: service_healthy`.
3. Inside compose, set `DB_URL=jdbc:mysql://mysql:3306/indentia`.
4. Production: provide secrets through the environment or a secret store, set `APP_SEED_ENABLED=false`, and serve over HTTPS only.
