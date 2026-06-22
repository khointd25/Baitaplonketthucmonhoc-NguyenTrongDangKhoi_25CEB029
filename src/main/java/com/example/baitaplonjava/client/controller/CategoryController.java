package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Category;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

/**
 * Điều khiển màn hình Danh mục (CategoryView)
 */
public class CategoryController {

    @FXML private TableView<Category> tblCategories;
    @FXML private TableColumn<Category, Integer> colId;
    @FXML private TableColumn<Category, String> colName;
    @FXML private TableColumn<Category, String> colType;

    // Form
    @FXML private Label lblFormTitle;
    @FXML private TextField txtName;
    @FXML private ComboBox<String> cbType;
    @FXML private Button btnSave;
    @FXML private Button btnDelete;

    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();
    private Category selectedCategory = null;

    @FXML
    public void initialize() {
        cbType.setItems(FXCollections.observableArrayList("INCOME", "EXPENSE"));
        cbType.setValue("EXPENSE");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        
        colType.setCellValueFactory(cellData -> {
            String type = cellData.getValue().getType();
            return new SimpleStringProperty(type.equals("INCOME") ? "Thu nhập (+)" : "Chi tiêu (-)");
        });

        tblCategories.setItems(categoryList);

        // Lắng nghe click dòng
        tblCategories.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });

        loadCategories();
        btnDelete.setDisable(true);
    }

    private void loadCategories() {
        int userId = ClientApp.getCurrentUser().getId();
        Request req = new Request("GET_CATEGORIES", userId, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof List) {
                categoryList.clear();
                List<?> list = (List<?>) res.getData();
                for (Object o : list) {
                    if (o instanceof Category) {
                        categoryList.add((Category) o);
                    }
                }
            }
        });
        new Thread(task).start();
    }

    private void populateForm(Category c) {
        selectedCategory = c;
        lblFormTitle.setText("Chỉnh Sửa Danh Mục #" + c.getId());
        txtName.setText(c.getName());
        cbType.setValue(c.getType());
        btnDelete.setDisable(false);
    }

    @FXML
    private void handleClearForm() {
        selectedCategory = null;
        lblFormTitle.setText("Thêm Danh Mục Mới");
        txtName.clear();
        cbType.setValue("EXPENSE");
        btnDelete.setDisable(true);
        tblCategories.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSave() {
        String name = txtName.getText().trim();
        String type = cbType.getValue();

        if (name.isEmpty()) {
            showAlert("Lỗi", "Vui lòng nhập tên danh mục.", Alert.AlertType.ERROR);
            return;
        }

        int userId = ClientApp.getCurrentUser().getId();
        Category c = new Category();
        c.setUserId(userId);
        c.setName(name);
        c.setType(type);

        String action;
        if (selectedCategory == null) {
            action = "ADD_CATEGORY";
        } else {
            action = "UPDATE_CATEGORY";
            c.setId(selectedCategory.getId());
        }

        Request req = new Request(action, c, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess()) {
                showAlert("Thành công", "Đã lưu danh mục thành công.", Alert.AlertType.INFORMATION);
                handleClearForm();
                loadCategories();
            } else {
                showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleDelete() {
        if (selectedCategory == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Bạn có muốn xóa danh mục này?");
        confirm.setContentText("Hành động này sẽ XÓA TẤT CẢ các giao dịch thuộc danh mục này!");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Request req = new Request("DELETE_CATEGORY", selectedCategory.getId(), ClientApp.getCurrentUser().getUsername());

            Task<Response> task = new Task<>() {
                @Override
                protected Response call() {
                    return ClientService.getInstance().sendRequest(req);
                }
            };

            task.setOnSucceeded(event -> {
                Response res = task.getValue();
                if (res.isSuccess()) {
                    showAlert("Thành công", "Đã xóa danh mục.", Alert.AlertType.INFORMATION);
                    handleClearForm();
                    loadCategories();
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
