package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;
import com.example.baitaplonjava.model.User;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Điều khiển màn hình đăng nhập (LoginView)
 */
public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblError;

    @FXML
    public void initialize() {
        lblError.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            return;
        }

        // Vô hiệu hóa nút trong lúc gửi request
        btnLogin.setDisable(true);
        btnLogin.setText("Đang đăng nhập...");
        lblError.setText("");

        // Chạy ngầm gọi server để không gây đơ giao diện (JavaFX Task)
        Task<Response> loginTask = new Task<>() {
            @Override
            protected Response call() {
                Map<String, String> creds = new HashMap<>();
                creds.put("username", username);
                creds.put("password", password);
                
                Request req = new Request("LOGIN", creds);
                return ClientService.getInstance().sendRequest(req);
            }
        };

        // Xử lý kết quả trả về khi Task hoàn thành
        loginTask.setOnSucceeded(event -> {
            btnLogin.setDisable(false);
            btnLogin.setText("Đăng Nhập");
            
            Response res = loginTask.getValue();
            if (res.isSuccess()) {
                User user = (User) res.getData();
                ClientApp.showMainView(user);
            } else {
                lblError.setText(res.getMessage());
            }
        });

        // Xử lý lỗi hệ thống/mạng đột ngột
        loginTask.setOnFailed(event -> {
            btnLogin.setDisable(false);
            btnLogin.setText("Đăng Nhập");
            lblError.setText("Không thể kết nối đến máy chủ. Vui lòng bật Server lên trước.");
        });

        // Bắt đầu chạy luồng phụ
        new Thread(loginTask).start();
    }
}
