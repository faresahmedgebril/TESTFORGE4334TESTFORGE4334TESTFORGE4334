# TESTFORGE

**A JavaFX desktop application for managing software testing and QA workflows.**

This repository uses Java 21, JavaFX, JDBC, MySQL 8 / MariaDB 10.11-compatible SQL, Maven and JUnit 5. It is a desktop application; it does not use Spring Boot, a REST API or an ORM.

## Main modules

- Login and Admin bootstrap with salted PBKDF2-HMAC-SHA256 password hashes.
- Dashboard and project management.
- Requirements, test suites and test cases.
- Test runs and PASS / FAIL / BLOCKED execution tracking.
- Defect tracking and reporting.
- User settings and notifications.
- Global search across projects, requirements, test cases and defects.

## Architecture

```text
JavaFX Views
   ↓
Controllers / navigation
   ↓
Services (validation and workflow rules)
   ↓
Repositories / DAO (JDBC and prepared statements)
   ↓
DatabaseConnection
   ↓
MySQL database: testforge
```

The Java sources are under `src/main/java/com/mycompany/mavenproject3`. This project currently builds most page content programmatically using JavaFX; the JavaFX FXML dependency is present but the current screens are not FXML-driven.

## Data structures

| Structure | Current use in TESTFORGE |
|---|---|
| DoublyLinkedList | Keeps the in-memory project cache in insertion order. |
| CustomHashTable | Looks up cached projects by project ID. |
| CustomStack | Stores project undo actions (LIFO). |
| MaxHeap | Orders projects by open-defect count. |
| CircularQueue | Holds recent dashboard activity in FIFO order. |

See [the Arabic data-structures guide](docs/DATA-STRUCTURES-AR.md) for diagrams, operations and time complexity, and [the Arabic code walkthrough](docs/CODE-WALKTHROUGH-AR.md) for the full application flow.

## Requirements

- JDK 21
- Maven 3.9+
- MySQL 8.x or MariaDB 10.11
- A local database user with permission to create tables and read/write TESTFORGE data

## Database setup

1. Start MySQL or MariaDB.
2. From the project root, create the database and all tables:

   ```bash
   mysql -u root -p < database/schema.sql
   ```

   The script creates the `testforge` database and required tables.

3. Create the local configuration directory on Windows PowerShell:

   ```powershell
   New-Item -ItemType Directory -Force "$env:USERPROFILE\.testforge"
   Copy-Item database.properties.example "$env:USERPROFILE\.testforge\database.properties"
   ```

4. Edit `%USERPROFILE%\.testforge\database.properties` and set your local MySQL username, password, host and port. You can also set the environment variables `TESTFORGE_DB_URL`, `TESTFORGE_DB_USER` and `TESTFORGE_DB_PASSWORD`.

The default fallback is `jdbc:mysql://localhost:3306/testforge`, user `root`, empty password. Do not use that fallback for a shared or production database. Never commit a real password.

## Create the first administrator

Run `com.mycompany.mavenproject3.AdminBootstrap` from NetBeans or IntelliJ after the schema has been created. It creates the first Admin only when the `users` table is empty. The password is hashed before being stored.

## Build and run

Run the unit tests and compile the application:

```bash
mvn clean verify
```

Launch the JavaFX desktop application:

```bash
mvn javafx:run
```

## CI

GitHub Actions provisions a disposable MySQL 8.4 service, applies `database/schema.sql`, compiles the Java 21 application and runs JUnit plus a database connection/schema smoke test. CI does not launch the desktop GUI.

## Known MVP boundaries

- JDBC calls are synchronous from JavaFX event handlers and can briefly block the UI during slow database operations.
- The Login screen's Forgot Password link gives administrator guidance; it is not an automated password-reset flow.
- The Remember Email checkbox is visual only and does not persist a remembered email.
- The integrations section shows connection status placeholders; Jira, GitHub and Postman are not connected from the app.
- Some entity forms and edit/delete flows are basic and should be validated against the course acceptance criteria.
- Automated JavaFX UI acceptance tests and a manual Windows acceptance record are still required.

## Project documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Data Structures — Arabic](docs/DATA-STRUCTURES-AR.md)
- [Code Walkthrough — Arabic](docs/CODE-WALKTHROUGH-AR.md)
- [Code Review Report](docs/REVIEW-REPORT.md)
