import { devSwitcherEnabled } from "@/lib/dev-auto-login";
import { can, getSession } from "@/lib/server/current-user";
import DevUserSwitcher from "./DevUserSwitcher";
import SideNav, { type NavLink } from "./SideNav";

const roleLabel = (role: string) =>
  role
    .toLowerCase()
    .split("_")
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(" ");

// Server part of the navigation: reads the signed-in user once and passes only
// the links they can use (the server still checks every request).
export default async function AppNav() {
  const session = await getSession();
  const links: NavLink[] = [];
  if (can(session, "indent.view")) links.push({ href: "/indents", label: "All Indents" });
  if (can(session, "indent.create")) links.push({ href: "/indents/new", label: "New Indent" });
  const userLabel = session
    ? `${session.user.name} · ${session.user.roles.map(roleLabel).join(", ") || "No role"}`
    : "Not signed in";
  return (
    <SideNav links={links} userLabel={userLabel} signedIn={Boolean(session)}>
      {devSwitcherEnabled(process.env) && <DevUserSwitcher />}
    </SideNav>
  );
}

/** Shown while the user is being read. */
export function NavFallback() {
  return <aside className="no-print bg-[var(--navy)] md:sticky md:top-0 md:h-screen md:w-56 md:self-start" aria-hidden="true" />;
}
