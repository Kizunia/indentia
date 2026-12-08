# Create and submit an Indent

```mermaid
flowchart TD
    A[Open New Indent] --> B[Enter Indent details]
    B --> C[Add item]
    C --> D{Existing Item?}
    D -- yes --> E[Auto-fill details + show Current Stock]
    D -- no --> F[Create Item with generated code, stock 0]
    E --> G[Item added to list]
    F --> G
    G --> H{More items?}
    H -- yes --> C
    H -- no --> I{Validate}
    I -- invalid --> B
    I -- valid --> J{Action}
    J -- Save as Draft --> K[Status: Draft]
    J -- Save & Submit --> L[Status: Submitted]
    K --> M[Edit items / delete] --> N[Submit] --> L
```
Each save, submit, update and delete asks for confirmation first.
