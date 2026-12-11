# JWT

## Claims
| Claim | Example | Meaning |
|---|---|---|
| `iss` | `indentia` | Issuer (`app.jwt.issuer`), checked on decode |
| `sub` | `rohit.deshmukh@ex.com` | User email |
| `role` | `ADMIN` | Single role, without the `ROLE_` prefix |
| `uid` | `1` | User id |
| `name` | `Rohit Deshmukh` | Full name (`security.SecurityConstants.NAME_CLAIM`) |
| `dept` | `2` | Department id; **omitted** when the user has none |
| `iat`, `exp` | – | Issued-at and expiry |

`security.CurrentUser.from(Jwt)` turns these claims into the principal injected into controllers.

## Signing
- HS256 with `JWT_SECRET`, which is base64 and must decode to **at least 32 bytes**. The app refuses to start otherwise.
- Generate a secret with `openssl rand -base64 48`.
- Beans are in `security.JwtConfig` (`NimbusJwtEncoder`, `NimbusJwtDecoder`).

## Validation on each request
The signature, `exp`/`nbf` (with default clock skew) and `iss` are checked. The `role` claim is mapped to the `ROLE_<role>` authority.

## Rotation
Changing `JWT_SECRET` invalidates every issued token. Users have to log in again.

## Future
- Refresh tokens
- RS256 if other services need to verify tokens
