# 📊 Personal Finance Tracker - Quản lý Thu Chi Cá Nhân (Java Desktop Client/Server)

Dự án này là sản phẩm ứng dụng **Java Desktop Client/Server** hoàn chỉnh sử dụng **JavaFX** làm giao diện người dùng và **SQLite** làm cơ sở dữ liệu nhúng phía Server. Hệ thống được phát triển theo mô hình nhiều lớp (Multi-layered Architecture) và giao tiếp thông qua giao thức **TCP/IP Sockets**.

---

## 📁 Cấu Trúc Dự Án (Folder Architecture)

```text
baitaplonjava/
├── run_server.bat         # Script khởi chạy Server nhanh (Windows)
├── run_client.bat         # Script khởi chạy Client nhanh (Windows)
├── pom.xml                # Quản lý dependencies Maven (SQLite, JavaFX, v.v.)
├── README.md              # Tài liệu hướng dẫn sử dụng này
├── src/
│   └── main/
│       ├── java/
│       │   ├── module-info.java    # Cấu hình Module Java 9+ (JavaFX exports/opens)
│       │   └── com/example/baitaplonjava/
│       │       ├── client/         # Client Application
│       │       │   ├── ClientApp.java               # Điểm chạy giao diện Client
│       │       │   ├── controller/                  # Logic kết nối giao diện FXML
│       │       │   │   ├── LoginController.java     # Đăng nhập & bảo mật
│       │       │   │   ├── MainController.java      # Điều hướng Sidebar chính
│       │       │   │   ├── DashboardController.java # Biểu đồ & thống kê số dư
│       │       │   │   ├── TransactionController.java # CRUD & Tìm kiếm, phân trang
│       │       │   │   ├── CategoryController.java   # CRUD Danh mục thu chi
│       │       │   │   ├── BudgetController.java     # Đặt hạn mức chi tiêu tháng
│       │       │   │   ├── UserController.java       # (Admin) Quản lý tài khoản
│       │       │   │   └── LogController.java        # (Admin) Nhật ký hoạt động
│       │       │   └── service/
│       │       │       └── ClientService.java       # Gửi/nhận Request qua Socket
│       │       ├── server/         # Server Application
│       │       │   ├── ServerMain.java              # Điểm chạy Server Socket
│       │       │   ├── ClientHandler.java           # Luồng xử lý client song song
│       │       │   ├── db/
│       │       │   │   └── DatabaseHelper.java      # Kết nối SQLite & Seeding DB
│       │       │   ├── dao/                         # Lớp JDBC tương tác CSDL
│       │       │   │   ├── UserDAO.java
│       │       │   │   ├── CategoryDAO.java
│       │       │   │   ├── TransactionDAO.java
│       │       │   │   ├── BudgetDAO.java
│       │       │   │   └── SystemLogDAO.java
│       │       │   └── security/
│       │       │       ├── PasswordUtil.java        # Băm mật khẩu (SHA-256 + Salt)
│       │       │       └── AESUtil.java             # Mã hoá dữ liệu nhạy cảm (SĐT/Email)
│       │       ├── model/          # DTOs / Thực thể chia sẻ (Serializable)
│       │       │   ├── Request.java, Response.java  # Giao thức truyền tin Socket
│       │       │   ├── User.java, Transaction.java
│       │       │   ├── Category.java, Budget.java
│       │       │   └── SystemLog.java
│       │       └── util/
│       │           └── ConfigLoader.java            # Tải cấu hình từ properties
│       └── resources/
│           ├── client.properties   # Cấu hình kết nối host/port client
│           ├── server.properties   # Cấu hình port server & db url
│           ├── css/
│           │   └── style.css       # Tạo kiểu giao diện hiện đại tông màu Cam
│           └── fxml/               # Thiết kế bố cục UI XML
│               ├── LoginView.fxml, MainView.fxml, DashboardView.fxml,
│               ├── TransactionView.fxml, CategoryView.fxml, BudgetView.fxml,
│               └── UserView.fxml, LogView.fxml
```

---

## 🛠️ Hướng Dẫn Cài Đặt & Chạy Chương Trình

### 1. Yêu Cầu Hệ Thống
- **Java JDK**: Phiên bản 17 hoặc mới hơn (đã cài đặt biến môi trường `JAVA_HOME`).
- **Maven**: Dự án tích hợp sẵn Maven Wrapper (`mvnw`), không cần cài đặt Maven riêng.

