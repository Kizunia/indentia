# SRS v2.0 summary

Source: [Organize Indent System SRS v2.0.docx](Organize%20Indent%20System%20SRS%20v2.0.docx), dated 2026-12-05.

## Context
SRS v2.0 describes a **Next.js prototype with JSON-file storage** (repository `Kizunia/indent-edi`, commit f447bbe). Indentia rebuilds the backend in **Spring Boot and PostgreSQL 17**. The SRS defines *what* the system must do; the prototype's implementation choices (JSON files, no server-side rule checks) are not requirements.

## Section map
| SRS § | Topic | Where it lives here |
|---|---|---|
| 1–3 | Purpose, scope | [product/vision](../../product/vision/scope.md) |
| 4, 17 | Business process, workflows | [product/workflows](../../product/workflows/create-and-submit-indent.md) |
| 5 | Functional requirements | [functional-requirements.md](../functional-requirements.md) |
| 6 | Users and access | [roles-and-permissions](../../product/rules/roles-and-permissions.md) |
| 7–11 | Feature details | [product/features](../../product/features/) |
| 12 | Validation | [validation-rules](../../product/rules/validation-rules.md) |
| 13 | NFRs | [non-functional-requirements.md](../non-functional-requirements.md) |
| 14 | HTTP API (prototype) | See the prototype API below |
| 15 | Data | [domain-model](../../product/domain/domain-model.md) |
| 16, 18 | Use cases, UML | [use-cases.md](../use-cases.md) |
| 19 | Business rules | [business-rules](../../product/rules/business-rules.md) |
| 24 | Limitations, open decisions | [open-decisions](../../product/decisions/open-decisions.md) |

## Prototype API (SRS §14.2), for reference
| Method | Path | Purpose |
|---|---|---|
| GET / POST | `/api/indents` | List (search, filter, page) / create |
| GET / PUT / DELETE | `/api/indents/{id}` | Read / update / delete |
| DELETE | `/api/indents/{id}/items/{indentItemId}` | Delete an item |
| POST | `/api/indents/export` | Excel file |
| GET / POST | `/api/items` | Search (`?q=`) / create |
| GET | `/api/stock/{itemCode}` | Current Stock |
| GET | `/api/meta` | Departments and Indent Types |

The Spring backend follows these paths unless an ADR says otherwise.
