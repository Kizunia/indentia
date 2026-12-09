// Dev auto sign-in must be impossible in production (phase 5 security pass).
type Env = Record<string, string | undefined>;

/** True only outside production and only when the flag is on. proxy.ts uses this, so a mistake in the environment cannot enable it. */
export function devAutoLoginEnabled(env: Env): boolean {
  return env.NODE_ENV !== "production" && env.INDENTIA_DEV_AUTO_LOGIN === "true";
}

/** Throws at startup when production is configured with the dev auto sign-in flag. */
export function assertDevAutoLoginSafe(env: Env): void {
  if (env.NODE_ENV === "production" && env.INDENTIA_DEV_AUTO_LOGIN === "true") {
    throw new Error("INDENTIA_DEV_AUTO_LOGIN=true is not allowed in production. Remove it or set it to false.");
  }
}
