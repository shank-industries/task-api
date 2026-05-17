# Task Management API

Spring Boot (MVC) Task Management API backed by an in-memory H2 database via Spring Data JPA.

## Module Layout

- `task-model` — `Task` JPA entity, `TaskStatus` enum, `TaskNotFoundException`.
- `task-web-model` — REST request/response DTOs (`CreateTaskRequest`, `UpdateTaskRequest`, `TaskResponse`, `ErrorResponse`, `ApiFieldError`).
- `task-repository` — Spring Data JPA `TaskRepository` extending `JpaRepository<Task, String>`.
- `task-service` — service interface (`TaskManagementService`).
- `task-service-impl` — service implementation (`DefaultTaskManagementService`) + unit tests.
- `task-application` — Spring Boot bootstrap, `TaskController`, `TaskExceptionHandler`, configuration, `application.properties`, integration & controller tests.

## Requirements Covered

- `POST /tasks` creates a task with generated string ID (UUID).
- `GET /tasks/{id}` retrieves a task or returns `404`.
- `PUT /tasks/{id}` applies non-null fields or returns `404`.
- `DELETE /tasks/{id}` deletes a task and returns `204`, or `404` if missing.
- `GET /tasks` returns tasks sorted by `due_date` (ascending).
- `GET /tasks?status=PENDING&page=0&size=20` supports optional status filter and pagination.
- `title` and `due_date` are required for creation; `status` defaults to `PENDING` when omitted.
- `due_date` must be a future date (`@Future` on the request).

## Build & Test

```bash
./mvnw clean package
```

## Run The API

```bash
./mvnw -pl task-application -am spring-boot:run
```

The service starts on `http://localhost:8080`.
Swagger UI is at `http://localhost:8080/swagger-ui.html`.

## Example Requests

```bash
curl -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Submit challenge",
    "description": "Finish implementation and tests",
    "status": "IN_PROGRESS",
    "due_date": "2026-05-20"
  }'
```

```bash
curl 'http://localhost:8080/tasks?status=PENDING&page=0&size=10'
```

## Configuration

`task-application/src/main/resources/application.properties` holds H2 (in-memory), JPA, Jackson, springdoc, and `task.api.*` paging settings.
