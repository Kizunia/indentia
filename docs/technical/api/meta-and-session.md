# Meta and session API

## `GET /api/meta`
Any signed-in user. Active masters and settings for the screens.
```json
{ "departments": [ { "id": 1, "code": "PRODUCTION", "name": "Production" } ],
  "indentTypes":  [ { "id": 1, "code": "GENERAL", "name": "General" } ],
  "units": [ "NOS", "KG" ],
  "statuses": [ { "code": "DRAFT", "name": "Draft", "isEditable": true },
                { "code": "SUBMITTED", "name": "Submitted", "isEditable": false } ],
  "settings": { "appTimezone": "Asia/Kolkata", "allowDuplicateItems": false, "today": "2026-12-09" } }
```

## `GET /api/me`
Who is signed in and what they may do; the UI uses `actions` to show or hide buttons (the server still checks every request).
```json
{ "user": { "id": "amit.patil@ex.com", "name": "Amit Patil", "roles": [ "DEPARTMENT_EMPLOYEE" ], "departmentId": 1 },
  "actions": [ "indent.view", "indent.create", "indent.edit", "indent.submit", "indent.delete", "indent.export", "indent.print" ] }
```

## `GET/POST /api/dev/session`
Dev and test profiles only (404 in prod): list the demo users and sign in as one without a password.

Login and `/api/auth/me` are in [auth](auth.md).
