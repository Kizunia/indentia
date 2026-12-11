# Auth API

## `POST /api/auth/login`
Public.

**Request:**
```json
{ "email": "rohit.deshmukh@ex.com", "password": "Admin@1234" }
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
{ "id": 6, "email": "rohit.deshmukh@ex.com", "fullName": "Rohit Deshmukh", "role": "ADMIN", "departmentId": null }
```

**Errors:** 401 when the token is missing or invalid.

## Try it
```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"rohit.deshmukh@ex.com","password":"Admin@1234"}' | jq -r .accessToken)
curl -s localhost:8080/api/auth/me -H "Authorization: Bearer $TOKEN"
```

## Dev session (dev/test profiles only; 404 in prod)
| Endpoint | Body | Response |
|---|---|---|
| `GET /api/dev/session` | – | `{ "users": [{ "id": "dev-admin", "name": "Dev Admin" }, ...], "currentUserId": "dev-admin" }` |
| `POST /api/dev/session` | `{ "userId": "dev-emp-1" }` | Same token shape as login, no password |

An unknown `userId` returns 400 `VALIDATION_FAILED` with `fieldErrors.userId = "Select a valid user."`.
