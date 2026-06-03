# Student Deadline Manager

A production-style Java desktop application for students to track academic deadlines, plan weekly work, and export reports. Built with Java 21, JavaFX, SQLite, and a layered architecture that keeps business logic out of the UI.

## Features

- **Deadline CRUD** — Create, edit, view, and delete deadlines with validation
- **Dashboard** — Overview stats (total, completed, overdue, due today, due soon, upcoming) with quick-access lists
- **Deadline list** — Search, filter by category/status, sort by due date, toggle completed items
- **Calendar** — Monthly grid showing deadlines per day
- **Weekly planner** — Seven-day column view for the current week
- **Due Soon** — Focused view for overdue and upcoming deadlines (configurable threshold)
- **Attachments** — Copy files to `data/attachments/` with safe filenames; open or handle missing files gracefully
- **Export** — CSV and PDF reports saved to `data/exports/`
- **Reports & charts** — Pie charts of deadlines by category and by status, plus a recent-activity feed
- **Reminders** — On launch, a summary of overdue / due-today / due-soon deadlines; a live count badge on the sidebar
- **Dashboard progress** — Overall completion percentage with a progress bar
- **Settings** — Student name, due-soon threshold, default reminder days, and UI language (persisted in SQLite)
- **Localization** — Full Turkish/English UI (default Turkish); dates, month and weekday names follow the active language
- **Activity log** — Tracks create, update, delete, export, and settings changes
- **Premium dark UI** — Elevated cards, gradient accents, styled controls/scrollbars, colored status badges

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| UI | JavaFX 21 |
| Database | SQLite via JDBC |
| Build | Maven |
| Logging | SLF4J + Logback |
| Export | OpenCSV, Apache PDFBox |
| Tests | JUnit 5 |

## Architecture

Strict separation of concerns — **no SQL or business logic in the UI layer**.

```
com.ohmmycode.deadlinemanager
├── app/          Application entry point and dependency wiring
├── model/        Domain entities and enums
├── repository/   Database access (JDBC)
├── service/      Business logic
├── ui/           JavaFX views and components
├── util/         Helpers (dates, files, CSV, PDF, validation)
└── exception/    Custom exceptions
```

### Computed Status Rules

| State | Rule |
|-------|------|
| Completed | Status is Completed (always) |
| Due Today | Due date equals today |
| Due Soon | Due within N days (default 3, configurable) |
| Upcoming | Due date beyond threshold |
| Overdue | Past due and not completed |

### Localization

All UI strings live in `src/main/resources/i18n/messages*.properties` and are resolved through
`util.I18n` (`t(key)`, `t(key, args)`, plus enum/plural helpers). The bundle is loaded with a
no-fallback control so an English request never leaks the Turkish system locale. The active
language is read from settings on startup (default **Turkish**) and can be switched live from
**Settings → Language**, which rebuilds the UI in place. Dates, month and weekday names use
`java.time` localized formatting for the active locale.

## Prerequisites

- **JDK 21** or later
- **Maven 3.8+**
- JavaFX is included via Maven dependencies (no separate install required)

## Getting Started

### Clone and build

```bash
cd student-deadline-manager
mvn compile
```

### Run tests

```bash
mvn test
```

### Run the application

```bash
mvn javafx:run
```

Alternatively:

```bash
mvn clean package
java --module-path <path-to-javafx> --add-modules javafx.controls,javafx.fxml -jar target/student-deadline-manager-1.0.0.jar
```

The `javafx:run` goal is the recommended approach.

## Project Structure

```
student-deadline-manager/
├── pom.xml
├── README.md
├── data/
│   ├── app.db              (created at runtime)
│   ├── app.log             (created at runtime)
│   ├── attachments/        (stored files)
│   └── exports/            (CSV/PDF output)
└── src/
    ├── main/java/com/ohmmycode/deadlinemanager/
    │   ├── app/Main.java
    │   ├── model/
    │   ├── repository/
    │   ├── service/
    │   ├── ui/
    │   ├── util/
    │   └── exception/
    ├── main/resources/
    │   ├── styles/app.css
    │   ├── i18n/messages.properties      (English, base)
    │   ├── i18n/messages_tr.properties   (Turkish)
    │   └── logback.xml
    └── test/java/            (JUnit 5 tests)
```

## Database Schema

SQLite database at `data/app.db`:

- **deadlines** — All deadline fields (title, due date/time, category, priority, status, course, tags, attachment path, notes, timestamps)
- **activity_logs** — Action audit trail
- **settings** — Key-value application settings

## Usage Tips

1. Start on the **Dashboard** for a quick overview of what needs attention.
2. Use **Add Deadline** from the sidebar or the list view toolbar.
3. Attach supporting documents (syllabi, rubrics) via the form's attachment picker.
4. Adjust the **Due Soon** threshold in **Settings** to match your planning style.
5. Export deadlines before the end of term via **Reports & Export**.

## Testing

Tests use temporary databases and file directories — they never touch production `data/app.db`.

| Test Class | Coverage |
|------------|----------|
| `DeadlineStatusServiceTest` | Status computation, days remaining, overdue/due soon |
| `DeadlineServiceTest` | CRUD, validation, search, sort |
| `DashboardServiceTest` | Stats aggregation |
| `FileStorageServiceTest` | Safe filenames, copy, delete |
| `ExportServiceTest` | CSV/PDF generation |
| `RepositoryTest` | JDBC CRUD for all repositories |
| `CssSanityTest` | Parses `app.css` with the JavaFX CSS parser to catch stylesheet syntax errors |

## Known Limitations

- Single-user desktop app; no multi-user sync or cloud backup
- Attachment open relies on the OS default application (`Desktop.open`)
- PDF export uses a simple text layout (not a full template engine)
- Reminders are shown in-app on launch; there is no OS-level/background notification
- CSV/PDF exports keep English column headers (data-interchange format) regardless of UI language
- JavaFX requires a graphical environment (headless CI runs tests only)

## License

This project is provided as an educational/demonstration application.

## Author

Built for the **OhmmyCode Student Planner** series — package `com.ohmmycode.deadlinemanager`.
