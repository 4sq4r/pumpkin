# Pumpkin

A web platform for booking beauty services.

## Overview

Pumpkin connects **clients** looking for beauty services with **service providers** who offer them.

The initial focus is on **private service providers**: individual entrepreneurs working independently. Large beauty salons and multi-staff businesses are **out of scope** for now.

## User types

| User type | Description |
|-----------|-------------|
| **Client** | A person who looks for, books and receives beauty services. |
| **Service provider** | An individual entrepreneur who offers beauty services to clients. |

## Platform

- **Phase 1:** a web application.
- Other platforms (such as mobile apps) may follow later.

## Tech stack

| Layer | Technology |
|-------|------------|
| Frontend | React (JavaScript) |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |

## Project structure

```
pumpkin/
├── frontend/              # React web application (Vite)
├── backend/
│   └── core-service/      # Spring Boot service (Gradle, Java 25)
└── docker-compose.yml     # Local infrastructure (PostgreSQL, MinIO)
```

When the backend is split into microservices, each service lives in its own folder under `backend/` (for example `backend/<service-name>/`) and is a separate Spring Boot project.

## Running locally

Requirements: Node.js 24+, JDK 25, Docker.

```bash
# 1. Database and media storage (MinIO console: http://localhost:9001, pumpkin / pumpkin-secret)
docker compose up -d

# 2. Backend (http://localhost:8080)
cd backend/core-service
./gradlew bootRun

# 3. Frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Backend settings can be overridden with environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`.

### Authentication

Login and registration return a signed JWT. The frontend sends it as `Authorization: Bearer <token>`. Anyone can read the catalog (`GET /api/categories`, `GET /api/offerings`). Changing it and opening the management panel require a logged-in user.

| Variable | Default | Meaning |
|----------|---------|---------|
| `JWT_SECRET` | development key | HMAC key for signing tokens, at least 32 bytes. Always set your own outside local development. |
| `JWT_TTL` | `7d` | How long a token stays valid. |

### Media storage (S3)

Photos of categories and services are stored in any S3-compatible storage through the AWS SDK. Locally that is MinIO from `docker-compose.yml`; in other environments it can be AWS S3 or another S3-compatible service.

| Variable | Default | Meaning |
|----------|---------|---------|
| `S3_ENDPOINT` | `http://localhost:9000` | Custom S3 endpoint. Leave empty for AWS S3. |
| `S3_REGION` | `us-east-1` | Bucket region. |
| `S3_ACCESS_KEY`, `S3_SECRET_KEY` | MinIO credentials | Leave `S3_ACCESS_KEY` empty to use the default AWS credential chain (IAM role, profile, env). |
| `S3_BUCKET` | `pumpkin-media` | Bucket for photos. |
| `S3_PUBLIC_URL` | `http://localhost:9000/pumpkin-media` | Base URL the browser loads photos from, for example a CDN. |
| `S3_PATH_STYLE_ACCESS` | `true` | Path-style URLs, needed for MinIO. Use `false` for AWS S3. |
| `S3_AUTO_CREATE_BUCKET` | `true` | Create the bucket with a public-read policy at startup if it is missing. Use `false` where the bucket is managed separately. |

Uploads accept JPEG, PNG and WebP up to 10 MB. The format is checked by the file signature. A service can have up to 10 photos, a category has one.

## Architecture

The project follows DRY, KISS, SOLID and the controller → facade → processor → service → repository architecture. See [CLAUDE.md](CLAUDE.md#architecture-principles) for details.

## Scope notes

- Individual providers only. Salons are not supported yet.
- Two roles: client and service provider.

## Contributing

All commits and pushes are made by the product owner. See [CLAUDE.md](CLAUDE.md) for the rules AI assistants follow in this project.
