# Domain model

These are business concepts, not database tables. For tables, see [technical/database](../../technical/database/overview.md).

```mermaid
classDiagram
    class Indent {
      indentNumber
      indentType
      indentDate
      department
      createdBy
      remark
      status
    }
    class IndentItem {
      purpose
      requiredQuantity
      requiredDate
      unit
      stockAtEntry
    }
    class Item {
      itemCode
      itemName
      specification
      drawingNumber
      unit
    }
    class Stock {
      currentQuantity
    }
    class User {
      email
      fullName
      role
    }
    Indent "1" *-- "1..*" IndentItem
    IndentItem "*" --> "1" Item
    Item "1" -- "0..1" Stock
    User "1" --> "*" Indent : creates
```

## Key points
- An Indent always has **at least one** item (BR-01, BR-15).
- An Indent Item **copies** the Item's details and stock when it is added, so later changes to the Item do not rewrite history.
- Linking `User → Indent` is new: in SRS v2.0, "Created By" is free text.
