# Secure Portal: Spring Boot + React + Keycloak SSO

Single sign-on demo with OAuth2 / OpenID Connect (Authorization Code + PKCE),
role-based access control enforced in a Spring Boot API, and optional MFA in Keycloak.

## Stack

- Java 21, Spring Boot 4.2, Spring Security 7 (JWT resource server)
- React 19 + TypeScript (Vite), react-oidc-context
- Keycloak 26 (Docker)
- JUnit 5 + spring-security-test

## What it shows

- Login through Keycloak with PKCE (public client, no secret in the browser)
- Keycloak realm roles mapped to Spring Security roles
- `/api/admin/**` returns **403** for non-admins, enforced on the server, not just hidden in the UI
- MFA (TOTP) can be switched on in Keycloak with no code changes
- Security tests for the 401 and 403 cases

## Screenshots

| Keycloak login | alice (user): admin API returns 403 | bob (admin): admin API returns 200 |
|---|---|---|
| ![Keycloak login](docs/keycloak-login.jpg) | ![alice gets 403](docs/alice-403.jpg) | ![bob gets 200](docs/bob-200.jpg) |

## How it works

1. The React app sends the user to Keycloak's login page (Authorization Code + PKCE).
2. Keycloak returns an access token (JWT) with the user's realm roles.
3. React calls the API with `Authorization: Bearer <token>`.
4. Spring Boot checks the token signature with Keycloak's public keys and maps `realm_access.roles` to `ROLE_*`.
5. The API answers 200, 401 (no or bad token) or 403 (wrong role).

## Run it locally

Requirements: Docker Desktop, JDK 21, Maven 3.9+, Node.js 22+.

```bash
# 1. Keycloak on http://localhost:8180 (imports realm "portal" with demo users)
docker compose up -d

# 2. API on http://localhost:8080
cd backend
mvn spring-boot:run

# 3. React app on http://localhost:5173
cd frontend
npm install
npm run dev
```

### Run Keycloak without Docker

Download the Keycloak ZIP from keycloak.org, unzip it, copy `keycloak/portal-realm.json`
into its `data/import` folder, then (with Java 21):

```bash
# Windows: bin\kc.bat ... (set the two variables with "set" instead of "export")
export KC_BOOTSTRAP_ADMIN_USERNAME=admin KC_BOOTSTRAP_ADMIN_PASSWORD=admin
bin/kc.sh start-dev --http-port=8180 --import-realm
```

### Demo users (local demo only)

| User  | Password          | Roles       |
|-------|-------------------|-------------|
| alice | `alice-demo-pass` | user        |
| bob   | `bob-demo-pass`   | user, admin |

Keycloak admin console: http://localhost:8180 with `admin` / `admin` (local only).

## Endpoints

| Endpoint                | No token | alice (user) | bob (admin) |
|-------------------------|----------|--------------|-------------|
| `GET /api/public/hello` | 200      | 200          | 200         |
| `GET /api/me`           | 401      | 200          | 200         |
| `GET /api/admin/stats`  | 401      | **403**      | **200**     |

## Tests

```bash
cd backend
mvn test
```

The tests use `spring-security-test` to create signed-in users, so Keycloak does not need to be running.

## Turn on MFA

Keycloak admin console > realm `portal` > Users > bob > Required user actions > **Configure OTP**.
On the next login, bob scans a QR code with Google or Microsoft Authenticator.

## Production notes

- Run Keycloak in `start` mode with a real database and HTTPS.
- Restrict CORS to real domains and keep secrets in environment variables.
- Remove the demo users and change the admin password.
