# Network Device Monitoring Service

A full-stack implementation of the BCS assignment with separate backend and frontend directories.

## Assumptions and Considerations

- Device identifiers are generated as UUIDs by the backend.
- A device with no status reports is treated as stale.
- Stale threshold is fixed at 15 minutes from current server time.
- Status report timestamp can be supplied by client; if omitted, backend uses server UTC time.
- Current status is derived from the latest report per device.

## Project Structure

- `backend`: Java 17 Spring Boot API, PostgreSQL persistence, Flyway migrations, tests.
- `frontend`: Next.js + TypeScript web UI.

## Backend Setup (PostgreSQL)

### 1) Configure env vars

Use these values (defaulted in the application config):

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=postgres
DB_USER=postgres
DB_PASSWORD=postgres
```

You can set these in your shell or copy `backend/.env.example`.

### 2) Run backend

```bash
cd backend
mvn spring-boot:run
```

Backend base URL: `http://localhost:8080`

## Frontend Setup (Next.js)

### 1) Configure frontend env

Copy `frontend/.env.local.example` to `.env.local` and set:

```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api
```

### 2) Run frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:3000`

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/devices` | List all devices with current status, last report timestamp, and stale indicator |
| `POST` | `/api/devices` | Register a new device |
| `GET` | `/api/devices/{deviceId}` | Get device details with latest 20 status reports |
| `PATCH` | `/api/devices/{deviceId}` | Update device fields (`deviceName`, `deviceType`, `host`, `location`) |
| `POST` | `/api/devices/{deviceId}/status-reports` | Submit a status report for a device |

## Database Migration

Flyway migration is in:

- `backend/src/main/resources/db/migration/V1__create_tables.sql`

## Tests

```bash
cd backend
mvn test
```
