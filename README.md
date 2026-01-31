# RESTful Task Manager API (Scala + Play Framework)

A clean, asynchronous RESTful Task Manager API built with Scala 2.13 and Play Framework.

---

## Features

- CRUD REST API for tasks
- Task status lifecycle (`todo`, `in-progress`, `done`)
- Pagination and filtering
- Input validation with structured error responses
- Asynchronous controllers using `Future`
- Repository pattern with dependency injection (Guice)
- In-memory persistence (easy to swap for a database)
- Controller-level tests with ScalaTest + Play

---

## Tech Stack

- **Scala**: 2.13.x
- **Play Framework**: 3.0.x
- **sbt**: 1.12.x
- **Java**: 17
- **Testing**: ScalaTest + Play Test Helpers
- **Dependency Injection**: Guice
- **JSON**: Play JSON

---

## Project Structure

```
app/
 ├── api/
 │   ├── dto/           # Request / Response DTOs + JSON formats
 │   └── validation/    # Validation logic
 ├── controllers/       # Play controllers (REST endpoints)
 ├── domain/            # Core domain models
 ├── repository/        # Repository interfaces + implementations
 ├── service/           # Business logic
 └── modules/           # Guice DI bindings

test/
 └── controllers/       # Controller integration tests

conf/
 └── routes              # HTTP routing definitions
```

---

## Getting Started

### Prerequisites

Make sure you have the following installed:

- **Java 17**
- **sbt**
- **Git**

Check versions:

```bash
java -version
sbt --version
```

---

### Running the application

```bash
sbt run
```

The server will start on:

```
http://localhost:9000
```

Health check:

```bash
curl http://localhost:9000/health
```

---

## API Endpoints

### Create a task

```bash
curl -X POST http://localhost:9000/tasks   -H "Content-Type: application/json"   -d '{
    "title": "Learn Play Framework",
    "description": "Build a REST API with Scala"
  }'
```

---

### Get a task by ID

```bash
curl http://localhost:9000/tasks/1
```

---

### Update a task

```bash
curl -X PUT http://localhost:9000/tasks/1   -H "Content-Type: application/json"   -d '{
    "status": "in-progress"
  }'
```

You can update:

- `title`
- `description`
- `status` (`todo`, `in-progress`, `done`)

---

### Delete a task

```bash
curl -X DELETE http://localhost:9000/tasks/1
```

---

### List tasks (pagination & filtering)

```bash
curl "http://localhost:9000/tasks?page=1&pageSize=10"
```

Filter by status:

```bash
curl "http://localhost:9000/tasks?status=todo"
```

Search by text:

```bash
curl "http://localhost:9000/tasks?q=play"
```

---

## Validation Errors (Example)

```json
{
  "error": "validation_failed",
  "details": [
    {
      "field": "title",
      "message": "must not be empty"
    }
  ]
}
```

---

## Running Tests

```bash
sbt test
```

Includes:

- Controller integration tests
- JSON validation checks
- Pagination verification

---

## Design Decisions

- DTOs vs Domain Models: Keeps API contracts separate from core business logic.
- Repository Pattern: Allows easy swap from in-memory storage to a real database.
- Async-first: All controllers and services are non-blocking.
- Test Scope Isolation: Tests run using a real Play application context.

---

## License

MIT License
