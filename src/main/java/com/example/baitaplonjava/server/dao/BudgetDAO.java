package com.example.baitaplonjava.server.dao;

import com.example.baitaplonjava.model.Budget;
import com.example.baitaplonjava.server.db.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp DAO quản lý hạn mức ngân sách chi tiêu (budgets)
 */
public class BudgetDAO {

    private Budget mapBudget(ResultSet rs) throws SQLException {
        Budget b = new Budget();
        b.setId(rs.getInt("id"));
        b.setUserId(rs.getInt("user_id"));
        b.setCategoryId(rs.getInt("category_id"));
        b.setCategoryName(rs.getString("category_name"));
        b.setAmount(rs.getDouble("amount"));
        b.setMonthYear(rs.getString("month_year"));
        return b;
    }

    public List<Budget> findByUserId(int userId) {
        List<Budget> list = new ArrayList<>();
        String sql = "SELECT b.*, c.name AS category_name FROM budgets b "
                + "JOIN categories c ON b.category_id = c.id "
                + "WHERE b.user_id = ? ORDER BY b.month_year DESC, c.name ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBudget(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Budget> findByUserIdAndMonth(int userId, String monthYear) {
        List<Budget> list = new ArrayList<>();
        String sql = "SELECT b.*, c.name AS category_name FROM budgets b "
                + "JOIN categories c ON b.category_id = c.id "
                + "WHERE b.user_id = ? AND b.month_year = ? ORDER BY c.name ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, monthYear);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBudget(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Budget findByUserIdAndCategoryAndMonth(int userId, int categoryId, String monthYear) {
        String sql = "SELECT b.*, c.name AS category_name FROM budgets b "
                + "JOIN categories c ON b.category_id = c.id "
                + "WHERE b.user_id = ? AND b.category_id = ? AND b.month_year = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, categoryId);
            pstmt.setString(3, monthYear);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapBudget(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Budget budget) {
        String sql = "INSERT INTO budgets (user_id, category_id, amount, month_year) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, budget.getUserId());
            pstmt.setInt(2, budget.getCategoryId());
            pstmt.setDouble(3, budget.getAmount());
            pstmt.setString(4, budget.getMonthYear());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Budget budget) {
        String sql = "UPDATE budgets SET amount = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, budget.getAmount());
            pstmt.setInt(2, budget.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM budgets WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
