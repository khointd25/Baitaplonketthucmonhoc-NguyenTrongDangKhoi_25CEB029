package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

/**
 * Điều khiển màn hình khung chính và điều hướng Sidebar (MainView)
 */
public class MainController {

    @FXML private Label lblFullName;
    @FXML private Label lblRole;
    @FXML private Label lblViewTitle;
    @FXML private StackPane contentArea;

    // Các nút điều hướng
    @FXML private Button btnDashboard;
    @FXML private Button btnTransactions;
    @FXML private Button btnCategories;
    @FXML private Button btnBudgets;
    @FXML private Button btnUsers;
    @FXML private Button btnLogs;

    // Vùng chứa menu admin
    @FXML private VBox adminMenuBox;

    private Button currentActiveButton;

    @FXML
    public void initialize() {
        User user = ClientApp.getCurrentUser();
        if (user != null) {
            lblFullName.setText(user.getFullName());
            lblRole.setText(user.getRole().equals("ADMIN") ? "Quản trị viên (ADMIN)" : "Nhân viên thường (USER)");

            // Hiển thị thanh menu của Admin nếu quyền hợp lệ
            if ("ADMIN".equals(user.getRole())) {
                adminMenuBox.setVisible(true);
                adminMenuBox.setManaged(true);
            }
        }

        currentActiveButton = btnDashboard;
        
        // Mặc định tải màn hình Dashboard khi mở app
        loadSubView("/fxml/DashboardView.fxml", "Tổng Quan Thống Kê");
    }

    @FXML
    private void handleShowDashboard() {
        setActiveButton(btnDashboard);
        loadSubView("/fxml/DashboardView.fxml", "Tổng Quan Thống Kê");
    }

    @FXML
    private void handleShowTransactions() {
        setActiveButton(btnTransactions);
        loadSubView("/fxml/TransactionView.fxml", "Quản Lý Giao Dịch Thu Chi");
    }

    @FXML
    private void handleShowCategories() {
        setActiveButton(btnCategories);
        loadSubView("/fxml/CategoryView.fxml", "Quản Lý Danh Mục Giao Dịch");
    }

    @FXML
    private void handleShowBudgets() {
        setActiveButton(btnBudgets);
        loadSubView("/fxml/BudgetView.fxml", "Hạn Mức Ngân Sách Chi Tiêu");
    }

    @FXML
    private void handleShowUsers() {
        setActiveButton(btnUsers);
        loadSubView("/fxml/UserView.fxml", "Quản Lý Tài Khoản Thành Viên");
    }

    @FXML
    private void handleShowLogs() {
        setActiveButton(btnLogs);
        loadSubView("/fxml/LogView.fxml", "Nhật Ký Hoạt Động Hệ Thống");
    }

    @FXML
    private void handleLogout() {
        ClientApp.showLoginView();
    }

    /**
     * Nạp giao diện con (.fxml) vào StackPane trung tâm
     */
    private void loadSubView(String fxmlPath, String title) {
        try {
            lblViewTitle.setText(title);
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            contentArea.getChildren().clear();
            contentArea.getChildren().add(root);
        } catch (IOException e) {
            System.err.println("[MainController] Lỗi nạp màn hình con " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Cập nhật kiểu CSS active cho nút đang nhấn
     */
    private void setActiveButton(Button button) {
        if (currentActiveButton != null) {
            currentActiveButton.getStyleClass().remove("nav-button-active");
        }
        button.getStyleClass().add("nav-button-active");
        currentActiveButton = button;
    }
}
