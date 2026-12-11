# Use cases

Full use-case tables are in SRS §16. This is the index plus the use cases added since.

| ID | Use case | Primary actor | Status |
|---|---|---|---|
| UC-01 | Create Indent | USER | ✅ |
| UC-02 | Add Item | USER | ✅ |
| UC-03 | Save Draft | USER | ✅ |
| UC-04 | Submit Indent | USER | ✅ |
| UC-05 | View Indent | Any | ✅ |
| UC-06 | Search and filter | Any | ✅ |
| UC-07 | Export to Excel | Any | ✅ |
| UC-08 | Print Indent | Any | ✅ |
| UC-09 | Edit Draft items | USER | ✅ |
| UC-10 | Delete Indent | USER / ADMIN | ✅ |
| UC-11 | Delete item | USER | ✅ |
| UC-A01 | Sign in | Any | ✅ |

## UC-A01 Sign in
| Field | Details |
|---|---|
| Actor | Any user |
| Precondition | The user account exists and is enabled |
| Main flow | 1. Enter email and password. 2. The system verifies them. 3. The system returns an access token. |
| Exception | Wrong credentials or disabled account: 401, no token |
| Postcondition | The client holds a token for later requests |
