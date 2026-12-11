import "server-only";
import { cache } from "react";
import { redirect } from "next/navigation";
import type { Session } from "@/lib/types";
import { BackendError, backendFetch } from "./backend";
import { readToken } from "./session";

/** The signed-in user and their actions (GET /api/me), once per request. Null when not signed in. */
export const getSession = cache(async (): Promise<Session | null> => {
  if (!(await readToken())) return null;
  try {
    return await backendFetch<Session>("/api/me");
  } catch (err) {
    if (err instanceof BackendError && err.status === 401) return null; // expired or invalid token
    throw err;
  }
});

/** For pages: the session, or a redirect to /login. */
export async function requireSession(): Promise<Session> {
  const session = await getSession();
  if (!session) redirect("/login?expired=1");
  return session;
}

/** Whether the session allows an action such as "indent.create". The server still checks every request. */
export const can = (session: Session | null, action: string): boolean => !!session?.actions.includes(action);
