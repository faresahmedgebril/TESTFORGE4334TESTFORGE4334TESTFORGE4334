# TESTFORGE Architecture

## Runtime layers

```text
JavaFX Views
   ↓
Navigator / Page Views
   ↓
Controllers
   ↓
Services
   ↓
Repository interfaces
   ↓
JDBC repository implementations
   ↓
DatabaseConnection
   ↓
MySQL database (testforge)
```

- **Views:** JavaFX nodes, forms, tables, dialogs and cards. Most page content is built programmatically.
- **Navigator:** stores page factories, changes the active route and replaces the visible page inside a StackPane.
- **Controllers:** accept page actions and call typed application services.
- **Services:** validate inputs, coordinate workflows and use in-memory structures.
- **Repositories:** interfaces define data operations; JDBC classes own SQL and map result sets to Java objects.
- **DatabaseConnection:** central connection factory. All JDBC repositories use the same configuration rules.

## Project structure

```text
TESTFORGE/
├── pom.xml
├── database/
│   └── schema.sql
├── database.properties.example
├── src/
│   ├── main/java/com/mycompany/mavenproject3/
│   └── test/java/com/mycompany/mavenproject3/
└── docs/
```

## Startup sequence

1. `MainApp.start()` creates the application services and repository implementations.
2. `showLogin()` renders `LoginView`.
3. `AuthService.login()` normalizes the email, reads the stored password hash and checks the account state.
4. `PasswordHasher.verify()` derives PBKDF2-HMAC-SHA256 with the stored salt and compares the hash.
5. On success, `AppSession` stores the current user.
6. `MainApp.openWorkspace()` creates the navigation host and registers page factories.
7. `MainLayout` displays the sidebar, top bar and current page.

## Project workflow

- `ProjectController` receives view actions and calls `ProjectService`.
- `ProjectServiceImpl` reads/writes via `ProjectRepository`.
- `JdbcProjectRepository` uses prepared statements and maps rows to `Project`.
- The service rebuilds an in-memory cache and index after mutations.
- Project status changes and creation are recorded as undo actions.

## Data structures

The five custom structures are documented in [DATA-STRUCTURES-AR.md](DATA-STRUCTURES-AR.md). They serve the in-memory project cache, ID lookup, undo history, defect-priority ordering and recent activity queue. They do not replace database tables or indexes.

## Database

The canonical schema is `database/schema.sql`. The local file `~/.testforge/database.properties` or environment variables configure the connection. The application expects MySQL-compatible JDBC.

## Threading boundary

At present, several JavaFX event handlers call services and JDBC synchronously. For slow queries, this can block the JavaFX Application Thread. A later hardening pass should move database work to JavaFX `Task` / `Service` workers and update controls on the JavaFX thread.
