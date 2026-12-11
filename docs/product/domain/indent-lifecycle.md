# Indent lifecycle

```mermaid
stateDiagram-v2
    [*] --> Draft : Save as Draft
    [*] --> Submitted : Save & Submit
    Draft --> Submitted : Submit
    Draft --> [*] : Delete
    Submitted --> PendingApproval : (future) approval hand-off
    PendingApproval --> Approved : (future)
    PendingApproval --> Rejected : (future)
    Submitted --> Cancelled : (future)
```

| Status | Set by | Editable | Notes |
|---|---|---|---|
| Draft | User | Item fields and Remark | Purpose, quantity, required date, unit, department |
| Submitted | User | No | End of the Indentia flow today |
| Pending Approval, Approved, Rejected, Cancelled | Not set by anything yet | No | Placeholders until the approval contract is defined |

The status list is **provisional**. See [open decisions](../decisions/open-decisions.md).

**Save & Submit** creates the Draft and submits it in one transaction. A failed submit leaves nothing behind.