### 2. Cách Khởi Chạy
#### Bước 1: Khởi động Server
Nhấn đúp chuột vào file **`run_server.bat`** (hoặc chạy lệnh sau trong thư mục dự án):
```bash
.\mvnw.cmd compile exec:java -Dexec.mainClass="com.example.baitaplonjava.server.ServerMain"
```
*Server sẽ tự động tạo file cơ sở dữ liệu `finance.db` và gieo dữ liệu tài khoản mẫu.*

#### Bước 2: Khởi động Client
Nhấn đúp chuột vào file **`run_client.bat`** (hoặc chạy lệnh sau trong cửa sổ terminal mới):
```bash
.\mvnw.cmd javafx:run
```

---

## 👥 Tài Khoản Đăng Nhập Mẫu

Hệ thống hỗ trợ phân quyền tài khoản:
1. **Tài khoản ADMIN** (Quản trị viên):
   - **Tên đăng nhập**: `admin`
   - **Mật khẩu**: `admin123`
   - *Quyền hạn: Xem Dashboard, CRUD giao dịch/danh mục/hạn mức cá nhân, CRUD quản lý tài khoản người dùng, xem và xoá toàn bộ nhật ký hệ thống.*
2. **Tài khoản USER** (Thành viên thường):
   - **Tên đăng nhập**: `user`
   - **Mật khẩu**: `user123`
   - *Quyền hạn: Xem Dashboard, CRUD giao dịch/danh mục/hạn mức cá nhân. Bị ẩn menu quản lý tài khoản và nhật ký hệ thống.*

---

## ✨ Các Chức Năng Đã Hoàn Thiện

### 1. Đăng nhập và Phân quyền
- Màn hình đăng nhập bảo mật. Đăng nhập sai quá **3 lần** sẽ tự động **khóa tài khoản** tạm thời (trạng thái `LOCKED`).
- Phân quyền rõ ràng trên sidebar dựa theo vai trò tài khoản được trả về từ Server.

### 2. Quản lý Dữ liệu Chính (CRUD)
- **Giao dịch**: Thêm, sửa, xoá giao dịch với đầy đủ kiểm tra dữ liệu đầu vào.
- **Danh mục**: Thêm, sửa, xoá danh mục thu/chi riêng của từng tài khoản.
- **Hạn mức**: Đặt ngân sách chi tiêu tháng theo danh mục.

### 3. Tìm kiếm, lọc và phân trang nâng cao
- Tìm kiếm tức thì theo từ khoá ghi chú giao dịch.
- Bộ lọc theo loại giao dịch (Thu/Chi/Tất cả) và khoảng thời gian (Từ ngày - Đến ngày).
- **Phân trang dữ liệu** 20 dòng mỗi trang trên `TableView` phía Client giúp tối ưu bộ nhớ.

### 4. Giao diện Modern Flat Design
- Tông màu cam thương hiệu kết hợp bo góc mềm mại, đổ bóng nổi bật.
- Tích hợp biểu đồ thống kê:
  - `PieChart`: Phân bổ chi tiêu theo phần trăm danh mục.
  - `BarChart`: So sánh tổng thu nhập và chi tiêu giữa các tháng.
- Giao diện **không bị treo** (Non-blocking UI) nhờ việc sử dụng JavaFX `Task` xử lý ngầm socket.

### 5. Mã hóa & Bảo mật
- **Password Hashing**: Mật khẩu được băm bằng thuật toán **SHA-256** kết hợp chuỗi **Salt** ngẫu nhiên riêng cho từng user.
- **Mã hoá nhạy cảm**: Số điện thoại và Email được mã hoá bằng thuật toán đối xứng **AES** trước khi lưu xuống SQLite và được tự động giải mã khi hiển thị lên màn hình.

### 6. Nhập & Xuất Dữ liệu (Import/Export XML & CSV)
- Xuất toàn bộ giao dịch ra file **CSV** (hỗ trợ BOM UTF-8 đọc tốt bằng Excel) và file **XML** chuẩn hóa.
- Nhập dữ liệu giao dịch hàng loạt từ file **CSV/XML**. Kiểm tra lỗi cú pháp, tính nhất quán danh mục trước khi lưu.
- Sử dụng **Database Transaction (Batch)** phía Server để rollback toàn bộ nếu quá trình nhập một dòng bị lỗi.

### 7. Ghi Log Hệ Thống
- Ghi nhận nhật ký tự động xuống cơ sở dữ liệu khi người dùng đăng nhập, thêm/sửa/xoá giao dịch, import/export dữ liệu.
