# Assumptions and constraints

## Assumptions
- Desktop-first internal tool, used by company staff only.
- Sample master and stock data stand in for company data until it is provided.
- Dates are shown in IST. They are stored in UTC.

## Constraints
- Backend: Spring Boot and MySQL (replacing the prototype's JSON files).
- No integration with an external system in the current phase.
- The domain schema is designed by the team in parallel. The auth work only owns the `users` table.
