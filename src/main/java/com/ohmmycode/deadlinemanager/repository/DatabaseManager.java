package com.ohmmycode.deadlinemanager.repository;

import com.ohmmycode.deadlinemanager.exception.RepositoryException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the SQLite database location and schema. Hands out short-lived connections
 * that the caller is expected to close (typically via try-with-resources). SQLite is
 * file-based, so a fresh connection per operation is correct and avoids the previous
 * bug where a single shared connection was closed by repository try-with-resources
 * blocks and then silently reopened on every call.
 */
public class DatabaseManager {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);

    private static DatabaseManager instance;
    private final Path dbPath;

    private DatabaseManager(Path dbPath) {
        this.dbPath = dbPath;
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            Path dataDir = Paths.get("data");
            Path db = dataDir.resolve("app.db");
            instance = new DatabaseManager(db);
        }
        return instance;
    }

    public static synchronized DatabaseManager createForTesting(Path dbPath) {
        DatabaseManager manager = new DatabaseManager(dbPath);
        manager.initialize();
        return manager;
    }

    public static synchronized void resetInstance() {
        instance = null;
    }

    public void initialize() {
        try {
            if (dbPath.getParent() != null) {
                Files.createDirectories(dbPath.getParent());
            }
            try (Connection conn = openConnection();
                 Statement stmt = conn.createStatement()) {
                createSchema(stmt);
            }
            logger.info("Database initialized at {}", dbPath.toAbsolutePath());
        } catch (SQLException e) {
            throw new RepositoryException("Failed to initialize database", e);
        } catch (Exception e) {
            throw new RepositoryException("Failed to prepare database directory", e);
        }
    }

    private void createSchema(Statement stmt) throws SQLException {
        stmt.execute("""
                CREATE TABLE IF NOT EXISTS deadlines (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    due_date TEXT NOT NULL,
                    due_time TEXT,
                    category TEXT NOT NULL,
                    priority TEXT NOT NULL,
                    status TEXT NOT NULL,
                    course_name TEXT,
                    tags TEXT,
                    attachment_path TEXT,
                    reminder_days INTEGER DEFAULT 3,
                    notes TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """);

        stmt.execute("""
                CREATE TABLE IF NOT EXISTS activity_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    action_type TEXT NOT NULL,
                    entity_type TEXT NOT NULL,
                    entity_id INTEGER,
                    description TEXT NOT NULL,
                    created_at TEXT NOT NULL
                )
                """);

        stmt.execute("""
                CREATE TABLE IF NOT EXISTS settings (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL
                )
                """);
    }

    private Connection openConnection() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath.toAbsolutePath());
        conn.setAutoCommit(true);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA busy_timeout = 5000");
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /**
     * Returns a new connection. The caller owns it and must close it
     * (repositories do this with try-with-resources).
     */
    public Connection getConnection() {
        try {
            return openConnection();
        } catch (SQLException e) {
            throw new RepositoryException("Failed to obtain database connection", e);
        }
    }

    public Path getDbPath() {
        return dbPath;
    }

    /**
     * No-op: connections are per-operation and closed by their callers. Kept so the
     * application lifecycle ({@code ApplicationContext.shutdown}) and tests can call it.
     */
    public void close() {
        // intentionally empty
    }
}
