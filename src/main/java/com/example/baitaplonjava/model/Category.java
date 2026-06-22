package com.example.baitaplonjava.model;

import java.io.Serializable;

/**
 * Thực thể Danh mục Thu/Chi (Categories)
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String name;
    private String type; // "INCOME" (Thu nhập), "EXPENSE" (Chi tiêu)

    public Category() {}

    public Category(int id, int userId, String name, String type) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return name + " (" + (type.equals("INCOME") ? "Thu" : "Chi") + ")";
    }
}
