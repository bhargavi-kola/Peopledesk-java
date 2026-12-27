# PeopleDesk — Employee Management System

A small, runnable portfolio learning project for employee-directory CRUD with **Java 17+, Spring Boot, Spring Data JPA, Jakarta Validation, an HTML/CSS/JavaScript dashboard, and H2 or MySQL**.

**Attribution:** This is an AI-assisted starter project generated with ChatGPT. It is intended for the learner to study, test, modify, and explain. Do not present unmodified AI-generated work as entirely your own development. See the learning checklist and suggested honest portfolio wording below.

## What it does

- Browse, create, edit and delete fictional employee records through a local dashboard.
- Search by name, email, department or job title and filter by status.
- Normalize emails and enforce uniqueness in the service and the database.
- Validate requests server-side with constraints and return appropriate REST status codes.
- Store records on disk in H2 for an easy demo; optional MySQL profile.
- Automated integration tests cover core HTTP flows, validation, conflicts, search and serving the dashboard.

**Scope:** local educational demo only. No authentication, authorization, audit logging or production security controls. Do not expose it publicly or use actual employee data. The demo records are invented. The optional MySQL configuration is not a managed or hosted service.

## Run locally (Java and Maven installed)

Requires JDK 17 or later and Maven 3.9+, plus internet for the first dependency download.

```bash
mvn clean verify
mvn spring-boot:run
```

Open http://127.0.0.1:8080/ to view PeopleDesk. The local H2 database is stored in `data/` (ignored by Git). Four fictional employees are added to an empty demo database. Configure `--app.demo-data=false` to disable seeding.

Alternatively run the executable JAR:

```bash
java -jar target/employee-management-1.0.0.jar
```

## Optional local MySQL database

Install Docker and Docker Compose or configure your own MySQL 8.4 database on localhost. Choose passwords; don't commit them to Git.

```bash
export DB_USERNAME=employees
export DB_PASSWORD='choose-a-local-dev-password'
export MYSQL_ROOT_PASSWORD='choose-a-different-root-password'
docker compose up -d
# Once MySQL is ready:
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

For an existing local MySQL server, create the `employee_management` database and a limited user, and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as needed. This profile disables automatic sample data. Schema management uses Hibernate `ddl-auto=update` for learning; in production use versioned migrations and an approved approach to secrets.

## API

Base URL: `http://127.0.0.1:8080/api/employees`

| Method and path | Behavior | Success |
|---|---|---|
| GET /api/employees | List; optional `search` and `status` | 200 |
| GET /api/employees/{id} | Fetch one record | 200 |
| POST /api/employees | Create record | 201 and Location header |
| PUT /api/employees/{id} | Replace editable fields | 200 |
| DELETE /api/employees/{id} | Delete record | 204 |

Example create request:

```bash
curl -i -X POST http://127.0.0.1:8080/api/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"Demo Person","email":"demo@example.test","department":"Engineering","jobTitle":"Developer","joiningDate":"2024-01-01","status":"ACTIVE"}'
```

Valid status values: `ACTIVE`, `ON_LEAVE`, `INACTIVE`. A joining date cannot be in the future. Invalid requests return 400, a missing record 404, a duplicate email or database conflict 409.

## Architecture

```
Browser (static HTML/CSS/JavaScript)
           ↓ HTTP / JSON
EmployeeController (REST endpoints, @Valid)
           ↓
EmployeeService (transactions, search, business rules)
           ↓
EmployeeRepository (Spring Data JPA)
           ↓
H2 file database OR separate MySQL database
```

The request record is separate from the entity, making request validation explicit. `ApiErrorHandler` converts expected exceptions to client-readable errors. It does not return raw database errors. The browser renders user-supplied strings as text rather than injecting HTML.

## Interview preparation and practice

Start with [LEARNING_GUIDE.md](LEARNING_GUIDE.md). Before adding the project to your resume, run it, test each API, read the source, explain it without assistance, and complete two of the listed modifications. Add only skills you can demonstrate.

After that, accurate wording might be: **Employee Management System — AI-assisted hands-on portfolio project, Java/Spring Boot/JPA/REST. Studied and tested CRUD and validation, and implemented [your actual changes].** Replace the bracketed section with modifications you personally completed.
