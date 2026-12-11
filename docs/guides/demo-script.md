# Demo script

About 10 minutes. Adapted from the prototype's `docs/presentation/06-demo-and-qa.md`.

## Before you demo
1. `docker compose up -d`, then `cd backend && ./mvnw spring-boot:run`, then `cd frontend && npm run dev` (see [getting started](getting-started.md)). Or `docker compose --profile app up --build` and sign in at `/login`.
2. Open http://localhost:3000 and sign in with a [demo account](getting-started.md#5-demo-accounts). To switch roles without signing out, start the frontend with `INDENTIA_DEV_SWITCHER=true` (dev only, hidden by default): **Signed in as (dev)** then appears at the bottom of the side navigation.
3. Sample data: 21 indents across the demo users, Drafts and Submitted.

## Script A: the indent journey
| Step | Do | Say |
|---|---|---|
| 1 | Open **All Indents**; use a filter, then **Clear filters** | "Search, six filters, 10, 20 or 50 rows per page. The URL keeps the filters, so a link can be shared." |
| 2 | Pick a date range | "One box for a day or a range; future days are disabled." |
| 3 | **Items** on a row | "The lines open in place." |
| 4 | **New Indent**; add two items | "Current stock shows as soon as you pick an item; it never changes the stock." (BR-04) |
| 5 | Press **Save Draft** with no items | "An indent can never be saved empty." (FR-08) |
| 6 | **Save Draft**, confirm | "Every important action asks first. The number is final only on save." |
| 7 | On the detail page: **Edit**, change a line, **Submit** | "Once submitted it is read-only." (BR-05) |
| 8 | **Export** from the list (all matching) | "One row per item; the file name carries the date and time." |
| 9 | **Print** | "Landscape, controls hidden, who printed it and when." |

## Script B: roles and the server's rules
| Step | Do | Say |
|---|---|---|
| 1 | Sign in as the Purchase account (or switch to **Dev Purchase Employee**) | "Purchase sees everything but cannot create or change." There is no New Indent, no Delete. |
| 2 | Open `/indents/new` | "Refused with a clear page, not an error." |
| 3 | Switch to **Dev Employee (Dept 2)**; open an indent of another user (by link) | "Not found: you cannot even tell it exists." |
| 4 | Switch to **Dev Admin** | "Admin may do everything." |
| 5 | Open `/swagger-ui.html` on the backend | "Every rule is enforced here, not only in the screens." |

Say that the dev switcher is off by default and does not exist in production: the backend returns 404 for it, and the frontend refuses to start with auto sign-in on.

## Likely questions
- **Why "Expected" on the number?** The final number is assigned on save, so numbers have no gaps and two users never get the same one.
- **Who decides roles and permissions?** The company; the matrix is a provisional default ([ADR 0008](../technical/adr/0008-roles-departments-permission-matrix.md)).
- **Can a submitted indent be changed?** Not here; approval belongs to another team.
- **Two people edit the same Draft?** The second save gets "Indent was changed" and **Reload**; nothing is overwritten.
- **Does an indent reduce stock?** No.
- **What is still open?** The [provisional decisions](../product/decisions/open-decisions.md), Playwright E2E, login rate limiting, user management.
