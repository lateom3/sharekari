# ShareKari

No-login, link-based file sharing app built with **Spring Boot 3 (Java 21, Maven)** and **React (Vite)**.

Anyone with a room link (`/r/<roomId>`) can upload and download files until the room expires.

## Project Structure

- `backend/` — Spring Boot REST API with Flyway migrations, H2 (`dev`) / PostgreSQL (`prod`), local signed storage (`dev`) / S3 or Cloudflare R2 presigned URLs (`prod`), rate limiting, scheduled cleanup, and a disabled-by-default `media/` extension point for future MP3/MP4 import jobs.
- `frontend/` — React + Vite UI with drag-and-drop multi-upload progress bars, copy link, QR code modal, expiry countdown, creator delete button, and abuse reporting.

## Quick Start (Local — Free, Zero Cloud Accounts)

### 1. Run the Backend (`dev` profile: H2 + local disk)
```bash
cd backend
mvn spring-boot:run
```
- API runs at `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/sharekari`, user: `sa`, empty password)
- Uploaded files stored under `backend/data/uploads/`

### 2. Run the Frontend
```bash
cd frontend
npm install
npm run dev
```
- Open `http://localhost:5173` (Vite proxies `/api` requests to `localhost:8080`)

## Production Configuration (`prod` profile: PostgreSQL + Cloudflare R2 / S3)

Set these environment variables and run with `SPRING_PROFILES_ACTIVE=prod`:

```env
SPRING_PROFILES_ACTIVE=prod
DATABASE_URL=jdbc:postgresql://<host>:5432/<db>?sslmode=require
DATABASE_USERNAME=<user>
DATABASE_PASSWORD=<password>
S3_ENDPOINT=https://<account-id>.r2.cloudflarestorage.com
S3_REGION=auto
S3_BUCKET=<bucket-name>
S3_ACCESS_KEY=<access-key>
S3_SECRET_KEY=<secret-key>
SHAREKARI_PUBLIC_APP_URL=https://your-frontend-domain.com
SHAREKARI_CORS_ORIGINS=https://your-frontend-domain.com
```

For the frontend production build, set `VITE_API_BASE_URL` to your deployed backend URL (e.g., `https://api.your-domain.com`).

## Future Update: Async MP3 / MP4 Media Import

- Schema is already reserved in `V2__media_jobs.sql`.
- Endpoint stub exists at `POST /api/rooms/{roomId}/media-jobs` and stays disabled unless `SHAREKARI_MEDIA_ENABLED=true`.
- When adding a worker, validate URLs strictly, invoke tools via `ProcessBuilder` argument lists (never shell concatenation), enforce duration/size/timeout limits, and ensure compliance with platform terms and copyright rules.
