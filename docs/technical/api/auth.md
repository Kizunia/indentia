# Auth API

## `POST /api/auth/login`
Public.

**Request:**
```json
{ "email": "admin@ex.com", "password": "Admin@1234" }
```

**200 response:**
```json
{ "accessToken": "eyJ...", "tokenType": "Bearer", "expiresAt": "2026-12-08T07:45:41Z" }
```

**Errors:**
- 400: invalid email or blank password
- 401: wrong credentials or disabled account

## `GET /api/auth/me`
Needs a Bearer token.

**200 response:**
```json
{ "id": 1, "email": "admin@ex.com", "fullName": "Demo Admin", "role": "ADMIN" }
```

**Errors:** 401 when the token is missing or invalid.

## Try it
```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@ex.com","password":"Admin@1234"}' | jq -r .accessToken)
curl -s localhost:8080/api/auth/me -H "Authorization: Bearer $TOKEN"
```
