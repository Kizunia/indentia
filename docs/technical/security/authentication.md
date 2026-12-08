# Authentication flow

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant S as AuthService
    participant M as AuthenticationManager
    participant U as AppUserDetailsService
    participant T as JwtTokenService
    C->>A: POST /api/auth/login {email, password}
    A->>S: login(request)
    S->>M: authenticate(email, password)
    M->>U: loadUserByUsername(email)
    U-->>M: AppUserPrincipal (hash, role, enabled)
    M->>M: BCrypt match + enabled check
    alt failure
        M-->>C: 401 ProblemDetail
    end
    S->>T: issue(sub=email, role, uid)
    T-->>C: {accessToken, tokenType: "Bearer", expiresAt}
```

## Classes
- `auth.AuthService`: runs the login and builds the token claims
- `security.SecurityConfig#authenticationManager`: `DaoAuthenticationProvider` with the password encoder
- `user.AppUserDetailsService`: loads the user by email (case-insensitive)
- `security.JwtTokenService`: signs the token

The response gives the same 401 for an unknown email and a wrong password, so it does not reveal which accounts exist.
