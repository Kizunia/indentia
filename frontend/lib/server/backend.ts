import "server-only";
import { notFound, redirect } from "next/navigation";
import { connection } from "next/server";
import { getConfig } from "./config";
import { readToken } from "./session";

/** A ProblemDetail answer from Spring (docs/plan/contracts/errors.md), or a plain failure. */
export class BackendError extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
    readonly fieldErrors?: Record<string, string>,
    readonly requestId?: string,
  ) {
    super(message);
    this.name = "BackendError";
  }
}

type Init = Omit<RequestInit, "body"> & { json?: unknown };

/** Builds a BackendError from a failed response; never throws. */
export async function errorFromResponse(res: Response): Promise<BackendError> {
  try {
    const body = await res.json();
    return new BackendError(
      res.status,
      typeof body?.code === "string" ? body.code : "INTERNAL",
      typeof body?.detail === "string" ? body.detail : "Something went wrong. Please try again.",
      body?.fieldErrors,
      typeof body?.requestId === "string" ? body.requestId : undefined,
    );
  } catch {
    return new BackendError(res.status, "INTERNAL", "Something went wrong. Please try again.");
  }
}

/**
 * Calls the Spring API as the signed-in user (Bearer from the session cookie). Never cached: pages always show
 * the current data. Throws BackendError for any non-2xx answer; a refused connection is a plain Error.
 */
export async function backendFetch<T>(path: string, { json, headers, ...init }: Init = {}): Promise<T> {
  await connection(); // user data: always render at request time
  const token = await readToken();
  const res = await fetch(getConfig().backendUrl + path, {
    ...init,
    cache: "no-store",
    headers: {
      Accept: "application/json",
      ...(json !== undefined ? { "Content-Type": "application/json" } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...headers,
    },
    body: json !== undefined ? JSON.stringify(json) : undefined,
  });
  if (!res.ok) throw await errorFromResponse(res);
  return (res.status === 204 ? undefined : await res.json()) as T;
}

/**
 * Runs page data loading and maps the backend's answer to the standard pages (docs/plan task 5):
 * 401 sends to /login, 403 to /forbidden, 404 to notFound(); anything else reaches error.tsx.
 */
export async function guarded<T>(run: () => Promise<T>): Promise<T> {
  try {
    return await run();
  } catch (err) {
    if (err instanceof BackendError) {
      if (err.status === 401) redirect("/login?expired=1");
      if (err.status === 403) redirect("/forbidden");
      if (err.status === 404) notFound();
    }
    throw err;
  }
}
