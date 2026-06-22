package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;
import com.example.baitaplonjava.model.SystemLog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

/**
 * Điều khiển màn hình Nhật ký (LogView) - Chỉ dành cho ADMIN
 */
public class LogController {

    @FXML private TextField txtFilterText;
    @FXML private TableView<SystemLog> tblLogs;
    @FXML private TableColumn<SystemLog, Integer> colId;
    @FXML private TableColumn<SystemLog, String> colTimestamp;
    @FXML private TableColumn<SystemLog, String> colUsername;
    @FXML private TableColumn<SystemLog, String> colAction;
    @FXML private TableColumn<SystemLog, String> colStatus;
    @FXML private TableColumn<SystemLog, String> colDetails;

    private final ObservableList<SystemLog> rawLogsList = FXCollections.observableArrayList();
    private FilteredList<SystemLog> filteredLogsList;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTimestamp.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDetails.setCellValueFactory(new PropertyValueFactory<>("details"));

        // Tạo FilteredList bao bọc danh sách gốc
        filteredLogsList = new FilteredList<>(rawLogsList, p -> true);
        tblLogs.setItems(filteredLogsList);

        loadLogs();
    }

    private void loadLogs() {
        Request req = new Request("GET_LOGS", null, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof List) {
                rawLogsList.clear();
                List<?> list = (List<?>) res.getData();
                for (Object o : list) {
                    if (o instanceof SystemLog) {
                        rawLogsList.add((SystemLog) o);
                    }
                }
                applyFilter();
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleRefresh() {
        loadLogs();
    }

    @FXML
    private void handleFilterKeyReleased() {
        applyFilter();
    }

    private void applyFilter() {
        String filter = txtFilterText.getText().trim().toLowerCase();
        if (filter.isEmpty()) {
            filteredLogsList.setPredicate(log -> true);
        } else {
            filteredLogsList.setPredicate(log -> 
                log.getUsername().toLowerCase().contains(filter) ||
                log.getAction().toLowerCase().contains(filter) ||
                log.getStatus().toLowerCase().contains(filter) ||
                log.getDetails().toLowerCase().contains(filter)
            );
        }
    }

    @FXML
    private void handleClearLogs() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa nhật ký");
        confirm.setHeaderText("Bạn có chắc chắn muốn xóa sạch toàn bộ lịch sử nhật ký hệ thống?");
        confirm.setContentText("Hành động này sẽ giải phóng dung lượng bảng logs của cơ sở dữ liệu.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Request req = new Request("CLEAR_LOGS", null, ClientApp.getCurrentUser().getUsername());

            Task<Response> task = new Task<>() {
                @Override
                protected Response call() {
                    return ClientService.getInstance().sendRequest(req);
                }
            };

            task.setOnSucceeded(event -> {
                Response res = task.getValue();
                if (res.isSuccess()) {
                    showAlert("Thành công", "Đã xóa toàn bộ logs hệ thống.", Alert.AlertType.INFORMATION);
                    loadLogs();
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
