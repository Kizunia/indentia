import "server-only";

// The only server configuration the frontend needs (docs/plan/contracts/configuration.md).
// Read at request time so a changed environment needs a restart, not a rebuild.
export function getConfig() {
  return {
    backendUrl: (process.env.BACKEND_URL ?? "http://localhost:8080").replace(/\/+$/, ""),
    devAutoLogin: process.env.INDENTIA_DEV_AUTO_LOGIN === "true",
    cookieSecure: process.env.SESSION_COOKIE_SECURE === "true",
  };
}
