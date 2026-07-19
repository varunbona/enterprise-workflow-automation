# Enterprise Workflow Automation System

A backend service for routing tasks through an approval workflow — the kind of
internal tool a business team would use instead of chasing approvals over email.
Built with Java, Spring Boot, Spring Security (JWT), and JPA.

## What it does

- Users register/log in and get issued a JWT.
- Employees create tasks and can submit them for approval.
- Managers/Admins review pending approvals and approve or reject them.
- Role-based access control (RBAC) restricts who can hit which endpoints.

## Tech stack

| Layer          | Choice                              |
|----------------|--------------------------------------|
| Language       | Java 17                              |
| Framework      | Spring Boot 3 (Web, Security, JPA)   |
| Auth           | JWT (jjwt)                           |
| Database       | MySQL (prod), H2 in-memory (dev)     |
| Docs           | springdoc-openapi / Swagger UI       |
| Build          | Maven                                |
| Containerized  | Docker + Docker Compose              |

## Running it locally (no Docker, no MySQL needed)

The `dev` profile uses an in-memory H2 database, so you can run this with
nothing installed but Java and Maven.

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`. Swagger UI is at
`http://localhost:8080/swagger-ui.html`, and the H2 console (if you want to
poke at the data directly) is at `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:workflowdb`).

## Running it with Docker (MySQL-backed, closer to production)

```bash
docker-compose up --build
```

This spins up MySQL and the app together, with the app waiting for MySQL's
healthcheck before starting.

## Running the tests

```bash
mvn test
```

## API walkthrough

**1. Register a user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Priya Manager","email":"priya@example.com","password":"password123","role":"MANAGER"}'
```

**2. Log in** (also works for the user above)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"priya@example.com","password":"password123"}'
```
Response includes a `token` — use it as `Authorization: Bearer <token>` on
everything below.

**3. Create a task**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Renew vendor contract","description":"Q3 renewal for the AWS support plan"}'
```

**4. Submit it for approval**
```bash
curl -X POST http://localhost:8080/api/tasks/1/submit-for-approval \
  -H "Authorization: Bearer <token>"
```

**5. As a MANAGER/ADMIN, review pending approvals**
```bash
curl http://localhost:8080/api/approvals/pending \
  -H "Authorization: Bearer <manager-token>"
```

**6. Approve or reject**
```bash
curl -X POST http://localhost:8080/api/approvals/1/decision \
  -H "Authorization: Bearer <manager-token>" \
  -H "Content-Type: application/json" \
  -d '{"approved": true, "comments": "Looks good, approved."}'
```

## Design notes

- **RBAC** is enforced at two levels: route-level rules in `SecurityConfig`
  (e.g. `/api/approvals/**` requires `MANAGER` or `ADMIN`) and method-level
  checks in the service layer for ownership rules (e.g. only a task's creator
  or assignee can submit it for approval).
- **Passwords** are hashed with BCrypt, never stored or logged in plain text.
- **Errors** go through a single `GlobalExceptionHandler` so every error
  response has the same shape (`timestamp`, `status`, `error`, `message`).
- **Pagination** is built into the list endpoints (`/api/tasks`,
  `/api/approvals/pending`) via Spring Data's `Pageable`, so they won't fall
  over as data grows.

## Project structure

```
src/main/java/com/varun/workflow/
├── config/         # Security configuration
├── controller/      # REST endpoints
├── dto/             # Request/response payloads
├── entity/           # JPA entities
├── exception/         # Custom exceptions + global handler
├── repository/         # Spring Data repositories
├── security/            # JWT filter and token service
└── service/              # Business logic
```

## Possible next steps

- Add refresh tokens (current setup is access-token-only for simplicity).
- Add an audit log table for who changed what, when.
- Add email/Slack notification when a task is submitted or decided on.
