# Employee Management System

A mini project built with Java 25 and Spring Boot 4.2.0.

## Module 1

The application provides GET /hello, which returns Hello World.

## Module 2

Spring creates `UtilityService` from its `@Service` annotation. `AppConfig` creates an `EmployeeNameFormatter` bean using `@Configuration` and `@Bean`. Constructor injection connects the formatter to the service and the service to `HelloController`.

## Module 3

Introduced `GET /employees` and `POST /employees` using in-memory storage. Module 4 replaces that storage with PostgreSQL.

## Module 4

Employees and departments are stored in PostgreSQL. Docker Compose starts the application, PostgreSQL, and pgAdmin.

Employee APIs:

- `GET /employees`: list employees.
- `GET /employees/{id}`: get one employee.
- `POST /employees?departmentId={id}`: create an employee.
- `PUT /employees/{id}?departmentId={departmentId}`: update an employee.
- `DELETE /employees/{id}`: delete an employee.
- `GET /employees/search?name={name}`: search by name.
- `GET /employees/department/{id}`: search by department.

Department APIs:

- `GET /departments`: list departments.
- `POST /departments`: create a department.

Create a department first:

```bash
curl -i -X POST http://localhost:8080/departments -H 'Content-Type: application/json' -d '{"name":"Engineering"}'
```

Use the returned department ID to create an employee:

```bash
curl -i -X POST 'http://localhost:8080/employees?departmentId=1' -H 'Content-Type: application/json' -d '{"name":"Nguyen Van A","email":"a@example.com"}'
```

pgAdmin is available at `http://localhost:5050`. Sign in with `admin@example.com` / `admin123`, then connect to host `database`, port `5432`, database `employee_management`, user `employee_user`, password `employee_password`.

## Module 5

Employee create and update requests validate that the name is not blank and the email has a valid format. Invalid input returns HTTP 400 with field-specific messages. A missing employee returns HTTP 404, and malformed JSON returns HTTP 400.

Example invalid request:

```bash
curl -i --json '{"name":"   ","email":"an@example.com"}' 'http://localhost:8080/employees?departmentId=1'
```

Expected response body:

```json
{"name":"Name must not be blank"}
```

## Module 6

Thymeleaf renders employee web pages using Spring MVC controllers.

Web pages:

- `http://localhost:8080/employees/list`: view the employee list.
- `http://localhost:8080/employees/add`: add an employee using a form.
- `http://localhost:8080/employees/find`: search employees by name or department.

The add form requires a name, a valid email, and a department. Create a department using the API described in Module 4 before adding an employee.

After a successful submission, the application redirects to the employee list. Validation errors are displayed on the form.

The search page displays matching employees or `No employees found.` when there are no matches.

## Module 7

Employee creation, updates, and deletion are logged at INFO level using SLF4J.

View application logs:

```bash
docker compose logs -f employee-management
```

Database configuration is separated into two profiles:

- `dev`: connects to the local Docker database.
- `prod`: reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from environment variables.

Both profiles use Flyway migrations to manage the schema and `ddl-auto: validate` to check entity mappings.

Docker Compose activates the `dev` profile.

To test the `prod` profile locally against the existing Docker database:

```bash
docker compose run --rm -p 8081:8080 -e SPRING_PROFILES_ACTIVE=prod -e DB_URL=jdbc:postgresql://database:5432/employee_management -e DB_USERNAME=employee_user -e DB_PASSWORD=employee_password employee-management
```

In another terminal, verify the API:

```bash
curl -i -u admin01:admin1 http://localhost:8081/employees
```

This test uses the same database as `dev`. It does not deploy the application to a production server. Press Ctrl+C in the temporary container's terminal to stop it.

## Module 8

- `GET /employees/count` returns the total number of employees.
- Caffeine caches the count for 60 seconds. Employee changes do not immediately refresh the cached count.
- A scheduled task logs `System running` every 30 seconds.
- `GET /actuator/health` reports application health.

Verify the endpoints:

```bash
curl -i http://localhost:8080/employees/count
curl -i http://localhost:8080/actuator/health
```

To verify caching, request the count, add an employee, and request the count again before the 60-second expiry. The cached count remains unchanged. After expiry, the next request retrieves the updated count from PostgreSQL.

## Module 9

Accounts are stored in PostgreSQL with BCrypt password hashes.

- Registration creates accounts with the USER role.
- USER can view employees through GET /employees and /employees/list.
- ADMIN can manage employees and access other management endpoints.
- Browser login uses /login. API requests support HTTP Basic authentication.
- State-changing requests require a session cookie and CSRF token, except registration.

### Register an account

```bash
curl -i -X POST http://localhost:8080/auth/register -H 'Content-Type: application/json' -d '{"username":"user01","password":"user1"}'
```

Open http://localhost:8080/login to sign in.

### Prepare a local administrator

Register another account:

```bash
curl -i -X POST http://localhost:8080/auth/register -H 'Content-Type: application/json' -d '{"username":"admin01","password":"admin1"}'
```

Grant ADMIN through database administration:

```bash
docker compose exec database psql -U employee_user -d employee_management -c "UPDATE app_users SET role = 'ADMIN' WHERE username = 'admin01';"
```

These are local practice credentials. Accounts persist in the database; registration returns HTTP 409 if the username already exists.

### Verify access

```bash
curl -i -u user01:user1 http://localhost:8080/employees
curl -i -u user01:user1 http://localhost:8080/departments
curl -i -u admin01:admin1 http://localhost:8080/departments
```

