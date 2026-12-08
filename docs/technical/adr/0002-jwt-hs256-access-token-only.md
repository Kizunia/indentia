# 0002. JWT (HS256), access token only
- Status: Accepted
- Date: 2026-12-08

## Context
A separate frontend (Next.js) will call the API. HTTP Basic would send the password with every request. The SRS has no auth at all, but the demo needs users and roles.

## Decision
- Log in with email and password to get an HS256-signed JWT. It expires after 60 minutes (configurable). There is no refresh token.
- Use Spring Security's OAuth2 Resource Server (Nimbus) for encoding and decoding, not a third-party JWT library.
- The API is stateless and CSRF protection is disabled.

## Consequences
- Simple setup, and one secret in `.env`.
- Users log in again after expiry. Tokens cannot be revoked before they expire.
- Refresh tokens, or RS256 for multiple services, can be added later without changing controllers.
