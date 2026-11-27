# TripLedger

**A corporate travel and expense management platform built with Spring Boot, MySQL, React and Docker.**

TripLedger follows requests from trip planning through manager approval, connects expense claims to approved travel, checks category limits, records reimbursement decisions, and keeps an audit trail for the workspace.

## Product capabilities

- Role-aware employee and manager workspaces with session authentication and BCrypt password storage.
- Trip lifecycle: request, approve, decline with a reason, cancel, and complete.
- Expense lifecycle: submit claims and receipt links, attach approved trips, run policy checks, approve with an exception note, decline, and reimburse.
- Manager approval inbox for trips and expenses, including out-of-policy claims.
- Workspace dashboard, recent activity, monthly/category/department reports, and CSV export.
- Per-claim travel policy limits and ownership checks on employee data.
- Audit events recorded alongside workflow updates.
- H2 demo profile for quick local exploration and MySQL with Flyway migrations for the container stack.
- Health endpoint, consistent API error responses, request validation, and Docker health checks.

## Architecture

```mermaid
flowchart LR
  Browser[React feature workspace] -->|/api via Nginx| API[Spring Boot REST API]
  API --> Identity[Identity module]
  API --> Travel[Travel module]
  API --> Expense[Expense and policy modules]
  API --> Workspace[Dashboard and reporting]
  API --> Audit[Audit module]
  Identity --> DB[(MySQL 8.4)]
  Travel --> DB
  Expense --> DB
  Workspace --> DB
  Audit --> DB
  Flyway[Flyway schema migrations] --> DB
```

The backend is a **modular monolith**: each business area owns its API, application service, domain model, and persistence adapter. This keeps business boundaries visible without adding distributed-system overhead to a portfolio-scale product. The browser is also split by feature, with shared UI and formatting modules.

See [Architecture](docs/ARCHITECTURE.md), [API reference](docs/API.md), [Development guide](docs/DEVELOPMENT.md), and [Interview walkthrough](docs/INTERVIEW_WALKTHROUGH.md) for the design tour. Key trade-offs are recorded in `docs/adr`.

## Repository layout

```text
backend/src/main/java/com/tripledger/
  identity/      authentication, user identity, ownership and role rules
  travel/        trip request and lifecycle
  expense/       claims, policy evaluation and reimbursement
  approvals/     manager inbox
  workspace/     dashboard and report queries
  audit/         immutable activity records
  shared/        cross-feature currency, DTO and error contracts
  platform/      Spring configuration and demo data
frontend/src/
  features/      auth, dashboard, trips, expenses, approvals, reports, policies
  components/    shared UI and request dialogs
  lib/           API client and formatting helpers
docs/            architecture, API, development and interview notes
scripts/         Windows demo start/stop helpers
```

## Run the demo

### Docker Compose: full stack with persistent MySQL

Requirements: Docker Desktop with Compose.

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open **http://localhost:5173**. The stack starts MySQL, waits for its health check, applies Flyway migrations, starts the API, and then serves the React application behind Nginx. Sample accounts and data are loaded by the explicit `seed-demo` profile. Demo credentials are in the table below. The local `.env` file is ignored by Git.

Stop the services with `docker compose down`. The named MySQL volume remains so data survives a normal stop/start cycle. To launch from PowerShell, use `scripts/start-demo.ps1` and `scripts/stop-demo.ps1`.

### Local development: H2 and Vite

Requirements: Java 17+ and Node.js 20.19+. The checked-in Maven wrapper downloads and uses the project Maven version.

Terminal 1:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Terminal 2:

```powershell
cd frontend
npm ci
npm run dev
```

Open **http://localhost:5173**. The default `demo` profile groups in `seed-demo`, so the in-memory H2 workspace loads automatically. Vite proxies `/api` requests to port 8080.

### Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Manager / admin | alex@tripledger.io | Travel@123 |
| Employee | aarav@tripledger.io | Travel@123 |
| Employee | simran@tripledger.io | Travel@123 |

The sample trips use dates relative to startup so the dashboard remains useful during a live walkthrough.

## Build commands

```powershell
cd frontend
npm ci
npm run build
```

```powershell
cd backend
.\mvnw.cmd -DskipTests package
```

The backend requires JDK 17. The MySQL profile validates the Flyway-managed schema instead of changing it automatically. To use it outside Compose, provide `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` and activate `mysql`; include `seed-demo` only for a disposable demonstration database.

## API overview

All application routes are under `/api`. Login and registration are public; other application routes require an authenticated session.

| Method | Route | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Create an employee account |
| POST | `/api/auth/login` | Sign in and create a session |
| GET | `/api/auth/me` | Return the current account |
| POST | `/api/auth/logout` | End the session |
| GET, POST | `/api/trips` | List visible trips or submit a request |
| POST | `/api/trips/{id}/approve`, `/reject` | Manager trip decisions |
| POST | `/api/trips/{id}/cancel`, `/complete` | Update an owned trip |
| GET, POST | `/api/expenses` | List claims or submit an expense |
| POST | `/api/expenses/{id}/approve`, `/reject` | Manager expense decisions |
| POST | `/api/expenses/{id}/reimburse` | Record reimbursement |
| GET | `/api/approvals` | Manager review queue |
| GET | `/api/dashboard`, `/api/reports` | Workspace metrics and spend reports |
| GET | `/api/policies`, `/api/activity` | Policy rules and recent audit events |
| GET | `/actuator/health` | Service health |

See [docs/API.md](docs/API.md) for the route details and workflow behavior.

## Portfolio walkthrough

1. Sign in as Alex and review the pending trip and expense queues.
2. Approve the Hyderabad request; sign in as Aarav and submit another trip.
3. Submit a Meals claim above the policy cap and show that it is flagged.
4. Sign back in as Alex, approve with an override note, and mark the claim reimbursed.
5. Show employee-scoped data, dashboard activity, department/category reports, and CSV export.
6. Explain how the workflow services, access policy, and audit writer cooperate in one transaction.

TripLedger is a portfolio demo. Receipt documents are represented by URLs, currency is INR-only, and booking, foreign exchange and payment integrations are not connected.
