import { describe, expect, it } from "vitest";
import { diffStock, lineToEdit, matchOption, toDraftLine, validateLineEdit, validateLineFields } from "@/components/indents/draft";
import type { IndentDetail, ItemOption } from "@/lib/types";
import { displayInstant, displayQuantity, displayTime } from "@/lib/shared/format";

describe("display helpers", () => {
  it("trims quantity zeros but never invents a 0 for unknown stock", () => {
    expect(displayQuantity("12.500")).toBe("12.5");
    expect(displayQuantity("3.000")).toBe("3");
    expect(displayQuantity("100")).toBe("100");
    expect(displayQuantity("0.050")).toBe("0.05");
    expect(displayQuantity(null)).toBe("Not available");
  });
  it("formats time and instants in the company zone", () => {
    expect(displayTime("14:05:09")).toBe("14:05");
    expect(displayInstant("2026-11-19T20:30:00Z", "Asia/Kolkata")).toBe("2026-11-20 02:00");
    expect(displayInstant(null, "Asia/Kolkata")).toBe("");
  });
});

describe("stock freshness diff (DEC-013)", () => {
  const lines = [
    { itemId: 1, itemName: "A", stock: "5.000" },
    { itemId: 2, itemName: "B", stock: null },
  ];
  it("lists only real changes, comparing numerically", () => {
    const current = [
      { itemId: 1, quantity: "5", updatedAt: null },
      { itemId: 2, quantity: "7.000", updatedAt: null },
    ];
    expect(diffStock(lines, current)).toEqual([{ itemName: "B", was: null, now: "7.000" }]);
  });
  it("reports stock that disappeared", () => {
    const current = [{ itemId: 1, quantity: null, updatedAt: null }];
    expect(diffStock(lines, current)).toEqual([{ itemName: "A", was: "5.000", now: null }]);
  });
});

describe("Item Name / Item Code linking (DEC-027)", () => {
  const opt = (id: number, itemCode: string, itemName: string): ItemOption => ({
    id, itemCode, itemName, specification: null, drawingNumber: null, defaultUnit: null,
  });
  const options = [opt(1, "ITM-000001", "Mild Steel Rod"), opt(2, "ITM-000002", "Ball Bearing"), opt(3, "ITM-000003", "Ball Bearing")];

  it("finds the item for a typed code, ignoring case and spaces", () => {
    expect(matchOption(" itm-000001 ", options, "code")?.id).toBe(1);
    expect(matchOption("ITM-000099", options, "code")).toBeUndefined();
  });
  it("finds the item for a typed name", () => {
    expect(matchOption("mild steel rod", options, "name")?.id).toBe(1);
  });
  it("never picks silently when the name is ambiguous or empty", () => {
    expect(matchOption("Ball Bearing", options, "name")).toBeUndefined();
    expect(matchOption("   ", options, "name")).toBeUndefined();
  });
  it("matches only on the field being typed in", () => {
    expect(matchOption("ITM-000001", options, "name")).toBeUndefined();
    expect(matchOption("Mild Steel Rod", options, "code")).toBeUndefined();
  });
});

describe("inline line edit validation", () => {
  const sampleLine: IndentDetail["items"][number] = {
    id: 101,
    lineNumber: 1,
    itemId: 10,
    itemCode: "ITM-000010",
    itemName: "Ball Bearing",
    specification: null,
    drawingNumber: null,
    department: { id: 1, code: "PROD", name: "Production" },
    purpose: "Motor",
    currentStock: "5.000",
    stockCheckedAt: null,
    requiredQuantity: "2.000",
    unit: "Nos",
    requiredDate: "2026-12-10",
  };

  it("validates inline line edits consistently", () => {
    const edit = lineToEdit(toDraftLine(sampleLine));
    expect(validateLineEdit(edit, "2026-12-08")).toBeNull();
    expect(validateLineEdit({ ...edit, quantity: "0" }, "2026-12-08")).toMatch(/quantity/i);
    expect(validateLineEdit({ ...edit, date: "2026-12-07" }, "2026-12-08")).toMatch(/before the indent date/i);
    expect(validateLineEdit({ ...edit, departmentId: "" }, "2026-12-08")).toMatch(/department/i);
    expect(validateLineEdit({ ...edit, unit: "" }, "2026-12-08")).toMatch(/unit/i);

    expect(
      validateLineFields({ departmentId: "", purpose: "", quantity: "-2", unit: "", date: "" }, "2026-12-08")
    ).toEqual({
      department: "Select a department.",
      quantity: "Enter a quantity greater than 0 (up to 3 decimal places).",
      unit: "Select a unit.",
      requiredDate: "Required date is required.",
    });
    expect(validateLineFields({ ...edit, date: "2026-02-31" }, "2026-12-08")).toEqual({
      requiredDate: "Enter a valid required date.",
    });
  });
});
