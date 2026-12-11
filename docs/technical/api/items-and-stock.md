# Items and stock API

Read-only. Both need **create or edit** (Admin, Department Employee, Department Head); Purchase and Store get `403`.

## `GET /api/items?q=&field=`
`q` (max 100, empty returns the first items), `field` = `name` | `code` (any case; omit to search both). Active items only; names or codes that start with the text come first, then contains-matches. At most 20 results.
```json
{ "items": [ { "id": 7, "itemCode": "ITM-0007", "itemName": "Hex Bolt", "specification": "M8 x 40",
               "drawingNumber": "DRG-12", "defaultUnit": "NOS" } ],
  "hasMore": false }
```
A bad `field` gives `400` with `fieldErrors.field`.

## `GET /api/stock?itemIds=1,2,3`
1 to 200 ids, comma separated. One entry per id, in order. `quantity` is `null` when stock is unknown ("Not available", never 0).
```json
{ "stock": [ { "itemId": 1, "quantity": "40.000", "updatedAt": "2026-12-09T10:00:00Z" },
             { "itemId": 2, "quantity": null,     "updatedAt": null } ] }
```
Stock comes from the replaceable `StockProvider` (see [domain services](../../product-implementation/phase-2-services.md)). A provider failure is `502 STOCK_UNAVAILABLE`.
