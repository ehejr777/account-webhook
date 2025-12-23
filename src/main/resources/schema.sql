CREATE TABLE IF NOT EXISTS inbox_event (
                                           id INTEGER PRIMARY KEY AUTOINCREMENT,
                                           event_id TEXT NOT NULL UNIQUE,
                                           event_type TEXT NOT NULL,
                                           payload TEXT NOT NULL,
                                           status TEXT NOT NULL,
                                           error_message TEXT,
                                           created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT
    );

CREATE INDEX IF NOT EXISTS idx_inbox_event_status
    ON inbox_event(status);

CREATE TABLE IF NOT EXISTS account (
                                       account_key TEXT PRIMARY KEY,
                                       email TEXT,
                                       status TEXT NOT NULL,
                                       created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );
