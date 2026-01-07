package com.example.mergeall.models;

import com.google.firebase.Timestamp;

public class Comment {
    public String id;
    public String text;
    public String userId;
    public String userName;
    public Timestamp timestamp;
    public boolean edited;
    public Timestamp editTimestamp;

    // Empty constructor for Firestore
    public Comment() {}

    public Comment(String text, String userId, String userName) {
        this.text = text;
        this.userId = userId;
        this.userName = userName;
        this.timestamp = Timestamp.now();
        this.edited = false;
    }

    // Getters
    public String getId() { return id; }
    public String getText() { return text; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public Timestamp getTimestamp() { return timestamp; }
    public boolean isEdited() { return edited; }
    public Timestamp getEditTimestamp() { return editTimestamp; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
    public void setEdited(boolean edited) { this.edited = edited; }
    public void setEditTimestamp(Timestamp editTimestamp) { this.editTimestamp = editTimestamp; }
}