Expected statuses: 200, 403, and 200.

For POST, PUT, and DELETE requests, obtain a CSRF token:

```bash
curl -u admin01:admin1 -c /tmp/employee-admin-cookies.txt http://localhost:8080/auth/csrf
```

Send the returned token using the X-CSRF-TOKEN header and the saved cookie using curl -b.

API examples in earlier modules now require authentication and the appropriate role. State-changing examples also require CSRF protection.
Registration validates nonblank credentials, limits usernames to 100 characters and passwords to 72 UTF-8 bytes, and returns HTTP 409 for duplicate usernames, including concurrent registrations.

## Module 10

Employee statistics are available to ADMIN users:

- `GET /api/employees/statistics`: returns statistics as JSON.
- `/employees/statistics`: displays statistics using Thymeleaf.

The report includes the total employee count and the employee count for each department, including departments with no employees.

Department counts are calculated using a JPQL query with LEFT JOIN and GROUP BY. The total employee count reuses the 60-second cache from Module 8, while department counts are queried on each request. These values may temporarily differ after employee changes.

Verify the API:

```bash
curl -i -u admin01:admin1 http://localhost:8080/api/employees/statistics
```

Expected status: HTTP 200. Requests with the USER role return HTTP 403.

## Internationalization

Application validation messages, business errors, and employee page labels support English and Vietnamese.

The language is selected using the `Accept-Language` request header:

- `en`: English.
- `vi`: Vietnamese.
- Missing or unsupported language: English.

Translations are stored in `messages.properties` and `messages_vi.properties`.

Business services throw `BusinessException` with an `ErrorCode`. The global exception handler maps the code to an HTTP status and resolves the translated message.

Verify Vietnamese validation:

```bash
curl -i -H 'Accept-Language: vi' --json '{"username":"","password":""}' http://localhost:8080/auth/register
```

Verify a translated business error:

```bash
curl -i -u admin01:admin1 -H 'Accept-Language: vi' http://localhost:8080/employees/999999
```

View translated HTML:

```bash
curl -u admin01:admin1 -H 'Accept-Language: vi' http://localhost:8080/employees/list
```

For browser pages, configure the browser's preferred language. A `lang` query parameter is not supported.

Database values, browser-native validation messages, and Spring Security's default login/error pages are not translated by these application message bundles.

## Package Structure

Source packages are organized under `com.example.employee_management`:

| Package | Responsibility |
| --- | --- |
| auth | Registration endpoints, request data, and authentication lookup |
| user | User accounts, roles, and account persistence |
| employee | Employee entities, services, repositories, and controllers |
| department | Department entities, repositories, and controllers |
| config | Bean definitions, security, caching, and scheduling configuration |
| common | Shared formatting services and exception handling |
| scheduling | Scheduled background tasks |
| hello | Introductory Hello World endpoint |
| reporting | Employee statistics queries, report data, services, and controllers |

`EmployeeManagementApplication` remains in the root package so Spring can discover components, entities, and repositories in its subpackages.

## JDBC Sessions

Spring Session JDBC stores sessions in PostgreSQL using tables created by Flyway V2:

- `spring_session`: session metadata.
- `spring_session_attributes`: serialized session attributes.

Spring Session schema initialization is disabled because Flyway manages these tables.

The session cookie is named `SESSION`. Users must sign in again once after upgrading from the previous in-memory sessions.

Unexpired sessions and CSRF tokens survive application restarts and can be shared by application instances using the same database and compatible session configuration.

Failed form logins redirect to `/login?error` without saving the authentication exception in the session.

### Verify session persistence

1. Sign in through `/login`.
2. Restart only the application:

```bash
docker compose restart employee-management
```

3. Wait for application startup, then reload `/employees/list` in the same browser. The user should remain signed in.

To test CSRF sharing, start another instance:

```bash
docker compose run --rm -p 8081:8080 employee-management
```

Obtain a CSRF token and session cookie from port 8080, then send both with an authenticated POST request to port 8081. The request should succeed.

Press Ctrl+C in the second instance's terminal to stop the temporary container.

## Database Migrations

Flyway manages database schema changes using SQL files in:

```text
src/main/resources/db/migration
```

On an empty database, Flyway runs `V1__create_initial_schema.sql` to create the initial tables. Both dev and prod use Hibernate schema validation after migrations.

For future schema changes, add a new versioned migration. Do not edit migrations already applied to a database.

### Adopt an existing database

Use this procedure only for the existing pre-Flyway schema that has been verified to match V1. Back up the database first.

Stop the application:

```bash
docker compose stop employee-management
```

Build the image:

```bash
docker compose build employee-management
```

Run once with baseline enabled:

```bash
docker compose run --rm -e SPRING_FLYWAY_BASELINE_ON_MIGRATE=true -e SPRING_FLYWAY_BASELINE_VERSION=1 employee-management
```

After successful startup, press Ctrl+C and start normally:

```bash
docker compose up -d employee-management
```

Baseline records version 1 without executing V1 on the existing database. It does not verify that the existing schema matches V1. Do not enable automatic baseline permanently.

Migration history is stored in `flyway_schema_history`.

## Requirements

Docker and Docker Compose. Java and Maven are not required on the host machine.

## Run

From the repository root, run:

```bash
docker compose up --build
```

After preparing the administrator account as described in Module 9, verify the API in another terminal:

```bash
curl -u admin01:admin1 http://localhost:8080/hello
```

Expected response: Hello World.

Press Ctrl+C in the Docker Compose terminal to stop the application.