package com.example.baitaplonjava.model;

import java.io.Serializable;

/**
 * Thực thể Hạn mức Chi tiêu (Budgets)
 */
public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private int categoryId;
    private String categoryName; // DTO Field để hiển thị
    private double amount;
    private String monthYear; // Định dạng MM/YYYY

    public Budget() {}

    public Budget(int id, int userId, int categoryId, String categoryName, double amount, String monthYear) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.monthYear = monthYear;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }
}
