package com.svu.taskmanager.model;
public class Task {
    public long id; public String title; public String description; public int priority; public String dueDate; public boolean isDone;
    public Task(long id, String title, String description, int priority, String dueDate, boolean isDone) {
        this.id = id; this.title = title; this.description = description; this.priority = priority; this.dueDate = dueDate; this.isDone = isDone;
    }
}