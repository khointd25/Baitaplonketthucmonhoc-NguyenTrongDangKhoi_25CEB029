package com.example.baitaplonjava.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Thực thể Người dùng (Users)
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String username;
    private String passwordHash;
    private String salt;
    private String role; // "ADMIN", "USER"
    private String fullName;
    private String phone; // Lưu trữ dạng giải mã khi ở Client, mã hóa ở DB
    private String email; // Lưu trữ dạng giải mã khi ở Client, mã hóa ở DB
    private String status; // "ACTIVE", "LOCKED"
    private int failedAttempts;
    private String createdAt;

    public User() {}

    public User(int id, String username, String passwordHash, String salt, String role, 
                String fullName, String phone, String email, String status, int failedAttempts, String createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.failedAttempts = failedAttempts;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
