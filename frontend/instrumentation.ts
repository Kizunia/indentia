import { assertDevAutoLoginSafe } from "@/lib/dev-auto-login";

// Runs once when the server starts: refuse to start in production with the dev auto sign-in switched on.
export function register() {
  assertDevAutoLoginSafe(process.env);
}
