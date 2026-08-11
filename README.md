# Credit Card Fraud Detection

A full-stack fraud detection and card management system, with a public marketing landing page at `/` and the authenticated app starting at `/login`.

## Architecture

- **Frontend** — Angular 21 (standalone components, Angular Material)
- **Backend** — Spring Boot 3 / Java 21 (Maven), JWT authentication, Flyway migrations, Gmail SMTP email notifications, Gemini-based AI service
- **Database** — PostgreSQL

```
                ┌────────────┐        /api/*        ┌────────────┐        JDBC        ┌────────────┐
  Browser ───▶  │  frontend  │ ───────proxy────────▶ │  backend   │ ──────────────────▶│  postgres  │
                │ (nginx:80) │                        │ (Spring:8080)                   │   :5432    │
                └────────────┘                        └────────────┘                    └────────────┘
```

## Docker Architecture

- **backend/Dockerfile** — multi-stage build: `eclipse-temurin:21-jdk-alpine` builds the jar with the Maven wrapper, `eclipse-temurin:21-jre-alpine` runs it as a non-root user. Exposes `8080`.
- **frontend/Dockerfile** — multi-stage build: `node:20-alpine` runs `ng build --configuration production`, `nginx:alpine` serves the compiled static files. Exposes `80`.
- **frontend/nginx.conf** — SPA fallback routing, gzip compression, long-lived caching for hashed static assets, and a reverse proxy from `/api/` to the `backend` service.
- **docker-compose.yml** — wires up `postgres`, `backend`, and `frontend` on an internal bridge network (`cc-network`), with a named volume (`postgres_data`) for database persistence, health checks, and `restart: unless-stopped` policies. The backend connects to Postgres using the Docker service name `postgres`, not `localhost`.

## Environment Variables

All secrets and environment-specific values are supplied via env vars — nothing sensitive is hardcoded in `application.properties` or the Angular environment files.

| Variable | Used by | Description |
|---|---|---|
| `POSTGRES_DB` | postgres, backend | Database name |
| `POSTGRES_USER` | postgres, backend | Database user |
| `POSTGRES_PASSWORD` | postgres, backend | Database password |
| `DB_URL` | backend (standalone only) | Full JDBC URL when running outside docker-compose |
| `DB_USERNAME` | backend (standalone only) | DB username when running outside docker-compose |
| `DB_PASSWORD` | backend (standalone only) | DB password when running outside docker-compose |
| `SERVER_PORT` | backend | Port the backend listens on (default `8080`) |
| `JWT_SECRET` | backend | Signing key for JWTs |
| `JWT_EXPIRATION` | backend | Token lifetime in ms |
| `MAIL_USERNAME` | backend | Gmail SMTP username |
| `MAIL_PASSWORD` | backend | Gmail SMTP app password |
| `GEMINI_API_KEY` | backend | Gemini API key for the AI service |
| `ADMIN_BOOTSTRAP_TOKEN` | backend | Optional. When set, claiming the first administrator additionally requires this token. Leave unset for first-requester-wins. |

The frontend has no runtime env vars — it calls the API via the relative path `/api`, which nginx proxies to the `backend` container. See [`frontend/.env.example`](frontend/.env.example).

### Creating your `.env`

```bash
cp backend/.env.example backend/.env
cp .env.example .env
```

Then fill in real values in both files. `backend/.env` supplies the backend container's runtime env vars; the root `.env` supplies `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` used for variable interpolation inside `docker-compose.yml` itself (Docker Compose auto-loads a root-level `.env` for this; an `env_file:` on a service does not cover it). Keep the Postgres values in both files in sync. Neither file is committed.

## Roles & Administrator Access

Three roles: `CUSTOMER` (default for every signup), `ADMIN`, and `SUPER_ADMIN`.
`SUPER_ADMIN` implies `ADMIN` through a role hierarchy declared once in
`RoleHierarchyConfig`, so authorization rules only ever need to ask for `ADMIN`.

**Roles are assigned exclusively by the server.** Registration has no role field, and a
`role` sent in a signup body is ignored.

### Bootstrapping the first administrator

A fresh deployment has no administrators. The first authenticated user to call
`POST /api/admin-access/request` becomes the `SUPER_ADMIN`. This happens **once for the
lifetime of the database** — a partial unique index guarantees a second bootstrap row can
never be inserted, so the window cannot be re-opened by removing all administrators.

Set `ADMIN_BOOTSTRAP_TOKEN` if you want that first claim to also require a shared secret.

### After bootstrap

1. User registers (becomes `CUSTOMER`).
2. User requests admin access → status `PENDING`; their role does **not** change.
3. An existing administrator approves, rejects, or later revokes.

Approvals and revocations take effect on the **next request** — authorities are read from
the database on every call, never from the JWT claim, so a revoked administrator cannot
keep using an unexpired token.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | `/api/auth/me` | authenticated | Current identity/role from the database |
| GET | `/api/admin-access/status` | authenticated | My role, request state, bootstrap availability |
| POST | `/api/admin-access/request` | authenticated | Claim bootstrap, or open a pending request |
| GET | `/api/admin/access-requests` | admin | List requests (`?status=PENDING`) |
| POST | `/api/admin/access-requests/{id}/approve` | admin | Approve → target becomes `ADMIN` |
| POST | `/api/admin/access-requests/{id}/reject` | admin | Reject, role unchanged |
| POST | `/api/admin/access-requests/users/{userId}/revoke` | admin | Revoke → target becomes `CUSTOMER` |

Enforced invariants: no self-approval, no self-revocation, no deciding an already-decided
request, at most one pending request per user, the last remaining administrator cannot be
revoked, and only a `SUPER_ADMIN` may revoke another `SUPER_ADMIN`.

In the UI, customers get an **Admin Access** page to request and track status;
administrators get an **Admin Requests** page to approve, reject, and revoke.

## Running Locally (without Docker)

Backend:
```bash
cd backend
# export the variables in backend/.env into your shell, or configure them
# in your IDE's run configuration, then:
./mvnw spring-boot:run
```

Frontend:
```bash
cd frontend
npm install
npm start
```

The frontend dev server runs on `http://localhost:4200` and calls the backend directly at `http://localhost:8080/api` (see `src/environments/environment.ts`). A local PostgreSQL instance must be running and match `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`.

## Running with Docker

1. Create `backend/.env` from `backend/.env.example` (see above).
2. Build the images:
   ```bash
   docker compose build
   ```
3. Start the stack:
   ```bash
   docker compose up -d
   ```
4. Open the app at `http://localhost` (frontend, port 80). The backend is reachable at `http://localhost:8080` if needed directly.

Flyway migrations run automatically on backend startup against the `postgres` container, and data persists across restarts in the `postgres_data` named volume.

### Useful Docker Commands

```bash
# Build all images
docker compose build

# Start the stack in the background
docker compose up -d

# Tail logs for all services
docker compose logs -f

# Tail logs for a single service
docker compose logs -f backend

# Stop and remove containers (keeps the postgres_data volume)
docker compose down

# Stop and remove containers AND the postgres_data volume (destroys data)
docker compose down -v

# Rebuild a single service after a code change
docker compose build backend && docker compose up -d backend
```
