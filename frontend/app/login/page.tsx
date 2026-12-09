import LoginForm from "@/components/layout/LoginForm";

export const metadata = { title: "Sign in · Organize Indent System" };

type SearchParams = Promise<Record<string, string | string[] | undefined>>;

// R7: the form posts to the Next BFF, which stores the JWT in an httpOnly cookie. People who were sent here
// because their session is missing or expired see the old "not signed in" wording.
export default async function LoginPage({ searchParams }: { searchParams: SearchParams }) {
  const { expired } = await searchParams;
  return (
    <div className="mx-auto max-w-sm p-8">
      <h1 className="text-xl font-bold">{expired ? "You are not signed in" : "Sign in"}</h1>
      <p className="mt-2 text-[var(--ink-soft)]">{expired ? "Please sign in and try again." : "Use your work email and password."}</p>
      <LoginForm />
    </div>
  );
}
