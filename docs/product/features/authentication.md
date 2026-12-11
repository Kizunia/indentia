# Authentication (demo)

> **Status:** implemented. This goes **beyond SRS v2.0**, which puts login out of scope. It was added for the demo and for future role-based features.

## Capabilities
- Users sign in with **email and password** and get an access token valid for 60 minutes.
- Every user has exactly **one role**: `DEPARTMENT_EMPLOYEE`, `DEPARTMENT_HEAD`, `PURCHASE_EMPLOYEE`, `STORE_EMPLOYEE` or `ADMIN` (legacy `USER`, `APPROVER`, `STORE_KEEPER` still load but have no permissions).
- `GET /api/auth/me` returns the signed-in user.
- There is no self-registration. Users are seeded; admin user management comes later.

## Demo accounts (seeded in dev/test only)
| Email | Password | Role | Department |
|---|---|---|---|
| amit.patil@ex.com | Emp1@1234 | DEPARTMENT_EMPLOYEE | Production |
| neha.kulkarni@ex.com | Emp2@1234 | DEPARTMENT_EMPLOYEE | Maintenance |
| sneha.joshi@ex.com | Head1@1234 | DEPARTMENT_HEAD | Production |
| soham.kale@ex.com | Purchase@1234 | PURCHASE_EMPLOYEE | – |
| vikram.rane@ex.com | Store@1234 | STORE_EMPLOYEE | – |
| rohit.deshmukh@ex.com | Admin@1234 | ADMIN | – |

## Dev session switcher
In dev/test only, `GET/POST /api/dev/session` lists the six users and issues a token for one of them without a password. It returns 404 in prod.

Technical details: [security overview](../../technical/security/overview.md).
