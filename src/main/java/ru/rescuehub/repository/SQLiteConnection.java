package ru.rescuehub.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLiteConnection {
    private static final String DB_FILE = "rescue_hub.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void initDatabase() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS reports (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    kind TEXT NOT NULL CHECK(kind IN ('LOST', 'FOUND')),
                    species TEXT NOT NULL CHECK(species IN ('DOG', 'CAT', 'OTHER')),
                    size TEXT NOT NULL CHECK(size IN ('SMALL', 'MEDIUM', 'LARGE')),
                    color TEXT NOT NULL CHECK(color IN ('BLACK', 'WHITE', 'GRAY', 'BROWN', 'MIXED', 'OTHER')),
                    district TEXT NOT NULL,
                    event_date TEXT NOT NULL,
                    description TEXT NOT NULL CHECK(length(description) BETWEEN 10 AND 500),
                    contact TEXT NOT NULL CHECK(length(contact) BETWEEN 3 AND 80),
                    status TEXT NOT NULL CHECK(status IN ('OPEN', 'RESOLVED', 'ARCHIVED')),
                    created_at TEXT NOT NULL
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS matches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    lost_id INTEGER NOT NULL,
                    found_id INTEGER NOT NULL,
                    score INTEGER NOT NULL CHECK(score BETWEEN 0 AND 100),
                    status TEXT NOT NULL CHECK(status IN ('PENDING', 'REJECTED', 'CONFIRMED')),
                    created_at TEXT NOT NULL,
                    decided_at TEXT,
                    UNIQUE(lost_id, found_id),
                    FOREIGN KEY (lost_id) REFERENCES reports(id),
                    FOREIGN KEY (found_id) REFERENCES reports(id)
                )
            """);
        }
    }

    public static boolean databaseExists() {
        return Files.exists(Path.of(DB_FILE));
    }

    public static void deleteDatabase() {
        try {
            Files.deleteIfExists(Path.of(DB_FILE));
        } catch (Exception ignored) {
        }
    }
}
