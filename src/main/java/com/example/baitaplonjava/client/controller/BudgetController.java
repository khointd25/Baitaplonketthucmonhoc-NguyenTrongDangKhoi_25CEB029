package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Budget;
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

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Điều khiển màn hình quản lý Hạn mức chi tiêu (BudgetView)
 */
public class BudgetController {

    @FXML private TableView<Budget> tblBudgets;
    @FXML private TableColumn<Budget, Integer> colId;
    @FXML private TableColumn<Budget, String> colCategory;
    @FXML private TableColumn<Budget, String> colAmount;
    @FXML private TableColumn<Budget, String> colMonthYear;

    // Form
    @FXML private Label lblFormTitle;
    @FXML private ComboBox<Category> cbCategory;
    @FXML private TextField txtAmount;
    @FXML private TextField txtMonthYear;
    @FXML private Button btnSave;
    @FXML private Button btnDelete;

    private final ObservableList<Budget> budgetList = FXCollections.observableArrayList();
    private final List<Category> expenseCategories = new ArrayList<>();
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");
    private Budget selectedBudget = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        
        colAmount.setCellValueFactory(cellData -> {
            double amt = cellData.getValue().getAmount();
            return new SimpleStringProperty(formatter.format(amt));
        });

        colMonthYear.setCellValueFactory(new PropertyValueFactory<>("monthYear"));

        tblBudgets.setItems(budgetList);

        // Lắng nghe click dòng
        tblBudgets.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });

        // Đặt mặc định tháng năm hiện tại trong form
        txtMonthYear.setText(String.format("%02d/%d", LocalDate.now().getMonthValue(), LocalDate.now().getYear()));

        loadCategories();
        loadBudgets();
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
                expenseCategories.clear();
                List<?> list = (List<?>) res.getData();
                for (Object o : list) {
                    if (o instanceof Category) {
                        Category cat = (Category) o;
                        // Chỉ thêm danh mục loại CHI TIÊU vào hạn mức chi
                        if (cat.getType().equals("EXPENSE")) {
                            expenseCategories.add(cat);
                        }
                    }
                }
                cbCategory.setItems(FXCollections.observableArrayList(expenseCategories));
                if (!expenseCategories.isEmpty()) {
                    cbCategory.setValue(expenseCategories.get(0));
                }
            }
        });
        new Thread(task).start();
    }

    private void loadBudgets() {
        int userId = ClientApp.getCurrentUser().getId();
        Request req = new Request("GET_BUDGETS", userId, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof List) {
                budgetList.clear();
                List<?> list = (List<?>) res.getData();
                for (Object o : list) {
                    if (o instanceof Budget) {
                        budgetList.add((Budget) o);
                    }
                }
            }
        });
        new Thread(task).start();
    }

    private void populateForm(Budget b) {
        selectedBudget = b;
        lblFormTitle.setText("Chỉnh Sửa Hạn Mức #" + b.getId());
        
        // Chọn category tương ứng
        for (Category cat : cbCategory.getItems()) {
            if (cat.getId() == b.getCategoryId()) {
                cbCategory.setValue(cat);
                break;
            }
        }
        cbCategory.setDisable(true); // Không cho đổi danh mục khi đang sửa

        txtAmount.setText(String.format("%.0f", b.getAmount()));
        txtMonthYear.setText(b.getMonthYear());
        txtMonthYear.setDisable(true); // Không cho đổi tháng năm khi đang sửa
        btnDelete.setDisable(false);
    }

    @FXML
    private void handleClearForm() {
        selectedBudget = null;
        lblFormTitle.setText("Đặt Hạn Mức Chi Tiêu");
        cbCategory.setDisable(false);
        txtMonthYear.setDisable(false);
        if (!cbCategory.getItems().isEmpty()) {
            cbCategory.setValue(cbCategory.getItems().get(0));
        }
        txtAmount.clear();
        txtMonthYear.setText(String.format("%02d/%d", LocalDate.now().getMonthValue(), LocalDate.now().getYear()));
        btnDelete.setDisable(true);
        tblBudgets.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSave() {
        Category cat = cbCategory.getValue();
        String amountStr = txtAmount.getText().trim();
        String monthYear = txtMonthYear.getText().trim();

        if (cat == null || amountStr.isEmpty() || monthYear.isEmpty()) {
            showAlert("Lỗi", "Vui lòng điền đầy đủ các thông tin.", Alert.AlertType.ERROR);
            return;
        }

        // Validate MonthYear: Định dạng MM/YYYY
        if (!monthYear.matches("^(0[1-9]|1[0-2])/[0-9]{4}$")) {
            showAlert("Lỗi định dạng", "Định dạng Tháng/Năm phải là MM/YYYY (Ví dụ: 06/2026).", Alert.AlertType.ERROR);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showAlert("Lỗi", "Hạn mức tiền phải lớn hơn 0.", Alert.AlertType.ERROR);
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số tiền không hợp lệ. Chỉ được nhập số nguyên dương.", Alert.AlertType.ERROR);
            return;
        }

        int userId = ClientApp.getCurrentUser().getId();
        Budget b = new Budget();
        b.setUserId(userId);
        b.setCategoryId(cat.getId());
        b.setCategoryName(cat.getName());
        b.setAmount(amount);
        b.setMonthYear(monthYear);

        String action;
        if (selectedBudget == null) {
            action = "ADD_BUDGET";
        } else {
            action = "UPDATE_BUDGET";
            b.setId(selectedBudget.getId());
        }

        Request req = new Request(action, b, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess()) {
                showAlert("Thành công", "Đã lưu hạn mức chi tiêu thành công.", Alert.AlertType.INFORMATION);
                handleClearForm();
                loadBudgets();
            } else {
                showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleDelete() {
        if (selectedBudget == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Bạn có chắc chắn muốn xóa hạn mức chi này?");
        confirm.setContentText("Hệ thống sẽ không còn theo dõi và cảnh báo vượt hạn mức đối với danh mục này nữa.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Request req = new Request("DELETE_BUDGET", selectedBudget.getId(), ClientApp.getCurrentUser().getUsername());

            Task<Response> task = new Task<>() {
                @Override
                protected Response call() {
                    return ClientService.getInstance().sendRequest(req);
                }
            };

            task.setOnSucceeded(event -> {
                Response res = task.getValue();
                if (res.isSuccess()) {
                    showAlert("Thành công", "Đã xóa hạn mức.", Alert.AlertType.INFORMATION);
                    handleClearForm();
                    loadBudgets();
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
