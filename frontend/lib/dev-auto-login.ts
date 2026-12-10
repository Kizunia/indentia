// Dev auto sign-in must be impossible in production (phase 5 security pass).
type Env = Record<string, string | undefined>;

/** True only outside production and only when the flag is on. proxy.ts uses this, so a mistake in the environment cannot enable it. */
export function devAutoLoginEnabled(env: Env): boolean {
  return env.NODE_ENV !== "production" && env.INDENTIA_DEV_AUTO_LOGIN === "true";
}

/**
 * The "Signed in as (dev)" role switcher. Hidden by default, even in development: it appears only
 * outside production and only when INDENTIA_DEV_SWITCHER=true. Real sign-in is the normal way in.
 */
export function devSwitcherEnabled(env: Env): boolean {
  return env.NODE_ENV !== "production" && env.INDENTIA_DEV_SWITCHER === "true";
}

/** Throws at startup when production is configured with the dev auto sign-in flag. */
export function assertDevAutoLoginSafe(env: Env): void {
  if (env.NODE_ENV === "production" && env.INDENTIA_DEV_AUTO_LOGIN === "true") {
    throw new Error("INDENTIA_DEV_AUTO_LOGIN=true is not allowed in production. Remove it or set it to false.");
  }
}
