# Errors

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


ProblemDetail body: `{ type, title, status, detail, instance, code, fieldErrors?, requestId }`. `detail` is the user message. `fieldErrors` is keyed by request path (e.g. `items.0.requiredQuantity`, `line.requiredDate`, `requiredDate`). Every response carries the `X-Request-Id` header, and the same id appears in the logs (MDC).

| code | HTTP | title (ErrorDialog heading) | detail (message, verbatim) |
|---|---|---|---|
| UNAUTHENTICATED | 401 | Not signed in | You are not signed in. Please sign in and try again. |
| FORBIDDEN | 403 | Not allowed | You do not have permission to do this. |
| NOT_FOUND | 404 | Not found | We could not find what you were looking for. |
| VALIDATION_FAILED | 400 | Please check the form | Please correct the highlighted fields. |
| INDENT_EMPTY | 400 | Add an item first | An Indent cannot be saved without at least one Item. |
| DUPLICATE_ITEM | 409 | Item already added | This item is already in the indent. Edit its quantity instead. |
| NOT_EDITABLE | 409 | Indent cannot be changed | This indent can no longer be changed because it is not a Draft. |
| VERSION_CONFLICT | 409 | Indent was changed | This indent was changed by someone else. Reload to see the latest version. |
| STOCK_UNAVAILABLE | 502 | Stock unavailable | Current stock could not be retrieved right now. Please try again. |
| EXPORT_FAILED | 500 | Export failed | The export could not be completed. Please try again. |
| INTERNAL | 500 | Something went wrong | Something went wrong. Please try again. |

Mapping rules: bean validation, unreadable or unknown-field JSON, bad query parameters → `VALIDATION_FAILED` with `fieldErrors`; Spring Security 401/403 → `UNAUTHENTICATED`/`FORBIDDEN`; any other exception → `INTERNAL` (log the stack trace with the requestId; never echo `ex.getMessage()`). The existing `BusinessRuleException`/`ResourceNotFoundException` are replaced by `AppException(ErrorCode, fieldErrors?)`; remove or adapt them in Phase 2. The field messages are those of `indent-edi/client/lib/shared/schemas/*.ts` and `lib/services/*.ts`, verbatim (e.g. "Select a valid item.", "Select a valid department.", "Select a valid unit.", "Select a valid indent type.", "Required date cannot be before the indent date.", "This item is already in the indent.", "Provide at least one field to change.", "Select at least one indent to export.", "The 'to' date must not be before the 'from' date.", "Too many items requested.", "Search is too long.").

