# Student and Notification Microservices

## Responsibilities

### Student Service
- Owns the `students` database table and student CRUD data.
- Exposes the public student API.
- Calls Notification Service after registration.
- Applies connect/read timeouts and retries.
- Never reads or writes notification delivery state.

### Notification Service
- Owns notification delivery records and delivery-provider state.
- Exposes `POST /api/notifications/register`.
- Demonstrates HTTP 503 and timeout behavior.
- Does not access the student database.

## Communication contract

`POST /api/notifications/register`

```json
{"studentName":"Taylor Reed"}
```

Pass `X-Correlation-ID`; the student service creates one when absent.

## Demo failure scenarios

- `studentName=FAIL`: notification service returns HTTP 503.
- `studentName=DELAY`: notification waits 3.5 seconds and exceeds the 2-second read timeout.
- Stop the notification container to demonstrate connection failure.

## Run

```powershell
.\mvnw.cmd package -DskipTests
cd notification-service
..\mvnw.cmd package -DskipTests
cd ..
docker compose up --build
```

## Endpoints

- Student service: http://localhost:8081
- Notification service: http://localhost:8082
- Demo call: `POST http://localhost:8081/api/microservice-demo/student-registration?studentName=Taylor Reed`
- Health: http://localhost:8081/actuator/health and http://localhost:8082/actuator/health
