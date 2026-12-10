# Phase 5: verification

## Automated checks
| Check | Result |
|---|---|
| `./mvnw -Pquality verify` (backend) | 495 tests, 0 failures, BUILD SUCCESS |
| `npm run lint`, `typecheck`, `npm test` (104 tests, 6 files), `npm run build` | pass |
| `npm audit --omit=dev` | 0 vulnerabilities |
| `INDENTIA_DEV_AUTO_LOGIN=true next start` (production build) | refuses to start |
| `docker compose --profile app config -q` | valid |
| Backend jar (`./mvnw -o package`), frontend standalone `node server.js` (`/login` 200, CSS 200) | pass |
| `docker compose --profile app build` | **not verifiable here**: sandbox TLS proxy breaks Maven and npm inside the build |

## End-to-end
28 Playwright tests (desktop and 375 px) plus axe pass against the live stack: [E2E](../technical/testing/e2e.md). Screenshots feed the [user manual](../guides/user-manual/README.md).

## Parity pass
All checklist items, six roles, 1280 px and 375 px, print emulation: [audit](../audits/2026-12-09-prototype-parity.md). One defect found and fixed (PA-1), no open fail.

## Not done
- Visual side-by-side with the running prototype (MySQL image pull limited); text compared statically.
- CI not run on GitHub yet.
