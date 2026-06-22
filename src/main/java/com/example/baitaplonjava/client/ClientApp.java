package com.example.baitaplonjava.client;

import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Lớp khởi chạy ứng dụng JavaFX Client
 */
public class ClientApp extends Application {
    private static Stage primaryStage;
    private static User currentUser;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Hệ thống Quản lý Thu Chi Cá Nhân");
        
        // Cố gắng kết nối tới Server lúc khởi động
        ClientService.getInstance().connect();

        showLoginView();
    }

    /**
     * Hiển thị màn hình Đăng nhập
     */
    public static void showLoginView() {
        try {
            currentUser = null;
            FXMLLoader loader = new FXMLLoader(ClientApp.class.getResource("/fxml/LoginView.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("[ClientApp] Lỗi tải LoginView.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Chuyển sang màn hình chính sau khi đăng nhập thành công
     */
    public static void showMainView(User user) {
        try {
            currentUser = user;
            FXMLLoader loader = new FXMLLoader(ClientApp.class.getResource("/fxml/MainView.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1000, 650); // Thiết kế kích thước chuẩn cho desktop
            
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("[ClientApp] Lỗi tải MainView.fxml: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    @Override
    public void stop() {
        // Đóng kết nối khi tắt ứng dụng
        ClientService.getInstance().disconnect();
        System.out.println("[ClientApp] Đã tắt ứng dụng khách.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
