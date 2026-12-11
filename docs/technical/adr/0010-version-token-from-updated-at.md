# 0010. Optimistic-lock version token derived from updated_at
- Status: Accepted
- Date: 2026-12-09

## Context
The prototype locks edits with an integer `version`. The merged V2 schema has no version column and must not change.

## Decision
The token is `indent_master.updated_at` as an ISO-8601 UTC string (microseconds). Writes lock the row, compare tokens, then set `updatedAt` explicitly (no `@UpdateTimestamp`, strictly increasing). Every write touches the header. Mismatch → VERSION_CONFLICT; non-Draft → NOT_EDITABLE first.

## Consequences
API field `version` is a string. Precision must be truncated to microseconds on both sides.
