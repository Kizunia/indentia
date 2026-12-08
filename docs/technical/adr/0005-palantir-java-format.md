# 0005. Palantir Java Format via Spotless (warn-only)
- Status: Accepted
- Date: 2026-12-08

## Context
Several developers are contributing. Mixed formatting adds noise to diffs and reviews.

## Decision
- Format Java with Palantir Java Format, applied by the Spotless Maven plugin, plus EditorConfig and `.gitattributes` (LF).
- Spotless is **not** bound to the default build. It runs through `spotless:apply` / `spotless:check`, or the `quality` profile.

## Consequences
- One-time reformat commit (tabs became spaces).
- Formatting drift is possible until a check is added to CI. When CI lands, run `-Pquality verify` there.
