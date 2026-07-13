# Faculty Weekly Test System (Java Desktop + Server)

This is a simple **client–server** system:
- **Server**: Spring Boot REST API (PostgreSQL + JWT auth)
- **Client**: JavaFX desktop app (faculty + student screens)

It supports **MCQ-only** questions (A/B/C/D) and **manual** weekly-test generation by faculty.

## Project Structure
- `server/` Spring Boot REST API
- `client/` JavaFX desktop application

## Prerequisites
- Java 17+
- Maven installed (for building/running)
- PostgreSQL installed and running locally

## PostgreSQL setup
1. Create a database named `weeklytest`:
   - Database: `weeklytest`
   - Username: `postgres`
   - Password: `postgres`
2. If your credentials differ, edit `server/src/main/resources/application.yml`:
   - `spring.datasource.url`
   - `spring.datasource.username`
   - `spring.datasource.password`

On startup, Hibernate is configured with `ddl-auto: update`, so tables will be created automatically.

## Run the Server
From `server/`:
```powershell
mvn spring-boot:run
```

Server base URL: `http://localhost:8080`

## Run the Client (JavaFX)
From `client/`:
```powershell
mvn javafx:run
```

The client reads `client/src/main/resources/client.properties` for `server.baseUrl`.

## How to try the end-to-end flow
1. In the client login screen, use **Register** to create:
   - one **FACULTY**
   - one or more **STUDENTs**
2. Login as **faculty**:
   - Create a **Subject**
   - Add **MCQ questions** under that subject
   - Generate a **Weekly Test** (choose week number and number of questions)
3. Login as **student**:
   - Load available tests for the same week number
   - Take the test and submit answers
4. Login as **faculty**:
   - Open **Results** and load the generated weekly test

## Notes / Limits (by design)
- No file uploads (questions must be typed in the UI).
- No cron/scheduling; faculty generates tests manually.
- No advanced security (JWT secret is configured for college project simplicity).

