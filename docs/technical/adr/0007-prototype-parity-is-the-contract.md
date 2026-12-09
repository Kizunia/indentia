# 0007. Prototype parity is the functional contract
- Status: Accepted
- Date: 2026-12-09

## Context
Indentia rebuilds the prototype `indent-edi/` on Spring Boot. Some Indentia docs (SRS v2 summary, business rules) disagree with what the prototype actually does.

## Decision
No functional feature of the prototype may change. Precedence: plan rules > implementation plan > prototype behaviour > prototype docs > Indentia docs. Only the differences in [schema-constraints](../../product/decisions/schema-constraints.md) are allowed. `indent-edi/` is read-only. Prototype PROVISIONAL values keep that label.

## Consequences
Indentia docs are corrected to the prototype's behaviour in the same change. See [plan rules](../../plan/rules.md).
