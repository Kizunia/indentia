# Deployment (placeholder)

Not defined yet. The planned direction:

1. Add a `backend/Dockerfile` (or use `mvnw spring-boot:build-image`).
2. Add `backend` and `frontend` services to `compose.yaml`, with the backend depending on `postgres: service_healthy`.
3. Inside compose, set `DB_URL=jdbc:postgresql://postgres:5432/indentia`.
4. Production: set `SPRING_PROFILES_ACTIVE=prod` and provide `DB_*` and `JWT_SECRET` through the environment or a secret store. Serve over HTTPS only. See [profiles](../configuration/profiles.md).
