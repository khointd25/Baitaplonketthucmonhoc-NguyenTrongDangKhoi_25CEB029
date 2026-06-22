package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;
import com.example.baitaplonjava.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

/**
 * Điều khiển màn hình quản trị tài khoản (UserView) - Chỉ dành cho ADMIN
 */
public class UserController {

    @FXML private TableView<User> tblUsers;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colPhone;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colStatus;

    // Form
    @FXML private Label lblFormTitle;
    @FXML private TextField txtUsername;
    @FXML private TextField txtFullName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private ComboBox<String> cbRole;
    @FXML private ComboBox<String> cbStatus;
    
    @FXML private Button btnSave;
    @FXML private Button btnDelete;
    @FXML private Button btnResetPassword;

    private final ObservableList<User> userList = FXCollections.observableArrayList();
    private User selectedUser = null;

    @FXML
    public void initialize() {
        cbRole.setItems(FXCollections.observableArrayList("ADMIN", "USER"));
        cbRole.setValue("USER");

        cbStatus.setItems(FXCollections.observableArrayList("ACTIVE", "LOCKED"));
        cbStatus.setValue("ACTIVE");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tblUsers.setItems(userList);

        // Lắng nghe click dòng
        tblUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });

        loadUsers();
        btnDelete.setDisable(true);
        btnResetPassword.setDisable(true);
    }

    private void loadUsers() {
        Request req = new Request("GET_USERS", null, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof List) {
                userList.clear();
                List<?> list = (List<?>) res.getData();
                for (Object o : list) {
                    if (o instanceof User) {
                        userList.add((User) o);
                    }
                }
            }
        });
        new Thread(task).start();
    }

    private void populateForm(User u) {
        selectedUser = u;
        lblFormTitle.setText("Sửa Tài Khoản: " + u.getUsername());
        txtUsername.setText(u.getUsername());
        txtUsername.setDisable(true); // Không cho phép sửa username của tài khoản đã tồn tại
        
        txtFullName.setText(u.getFullName());
        txtPhone.setText(u.getPhone());
        txtEmail.setText(u.getEmail());
        cbRole.setValue(u.getRole());
        cbStatus.setValue(u.getStatus());

        btnDelete.setDisable(false);
        btnResetPassword.setDisable(false);
    }

    @FXML
    private void handleClearForm() {
        selectedUser = null;
        lblFormTitle.setText("Thêm Tài Khoản Mới");
        txtUsername.setDisable(false);
        txtUsername.clear();
        txtFullName.clear();
        txtPhone.clear();
        txtEmail.clear();
        cbRole.setValue("USER");
        cbStatus.setValue("ACTIVE");
        btnDelete.setDisable(true);
        btnResetPassword.setDisable(true);
        tblUsers.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSave() {
        String username = txtUsername.getText().trim();
        String fullName = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String role = cbRole.getValue();
        String status = cbStatus.getValue();

        if (username.isEmpty() || fullName.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập đầy đủ tất cả các trường.", Alert.AlertType.ERROR);
            return;
        }

        // Validate số điện thoại (tối thiểu 10 chữ số)
        if (!phone.matches("^[0-9]{10,11}$")) {
            showAlert("Lỗi định dạng", "Số điện thoại không hợp lệ (Phải từ 10 - 11 chữ số).", Alert.AlertType.ERROR);
            return;
        }

        // Validate email
        if (!email.matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$")) {
            showAlert("Lỗi định dạng", "Địa chỉ Email không đúng định dạng.", Alert.AlertType.ERROR);
            return;
        }

        User u = new User();
        u.setUsername(username);
        u.setFullName(fullName);
        u.setPhone(phone);
        u.setEmail(email);
        u.setRole(role);
        u.setStatus(status);

        String action;
        if (selectedUser == null) {
            action = "ADD_USER";
        } else {
            action = "UPDATE_USER";
            u.setId(selectedUser.getId());
        }

        Request req = new Request(action, u, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess()) {
                showAlert("Thành công", res.getMessage(), Alert.AlertType.INFORMATION);
                handleClearForm();
                loadUsers();
            } else {
                showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleDelete() {
        if (selectedUser == null) return;
        
        if ("admin".equals(selectedUser.getUsername())) {
            showAlert("Không thể xóa", "Không được phép xóa tài khoản quản trị hệ thống chính.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa tài khoản");
        confirm.setHeaderText("Bạn có chắc chắn muốn xóa tài khoản " + selectedUser.getUsername() + " không?");
        confirm.setContentText("Hành động này sẽ XÓA TOÀN BỘ danh mục, hạn mức, và lịch sử giao dịch liên quan!");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Request req = new Request("DELETE_USER", selectedUser.getId(), ClientApp.getCurrentUser().getUsername());

            Task<Response> task = new Task<>() {
                @Override
                protected Response call() {
                    return ClientService.getInstance().sendRequest(req);
                }
            };

            task.setOnSucceeded(event -> {
                Response res = task.getValue();
                if (res.isSuccess()) {
                    showAlert("Thành công", "Đã xóa người dùng thành công.", Alert.AlertType.INFORMATION);
                    handleClearForm();
                    loadUsers();
                } else {
                    showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
                }
            });
            new Thread(task).start();
        }
    }

    @FXML
    private void handleResetPassword() {
        if (selectedUser == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận Reset Mật Khẩu");
        confirm.setHeaderText("Đặt lại mật khẩu cho tài khoản " + selectedUser.getUsername() + "?");
        confirm.setContentText("Mật khẩu mới sẽ là mặc định '123456' và mở khóa tài khoản.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Request req = new Request("RESET_USER_PASSWORD", selectedUser.getId(), ClientApp.getCurrentUser().getUsername());

            Task<Response> task = new Task<>() {
                @Override
                protected Response call() {
                    return ClientService.getInstance().sendRequest(req);
                }
            };

            task.setOnSucceeded(event -> {
                Response res = task.getValue();
                if (res.isSuccess()) {
                    showAlert("Thành công", res.getMessage(), Alert.AlertType.INFORMATION);
                    handleClearForm();
                    loadUsers();
                } else {
                    showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
                }
            });
            new Thread(task).start();
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
