package com.example.baitaplonjava.server.dao;

import com.example.baitaplonjava.model.SystemLog;
import com.example.baitaplonjava.server.db.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp DAO quản lý ghi nhận nhật ký hệ thống (system_logs)
 */
public class SystemLogDAO {

    public List<SystemLog> findAll() {
        List<SystemLog> list = new ArrayList<>();
        String sql = "SELECT * FROM system_logs ORDER BY id DESC LIMIT 500"; // Giới hạn 500 dòng mới nhất
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new SystemLog(
                        rs.getInt("id"),
                        rs.getString("timestamp"),
                        rs.getString("username"),
                        rs.getString("action"),
                        rs.getString("status"),
                        rs.getString("details")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(SystemLog log) {
        String sql = "INSERT INTO system_logs (timestamp, username, action, status, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, log.getTimestamp());
            pstmt.setString(2, log.getUsername());
            pstmt.setString(3, log.getAction());
            pstmt.setString(4, log.getStatus());
            pstmt.setString(5, log.getDetails());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean clearAll() {
        String sql = "DELETE FROM system_logs";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql) >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
