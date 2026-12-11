// FR-15 (ADR 0020): how many indents one list page shows. The backend enforces the same choices.
export const PAGE_SIZES = [10, 20, 50] as const;
export const DEFAULT_PAGE_SIZE = 10;

/** Per-browser preference, not a secret. Written by the savePageSize Server Action. */
export const PAGE_SIZE_COOKIE = "indentia_page_size";

/** The chosen size, or the default for anything that is not one of the choices. */
export function parsePageSize(value: unknown): number {
  return PAGE_SIZES.find((size) => String(size) === String(value)) ?? DEFAULT_PAGE_SIZE;
}

/** Only the indent list may be returned to after saving, so the action cannot redirect elsewhere. */
export function safeListHref(href: unknown): string {
  return typeof href === "string" && (href === "/indents" || href.startsWith("/indents?")) ? href : "/indents";
}
