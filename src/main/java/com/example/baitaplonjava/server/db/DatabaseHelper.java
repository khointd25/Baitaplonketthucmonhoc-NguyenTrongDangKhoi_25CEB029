package com.example.baitaplonjava.server.db;

import com.example.baitaplonjava.util.ConfigLoader;
import com.example.baitaplonjava.server.security.PasswordUtil;
import com.example.baitaplonjava.server.security.AESUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Quản lý kết nối CSDL SQLite và khởi tạo cấu trúc bảng dữ liệu mẫu
 */
public class DatabaseHelper {
    private static String dbUrl;

    static {
        dbUrl = ConfigLoader.getServerProp("database.url", "jdbc:sqlite:finance.db");
    }

    /**
     * Mở và trả về đối tượng kết nối Connection đến SQLite
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    /**
     * Khởi tạo cấu trúc các bảng CSDL và chèn dữ liệu mẫu nếu chưa có
     */
    public static void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            
            // 1. Bảng Users
            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "username TEXT NOT NULL UNIQUE,"
                    + "password_hash TEXT NOT NULL,"
                    + "salt TEXT NOT NULL,"
                    + "role TEXT NOT NULL," // "ADMIN", "USER"
                    + "full_name TEXT NOT NULL,"
                    + "phone TEXT," // Mã hóa AES
                    + "email TEXT," // Mã hóa AES
                    + "status TEXT NOT NULL DEFAULT 'ACTIVE'," // "ACTIVE", "LOCKED"
                    + "failed_attempts INTEGER NOT NULL DEFAULT 0,"
                    + "created_at TEXT NOT NULL"
                    + ");");

            // 2. Bảng Categories
            stmt.execute("CREATE TABLE IF NOT EXISTS categories ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "user_id INTEGER NOT NULL,"
                    + "name TEXT NOT NULL,"
                    + "type TEXT NOT NULL," // "INCOME", "EXPENSE"
                    + "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE"
                    + ");");

            // 3. Bảng Transactions
            stmt.execute("CREATE TABLE IF NOT EXISTS transactions ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "user_id INTEGER NOT NULL,"
                    + "date TEXT NOT NULL," // YYYY-MM-DD
                    + "type TEXT NOT NULL," // "INCOME", "EXPENSE"
                    + "category_id INTEGER NOT NULL,"
                    + "amount REAL NOT NULL,"
                    + "note TEXT,"
                    + "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,"
                    + "FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE CASCADE"
                    + ");");

            // 4. Bảng Budgets
            stmt.execute("CREATE TABLE IF NOT EXISTS budgets ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "user_id INTEGER NOT NULL,"
                    + "category_id INTEGER NOT NULL,"
                    + "amount REAL NOT NULL,"
                    + "month_year TEXT NOT NULL," // MM/YYYY
                    + "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,"
                    + "FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE CASCADE"
                    + ");");

            // 5. Bảng System Logs
            stmt.execute("CREATE TABLE IF NOT EXISTS system_logs ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "timestamp TEXT NOT NULL,"
                    + "username TEXT NOT NULL,"
                    + "action TEXT NOT NULL,"
                    + "status TEXT NOT NULL,"
                    + "details TEXT"
                    + ");");

            System.out.println("[DB Helper] Kiểm tra & Khởi tạo cấu trúc các bảng thành công.");
            
            // Gieo dữ liệu mẫu nếu bảng users chưa có dữ liệu
            seedData(conn);

        } catch (SQLException e) {
            System.err.println("[DB Helper] Lỗi khởi tạo cơ sở dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.next() && rs.getInt(1) > 0) {
                // Đã có dữ liệu, không cần gieo
                return;
            }
            
            System.out.println("[DB Helper] CSDL trống. Đang gieo dữ liệu mẫu...");

            String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // 1. Tạo tài khoản Admin (admin/admin123)
            String adminSalt = PasswordUtil.generateSalt();
            String adminHash = PasswordUtil.hashPassword("admin123", adminSalt);
            String encAdminPhone = AESUtil.encrypt("0912345678");
            String encAdminEmail = AESUtil.encrypt("admin@finance.com");
            stmt.execute(String.format("INSERT INTO users (username, password_hash, salt, role, full_name, phone, email, status, failed_attempts, created_at) "
                    + "VALUES ('admin', '%s', '%s', 'ADMIN', 'Quản trị viên', '%s', '%s', 'ACTIVE', 0, '%s')",
                    adminHash, adminSalt, encAdminPhone, encAdminEmail, nowStr));

            // 2. Tạo tài khoản User thường (user/user123)
            String userSalt = PasswordUtil.generateSalt();
            String userHash = PasswordUtil.hashPassword("user123", userSalt);
            String encUserPhone = AESUtil.encrypt("0987654321");
            String encUserEmail = AESUtil.encrypt("user@finance.com");
            stmt.execute(String.format("INSERT INTO users (username, password_hash, salt, role, full_name, phone, email, status, failed_attempts, created_at) "
                    + "VALUES ('user', '%s', '%s', 'USER', 'Nguyễn Văn A', '%s', '%s', 'ACTIVE', 0, '%s')",
                    userHash, userSalt, encUserPhone, encUserEmail, nowStr));

            // Lấy ID vừa tạo
            int adminId = 1;
            int userId = 2;
            
            // 3. Tạo danh mục mẫu cho Admin và User
            // Danh mục Admin
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (1, 1, 'Lương', 'INCOME')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (2, 1, 'Ăn uống', 'EXPENSE')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (3, 1, 'Mua sắm', 'EXPENSE')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (4, 1, 'Nhà ở', 'EXPENSE')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (5, 1, 'Giải trí', 'EXPENSE')");

            // Danh mục User
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (6, 2, 'Lương', 'INCOME')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (7, 2, 'Kinh doanh', 'INCOME')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (8, 2, 'Ăn uống', 'EXPENSE')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (9, 2, 'Di chuyển', 'EXPENSE')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (10, 2, 'Mua sắm', 'EXPENSE')");
            stmt.execute("INSERT INTO categories (id, user_id, name, type) VALUES (11, 2, 'Học tập', 'EXPENSE')");

            // 4. Tạo giao dịch mẫu (Transactions) cho User trong 2 tháng qua để vẽ biểu đồ
            String todayStr = LocalDate.now().toString();
            String prevMonthStr = LocalDate.now().minusMonths(1).toString();
            
            // Giao dịch tháng trước
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + prevMonthStr + "', 'INCOME', 6, 15000000.0, 'Lương tháng trước')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + prevMonthStr + "', 'INCOME', 7, 3000000.0, 'Bán đồ cũ')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + prevMonthStr + "', 'EXPENSE', 8, 4500000.0, 'Tiền ăn uống cả tháng trước')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + prevMonthStr + "', 'EXPENSE', 9, 1200000.0, 'Đổ xăng & Grab')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + prevMonthStr + "', 'EXPENSE', 10, 2500000.0, 'Mua quần áo')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + prevMonthStr + "', 'EXPENSE', 11, 3000000.0, 'Học phí tiếng Anh')");

            // Giao dịch tháng này
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + todayStr + "', 'INCOME', 6, 15000000.0, 'Lương tháng này')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + todayStr + "', 'EXPENSE', 8, 3200000.0, 'Ăn tối sang trọng & ăn hàng ngày')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + todayStr + "', 'EXPENSE', 9, 800000.0, 'Tiền đi lại')");
            stmt.execute("INSERT INTO transactions (user_id, date, type, category_id, amount, note) "
                    + "VALUES (2, '" + todayStr + "', 'EXPENSE', 10, 1500000.0, 'Mua sách và đồ dùng')");

            // 5. Tạo hạn mức chi tiêu mẫu (Budgets) cho User tháng này
            String curMonthYear = String.format("%02d/%d", LocalDate.now().getMonthValue(), LocalDate.now().getYear());
            stmt.execute(String.format("INSERT INTO budgets (user_id, category_id, amount, month_year) VALUES (2, 8, 4000000.0, '%s')", curMonthYear)); // Hạn mức Ăn uống 4tr
            stmt.execute(String.format("INSERT INTO budgets (user_id, category_id, amount, month_year) VALUES (2, 9, 1000000.0, '%s')", curMonthYear)); // Hạn mức Di chuyển 1tr
            stmt.execute(String.format("INSERT INTO budgets (user_id, category_id, amount, month_year) VALUES (2, 10, 2000000.0, '%s')", curMonthYear)); // Hạn mức Mua sắm 2tr

            // 6. Tạo log mẫu
            stmt.execute(String.format("INSERT INTO system_logs (timestamp, username, action, status, details) VALUES ('%s', 'system', 'DB_INIT', 'SUCCESS', 'Khởi tạo dữ liệu gieo ban đầu')", nowStr));

            System.out.println("[DB Helper] Gieo dữ liệu mẫu hoàn tất.");
        }
    }
}
