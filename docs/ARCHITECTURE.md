# Architecture

## System boundaries

TripLedger is a modular monolith. It runs as one Spring Boot API and one React application, with MySQL as the durable store. That gives the code explicit business ownership while keeping local setup and deployment understandable.

```mermaid
flowchart TB
  User[Employee or manager browser]
  Web[React 19 feature modules]
  Proxy[Nginx reverse proxy]
  API[Spring Boot REST and session security]
  subgraph Business modules
    Identity[identity]
    Travel[travel]
    Expense[expense and policy]
    Queue[approvals]
    Workspace[workspace queries]
    Audit[audit]
  end
  DB[(MySQL)]
  Migrations[Flyway migrations]
  User --> Web --> Proxy --> API
  API --> Identity
  API --> Travel
  API --> Expense
  API --> Queue
  API --> Workspace
  Identity --> DB
  Travel --> DB
  Expense --> DB
  Queue --> DB
  Workspace --> DB
  Audit --> DB
  Travel --> Audit
  Expense --> Audit
  Migrations --> DB
```

## Backend module structure

Each feature uses four visible layers:

```text
<feature>/
  api/              HTTP controllers and request/response DTOs
  application/      use cases and workflow orchestration
  domain/           persistent domain objects and state enums
  infrastructure/   Spring Data repositories
```

- `identity` owns accounts, login lookup, and reusable ownership/role decisions.
- `travel` owns trip states and trip request/decision use cases.
- `expense` owns claims, policy evaluation, approval, and reimbursement.
- `approvals` combines pending items into a manager-facing queue.
- `workspace` composes dashboard and report read models across features.
- `audit` writes and reads timestamped decision events.
- `shared` contains small cross-feature contracts and common error/currency rules.
- `platform` contains framework wiring and opt-in sample data.

Controllers translate HTTP inputs and authenticated principals. Application services enforce workflow rules and transact writes. Entities are mapped to response records so persistence objects do not become the public API. `AccessPolicy` centralizes manager and owner checks. A successful trip or expense decision writes its audit record in the same Spring transaction.

## Workflow and state transitions

```mermaid
stateDiagram-v2
  [*] --> PENDING_APPROVAL: trip requested
  PENDING_APPROVAL --> APPROVED: manager approves
  PENDING_APPROVAL --> REJECTED: manager rejects with reason
  PENDING_APPROVAL --> CANCELLED: owner or manager cancels
  APPROVED --> CANCELLED: owner or manager cancels
  APPROVED --> COMPLETED: owner or manager completes
```

```mermaid
stateDiagram-v2
  [*] --> PENDING: expense submitted and policy checked
  PENDING --> APPROVED: manager approves
  PENDING --> REJECTED: manager rejects with reason
  APPROVED --> REIMBURSED: manager records reimbursement
```

Out-of-policy claims remain reviewable but require an override note to approve. Rejections also require a reason. Services reject invalid transitions with a conflict response rather than silently rewriting state.

## Persistence and profiles

- `demo`: H2 in-memory database, create/drop schema, and grouped sample-data seeding for local development.
- `mysql`: MySQL connection settings, Flyway schema migrations, and Hibernate schema validation.
- `seed-demo`: explicitly adds sample users, trips, claims and audit events. Compose enables it for a showcase database.

MySQL schema changes live under `backend/src/main/resources/db/migration/mysql`. The container stack uses a named volume, so restarting containers does not erase the local demo database.

```mermaid
erDiagram
  USERS ||--o{ TRIPS : requests
  USERS ||--o{ EXPENSES : submits
  TRIPS o|--o{ EXPENSES : groups
  USERS {
    bigint id PK
    string email UK
    string role
    string department
  }
  TRIPS {
    bigint id PK
    bigint owner_id FK
    date start_date
    date end_date
    decimal budget
    string status
  }
  EXPENSES {
    bigint id PK
    bigint owner_id FK
    bigint trip_id FK
    decimal amount
    string category
    string status
    boolean policy_flag
  }
  AUDIT_EVENTS {
    bigint id PK
    bigint actor_id
    string entity_type
    bigint entity_id
    datetime created_at
  }
```

The migration adds indexes for employee trip/claim history, manager queues by status, and recent audit lookup. Audit events retain actor/entity identifiers as a historical record instead of depending on live entity relationships.

## Frontend boundaries

`frontend/src/features` owns page-level UI by business area. `components` contains shared visual elements and request dialogs. `lib/formatters.js` provides the API fetch helper, date formatting, currency formatting and status labels. `App.jsx` coordinates session state, navigation, refreshes, action callbacks and modals; feature pages receive data and callbacks through props.

## Operational path

Docker Compose starts MySQL, waits for database health, starts the API, and serves the compiled SPA through Nginx. Nginx sends `/api` and `/actuator` traffic to the API; browser requests stay same-origin in the container deployment. The API exposes an Actuator health endpoint used by Compose before Nginx starts.

## Next production steps

The demo intentionally leaves some infrastructure concerns as extension points: CSRF protection for the session-based SPA, external identity provider integration, uploaded receipt storage, multi-currency conversion, payment execution, pagination for large queues, and concurrency control for simultaneous approvals.
