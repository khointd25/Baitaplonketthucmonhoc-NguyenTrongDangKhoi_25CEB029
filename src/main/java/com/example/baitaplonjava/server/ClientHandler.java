package com.example.baitaplonjava.server;

import com.example.baitaplonjava.model.*;
import com.example.baitaplonjava.server.dao.*;
import com.example.baitaplonjava.server.security.PasswordUtil;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Xử lý từng kết nối Client trên một Thread riêng biệt
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final BudgetDAO budgetDAO = new BudgetDAO();
    private final SystemLogDAO logDAO = new SystemLogDAO();

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            
            while (true) {
                // Đọc request từ client. Nếu client ngắt kết nối, sẽ ném EOFException và luồng thoát.
                Object obj = ois.readObject();
                if (!(obj instanceof Request)) {
                    continue;
                }
                
                Request req = (Request) obj;
                Response res = handleRequest(req);
                
                // Gửi phản hồi về cho client
                oos.writeObject(res);
                oos.flush();
            }
        } catch (java.io.EOFException | java.net.SocketException e) {
            // Client ngắt kết nối bình thường
            System.out.println("[ClientHandler] Client đã ngắt kết nối: " + socket.getRemoteSocketAddress());
        } catch (Exception e) {
            System.err.println("[ClientHandler] Lỗi xử lý Client: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Phân loại và xử lý request nghiệp vụ
     */
    private Response handleRequest(Request req) {
        String action = req.getAction();
        Object data = req.getData();
        String operator = req.getSessionToken() != null ? req.getSessionToken() : "system";

        try {
            switch (action) {
                case "LOGIN": {
                    Map<?, ?> credentials = (Map<?, ?>) data;
                    String username = (String) credentials.get("username");
                    String password = (String) credentials.get("password");
                    
                    User user = userDAO.findByUsername(username);
                    if (user == null) {
                        writeLog(username, "LOGIN", "FAILED", "Không tìm thấy tên đăng nhập");
                        return new Response(false, "Tài khoản hoặc mật khẩu không chính xác.");
                    }
                    
                    if ("LOCKED".equals(user.getStatus())) {
                        writeLog(username, "LOGIN", "FAILED", "Tài khoản đang bị khóa");
                        return new Response(false, "Tài khoản đang bị khóa tạm thời do đăng nhập sai nhiều lần.");
                    }

                    boolean matched = PasswordUtil.verifyPassword(password, user.getPasswordHash(), user.getSalt());
                    if (matched) {
                        // Reset số lần đăng nhập sai
                        userDAO.updateFailedAttempts(username, 0);
                        writeLog(username, "LOGIN", "SUCCESS", "Đăng nhập thành công với quyền " + user.getRole());
                        
                        // Xoá mật khẩu hash trước khi gửi về client bảo mật
                        user.setPasswordHash(null);
                        user.setSalt(null);
                        return new Response(true, "Đăng nhập thành công.", user);
                    } else {
                        int attempts = user.getFailedAttempts() + 1;
                        userDAO.updateFailedAttempts(username, attempts);
                        String msg = "Tài khoản hoặc mật khẩu không chính xác.";
                        
                        if (attempts >= 3) {
                            userDAO.updateStatus(username, "LOCKED");
                            msg = "Tài khoản của bạn đã bị khóa tạm thời do đăng nhập sai 3 lần.";
                            writeLog(username, "LOGIN", "LOCKED", "Khóa tài khoản do sai 3 lần");
                        } else {
                            writeLog(username, "LOGIN", "FAILED", "Sai mật khẩu lần thứ " + attempts);
                        }
                        return new Response(false, msg);
                    }
                }

                case "GET_DASHBOARD_STATS": {
                    int userId = (Integer) data;
                    String currentMonthYear = String.format("%02d/%d", LocalDate.now().getMonthValue(), LocalDate.now().getYear());
                    String startOfMonth = LocalDate.now().withDayOfMonth(1).toString();
                    String endOfMonth = LocalDate.now().with(java.time.temporal.TemporalAdjusters.lastDayOfMonth()).toString();

                    double totalIncome = transactionDAO.sumAmount(userId, "INCOME", "1970-01-01", "2999-12-31");
                    double totalExpense = transactionDAO.sumAmount(userId, "EXPENSE", "1970-01-01", "2999-12-31");
                    double currentBalance = totalIncome - totalExpense;

                    double monthIncome = transactionDAO.sumAmount(userId, "INCOME", startOfMonth, endOfMonth);
                    double monthExpense = transactionDAO.sumAmount(userId, "EXPENSE", startOfMonth, endOfMonth);

                    Map<String, Double> expenseByCategory = transactionDAO.expenseByCategory(userId, startOfMonth, endOfMonth);
                    List<Map<String, Object>> monthlyStats = transactionDAO.getMonthlyStats(userId);

                    Map<String, Object> stats = new HashMap<>();
                    stats.put("currentBalance", currentBalance);
                    stats.put("monthIncome", monthIncome);
                    stats.put("monthExpense", monthExpense);
                    stats.put("expenseByCategory", expenseByCategory);
                    stats.put("monthlyStats", monthlyStats);

                    return new Response(true, "Lấy thống kê thành công.", stats);
                }

                // --- GIAO DỊCH (TRANSACTIONS) ---
                case "GET_TRANSACTIONS_PAGED": {
                    Map<?, ?> params = (Map<?, ?>) data;
                    int userId = (Integer) params.get("userId");
                    String keyword = (String) params.get("keyword");
                    String type = (String) params.get("type");
                    String startDate = (String) params.get("startDate");
                    String endDate = (String) params.get("endDate");
                    int limit = (Integer) params.get("limit");
                    int offset = (Integer) params.get("offset");

                    List<Transaction> list = transactionDAO.searchTransactions(userId, keyword, type, startDate, endDate, limit, offset);
                    int totalCount = transactionDAO.countSearchTransactions(userId, keyword, type, startDate, endDate);

                    Map<String, Object> result = new HashMap<>();
                    result.put("list", list);
                    result.put("totalCount", totalCount);

                    return new Response(true, "Tải giao dịch thành công.", result);
                }

                case "ADD_TRANSACTION": {
                    Transaction t = (Transaction) data;
                    boolean success = transactionDAO.insert(t);
                    if (success) {
                        writeLog(operator, "ADD_TRANSACTION", "SUCCESS", String.format("Thêm giao dịch %.0fđ danh mục %s", t.getAmount(), t.getCategoryName()));
                        
                        // Kiểm tra Hạn mức Ngân sách (Budget Limit) nếu đây là khoản chi tiêu
                        if ("EXPENSE".equals(t.getType())) {
                            String dateStr = t.getDate(); // YYYY-MM-DD
                            String monthYear = dateStr.substring(5, 7) + "/" + dateStr.substring(0, 4); // MM/YYYY
                            Budget budget = budgetDAO.findByUserIdAndCategoryAndMonth(t.getUserId(), t.getCategoryId(), monthYear);
                            if (budget != null) {
                                // Tính tổng chi cho danh mục này trong tháng đó
                                String startOfMonth = dateStr.substring(0, 7) + "-01";
                                String endOfMonth = dateStr.substring(0, 7) + "-31"; // Tương đối SQLite tự lọc được
                                double sumExpense = transactionDAO.sumAmount(t.getUserId(), "EXPENSE", startOfMonth, endOfMonth);
                                if (sumExpense > budget.getAmount()) {
                                    Map<String, Object> warnData = new HashMap<>();
                                    warnData.put("budgetLimit", budget.getAmount());
                                    warnData.put("currentTotal", sumExpense);
                                    warnData.put("categoryName", budget.getCategoryName());
                                    return new Response(true, "VƯỢT_MỨC_NGÂN_SÁCH", warnData); // Vẫn thành công nhưng có cảnh báo vượt hạn mức
                                }
                            }
                        }
                        return new Response(true, "Thêm giao dịch thành công.");
                    }
                    return new Response(false, "Không thể thêm giao dịch.");
                }

                case "UPDATE_TRANSACTION": {
                    Transaction t = (Transaction) data;
                    boolean success = transactionDAO.update(t);
                    if (success) {
                        writeLog(operator, "UPDATE_TRANSACTION", "SUCCESS", "Cập nhật giao dịch ID: " + t.getId());
                        
                        // Kiểm tra Hạn mức Ngân sách sau khi sửa
                        if ("EXPENSE".equals(t.getType())) {
                            String dateStr = t.getDate();
                            String monthYear = dateStr.substring(5, 7) + "/" + dateStr.substring(0, 4);
                            Budget budget = budgetDAO.findByUserIdAndCategoryAndMonth(t.getUserId(), t.getCategoryId(), monthYear);
                            if (budget != null) {
                                String startOfMonth = dateStr.substring(0, 7) + "-01";
                                String endOfMonth = dateStr.substring(0, 7) + "-31";
                                double sumExpense = transactionDAO.sumAmount(t.getUserId(), "EXPENSE", startOfMonth, endOfMonth);
                                if (sumExpense > budget.getAmount()) {
                                    Map<String, Object> warnData = new HashMap<>();
                                    warnData.put("budgetLimit", budget.getAmount());
                                    warnData.put("currentTotal", sumExpense);
                                    warnData.put("categoryName", budget.getCategoryName());
                                    return new Response(true, "VƯỢT_MỨC_NGÂN_SÁCH", warnData);
                                }
                            }
                        }
                        return new Response(true, "Cập nhật giao dịch thành công.");
                    }
                    return new Response(false, "Không thể cập nhật giao dịch.");
                }

                case "DELETE_TRANSACTION": {
                    int id = (Integer) data;
                    boolean success = transactionDAO.delete(id);
                    if (success) {
                        writeLog(operator, "DELETE_TRANSACTION", "SUCCESS", "Xóa giao dịch ID: " + id);
                        return new Response(true, "Xóa giao dịch thành công.");
                    }
                    return new Response(false, "Không thể xóa giao dịch.");
                }

                case "IMPORT_TRANSACTIONS": {
                    List<Transaction> list = (List<Transaction>) data;
                    boolean success = transactionDAO.insertBatch(list);
                    if (success) {
                        writeLog(operator, "IMPORT_TRANSACTIONS", "SUCCESS", "Đã nhập lô giao dịch gồm " + list.size() + " dòng");
                        return new Response(true, "Nhập dữ liệu thành công từ file.");
                    }
                    return new Response(false, "Nhập dữ liệu lỗi. Rollback toàn bộ.");
                }

                case "GET_TRANSACTIONS_ALL": {
                    int userId = (Integer) data;
                    List<Transaction> list = transactionDAO.findByUserId(userId);
                    return new Response(true, "Lấy toàn bộ giao dịch thành công.", list);
                }

                // --- DANH MỤC (CATEGORIES) ---
                case "GET_CATEGORIES": {
                    int userId = (Integer) data;
                    List<Category> list = categoryDAO.findByUserId(userId);
                    return new Response(true, "Tải danh mục thành công.", list);
                }

                case "ADD_CATEGORY": {
                    Category c = (Category) data;
                    boolean success = categoryDAO.insert(c);
                    if (success) {
                        writeLog(operator, "ADD_CATEGORY", "SUCCESS", "Thêm danh mục: " + c.getName());
                        return new Response(true, "Thêm danh mục thành công.");
                    }
                    return new Response(false, "Không thể thêm danh mục.");
                }

                case "UPDATE_CATEGORY": {
                    Category c = (Category) data;
                    boolean success = categoryDAO.update(c);
                    if (success) {
                        writeLog(operator, "UPDATE_CATEGORY", "SUCCESS", "Sửa danh mục ID: " + c.getId());
                        return new Response(true, "Cập nhật danh mục thành công.");
                    }
                    return new Response(false, "Không thể cập nhật danh mục.");
                }

                case "DELETE_CATEGORY": {
                    int id = (Integer) data;
                    boolean success = categoryDAO.delete(id);
                    if (success) {
                        writeLog(operator, "DELETE_CATEGORY", "SUCCESS", "Xóa danh mục ID: " + id);
                        return new Response(true, "Xóa danh mục thành công.");
                    }
                    return new Response(false, "Không thể xóa danh mục. Có thể phát sinh lỗi ràng buộc dữ liệu.");
                }

                // --- HẠN MỨC NGÂN SÁCH (BUDGETS) ---
                case "GET_BUDGETS": {
                    int userId = (Integer) data;
                    List<Budget> list = budgetDAO.findByUserId(userId);
                    return new Response(true, "Tải hạn mức thành công.", list);
                }

                case "ADD_BUDGET": {
                    Budget b = (Budget) data;
                    // Kiểm tra xem đã có hạn mức cho danh mục này trong tháng này chưa
                    Budget existing = budgetDAO.findByUserIdAndCategoryAndMonth(b.getUserId(), b.getCategoryId(), b.getMonthYear());
                    if (existing != null) {
                        return new Response(false, "Hạn mức cho danh mục này trong tháng đã tồn tại. Vui lòng chọn Sửa.");
                    }
                    boolean success = budgetDAO.insert(b);
                    if (success) {
                        writeLog(operator, "ADD_BUDGET", "SUCCESS", String.format("Thêm hạn mức %.0fđ cho danh mục ID: %d", b.getAmount(), b.getCategoryId()));
                        return new Response(true, "Thêm hạn mức thành công.");
                    }
                    return new Response(false, "Không thể đặt hạn mức.");
                }

                case "UPDATE_BUDGET": {
                    Budget b = (Budget) data;
                    boolean success = budgetDAO.update(b);
                    if (success) {
                        writeLog(operator, "UPDATE_BUDGET", "SUCCESS", "Sửa hạn mức ID: " + b.getId());
                        return new Response(true, "Cập nhật hạn mức thành công.");
                    }
                    return new Response(false, "Không thể cập nhật hạn mức.");
                }

                case "DELETE_BUDGET": {
                    int id = (Integer) data;
                    boolean success = budgetDAO.delete(id);
                    if (success) {
                        writeLog(operator, "DELETE_BUDGET", "SUCCESS", "Xóa hạn mức ID: " + id);
                        return new Response(true, "Xóa hạn mức thành công.");
                    }
                    return new Response(false, "Không thể xóa hạn mức.");
                }

                // --- QUẢN TRỊ VIÊN - TÀI KHOẢN (USERS) ---
                case "GET_USERS": {
                    List<User> list = userDAO.findAll();
                    return new Response(true, "Tải danh sách người dùng thành công.", list);
                }

                case "ADD_USER": {
                    User u = (User) data;
                    // Hash mật khẩu plain text thành SHA-256 + Salt
                    String salt = PasswordUtil.generateSalt();
                    String hash = PasswordUtil.hashPassword("123456", salt); // Mật khẩu mặc định khi tạo mới
                    u.setSalt(salt);
                    u.setPasswordHash(hash);
                    u.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    
                    boolean success = userDAO.insert(u);
                    if (success) {
                        writeLog(operator, "ADD_USER", "SUCCESS", "Tạo tài khoản: " + u.getUsername());
                        
                        // Tự động tạo danh mục mặc định cho user mới để trải nghiệm tốt hơn
                        User createdUser = userDAO.findByUsername(u.getUsername());
                        if (createdUser != null) {
                            categoryDAO.insert(new Category(0, createdUser.getId(), "Ăn uống", "EXPENSE"));
                            categoryDAO.insert(new Category(0, createdUser.getId(), "Lương", "INCOME"));
                            categoryDAO.insert(new Category(0, createdUser.getId(), "Mua sắm", "EXPENSE"));
                            categoryDAO.insert(new Category(0, createdUser.getId(), "Giải trí", "EXPENSE"));
                        }
                        
                        return new Response(true, "Tạo người dùng thành công. Mật khẩu mặc định: 123456");
                    }
                    return new Response(false, "Tên tài khoản đã tồn tại hoặc lỗi CSDL.");
                }

                case "UPDATE_USER": {
                    User u = (User) data;
                    User dbUser = userDAO.findById(u.getId());
                    if (dbUser == null) {
                        return new Response(false, "Không tìm thấy người dùng.");
                    }
                    // Giữ nguyên password hash và salt cũ
                    u.setPasswordHash(dbUser.getPasswordHash());
                    u.setSalt(dbUser.getSalt());
                    
                    boolean success = userDAO.update(u);
                    if (success) {
                        writeLog(operator, "UPDATE_USER", "SUCCESS", "Cập nhật người dùng: " + u.getUsername());
                        return new Response(true, "Cập nhật người dùng thành công.");
                    }
                    return new Response(false, "Không thể cập nhật thông tin người dùng.");
                }

                case "RESET_USER_PASSWORD": {
                    int id = (Integer) data;
                    User u = userDAO.findById(id);
                    if (u == null) {
                        return new Response(false, "Không tìm thấy người dùng.");
                    }
                    String salt = PasswordUtil.generateSalt();
                    String hash = PasswordUtil.hashPassword("123456", salt);
                    u.setSalt(salt);
                    u.setPasswordHash(hash);
                    u.setFailedAttempts(0); // Reset số lần đăng nhập sai
                    u.setStatus("ACTIVE"); // Kích hoạt lại nếu bị khóa
                    boolean success = userDAO.update(u);
                    if (success) {
                        writeLog(operator, "RESET_PASSWORD", "SUCCESS", "Reset mật khẩu cho: " + u.getUsername());
                        return new Response(true, "Mật khẩu đã được đặt lại thành: 123456");
                    }
                    return new Response(false, "Không thể đặt lại mật khẩu.");
                }

                case "DELETE_USER": {
                    int id = (Integer) data;
                    User u = userDAO.findById(id);
                    if (u == null) {
                        return new Response(false, "Không tìm thấy người dùng.");
                    }
                    if ("admin".equals(u.getUsername())) {
                        return new Response(false, "Không thể xóa tài khoản admin hệ thống.");
                    }
                    boolean success = userDAO.delete(id);
                    if (success) {
                        writeLog(operator, "DELETE_USER", "SUCCESS", "Xóa tài khoản: " + u.getUsername());
                        return new Response(true, "Xóa người dùng thành công.");
                    }
                    return new Response(false, "Không thể xóa người dùng.");
                }

                // --- QUẢN TRỊ VIÊN - NHẬT KÝ (LOGS) ---
                case "GET_LOGS": {
                    List<SystemLog> list = logDAO.findAll();
                    return new Response(true, "Tải nhật ký thành công.", list);
                }

                case "CLEAR_LOGS": {
                    boolean success = logDAO.clearAll();
                    if (success) {
                        writeLog(operator, "CLEAR_LOGS", "SUCCESS", "Đã xóa toàn bộ nhật ký hệ thống");
                        return new Response(true, "Đã xóa sạch nhật ký hệ thống.");
                    }
                    return new Response(false, "Không thể xóa nhật ký.");
                }

                default:
                    return new Response(false, "Hành động không hợp lệ: " + action);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Lỗi Server xử lý nghiệp vụ: " + e.getMessage());
        }
    }

    private void writeLog(String username, String action, String status, String details) {
        SystemLog log = new SystemLog();
        log.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        log.setUsername(username);
        log.setAction(action);
        log.setStatus(status);
        log.setDetails(details);
        logDAO.insert(log);
    }
}
