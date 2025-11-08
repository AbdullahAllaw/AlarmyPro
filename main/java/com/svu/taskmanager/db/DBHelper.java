package com.svu.taskmanager.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "taskmanager.db";
    private static final int DB_VERSION = 1;

    public DBHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS Tasks (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "priority INTEGER NOT NULL," +
                    "due_date TEXT," +
                    "is_done INTEGER NOT NULL DEFAULT 0," +
                    "created_at TEXT DEFAULT (datetime('now'))" +
                    ")");
            db.execSQL("CREATE TABLE IF NOT EXISTS Notes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "note_text TEXT NOT NULL," +
                    "tag TEXT," +
                    "created_at TEXT DEFAULT (datetime('now'))," +
                    "updated_at TEXT" +
                    ")");
            db.execSQL("CREATE TABLE IF NOT EXISTS Reminders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "task_id INTEGER NOT NULL," +
                    "reminder_time TEXT NOT NULL," +
                    "is_triggered INTEGER NOT NULL DEFAULT 0," +
                    "FOREIGN KEY(task_id) REFERENCES Tasks(id) ON DELETE CASCADE" +
                    ")");
        } catch (SQLException e) {
            Log.e("DBHelper", "Error creating tables", e);
        }
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Reminders");
        db.execSQL("DROP TABLE IF EXISTS Notes");
        db.execSQL("DROP TABLE IF EXISTS Tasks");
        onCreate(db);
    }

    // Tasks
    public Cursor getTasks(String keyword) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM Tasks WHERE title LIKE ? OR description LIKE ? ORDER BY created_at DESC";
        return db.rawQuery(sql, new String[]{"%"+keyword+"%", "%"+keyword+"%"});
    }
    public long insertTask(String title, String description, int priority, String due, int isDone) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title); cv.put("description", description);
        cv.put("priority", priority); cv.put("due_date", due); cv.put("is_done", isDone);
        return db.insert("Tasks", null, cv);
    }
    public void updateTask(long id, String title, String description, int priority, String due, int isDone) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title); cv.put("description", description);
        cv.put("priority", priority); cv.put("due_date", due); cv.put("is_done", isDone);
        db.update("Tasks", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void deleteTask(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("Tasks", "id=?", new String[]{String.valueOf(id)});
    }

    // Notes
    public Cursor getNotes(String keyword) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM Notes WHERE note_text LIKE ? OR tag LIKE ? ORDER BY created_at DESC";
        return db.rawQuery(sql, new String[]{"%"+keyword+"%", "%"+keyword+"%"});
    }
    public long insertNote(String text, String tag) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("note_text", text); cv.put("tag", tag);
        return db.insert("Notes", null, cv);
    }
    public void updateNote(long id, String text, String tag) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("note_text", text); cv.put("tag", tag);
        cv.put("updated_at", "datetime('now')");
        db.update("Notes", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public void deleteNote(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("Notes", "id=?", new String[]{String.valueOf(id)});
    }

    // Reminders / Reports
    public long insertReminder(long taskId, String time) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("task_id", taskId); cv.put("reminder_time", time);
        return db.insert("Reminders", null, cv);
    }
    public Cursor getPendingReminders() {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT id, task_id, reminder_time FROM Reminders WHERE is_triggered = 0";
        return db.rawQuery(sql, null);
    }
    public void markReminderTriggered(long id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_triggered", 1);
        db.update("Reminders", cv, "id=?", new String[]{String.valueOf(id)});
    }
    public Cursor getUrgentNotesBetween(String from, String to) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT note_text, created_at FROM Notes WHERE (tag = 'عاجل' OR tag = 'urgent') " +
                "AND date(created_at) BETWEEN date(?) AND date(?) ORDER BY created_at DESC";
        return db.rawQuery(sql, new String[]{from, to});
    }
    public Cursor getCompletedTasks() {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT title, due_date FROM Tasks WHERE is_done = 1 ORDER BY date(due_date) DESC";
        return db.rawQuery(sql, null);
    }

    public Cursor getNoteById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT id, note_text, tag FROM Notes WHERE id=?", new String[]{String.valueOf(id)});
    }

    public Cursor getTaskById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT id, title, description, priority, due_date, is_done FROM Tasks WHERE id=?", new String[]{String.valueOf(id)});
    }
}
