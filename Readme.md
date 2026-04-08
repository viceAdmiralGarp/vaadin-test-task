# Vaadin Test Task — User Manager

A full-stack web application built with **Kotlin**, **Vaadin 24**, **Spring Boot 3**, and **PostgreSQL**.
Demonstrates role-based access control, server-side lazy pagination, and one-command Docker deployment.

---

## Tech Stack

| Layer        | Technology                                |
|-------------|-------------------------------------------|
| Language     | Kotlin 1.9 (JVM 21)                       |
| Build        | Gradle 8 (Kotlin DSL)                     |
| UI Framework | Vaadin 24 (Flow) + KaribuDSL              |
| Backend      | Spring Boot 3.3, Spring Security, Spring Data JPA |
| Database     | PostgreSQL 16                             |
| Migrations   | Flyway                                    |
| Container    | Docker + Docker Compose                   |

---

## Quick Start (Docker)

> **Single command** — no local JDK or Node.js required.

```bash
docker-compose up
```

The first run will:
1. Start PostgreSQL and wait until it is healthy.
2. Build the application image (Vaadin production bundle + fat JAR).
3. Run Flyway migrations to create the schema.
4. Seed the database with **500 users** via `DataInitializer`.

Open your browser at **http://localhost:8080**

> ⚠️ The first build downloads Gradle dependencies and compiles the Vaadin frontend bundle — expect **5–10 minutes** on a cold cache. Subsequent builds are much faster thanks to Docker layer caching.

---

## Default Credentials

| Role  | Email               | Password   |
|-------|---------------------|------------|
| Admin | admin@example.com   | `admin123` |
| User  | user@example.com    | `user123`  |

All 498 synthetic test users have password `password`.

---

## Features

### Authentication
- Login page powered by Vaadin's `LoginForm` + Spring Security form login.
- Passwords stored as BCrypt hashes (cost factor 12).
- Session invalidated on logout.

### Role-based Access Control
| Feature          | USER | ADMIN |
|-----------------|------|-------|
| View user list   | ✅   | ✅    |
| Search by name   | ✅   | ✅    |
| Search by email  | ✅   | ✅    |
| Sort columns     | ✅   | ✅    |
| Create user      | ❌   | ✅    |
| Edit user        | ❌   | ✅    |
| Delete user      | ❌   | ✅    |

### Dashboard
- **Server-side lazy loading** via Vaadin's `CallbackDataProvider` — only the visible page is fetched from the database.
- **Live filtering** on name and email (debounced 400 ms).
- **Sortable columns**: Name, Email, Created At, Updated At.
- **Confirmation dialog** before delete.
- **Form validation** with inline error messages.
- Notifications for success / error feedback.

---

## Running Locally (without Docker)

### Prerequisites
- JDK 21+
- Node.js 20+ (for Vaadin dev-mode frontend)
- PostgreSQL 16 running locally

### Steps

```bash
# 1. Clone the repository
git clone <repo-url>
cd vaadin-test-task

# 2. Set up a local PostgreSQL database
createdb usermanager

# 3. Configure the connection (or set env vars)
export DB_HOST=localhost
export DB_USER=postgres
export DB_PASSWORD=postgres

# 4. Run in development mode
./gradlew bootRun
```

On Windows:
```bash
gradlew.bat bootRun
```

Open **http://localhost:8080**

### Running Tests

```bash
./gradlew test
```

Tests use an **H2 in-memory database** (activated via the `test` Spring profile), so no external PostgreSQL instance is required.

---

## Project Structure

```
src/
├── main/
│   ├── frontend/                               # Vaadin frontend bundle (generated)
│   └── kotlin/org/matvey/vaadintesttask/
│       ├── VaadinTestTaskApplication.kt        # Entry point
│       ├── config/
│       │   └── SecurityConfig.kt              # Spring Security + Vaadin integration
│       ├── dto/
│       │   ├── UserDto.kt                     # Create/update payload
│       │   └── UserFilter.kt                  # Search/filter parameters
│       ├── entity/
│       │   └── AppUser.kt                     # JPA entity + Role enum
│       ├── repository/
│       │   └── AppUserRepository.kt           # Spring Data JPA repository
│       ├── service/
│       │   ├── AppUserService.kt              # CRUD + filter/sort logic
│       │   └── AppUserDetailsService.kt       # Spring Security UserDetailsService
│       ├── ui/
│       │   ├── MainLayout.kt                  # AppLayout shell (nav + logout)
│       │   ├── components/
│       │   │   └── UserFormDialog.kt          # Reusable create/edit dialog
│       │   └── view/
│       │       ├── DashboardView.kt           # Main grid view with CRUD
│       │       └── LoginView.kt               # @AnonymousAllowed login page
│       └── util/
│           └── DataInitializer.kt             # Seeds 500 users on first boot
└── resources/
    ├── application.yml
    └── db/migration/
        └── V1__create_schema.sql              # Flyway: table + indexes + trigger
```

---

## Architecture Notes & Trade-offs

### Server-side Data Provider
The `CallbackDataProvider` pattern means the database does the heavy lifting for pagination, filtering and sorting — the JVM never materialises all 500+ rows at once. Queries are translated to `Spring Data Page<AppUser>` calls backed by JPA Specifications.

### Schema ownership
Flyway owns the DDL; Hibernate is set to `validate` (not `create` or `update`). This prevents accidental schema drift in production and makes migrations explicit and reviewable.

### BCrypt cost factor
Cost factor 12 is used in production (`SecurityConfig`). Tests use factor 4 to keep the test suite fast.

### DataInitializer idempotency
The seeder checks `repository.count() > 0` before inserting, so it is safe to restart the container without re-seeding.

### Assumptions
- A single `AppUser` entity serves both authentication (Spring Security principal) and the managed user list — no separate `AuthUser` vs `ProfileUser` split, which keeps the model simple at this scale.
- Password reset and email verification are out of scope.
- Audit logging of individual field changes is out of scope (though the `updated_at` DB trigger provides row-level change timestamps).

---

## Bonus Items Implemented

- ✅ **Server-side pagination** via `CallbackDataProvider`
- ✅ **Unit tests** with Mockito + mockito-kotlin
- ✅ **Password hashing** with BCrypt (cost 12)
- ✅ **Secure authentication** via Spring Security
- ✅ **Database indexes** on all sortable/filterable columns
- ✅ **DB trigger** for automatic `updated_at` maintenance