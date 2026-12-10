import { expect, test } from "@playwright/test";
import { addItem, login, shot } from "./helpers";

// One indent from creation to export, as the employee who raises it.
test.describe.serial("indent journey (Employee, Production)", () => {
  let number = "";

  test("new indent form, add two items, save a draft", async ({ page }, info) => {
    await login(page, "employee1");
    await page.getByRole("link", { name: "New Indent" }).first().click();
    await expect(page.getByRole("heading", { name: "New Indent" })).toBeVisible();
    await expect(page.getByText("Final number is confirmed when you save.")).toBeVisible();
    await expect(page.getByRole("button", { name: "Save Draft" })).toBeDisabled();
    await shot(page, info, "10-new-indent-empty");

    await page.getByLabel("Indent Type").selectOption({ index: 1 });
    await page.getByLabel("Remark").first().fill("E2E: monthly consumables");

    // Validation: an empty line is refused with a readable dialog
    await page.getByRole("button", { name: "Add Item", exact: true }).click();
    await expect(page.getByRole("alertdialog")).toContainText("Please check the form");
    await shot(page, info, "11-add-item-validation");
    await page.getByRole("button", { name: "Close" }).click();

    await page.getByRole("combobox", { name: /Item Name/ }).fill("a");
    await expect(page.getByRole("listbox").getByRole("option").first()).toBeVisible();
    await shot(page, info, "12-item-search");
    await page.keyboard.press("Escape");
    await page.getByRole("combobox", { name: /Item Name/ }).fill("");

    await addItem(page, "Ball Bearing", "5");
    await addItem(page, "A4 Paper", "10");
    await expect(page.getByText("Current item list (2)")).toBeVisible();
    await shot(page, info, "13-new-indent-with-items", { full: true });

    await page.getByRole("button", { name: "Save Draft" }).click();
    await expect(page.getByRole("dialog")).toContainText("Are you sure you want to save this Indent?");
    await shot(page, info, "14-confirm-save");
    await page.getByRole("button", { name: "Save", exact: true }).click();
    const done = page.getByRole("dialog").filter({ hasText: "Indent saved" });
    await expect(done).toBeVisible();
    number = (await done.getByText(/IND-\d{8}-\d{4}/).first().innerText()).match(/IND-\d{8}-\d{4}/)![0];
    await shot(page, info, "15-indent-saved");
    await done.getByRole("button", { name: "View indent" }).click();
    await expect(page.getByRole("heading", { name: number })).toBeVisible();
  });

  test("draft detail: edit the remark, then submit", async ({ page }, info) => {
    await login(page, "employee1");
    await page.goto(`/indents/${number}`);
    await expect(page.getByText("Draft", { exact: true }).first()).toBeVisible();
    await shot(page, info, "20-draft-detail", { full: true });

    await page.getByRole("button", { name: "Edit", exact: true }).click();
    await shot(page, info, "21-edit-mode", { full: true });
    const remark = page.getByRole("textbox", { name: /Remark/ }).first();
    await remark.fill("E2E: monthly consumables (edited)");
    await page.getByRole("button", { name: "Update remark" }).click();
    await expect(page.getByRole("dialog")).toContainText("Are you sure you want to update this Indent?");
    await shot(page, info, "22-confirm-update");
    await page.getByRole("button", { name: "Update", exact: true }).click();
    await expect(page.getByText("E2E: monthly consumables (edited)")).toBeVisible();
    await page.getByRole("button", { name: "Done editing" }).click();

    await page.getByRole("button", { name: "Submit", exact: true }).click();
    await expect(page.getByRole("dialog")).toContainText("Are you sure you want to submit this Indent?");
    await shot(page, info, "23-confirm-submit");
    await page.getByRole("dialog").getByRole("button", { name: "Submit", exact: true }).click();
    await expect(page.getByText("Submitted", { exact: true }).first()).toBeVisible();
    await expect(page.getByRole("button", { name: "Edit", exact: true })).toHaveCount(0);
    await expect(page.getByRole("button", { name: "Delete", exact: true })).toHaveCount(0);
    await shot(page, info, "24-submitted-detail", { full: true });
  });

  test("print view hides the controls and names who printed", async ({ page }, info) => {
    await login(page, "employee1");
    await page.goto(`/indents/${number}`);
    await page.emulateMedia({ media: "print" });
    await expect(page.getByText(/Printed on .+ by Amit Patil/)).toBeVisible();
    await expect(page.getByRole("button", { name: "Print" })).toBeHidden();
    await shot(page, info, "25-print-preview", { full: true });
    await page.emulateMedia({ media: "screen" });
  });

  test("export one indent downloads an Excel file", async ({ page }) => {
    await login(page, "employee1");
    await page.goto(`/indents/${number}`);
    const download = page.waitForEvent("download");
    await page.getByRole("button", { name: "Export" }).click();
    expect((await download).suggestedFilename()).toMatch(/^indents-\d{8}-\d{4}\.xlsx$/);
  });

  test("a draft can be deleted after confirmation", async ({ page }, info) => {
    await login(page, "employee1");
    await page.goto("/indents/new");
    await page.getByLabel("Indent Type").selectOption({ index: 1 });
    await addItem(page, "Angle Grinder", "2");
    await page.getByRole("button", { name: "Save Draft" }).click();
    await page.getByRole("button", { name: "Save", exact: true }).click();
    const done = page.getByRole("dialog").filter({ hasText: "Indent saved" });
    const n = (await done.innerText()).match(/IND-\d{8}-\d{4}/)![0];
    await done.getByRole("button", { name: "View indent" }).click();
    await page.getByRole("button", { name: "Delete", exact: true }).click();
    await expect(page.getByRole("dialog")).toContainText("Are you sure you want to delete this Indent?");
    await shot(page, info, "26-confirm-delete");
    await page.getByRole("dialog").getByRole("button", { name: "Delete", exact: true }).click();
    await expect(page).toHaveURL(/\/indents(\?|$)/);
    await page.goto(`/indents?search=${n}`);
    await expect(page.getByText("No indents match your filters.")).toBeVisible();
  });

  test("discarding a new indent asks first", async ({ page }) => {
    await login(page, "employee1");
    await page.goto("/indents/new");
    await addItem(page, "Ball Bearing", "1");
    await page.getByRole("button", { name: "Cancel", exact: true }).click();
    await expect(page.getByRole("dialog")).toContainText("Discard this indent?");
    await page.getByRole("button", { name: "Discard" }).click();
    await expect(page).toHaveURL(/\/indents(\?|$)/);
  });
});
