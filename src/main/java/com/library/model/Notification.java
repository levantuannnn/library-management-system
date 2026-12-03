package com.library.model;

import java.time.LocalDateTime;

/** Bang notifications. Cot DB is_read map sang field boolean "read". */
public class Notification {
    private int id;
    private int userId;
    private String title;
    private String message;
    private String type; // INFO / BORROW / RETURN / FINE / ...
    private boolean read;
    private Integer relatedId;
    private LocalDateTime createdAt;

    public Notification() {
    }

    public Notification(int id, int userId, String title, String message, String type,
                        boolean read, Integer relatedId, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.read = read;
        this.relatedId = relatedId;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public Integer getRelatedId() { return relatedId; }
    public void setRelatedId(Integer relatedId) { this.relatedId = relatedId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
