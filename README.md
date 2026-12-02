# Employee Management System

A Spring Boot REST API for managing employees and departments. This project was built as a hands-on learning application covering common backend development tasks.

## Technology

- Java 27
- Spring Boot 4.1.2 and Maven
- Spring MVC, Spring Data JPA, Hibernate, MySQL 8.4
- Spring Security with HTTP Basic authentication and database-backed users
- Spring Batch, Spring Scheduler, Quartz, and ActiveMQ Artemis/JMS
- Spring Mail
- OpenAPI 3 and Swagger UI (springdoc-openapi)
- JUnit 5 and Spring Boot test support
- Docker Desktop

## Features

- Employee and department CRUD APIs, including the employee-to-department relationship
- Employee search by last name and paginated results
- Request validation, consistent error responses, and conflict handling for duplicate emails or departments that still have employees
- Admin and viewer roles: viewers can read employee and department APIs; admin can create, update, and delete records
- CSV employee import using Spring Batch reader, processor, writer, chunk processing, and skip logging
- Email test endpoint
- Spring `@Scheduled` examples and a JDBC-backed clustered Quartz job
- Artemis/JMS message publishing and listening examples
- Interactive API documentation generated from the application

## API overview

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/employees` | List employees |
| GET | `/api/employees/{id}` | Get one employee |
| POST | `/api/employees` | Create an employee |
| PUT | `/api/employees/{id}` | Update an employee |
| DELETE | `/api/employees/{id}` | Delete an employee |
| GET | `/api/employees/search?lastName=...` | Search by last name |
| GET | `/api/employees/paged?page=0&size=10&sort=lastName,asc` | Get a page of employees |
| GET | `/api/employees/search/paged?lastName=...&page=0&size=10` | Search with pagination |
| GET | `/api/departments` | List departments |
| GET | `/api/departments/{id}` | Get one department |
| POST | `/api/departments` | Create a department |
| PUT | `/api/departments/{id}` | Update a department |
| DELETE | `/api/departments/{id}` | Delete a department |
| GET | `/api/departments/{id}/employees` | List employees in a department |
| POST | `/api/admin/batch/employee-import` | Start the employee CSV import (admin only) |
| POST | `/api/email/test` | Send a test email (admin only) |

## API documentation

Run the application, then open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Swagger UI lists the endpoints, request fields, response types, and lets you try requests. The OpenAPI JSON is available at `/v3/api-docs`.

The API uses HTTP Basic authentication. The initial `admin` and `viewer` accounts are created when missing. Set `APP_USER_PASSWORD` and `VIEWER_PASSWORD` in the environment on the first run that creates those accounts. Passwords are stored as BCrypt hashes. Do not put real passwords in this README or commit `docker.env`.

## Run locally

1. Install JDK 27 and MySQL 8.4, and create the `employee_management` database. The application connects as `ems_app` by default.
2. Set `DB_PASSWORD`, `APP_USER_PASSWORD`, and `VIEWER_PASSWORD` in IntelliJ's run configuration. Existing user accounts are not overwritten when the application starts again.
3. Start MySQL and run `EmployeeManagementSystemApplication` from IntelliJ.
4. To test email delivery, run an SMTP test server on `localhost:1025` as configured in `application.properties`.

Run the tests from PowerShell with:

```powershell
.\mvnw.cmd test
```

## Run with Docker

The current Docker setup runs the API container and connects to MySQL and the SMTP test server on the Windows host. Ensure the database and SMTP server are running first. Create a local `docker.env` file (it is ignored by Git) with the required values; never commit secrets:

```dotenv
DB_PASSWORD=your-database-password
APP_USER_PASSWORD=your-admin-password
VIEWER_PASSWORD=your-viewer-password
SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/employee_management
SPRING_MAIL_HOST=host.docker.internal
```

Build the JAR and image, then start the container from the project directory:

```powershell
.\mvnw.cmd -DskipTests package
docker build -t employee-management-system:1.1 .
docker run --name ems-app -p 8080:8080 --env-file docker.env employee-management-system:1.1
```

Open Swagger UI at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). If port 8080 is already in use, choose another host port, for example `-p 8081:8080`, and open `http://localhost:8081/swagger-ui.html`.

## Learning topics covered

REST API design, Spring MVC, dependency injection, DTOs and Java records, validation, JPA entities and relationships, repositories, transactions and dirty checking, pagination and sorting, exception handling, logging, Spring Security, integration testing, JMS, email, scheduled jobs, Quartz clustering, Spring Batch, Docker images and containers, and OpenAPI/Swagger UI.

This is a learning project, not a production deployment. A future hardening pass can add Docker Compose for the database and application, production-specific configuration, and deployment infrastructure.
