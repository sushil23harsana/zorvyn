# Finance Dashboard Backend

Spring Boot backend for a finance dashboard system with JWT authentication, role-based access control, dashboard analytics, audit tracking, rate limiting, and OpenAPI documentation.

## Evaluator Quick Start

- Default active profile: `dev`
- Server URL: `http://localhost:8080`
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

### Seeded Login Accounts

These users are automatically created on startup in the `dev` profile:

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | `ADMIN` |
| `analyst` | `analyst123` | `ANALYST` |
| `viewer` | `viewer123` | `VIEWER` |

### H2 Database Details

The `dev` profile uses an in-memory H2 database.

- JDBC URL: `jdbc:h2:mem:financedb`
- Driver: `org.h2.Driver`
- Username: `sa`
- Password: blank
- Database name: `financedb`

Important:

- The database exists only while the Spring Boot app is running.
- For the H2 web console, replace any default value like `jdbc:h2:~/test` with `jdbc:h2:mem:financedb`.
- IntelliJ Database view usually cannot attach directly to this in-memory DB because it runs inside the application process. Use the H2 web console for evaluation, or switch to a file-based H2 URL if IDE inspection is required.

## Features

- JWT-based authentication with stateless Spring Security
- Role-based access control for `ADMIN`, `ANALYST`, and `VIEWER`
- User profile and admin user management APIs
- Financial record CRUD with soft delete, filters, search, and pagination
- Dashboard summary, category summary, monthly trends, and role-aware recent activity
- Global exception handling, request logging, and Bucket4j rate limiting
- H2 dev profile with seeded sample data and PostgreSQL-ready prod profile
- JUnit 5 and MockMvc integration tests

## Default Accounts

- `admin / admin123`
- `analyst / analyst123`
- `viewer / viewer123`

These accounts are seeded automatically in the `dev` profile.

## Running

This project is configured for Maven:

```bash
mvn spring-boot:run
```

The app starts with the `dev` profile by default via [application.properties](C:\Users\Hp\Desktop\Zorvyn\src\main\resources\application.properties).

Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)  
H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

### H2 Console Login

When the application is running in `dev`, use:

```text
JDBC URL: jdbc:h2:mem:financedb
User Name: sa
Password:
```

## Profiles

- `dev`: H2 in-memory database, SQL logging, Swagger, H2 console, seeded sample data
- `prod`: PostgreSQL via environment variables, stricter CORS, no H2 console
- `test`: H2 in-memory database with higher rate-limit allowance for tests

## Notes

- Financial records are soft-deleted and excluded from active queries.
- JWT expiration defaults to 24 hours.
- Timestamps are serialized in UTC.
- Admin self-protection rules prevent removing the last active admin.
