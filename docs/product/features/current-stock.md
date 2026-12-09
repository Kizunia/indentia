# Current stock

> **Status:** specified in SRS v2.0, not yet implemented in the Spring backend.

## Capabilities
- Look up Current Stock by Item Code when an Item is selected (FR-07)
- Store that value on the Indent Item as *stock at entry*
- An Item with no stock record shows **Not available**, not 0
- A warning shows when the quantity exceeds stock; it never blocks saving (BR-14)

## Not included
- Changing stock. Indents never increase or decrease it (BR-04).
- Warnings when stock is outdated
