package com.svu.taskmanager.model;
public class Note {
    public long id; public String text; public String tag; public String createdAt;
    public Note(long id, String text, String tag, String createdAt) {
        this.id = id; this.text = text; this.tag = tag; this.createdAt = createdAt;
    }
}