# 6. Roles

Your role decides what you see and can do. The rules are enforced by the server, so a screen that hides a button is also refused if someone tries another way.

| Role | Sees | Can create, edit, submit, delete |
|---|---|---|
| Department Employee | Only indents they created | Yes, own Drafts |
| Department Head | Their department's indents | Yes |
| Purchase Employee | All indents | No (view, export, print) |
| Store Employee | All indents | No (view, export, print) |
| Admin | All indents | Everything |

![An Employee sees only their own indents](screenshots/40-list-employee.png)

## When you are not allowed
- Opening a page you may not use shows "You do not have permission to do this."

![No permission](screenshots/41-forbidden.png)

- An indent you may not see shows "Indent not found". The system does not reveal that it exists.

![Not found](screenshots/36-not-found.png)

The permission matrix is a provisional default that the company can change ([decisions](../../product/decisions/open-decisions.md)).

## Trying other roles
Sign out and sign in with another account. Administrators can switch roles quickly on a development system, see the [getting started guide](../getting-started.md).
