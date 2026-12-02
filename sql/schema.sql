-- Rescue Hub Schema
-- PRAGMA foreign_keys = ON;  -- выполняется при каждом соединении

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
);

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
);
