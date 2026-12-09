// Response shapes of the Spring API (docs/plan/contracts/api.md). Pure types: safe to import from client
// components. Decimals are strings with 3 decimals, dates are YYYY-MM-DD, times are HH:mm:ss, instants are ISO-8601 UTC.

export interface Ref {
  id: number;
  code: string;
  name: string;
}

export type StatusCode = "DRAFT" | "SUBMITTED";

export interface StatusRef {
  code: StatusCode;
  name: string;
  isEditable: boolean;
}

export interface Line {
  id: number;
  lineNumber: number;
  itemId: number;
  itemCode: string;
  itemName: string;
  specification: string | null;
  drawingNumber: string | null;
  department: Ref;
  purpose: string | null;
  /** null = "Not available" (DEC-013). A stored snapshot is numeric: unknown stock is stored as 0.000. */
  currentStock: string | null;
  stockCheckedAt: string | null;
  requiredQuantity: string;
  /** Free text, one of `Meta.units`. */
  unit: string;
  requiredDate: string;
}

export interface IndentPermissions {
  canEdit: boolean;
  canSubmit: boolean;
  canDelete: boolean;
  canPrint: boolean;
}

export interface IndentSummary {
  indentNumber: string;
  /** Concurrency token (the backend's updated_at). Send it back unchanged on every change. */
  version: string;
  indentType: Ref;
  department: Ref;
  status: StatusRef;
  indentDate: string;
  indentTime: string;
  createdBy: { id: string; name: string };
  remark: string | null;
  itemCount: number;
  createdAt: string;
  submittedAt: string | null;
  permissions: IndentPermissions;
}

export interface IndentDetail extends IndentSummary {
  items: Line[];
}

export interface IndentPage {
  items: IndentSummary[];
  total: number;
  page: number;
  pageSize: number;
}

export interface ItemOption {
  id: number;
  itemCode: string;
  itemName: string;
  specification: string | null;
  drawingNumber: string | null;
  defaultUnit: string | null;
}

export interface StockEntry {
  itemId: number;
  /** null = "Not available". */
  quantity: string | null;
  updatedAt: string | null;
}

export interface Meta {
  departments: Ref[];
  indentTypes: Ref[];
  units: string[];
  statuses: StatusRef[];
  settings: { appTimezone: string; allowDuplicateItems: boolean; today: string };
}

/** `GET /api/me`: who is signed in and which actions the role allows. */
export interface Session {
  user: { id: string; name: string; roles: string[]; departmentId: number | null };
  actions: string[];
}
