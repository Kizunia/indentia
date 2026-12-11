import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "@playwright/test";
import { login } from "./helpers";

async function audit(page: Page) {
  const results = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"]).analyze();
  const bad = results.violations.filter((v) => v.impact === "serious" || v.impact === "critical");
  expect(bad.map((v) => `${v.id}: ${v.help} (${v.nodes.length})`)).toEqual([]);
}

test.describe("accessibility (axe, WCAG 2.1 A/AA: no serious or critical issues)", () => {
  test("login", async ({ page }) => {
    await page.context().clearCookies();
    await page.goto("/login");
    await audit(page);
  });

  test("list, new indent and detail", async ({ page }) => {
    await login(page, "admin");
    await audit(page);
    await page.goto("/indents/new");
    await expect(page.getByRole("heading", { name: "New Indent" })).toBeVisible();
    await audit(page);
    await page.goto("/indents");
    await page.locator("tbody a").first().click();
    await expect(page.getByText("Indent Details")).toBeVisible();
    await audit(page);
  });
});
