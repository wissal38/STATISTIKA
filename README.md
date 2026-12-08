# STATISTIKA

STATISTIKA is a port-traffic statistics application for importing, cleaning, and
analyzing port and vessel data. It includes a Spring Boot API and an Angular
frontend.

## Project structure

- `backend/` — Java 17 / Spring Boot REST API, JPA persistence, and H2 local database.
- `statistika-frontend/` — Angular 17 web application.
- `src/` — additional frontend source files.
- `diagramme-classe.puml` and `diagramme-use-case.puml` — PlantUML diagrams.
- `README_AUTH.md` — authentication and local-secret notes.

## Requirements

- JDK 17 or newer
- Maven
- Node.js and npm

## Run locally

### Backend

In PowerShell, from the repository root, set a local JWT key and (optionally) a
local demo-account password. The demo password is shared by the seeded demo
accounts; use this only for local development.

```powershell
cd .\backend
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:INITIAL_USERS_PASSWORD = Read-Host "Local demo-account password"
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. If `INITIAL_USERS_PASSWORD` is not
set, the application does not create demo users. Local database files are kept
under `backend/data/` and are excluded from Git.

### Frontend

Open a second PowerShell window at the repository root:

```powershell
cd .\statistika-frontend
npm install
npm start
```

The application is available at `http://localhost:4200` and uses the local API
at `http://localhost:8080`.

## Build

```powershell
# Backend
cd .\backend
mvn -DskipTests package

# Frontend (from the repository root)
cd ..\statistika-frontend
npm run build
```

Do not commit passwords, JWT keys, `.env` files, local databases, or build
artifacts. Configure secrets through environment variables instead.
