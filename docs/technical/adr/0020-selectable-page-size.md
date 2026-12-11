# ADR 0020: Users choose the page size of the indent list

Status: accepted (2026-12-11). Changes FR-15 ("10 per page") at the product owner's request, a deliberate difference from the prototype ([ADR 0007](0007-prototype-parity-is-the-contract.md)).

## Context
The indent list always showed 10 rows. Users working through many indents want to see more at once.

## Decision
- The choices are 10 (default), 20 and 50. The backend takes `size` on `GET /api/indents` and rejects other values, so a client cannot ask for an unbounded page.
- The choice is a viewing preference, not a filter: it is stored in the `indentia_page_size` cookie, not in the page address. The server renders the list with it.
- A Server Action sets the cookie, because some browsers expire cookies written by page script after a few days.
- A page past the end redirects to the last page. Changing the size returns to page 1 and clears the row selection.

## Consequences
- The preference is per browser, not per user: it stays after sign-out and does not follow the user to another device.
- A shared or bookmarked `?page=3` can show different rows to someone with a different size.
- The export is unaffected: it takes every matching indent.
- This is the first Server Action in the app. A reverse proxy that rewrites the `Host` header would need `serverActions.allowedOrigins`.
