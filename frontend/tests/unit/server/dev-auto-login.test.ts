import { describe, expect, it } from "vitest";
import { assertDevAutoLoginSafe, devAutoLoginEnabled } from "@/lib/dev-auto-login";

describe("dev auto sign-in guard", () => {
  it("is enabled only outside production with the flag on", () => {
    expect(devAutoLoginEnabled({ NODE_ENV: "development", INDENTIA_DEV_AUTO_LOGIN: "true" })).toBe(true);
    expect(devAutoLoginEnabled({ NODE_ENV: "development", INDENTIA_DEV_AUTO_LOGIN: "false" })).toBe(false);
    expect(devAutoLoginEnabled({ NODE_ENV: "development" })).toBe(false);
    expect(devAutoLoginEnabled({ NODE_ENV: "production", INDENTIA_DEV_AUTO_LOGIN: "true" })).toBe(false);
  });
  it("refuses to start in production with the flag on", () => {
    expect(() => assertDevAutoLoginSafe({ NODE_ENV: "production", INDENTIA_DEV_AUTO_LOGIN: "true" })).toThrow(/not allowed in production/);
    expect(() => assertDevAutoLoginSafe({ NODE_ENV: "production", INDENTIA_DEV_AUTO_LOGIN: "false" })).not.toThrow();
    expect(() => assertDevAutoLoginSafe({ NODE_ENV: "development", INDENTIA_DEV_AUTO_LOGIN: "true" })).not.toThrow();
  });
});
