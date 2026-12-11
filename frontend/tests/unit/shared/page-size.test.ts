import { describe, expect, it } from "vitest";
import { parsePageSize, safeListHref } from "@/lib/shared/page-size";

describe("rows per page (FR-15)", () => {
  it("accepts only the offered sizes", () => {
    expect(parsePageSize("10")).toBe(10);
    expect(parsePageSize("20")).toBe(20);
    expect(parsePageSize(50)).toBe(50);
  });

  it("falls back to 10 for anything else", () => {
    for (const value of [undefined, null, "", "25", "1000", "20abc", -10]) {
      expect(parsePageSize(value)).toBe(10);
    }
  });

  it("only returns to the indent list", () => {
    expect(safeListHref("/indents")).toBe("/indents");
    expect(safeListHref("/indents?status=DRAFT")).toBe("/indents?status=DRAFT");
    for (const href of ["https://example.com", "//example.com", "/indents-other", "/login", undefined]) {
      expect(safeListHref(href)).toBe("/indents");
    }
  });
});
