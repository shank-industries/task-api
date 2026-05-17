# Task Management API

Reactive Spring Boot WebFlux implementation of the offline Task Management API challenge.

## Module Layout

- `task-domain`: task aggregate, value objects, status enum, and domain validation.
- `task-application`: use-case service, commands, repository port, and application exceptions.
- `task-infrastructure`: in-memory repository adapter.
- `task-web`: WebFlux controller, request/response models, validation, and REST advice.
- `task-app`: Spring Boot bootstrap module and end-to-end API tests.

## Requirements Covered

- `POST /tasks` creates a task with generated string ID.
- `GET /tasks/{id}` retrieves a task or returns `404`.
- `PUT /tasks/{id}` updates provided fields or returns `404`.
- `DELETE /tasks/{id}` deletes a task and returns `204`.
- `GET /tasks` returns tasks sorted by `due_date`.
- `GET /tasks?status=PENDING&page=0&size=20` supports optional status filtering and pagination.
- `title` and `due_date` are required for creation.
- `due_date` must be a future date.
- `status` defaults to `PENDING` when omitted.

## Run Tests

```bash
./mvnw test
```

## Run The API

```bash
./mvnw -pl task-app spring-boot:run
```

The service starts on `http://localhost:8080`.

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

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
curl http://localhost:8080/tasks?status=PENDING&page=0&size=10
```

## Configuration

All application configuration is kept in `src/main/resources/application.properties` and packaged by `task-app`.
