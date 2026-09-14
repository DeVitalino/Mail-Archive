# Mail Archive API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-brightgreen?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-lightgrey)
![Status](https://img.shields.io/badge/status-in%20development-yellow)

> A production-ready REST API that connects to Gmail via official Google OAuth 2.0 to automatically sync, organize, and search email attachments — with SHA-256 deduplication, configurable storage, and full-text content search.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Environment Variables](#environment-variables)
- [API Documentation](#api-documentation)
- [Authentication Flow](#authentication-flow)
- [Testing](#testing)
- [Git Workflow](#git-workflow)
- [Project Status](#project-status)
- [License](#license)
- [Author](#author)

---

## Overview

**Mail Archive** solves a problem most people ignore until their inbox becomes unmanageable: Gmail attachments pile up, get lost in threads, and are nearly impossible to search or organize at scale.

This API connects securely to a user's Gmail account — without ever storing their password, using Google's official OAuth 2.0 flow — scans messages for attachments, deduplicates them by content (not filename), organizes them into a configurable folder structure, and makes them fully searchable, including by the *content* of the files themselves (not just their names), through Apache Tika.

It was built as a portfolio-grade project following Clean Architecture and SOLID principles, with a fully documented, test-covered, production-ready codebase — not a tutorial-style CRUD demo.

## Features

- 🔐 **Secure OAuth 2.0 authentication** — no Gmail password is ever requested or stored
- 🔍 **Flexible message search** — dynamic filtering by sender, date range, subject, and more
- 📎 **Automatic attachment detection** — any file type/MIME, no manual configuration needed
- 🔁 **SHA-256-based deduplication** — configurable strategy to avoid storing duplicate files
- 📁 **Configurable folder organization** — attachments are sorted automatically on disk
- 🧼 **Filename sanitization** — prevents path traversal and filesystem collisions
- 📊 **Stats dashboard endpoints** — sync history, storage usage, attachment counts
- 📤 **Data export** — CSV, Excel, and JSON formats
- 🔎 **Content-based search** — full-text search inside attachment content via Apache Tika
- ⏰ **Scheduled auto-sync** — background job keeps the archive up to date without manual triggers
- ✅ **Full test coverage** — unit and integration tests with JUnit 5, Mockito, and Testcontainers

## Tech Stack

| Category | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot, Spring Security, Spring Data JPA |
| Database | PostgreSQL |
| Auth | Google OAuth 2.0, Gmail API |
| Object Mapping | MapStruct |
| Boilerplate Reduction | Lombok |
| Content Analysis | Apache Tika |
| File Utilities | Apache Commons IO |
| API Docs | Springdoc OpenAPI (Swagger UI) |
| Testing | JUnit 5, Mockito, Testcontainers |
| Containerization | Docker, Docker Compose |
| Build Tool | Maven |

## Architecture

The project follows **Clean Architecture**, with each layer having a single, well-defined responsibility:

```
com.zerosoftwarehouse.mailarchive
├── controller      # REST endpoints — request/response only, no business logic
├── service         # Business logic orchestration (sync, dedup, etc.)
├── specification    # Dynamic JPA Specifications for flexible querying
├── repository      # Spring Data JPA repositories
├── entity          # JPA entities / persistence models
├── dto             # Request/response data transfer objects
├── mapper          # MapStruct entity <-> DTO mappers
├── security        # Spring Security + OAuth 2.0 configuration
├── gmail           # Gmail API client integration
├── storage         # Attachment persistence and folder organization
├── scheduler       # Scheduled sync jobs
├── config          # Cross-cutting configuration (Swagger, CORS, etc.)
├── exception       # Global exception handling
└── util            # Shared helpers (hashing, sanitization, etc.)
```

This separation keeps business rules independent from frameworks and infrastructure details — the `service` layer, for example, has no knowledge of HTTP or persistence specifics, which keeps it easy to test in isolation.

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose
- A Google Cloud project with the Gmail API enabled and OAuth 2.0 credentials

### 1. Clone the repository

```bash
git clone git@github.com:DeVitalino/Mail-Archive.git
cd Mail-Archive
```

### 2. Configure environment variables

Copy the example file and fill in your own values:

```bash
cp application-example.yml src/main/resources/application-local.yml
```

See [Environment Variables](#environment-variables) below for what each field means.

### 3. Start the database with Docker Compose

```bash
docker compose up -d
```

### 4. Run the application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

## Environment Variables

| Variable | Description |
|---|---|
| `GOOGLE_CLIENT_ID` | OAuth 2.0 client ID from Google Cloud Console |
| `GOOGLE_CLIENT_SECRET` | OAuth 2.0 client secret from Google Cloud Console |
| `GOOGLE_REDIRECT_URI` | OAuth callback URL registered in Google Cloud Console |
| `DB_URL` | PostgreSQL connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `ATTACHMENT_STORAGE_PATH` | Root folder where synced attachments are saved |

> ⚠️ Never commit real credentials. `application-local.yml` and `.env` are already covered by `.gitignore`.

## API Documentation

Once the application is running, interactive API documentation is available via Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

## Authentication Flow

1. Client hits the `/auth/google` endpoint
2. User is redirected to Google's consent screen
3. Google redirects back with an authorization code
4. The API exchanges the code for access/refresh tokens (never touching the user's password)
5. Tokens are used to authenticate subsequent calls to the Gmail API on the user's behalf

## Testing

Run the full test suite:

```bash
mvn test
```

Integration tests use **Testcontainers** to spin up a real PostgreSQL instance in Docker, so results reflect production behavior rather than an in-memory approximation.

## Git Workflow

This project follows a disciplined Git workflow, intended to reflect real-world team practices even as a solo project:

- **Conventional Commits** (`feat:`, `fix:`, `chore:`, `docs:`, etc.) for a readable, semantic history
- **One feature branch per architectural layer** (e.g. `feature/data-layer`, `feature/security-oauth`), each opened as its own Pull Request
- **Squash merges** into `main`, keeping the main branch history clean while preserving full detail inside each PR

## Project Status

| Layer | Status |
|---|---|
| Core (service, specification, storage, util) | ✅ Done |
| Data layer (entity, repository, dto, mapper) | ✅ Done |
| Security & OAuth 2.0 | ✅ Done |
| API layer (controller, exception handling) | ✅ Done |
| Scheduler | 🔄 In progress |
| Docs & infra (docker-compose, examples) | ⏳ Planned |

## License

Distributed under the MIT License. See `LICENSE` for more information.

## Author

**Mateus Vitalino**
Backend Developer — [Zero Software House](https://github.com/DeVitalino)

- GitHub: [@DeVitalino](https://github.com/DeVitalino)
- Email: Vitalino.tech@gmail.com
