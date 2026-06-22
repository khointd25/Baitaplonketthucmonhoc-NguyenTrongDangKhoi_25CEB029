package com.example.baitaplonjava.model;

import java.io.Serializable;

/**
 * Thực thể Nhật ký Hệ thống (System Logs)
 */
public class SystemLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String timestamp;
    private String username;
    private String action; // e.g. "LOGIN", "CREATE_TRANSACTION", "IMPORT_XML"
    private String status; // "SUCCESS", "FAILED"
    private String details;

    public SystemLog() {}

    public SystemLog(int id, String timestamp, String username, String action, String status, String details) {
        this.id = id;
        this.timestamp = timestamp;
        this.username = username;
        this.action = action;
        this.status = status;
        this.details = details;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
