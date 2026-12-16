import { useState } from "react";
import { useAuth } from "react-oidc-context";

const API = "http://localhost:8080/api";

type Me = { username: string; email: string; roles: string[] };

export default function App() {
  const auth = useAuth();
  const [me, setMe] = useState<Me | null>(null);
  const [output, setOutput] = useState("");

  async function callApi(path: string) {
    const headers: HeadersInit = auth.user
      ? { Authorization: `Bearer ${auth.user.access_token}` }
      : {};
    try {
      const res = await fetch(`${API}${path}`, { headers });
      const text = await res.text();
      setOutput(`${res.status} ${path}\n${text}`);
      return res.ok ? JSON.parse(text) : null;
    } catch {
      setOutput(`Could not reach ${API}${path}. Is the Spring Boot API running?`);
      return null;
    }
  }

  if (auth.isLoading) return <p className="page">Loading...</p>;
  if (auth.error) return <p className="page">Login error: {auth.error.message}</p>;

  return (
    <main className="page">
      <h1>Secure Portal</h1>
      <p className="subtitle">Spring Boot API + React, secured with Keycloak SSO</p>

      {auth.isAuthenticated ? (
        <section>
          <p>
            Signed in as <b>{auth.user?.profile.preferred_username}</b>
          </p>
          <div className="buttons">
            <button onClick={async () => setMe(await callApi("/me"))}>My profile</button>
            <button onClick={() => callApi("/admin/stats")}>Admin stats</button>
            <button className="secondary" onClick={() => auth.signoutRedirect()}>
              Log out
            </button>
          </div>
          {me && <p>Roles: {me.roles.join(", ")}</p>}
        </section>
      ) : (
        <button onClick={() => auth.signinRedirect()}>Log in with Keycloak</button>
      )}

      <div className="buttons">
        <button className="secondary" onClick={() => callApi("/public/hello")}>
          Call public API
        </button>
      </div>

      <pre className="output">{output || "API responses appear here."}</pre>
    </main>
  );
}
