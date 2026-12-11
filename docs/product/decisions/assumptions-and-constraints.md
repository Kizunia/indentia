# Assumptions and constraints

## Assumptions
- Desktop-first internal tool, used by company staff only.
- Sample master and stock data stand in for company data until it is provided.
- Indent date and time are assigned by the server in the business time zone, `Asia/Kolkata` by default (`APP_TIMEZONE`, **PROVISIONAL**). Instants are stored in UTC.

## Constraints
- Backend: Spring Boot and PostgreSQL 17 (replacing the prototype's JSON files and its MySQL).
- No integration with an external system in the current phase.
- The domain schema is designed by the team in parallel. The auth work only owns the `users` table.
