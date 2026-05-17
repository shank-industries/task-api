# Task Management API

Spring Boot (MVC) Task Management API backed by an in-memory H2 database via Spring Data JPA.

## Prerequisites

- **Java 25** (JDK 25)
- **Maven** (or use the bundled `./mvnw` wrapper — no separate install needed)

### Installing Java 25

**Option 1 — SDKMAN (recommended):**
```bash
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 25-open
sdk use java 25-open
```

**Option 2 — Direct download:**
Download the JDK 25 build from [jdk.java.net/25](https://jdk.java.net/25), unpack it, and set `JAVA_HOME`:
```bash
export JAVA_HOME=/path/to/jdk-25
export PATH=$JAVA_HOME/bin:$PATH
```

Verify:
```bash
java -version   # should print openjdk 25
```

## Multi Module Layout

- `task-model` — Entities, models, enums
- `task-web-model` — REST request/response DTOs
- `task-repository` — Spring Data JPA repository
- `task-service` — Service interface
- `task-service-impl` — Service implementation / business logic
- `task-application` — Spring Boot bootstrap, configuration, `application.properties`, global exception handler, integration & controller tests

## Build & Test

```bash
./mvnw clean package
```

Or, if you have Maven installed:
```bash
./mvnw clean package
```

## Start the Application

```bash
./mvnw -pl task-application -am spring-boot:run
```

The service starts on **http://localhost:8081**.

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/tasks` | Create a task |
| `GET` | `/tasks/{id}` | Get a task by ID |
| `PUT` | `/tasks/{id}` | Update a task |
| `DELETE` | `/tasks/{id}` | Delete a task |
| `GET` | `/tasks` | List tasks (with optional filter & pagination) |

## Swagger UI

Interactive API docs (OpenAPI 3): **http://localhost:8081/swagger-ui.html**

## H2 Console

The in-memory H2 database console is available at:

**http://localhost:8081/h2-console**

Use these connection settings:
- **JDBC URL:** `jdbc:h2:mem:taskdb`
- **Username:** `sa`
- **Password:** *(leave blank)*

> Note: The database is reset on every application restart (`ddl-auto=create-drop`).

## Example Requests

**Create a task:**
```bash
curl -X POST http://localhost:8081/tasks \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Submit challenge",
    "description": "Finish implementation and tests",
    "status": "IN_PROGRESS",
    "due_date": "2026-05-20"
  }'
```

**List tasks with filter and pagination:**
```bash
curl 'http://localhost:8081/tasks?status=PENDING&page=0&size=10'
```

## Configuration

`task-application/src/main/resources/application.properties` holds H2 (in-memory), JPA, Jackson, springdoc, and `task.api.*` paging settings.
