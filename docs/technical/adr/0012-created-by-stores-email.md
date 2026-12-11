# 0012. created_by stores the creator's email
- Status: Accepted
- Date: 2026-12-09

## Context
V2 has only `created_by VARCHAR(150)`; the prototype needs creator id, name, ownership and a Created By filter.

## Decision
Store the lower-case email (unique). Ownership and the filter use it; the display name is looked up from `users.full_name`, falling back to the email.

## Consequences
Renaming a user changes the name shown on old indents (see schema-constraints).
