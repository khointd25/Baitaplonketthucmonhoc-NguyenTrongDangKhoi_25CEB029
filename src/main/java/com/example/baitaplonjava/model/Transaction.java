package com.example.baitaplonjava.model;

import java.io.Serializable;

/**
 * Thực thể Giao dịch Thu/Chi (Transactions)
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String date; // Định dạng YYYY-MM-DD
    private String type; // "INCOME", "EXPENSE"
    private int categoryId;
    private String categoryName; // DTO Field để hiển thị trực tiếp
    private double amount;
    private String note;

    public Transaction() {}

    public Transaction(int id, int userId, String date, String type, int categoryId, String categoryName, double amount, String note) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
