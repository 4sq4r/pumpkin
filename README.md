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
└── docker-compose.yml     # Local infrastructure (PostgreSQL)
```

When the backend is split into microservices, each service lives in its own folder under `backend/` (for example `backend/<service-name>/`) and is a separate Spring Boot project.

## Running locally

Requirements: Node.js 24+, JDK 25, Docker.

```bash
# 1. Database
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

## Architecture

The project follows DRY, KISS, SOLID and onion architecture. See [CLAUDE.md](CLAUDE.md#architecture-principles) for details.

## Scope notes

- Individual providers only. Salons are not supported yet.
- Two roles: client and service provider.

## Contributing

All commits and pushes are made by the product owner. See [CLAUDE.md](CLAUDE.md) for the rules AI assistants follow in this project.
