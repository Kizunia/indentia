# 0008. Roles, user department and permission matrix
- Status: Accepted
- Date: 2026-12-09

## Context
The prototype has 5 roles with a role × action × scope matrix and a per-user department; Indentia has 4 different roles and no department.

## Decision
Roles: DEPARTMENT_EMPLOYEE, DEPARTMENT_HEAD, PURCHASE_EMPLOYEE, STORE_EMPLOYEE, ADMIN (legacy constants kept, no permissions). The matrix is copied from the prototype ([permissions](../../plan/contracts/permissions.md)), deny by default, PROVISIONAL. Migration `V4__add_user_department.sql` adds `users.department_id`. Fallback if V4 is rejected: config map email → department. A dev-only session switcher (profiles dev/test) replaces the prototype's dev user switcher.

## Consequences
Only the auth-owned `users` table changes; the domain schema stays as merged. Amends [ADR 0003](0003-role-as-varchar-column.md) (still one role per user).
