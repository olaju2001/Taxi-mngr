# Taxi Transaction Management System

Spring Boot 3 backend — a vertical slice of the TMS designed in the Probearbeit.

## Features

- **Pull** new tasks from an external request system (idempotent by `externalId`).
- **Assign** a task to one or more `(driver, taxi)` pairs. Double-booking prevention.
- **Accept** an assignment (driver). No reject.
- **Cancel** a task while it has no accepted assignments.
- Role-based access: `DISPATCHER` vs `DRIVER`, in-memory users, HTTP Basic.
- OpenAPI/Swagger UI at `/swagger`.
- H2 in-memory database.

## Run

```bash
./mvnw spring-boot:run        # or: mvn spring-boot:run
```

Then open:

- **Swagger UI:** http://localhost:8080/swagger
- **H2 console:** http://localhost:8080/h2-console
  (JDBC URL: `jdbc:h2:mem:tms`, user `sa`, no password)

## Users (in-memory)

| Username    | Password | Role        |
|-------------|----------|-------------|
| `dispatcher`| `pw`     | DISPATCHER  |
| `driver1`   | `pw`     | DRIVER      |
| `driver2`   | `pw`     | DRIVER      |

## Try the flow

```bash
# 1. Pull tasks from the external system
curl -u dispatcher:pw -X POST http://localhost:8080/api/tasks/pull

# 2. List tasks
curl -u dispatcher:pw http://localhost:8080/api/tasks

# 3. Assign task 1 to driver 1 + taxi 1
curl -u dispatcher:pw -X POST http://localhost:8080/api/tasks/1/assign \
  -H "Content-Type: application/json" \
  -d '{"pairs":[{"driverId":1,"taxiId":1}]}'

# 4. Driver sees their assignments
curl -u driver1:pw http://localhost:8080/api/drivers/1/assignments

# 5. Driver accepts
curl -u driver1:pw -X POST http://localhost:8080/api/assignments/1/accept \
  -H "X-Driver-Id: 1"

# 6. Cancel a task (only if OPEN and no ACCEPTED assignments)
curl -u dispatcher:pw -X POST http://localhost:8080/api/tasks/2/cancel
```

## Tests

```bash
mvn test
```

- Unit tests (Mockito): `TaskPullServiceTest`, `AssignmentServiceTest`,
  `DriverAssignmentServiceTest`, `TaskServiceTest`.
- Smoke test (`@SpringBootTest` + MockMvc): `EndToEndSmokeTest`.
- Security test: `TaskControllerSecurityTest`.

## Design notes (what to say about this project)

- **Why POST for `/api/tasks/pull`:** the pull writes state. GET must be safe; browsers and caches may replay it. POST is standard for action-style endpoints.
- **Double-booking check:** done at service level with two indexed queries on `Assignment (driver, status)` and `Assignment (taxi, status)`, in a ±1h window around `scheduledTime`. In production the window would come from the task's estimated duration.
- **Task vs Assignment status:** Task holds the high-level status on the dashboard; Assignment holds the per-driver state. Decoupled on purpose.
- **Security:** kept simple on purpose. In production this would sit behind an OAuth 2.0 / OIDC gateway, with JWT at the API and roles from an identity provider.

## Project structure

```
src/main/java/com/ola/tms
├── TmsApplication.java
├── config/              # Security, OpenAPI, seeding
├── domain/              # JPA entities + enums
├── repository/          # Spring Data JPA
├── service/             # business logic (+ external stub)
├── web/                 # controllers, DTOs, @ControllerAdvice
└── exception/           # NotFoundException, ConflictException
```
