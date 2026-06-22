package com.example.baitaplonjava.server.dao;

import com.example.baitaplonjava.model.Transaction;
import com.example.baitaplonjava.server.db.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lớp DAO quản lý thao tác CSDL cho bảng giao dịch (transactions)
 */
public class TransactionDAO {

    private Transaction mapTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setDate(rs.getString("date"));
        t.setType(rs.getString("type"));
        t.setCategoryId(rs.getInt("category_id"));
        t.setCategoryName(rs.getString("category_name")); // Lấy từ kết quả JOIN
        t.setAmount(rs.getDouble("amount"));
        t.setNote(rs.getString("note"));
        return t;
    }

    public List<Transaction> findByUserId(int userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, c.name AS category_name FROM transactions t "
                + "LEFT JOIN categories c ON t.category_id = c.id "
                + "WHERE t.user_id = ? ORDER BY t.date DESC, t.id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Tìm kiếm và phân trang giao dịch
     */
    public List<Transaction> searchTransactions(int userId, String keyword, String type, String startDate, String endDate, int limit, int offset) {
        List<Transaction> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT t.*, c.name AS category_name FROM transactions t ")
                .append("LEFT JOIN categories c ON t.category_id = c.id ")
                .append("WHERE t.user_id = ? ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (t.note LIKE ? OR c.name LIKE ?) ");
        }
        if (type != null && !type.equals("ALL")) {
            sql.append("AND t.type = ? ");
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append("AND t.date >= ? ");
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append("AND t.date <= ? ");
        }
        sql.append("ORDER BY t.date DESC, t.id DESC LIMIT ? OFFSET ?");

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.trim() + "%";
                pstmt.setString(paramIndex++, kw);
                pstmt.setString(paramIndex++, kw);
            }
            if (type != null && !type.equals("ALL")) {
                pstmt.setString(paramIndex++, type);
            }
            if (startDate != null && !startDate.isEmpty()) {
                pstmt.setString(paramIndex++, startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                pstmt.setString(paramIndex++, endDate);
            }
            pstmt.setInt(paramIndex++, limit);
            pstmt.setInt(paramIndex++, offset);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Đếm tổng số lượng giao dịch tìm kiếm (để phân trang)
     */
    public int countSearchTransactions(int userId, String keyword, String type, String startDate, String endDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM transactions t ")
                .append("LEFT JOIN categories c ON t.category_id = c.id ")
                .append("WHERE t.user_id = ? ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (t.note LIKE ? OR c.name LIKE ?) ");
        }
        if (type != null && !type.equals("ALL")) {
            sql.append("AND t.type = ? ");
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append("AND t.date >= ? ");
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append("AND t.date <= ? ");
        }

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = "%" + keyword.trim() + "%";
                pstmt.setString(paramIndex++, kw);
                pstmt.setString(paramIndex++, kw);
            }
            if (type != null && !type.equals("ALL")) {
                pstmt.setString(paramIndex++, type);
            }
            if (startDate != null && !startDate.isEmpty()) {
                pstmt.setString(paramIndex++, startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                pstmt.setString(paramIndex++, endDate);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Transaction findById(int id) {
        String sql = "SELECT t.*, c.name AS category_name FROM transactions t "
                + "LEFT JOIN categories c ON t.category_id = c.id "
                + "WHERE t.id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapTransaction(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Transaction t) {
        String sql = "INSERT INTO transactions (user_id, date, type, category_id, amount, note) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, t.getUserId());
            pstmt.setString(2, t.getDate());
            pstmt.setString(3, t.getType());
            pstmt.setInt(4, t.getCategoryId());
            pstmt.setDouble(5, t.getAmount());
            pstmt.setString(6, t.getNote());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Transaction t) {
        String sql = "UPDATE transactions SET date = ?, type = ?, category_id = ?, amount = ?, note = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, t.getDate());
            pstmt.setString(2, t.getType());
            pstmt.setInt(3, t.getCategoryId());
            pstmt.setDouble(4, t.getAmount());
            pstmt.setString(5, t.getNote());
            pstmt.setInt(6, t.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Sử dụng Transaction để Import dữ liệu lớn an toàn (Rollback nếu lỗi)
     */
    public boolean insertBatch(List<Transaction> list) {
        String sql = "INSERT INTO transactions (user_id, date, type, category_id, amount, note) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (Transaction t : list) {
                    pstmt.setInt(1, t.getUserId());
                    pstmt.setString(2, t.getDate());
                    pstmt.setString(3, t.getType());
                    pstmt.setInt(4, t.getCategoryId());
                    pstmt.setDouble(5, t.getAmount());
                    pstmt.setString(6, t.getNote());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
            
            conn.commit(); // Thành công hết -> Commit
            return true;
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Lỗi chèn lô. Rollback. Chi tiết: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Lỗi -> Rollback
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Tính tổng số tiền theo loại (Thu/Chi) trong khoảng thời gian
     */
    public double sumAmount(int userId, String type, String startDate, String endDate) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE user_id = ? AND type = ? AND date >= ? AND date <= ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, type);
            pstmt.setString(3, startDate);
            pstmt.setString(4, endDate);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Thống kê tổng chi tiêu theo từng danh mục
     */
    public Map<String, Double> expenseByCategory(int userId, String startDate, String endDate) {
        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT c.name, SUM(t.amount) FROM transactions t "
                + "JOIN categories c ON t.category_id = c.id "
                + "WHERE t.user_id = ? AND t.type = 'EXPENSE' AND t.date >= ? AND t.date <= ? "
                + "GROUP BY c.id";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, startDate);
            pstmt.setString(3, endDate);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getDouble(2));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Thống kê Thu vs Chi theo từng tháng để vẽ BarChart
     * Trả về List các Map có dạng: month -> "06/2026", income -> 1000.0, expense -> 500.0
     */
    public List<Map<String, Object>> getMonthlyStats(int userId) {
        List<Map<String, Object>> stats = new ArrayList<>();
        // Lấy dữ liệu gom nhóm theo tháng YYYY-MM
        String sql = "SELECT strftime('%m/%Y', date) as month_yr, " +
                     "SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as inc, " +
                     "SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as exp " +
                     "FROM transactions WHERE user_id = ? " +
                     "GROUP BY month_yr " +
                     "ORDER BY date ASC LIMIT 12";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> monthData = new HashMap<>();
                    monthData.put("month", rs.getString("month_yr"));
                    monthData.put("income", rs.getDouble("inc"));
                    monthData.put("expense", rs.getDouble("exp"));
                    stats.add(monthData);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }
}
