"use client";

import { useRouter } from "next/navigation";
import { useId, useState } from "react";
import { ApiError, apiFetch, toApiError } from "@/lib/client/api";
import Field from "@/components/ui/Field";

// Login form. A wrong password is the one error shown in plain words; the details of anything else stay in the
// standard error text (FR-22).
export default function LoginForm() {
  const id = useId();
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      await apiFetch("/api/session/login", { method: "POST", json: { email: email.trim(), password } });
      router.push("/indents");
      router.refresh();
    } catch (err) {
      const apiError: ApiError = toApiError(err);
      setError(apiError.status === 401 ? "Email or password is incorrect." : apiError.message);
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} className="mt-5 space-y-4" noValidate>
      <Field id={`${id}-email`} label="Email" required>
        <input id={`${id}-email`} className="input" type="email" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} required />
      </Field>
      <Field id={`${id}-password`} label="Password" required>
        <input id={`${id}-password`} className="input" type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} required />
      </Field>
      {error && (
        <p role="alert" className="text-[13px] text-[var(--red)]">
          {error}
        </p>
      )}
      <button type="submit" className="btn btn-primary w-full" disabled={busy || !email || !password}>
        {busy ? "Signing in…" : "Sign in"}
      </button>
    </form>
  );
}
