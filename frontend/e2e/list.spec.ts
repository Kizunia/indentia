import { expect, test } from "@playwright/test";
import { login, shot } from "./helpers";

test.describe("indent list (Admin sees everything)", () => {
  test.beforeEach(async ({ page }) => {
    await login(page, "admin");
  });

  test("columns, count and pagination", async ({ page }, info) => {
    await expect(page.getByRole("columnheader", { name: "Indent Number" })).toBeVisible();
    await expect(page.getByText(/Showing 1–10 of \d+/)).toBeVisible();
    await shot(page, info, "30-list-admin");
    await page.getByRole("link", { name: "Next" }).or(page.getByRole("button", { name: "Next" })).first().click();
    await expect(page.getByText(/Showing 11–/)).toBeVisible();
  });

  test("filters live in the URL and can be cleared", async ({ page }, info) => {
    await page.getByLabel("Status").selectOption({ label: "Draft" });
    await expect(page).toHaveURL(/status=DRAFT/);
    await expect(page.locator("tbody")).not.toContainText("Submitted");
    await shot(page, info, "31-list-filtered");
    await page.getByRole("button", { name: "Clear filters" }).click();
    await expect(page).not.toHaveURL(/status=/);
    await page.getByLabel("Search Indent Number").fill("0005");
    await expect(page).toHaveURL(/search=0005/);
  });

  test("date picker: range calendar and future date message", async ({ page }, info) => {
    await page.locator("button[aria-haspopup=dialog]").click();
    await expect(page.getByRole("dialog").getByText("Today")).toBeVisible();
    await shot(page, info, "32-date-picker");
    await page.keyboard.press("Escape");
    const future = new Date(Date.now() + 10 * 864e5).toISOString().slice(0, 10);
    await page.goto(`/indents?date=${future}`);
    await expect(page.getByText("Indent creation date cannot be in the future.")).toBeVisible();
  });

  test("expand a row to see its items", async ({ page }, info) => {
    await page.locator("tbody button[aria-expanded]").first().click();
    await expect(page.locator("tbody button[aria-expanded=true]")).toHaveCount(1);
    await expect(page.getByText("Loading items…")).toBeHidden();
    await shot(page, info, "33-row-expanded");
  });

  test("selection and export of all matching indents", async ({ page }, info) => {
    await page.locator("thead input[type=checkbox]").check();
    await expect(page.getByText(/All 10 indents on this page are selected\. Select all \d+ matching/)).toBeVisible();
    await shot(page, info, "34-selection");
    await page.getByRole("button", { name: /Select all \d+ matching/ }).click();
    const download = page.waitForEvent("download");
    await page.getByRole("button", { name: /Export all matching filters/ }).click();
    expect((await download).suggestedFilename()).toMatch(/^indents-\d{8}-\d{4}\.xlsx$/);
  });

  test("an empty result explains itself", async ({ page }, info) => {
    await page.goto("/indents?search=ZZZNOPE");
    await expect(page.getByText("No indents match your filters.")).toBeVisible();
    await expect(page.getByText("No records")).toBeVisible();
    await shot(page, info, "35-empty-state");
  });

  test("unknown indent shows a not-found page", async ({ page }, info) => {
    await page.goto("/indents/00000000-0000-0000-0000-000000000000");
    await expect(page.getByText("Indent not found")).toBeVisible();
    await shot(page, info, "36-not-found");
  });
});
