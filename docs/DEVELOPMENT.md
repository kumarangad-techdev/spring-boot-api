# Development guide

## Prerequisites

- Java 17 and the checked-in Maven wrapper (or Maven 3.9+) for the API.
- Node.js 20.19+ and npm for the React/Vite application.
- Docker Desktop with Compose for the full MySQL stack.

## Local loop

Start the API from `backend` with `./mvnw spring-boot:run` on Unix or `./mvnw.cmd spring-boot:run` on Windows. The default H2 profile seeds sample data. Start Vite from `frontend` with `npm ci` followed by `npm run dev`; Vite proxies API calls to `localhost:8080`.

For a persistent stack, copy `.env.example` to `.env` and run `docker compose up --build` from the repository root. The MySQL profile applies Flyway migrations and Hibernate validates the resulting schema. The `seed-demo` profile is explicit in Compose.

## Build without running tests

```powershell
cd frontend
npm ci
npm run build
```

```powershell
cd backend
.\mvnw.cmd -DskipTests package
```

## Useful configuration

| Variable | Purpose |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | Select `mysql` and optionally `seed-demo` |
| `DB_URL` | JDBC URL; defaults to local TripLedger MySQL |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Database password |
| `PORT` | API port; defaults to 8080 |

Do not commit `.env` or deploy the sample credentials. The H2 profile is intended for quick portfolio demos, not concurrent persistent use.
