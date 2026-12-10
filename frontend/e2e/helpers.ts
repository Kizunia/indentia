import { expect, type Page, type TestInfo } from "@playwright/test";
import { mkdirSync } from "node:fs";
import path from "node:path";

export const USERS = {
  employee1: { email: "amit.patil@ex.com", password: "Emp1@1234", name: "Amit Patil" },
  employee2: { email: "neha.kulkarni@ex.com", password: "Emp2@1234", name: "Neha Kulkarni" },
  head: { email: "sneha.joshi@ex.com", password: "Head1@1234", name: "Sneha Joshi" },
  purchase: { email: "soham.kale@ex.com", password: "Purchase@1234", name: "Soham Kale" },
  store: { email: "vikram.rane@ex.com", password: "Store@1234", name: "Vikram Rane" },
  admin: { email: "rohit.deshmukh@ex.com", password: "Admin@1234", name: "Rohit Deshmukh" },
} as const;
export type UserKey = keyof typeof USERS;

// Screenshots for the user manual. Set E2E_SCREENSHOTS=1 to (re)write them.
const SHOT_DIR = process.env.E2E_SHOT_DIR ?? path.resolve(__dirname, "../../docs/guides/user-manual/screenshots");
export async function shot(page: Page, info: TestInfo, name: string, opts: { full?: boolean } = {}) {
  if (!process.env.E2E_SCREENSHOTS) return;
  mkdirSync(SHOT_DIR, { recursive: true });
  const prefix = info.project.name === "mobile" ? "m-" : "";
  await page.screenshot({ path: path.join(SHOT_DIR, `${prefix}${name}.png`), fullPage: opts.full ?? false });
}

export async function login(page: Page, who: UserKey) {
  const u = USERS[who];
  await page.context().clearCookies();
  await page.goto("/login");
  await page.getByLabel("Email").fill(u.email);
  await page.getByLabel("Password").fill(u.password);
  await page.getByRole("button", { name: /sign in/i }).click();
  await page.waitForURL("**/indents");
  await expect(page.getByRole("heading", { name: "Indents", exact: true })).toBeVisible();
}

/** Pick the first matching item from the Item Name list and fill the rest of the line. */
export async function addItem(page: Page, search: string, qty: string) {
  const name = page.getByRole("combobox", { name: /Item Name/ });
  await name.fill(search);
  // wait for the debounced search to replace the previous list
  const option = page.getByRole("listbox").getByRole("option", { name: new RegExp(search, "i") }).first();
  await option.click();
  await expect(page.getByLabel("Item Code")).not.toHaveValue("");
  await page.getByLabel("Required Quantity").fill(qty);
  const unit = page.getByLabel("Unit", { exact: true });
  if ((await unit.inputValue()) === "") await unit.selectOption({ index: 1 });
  await page.getByLabel("Required Date").fill(new Date(Date.now() + 7 * 864e5).toISOString().slice(0, 10));
  await page.getByRole("button", { name: "Add Item", exact: true }).click();
}
