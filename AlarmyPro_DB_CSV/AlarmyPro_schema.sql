-- Schema extracted from AlarmyPro.db

-- TABLES
CREATE TABLE Notes (id INTEGER PRIMARY KEY AUTOINCREMENT,note_text TEXT NOT NULL,tag TEXT,created_at TEXT DEFAULT (datetime('now')),updated_at TEXT);
CREATE TABLE Reminders (id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,reminder_time TEXT NOT NULL,is_triggered INTEGER NOT NULL DEFAULT 0,FOREIGN KEY(task_id) REFERENCES Tasks(id) ON DELETE CASCADE);
CREATE TABLE Tasks (id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,description TEXT,priority INTEGER NOT NULL,due_date TEXT,is_done INTEGER NOT NULL DEFAULT 0,created_at TEXT DEFAULT (datetime('now')));
CREATE TABLE android_metadata (locale TEXT);

-- VIEWS

-- INDEXES

-- TRIGGERS
