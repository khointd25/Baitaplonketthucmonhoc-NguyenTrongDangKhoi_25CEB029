package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Category;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;
import com.example.baitaplonjava.model.Transaction;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Điều khiển màn hình Giao dịch (TransactionView)
 */
public class TransactionController {

    // Bộ lọc
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbFilterType;
    @FXML private DatePicker dpStart;
    @FXML private DatePicker dpEnd;

    // Bảng giao dịch
    @FXML private TableView<Transaction> tblTransactions;
    @FXML private TableColumn<Transaction, Integer> colId;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colCategory;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colNote;

    @FXML private Label lblTotalRows;
    @FXML private Label lblPageInfo;
    @FXML private Button btnPrevPage;
    @FXML private Button btnNextPage;

    // Form CRUD
    @FXML private Label lblFormTitle;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<Category> cbCategory;
    @FXML private TextField txtAmount;
    @FXML private TextField txtNote;
    @FXML private Button btnSave;
    @FXML private Button btnDelete;

    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();
    private final List<Category> allCategories = new ArrayList<>();
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");
    
    // Thuộc tính phân trang
    private int currentPage = 0;
    private final int itemsPerPage = 20;
    private int totalRows = 0;
    private Transaction selectedTransaction = null;

    @FXML
    public void initialize() {
        // Thiết lập bộ lọc loại giao dịch
        cbFilterType.setItems(FXCollections.observableArrayList("ALL", "INCOME", "EXPENSE"));
        cbFilterType.setValue("ALL");

        // Thiết lập ComboBox loại trong form
        cbType.setItems(FXCollections.observableArrayList("INCOME", "EXPENSE"));
        cbType.setValue("EXPENSE");

        // Liên kết các cột dữ liệu
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        
        colType.setCellValueFactory(cellData -> {
            String type = cellData.getValue().getType();
            return new SimpleStringProperty(type.equals("INCOME") ? "Thu nhập (+)" : "Chi tiêu (-)");
        });

        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        
        colAmount.setCellValueFactory(cellData -> {
            double amount = cellData.getValue().getAmount();
            return new SimpleStringProperty(formatter.format(amount));
        });
        
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));

        tblTransactions.setItems(transactionList);

        // Lắng nghe sự kiện click dòng trong bảng
        tblTransactions.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });

        // Tải danh mục và danh sách giao dịch
        loadCategoriesFromServer();
        loadTransactionsFromServer();
        btnDelete.setDisable(true); // Chỉ mở khi chọn dòng
    }

    /**
     * Tải danh mục của người dùng hiện tại từ Server để chọn trong form
     */
    private void loadCategoriesFromServer() {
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
                allCategories.clear();
                List<?> list = (List<?>) res.getData();
                for (Object o : list) {
                    if (o instanceof Category) {
                        allCategories.add((Category) o);
                    }
                }
                updateCategoryComboBox();
            }
        });
        new Thread(task).start();
    }

    /**
     * Cập nhật danh mục tương ứng với loại thu hay chi đang chọn trong form
     */
    @FXML
    private void handleTypeChanged() {
        updateCategoryComboBox();
    }

    private void updateCategoryComboBox() {
        String selectedType = cbType.getValue();
        ObservableList<Category> filteredCats = FXCollections.observableArrayList();
        for (Category cat : allCategories) {
            if (cat.getType().equals(selectedType)) {
                filteredCats.add(cat);
            }
        }
        cbCategory.setItems(filteredCats);
        if (!filteredCats.isEmpty()) {
            cbCategory.setValue(filteredCats.get(0));
        } else {
            cbCategory.setValue(null);
        }
    }

    /**
     * Tải dữ liệu giao dịch có lọc và phân trang từ Server
     */
    private void loadTransactionsFromServer() {
        int userId = ClientApp.getCurrentUser().getId();
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("keyword", txtSearch.getText());
        params.put("type", cbFilterType.getValue());
        params.put("startDate", dpStart.getValue() != null ? dpStart.getValue().toString() : "");
        params.put("endDate", dpEnd.getValue() != null ? dpEnd.getValue().toString() : "");
        params.put("limit", itemsPerPage);
        params.put("offset", currentPage * itemsPerPage);

        Request req = new Request("GET_TRANSACTIONS_PAGED", params, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof Map) {
                Map<?, ?> result = (Map<?, ?>) res.getData();
                List<?> list = (List<?>) result.get("list");
                totalRows = (Integer) result.get("totalCount");

                transactionList.clear();
                for (Object o : list) {
                    if (o instanceof Transaction) {
                        transactionList.add((Transaction) o);
                    }
                }

                // Cập nhật nhãn phân trang
                lblTotalRows.setText("Tổng số: " + totalRows + " dòng");
                int totalPages = (int) Math.ceil((double) totalRows / itemsPerPage);
                if (totalPages == 0) totalPages = 1;
                lblPageInfo.setText("Trang " + (currentPage + 1) + " / " + totalPages);

                btnPrevPage.setDisable(currentPage == 0);
                btnNextPage.setDisable((currentPage + 1) >= totalPages);
            }
        });
        new Thread(task).start();
    }

    @FXML private void handleFilter() {
        currentPage = 0;
        loadTransactionsFromServer();
    }

    @FXML private void handleResetFilter() {
        txtSearch.clear();
        cbFilterType.setValue("ALL");
        dpStart.setValue(null);
        dpEnd.setValue(null);
        currentPage = 0;
        loadTransactionsFromServer();
    }

    @FXML private void handlePrevPage() {
        if (currentPage > 0) {
            currentPage--;
            loadTransactionsFromServer();
        }
    }

    @FXML private void handleNextPage() {
        int totalPages = (int) Math.ceil((double) totalRows / itemsPerPage);
        if (currentPage + 1 < totalPages) {
            currentPage++;
            loadTransactionsFromServer();
        }
    }

    private void populateForm(Transaction t) {
        selectedTransaction = t;
        lblFormTitle.setText("Chỉnh Sửa Giao Dịch #" + t.getId());
        dpDate.setValue(LocalDate.parse(t.getDate()));
        cbType.setValue(t.getType());
        
        // Chọn đúng category trong ComboBox
        updateCategoryComboBox();
        for (Category cat : cbCategory.getItems()) {
            if (cat.getId() == t.getCategoryId()) {
                cbCategory.setValue(cat);
                break;
            }
        }

        txtAmount.setText(String.format(Locale.US, "%.0f", t.getAmount()));
        txtNote.setText(t.getNote());
        
        btnDelete.setDisable(false);
    }

    @FXML
    private void handleClearForm() {
        selectedTransaction = null;
        lblFormTitle.setText("Thêm Giao Dịch Mới");
        dpDate.setValue(LocalDate.now());
        cbType.setValue("EXPENSE");
        updateCategoryComboBox();
        txtAmount.clear();
        txtNote.clear();
        btnDelete.setDisable(true);
        tblTransactions.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSave() {
        LocalDate date = dpDate.getValue();
        String type = cbType.getValue();
        Category cat = cbCategory.getValue();
        String amountStr = txtAmount.getText().trim();
        String note = txtNote.getText().trim();

        if (date == null || cat == null || amountStr.isEmpty()) {
            showAlert("Lỗi", "Vui lòng điền đầy đủ các thông tin bắt buộc.", Alert.AlertType.ERROR);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showAlert("Lỗi", "Số tiền nhập vào phải lớn hơn 0.", Alert.AlertType.ERROR);
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số tiền không hợp lệ. Chỉ được nhập số nguyên dương.", Alert.AlertType.ERROR);
            return;
        }

        int userId = ClientApp.getCurrentUser().getId();
        
        Transaction t = new Transaction();
        t.setUserId(userId);
        t.setDate(date.toString());
        t.setType(type);
        t.setCategoryId(cat.getId());
        t.setCategoryName(cat.getName());
        t.setAmount(amount);
        t.setNote(note);

        String action;
        if (selectedTransaction == null) {
            action = "ADD_TRANSACTION";
        } else {
            action = "UPDATE_TRANSACTION";
            t.setId(selectedTransaction.getId());
        }

        Request req = new Request(action, t, ClientApp.getCurrentUser().getUsername());

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess()) {
                if ("VƯỢT_MỨC_NGÂN_SÁCH".equals(res.getMessage())) {
                    Map<?, ?> warn = (Map<?, ?>) res.getData();
                    double limit = (Double) warn.get("budgetLimit");
                    double total = (Double) warn.get("currentTotal");
                    String catName = (String) warn.get("categoryName");
                    
                    showAlert("⚠️ Cảnh Báo Hạn Mức Chi", 
                        String.format("Giao dịch được lưu thành công!\nNHƯNG chi tiêu trong tháng cho danh mục [%s] đã là %s, VƯỢT quá hạn mức thiết lập (%s).", 
                        catName, formatter.format(total), formatter.format(limit)), 
                        Alert.AlertType.WARNING);
                } else {
                    showAlert("Thành công", selectedTransaction == null ? "Thêm giao dịch mới thành công!" : "Cập nhật giao dịch thành công!", Alert.AlertType.INFORMATION);
                }
                handleClearForm();
                loadTransactionsFromServer();
            } else {
                showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleDelete() {
        if (selectedTransaction == null) return;
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Bạn có chắc chắn muốn xóa giao dịch này không?");
        confirm.setContentText("Hành động này không thể hoàn tác.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Request req = new Request("DELETE_TRANSACTION", selectedTransaction.getId(), ClientApp.getCurrentUser().getUsername());

            Task<Response> task = new Task<>() {
                @Override
                protected Response call() {
                    return ClientService.getInstance().sendRequest(req);
                }
            };

            task.setOnSucceeded(event -> {
                Response res = task.getValue();
                if (res.isSuccess()) {
                    showAlert("Thành công", "Đã xóa giao dịch.", Alert.AlertType.INFORMATION);
                    handleClearForm();
                    loadTransactionsFromServer();
                } else {
                    showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
                }
            });
            new Thread(task).start();
        }
    }

    // --- IMPORT / EXPORT DỮ LIỆU ---

    @FXML
    private void handleExportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Lưu file CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        fileChooser.setInitialFileName("transactions_export.csv");
        
        File file = fileChooser.showSaveDialog(ClientApp.getPrimaryStage());
        if (file == null) return;

        int userId = ClientApp.getCurrentUser().getId();
        Request req = new Request("GET_TRANSACTIONS_ALL", userId, ClientApp.getCurrentUser().getUsername());
        
        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof List) {
                List<?> list = (List<?>) res.getData();
                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                    // Viết Byte Order Mark (BOM) để Excel đọc Unicode tiếng Việt đúng
                    writer.write('\ufeff');
                    writer.write("Ngày,Loại,Danh mục,Số tiền,Ghi chú\n");
                    for (Object o : list) {
                        Transaction t = (Transaction) o;
                        writer.write(String.format("%s,%s,%s,%.2f,%s\n", 
                                t.getDate(), t.getType(), t.getCategoryName(), t.getAmount(), t.getNote()));
                    }
                    showAlert("Thành công", "Xuất file CSV thành công!", Alert.AlertType.INFORMATION);
                } catch (IOException e) {
                    showAlert("Lỗi", "Lỗi ghi file: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleExportXML() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Lưu file XML");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML Files (*.xml)", "*.xml"));
        fileChooser.setInitialFileName("transactions_export.xml");
        
        File file = fileChooser.showSaveDialog(ClientApp.getPrimaryStage());
        if (file == null) return;

        int userId = ClientApp.getCurrentUser().getId();
        Request req = new Request("GET_TRANSACTIONS_ALL", userId, ClientApp.getCurrentUser().getUsername());
        
        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess() && res.getData() instanceof List) {
                List<?> list = (List<?>) res.getData();
                try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
                    pw.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                    pw.println("<transactions>");
                    for (Object o : list) {
                        Transaction t = (Transaction) o;
                        pw.println("  <transaction>");
                        pw.println("    <date>" + t.getDate() + "</date>");
                        pw.println("    <type>" + t.getType() + "</type>");
                        pw.println("    <category>" + escapeXml(t.getCategoryName()) + "</category>");
                        pw.println("    <amount>" + String.format(Locale.US, "%.2f", t.getAmount()) + "</amount>");
                        pw.println("    <note>" + escapeXml(t.getNote()) + "</note>");
                        pw.println("  </transaction>");
                    }
                    pw.println("</transactions>");
                    showAlert("Thành công", "Xuất file XML thành công!", Alert.AlertType.INFORMATION);
                } catch (IOException e) {
                    showAlert("Lỗi", "Lỗi ghi file XML: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
        new Thread(task).start();
    }

    @FXML
    private void handleImportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn file CSV để Nhập");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        
        File file = fileChooser.showOpenDialog(ClientApp.getPrimaryStage());
        if (file == null) return;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            List<Transaction> importList = new ArrayList<>();
            String header = reader.readLine(); // Đọc dòng đầu
            
            // Xử lý BOM nếu có
            if (header != null && header.startsWith("\ufeff")) {
                header = header.substring(1);
            }

            String line;
            int lineNum = 1;
            int userId = ClientApp.getCurrentUser().getId();

            while ((line = reader.readLine()) != null) {
                lineNum++;
                String[] parts = line.split(",", -1);
                if (parts.length < 5) {
                    throw new Exception("Lỗi định dạng dòng " + lineNum + ": Thiếu dữ liệu cột.");
                }
                
                String date = parts[0].trim();
                String type = parts[1].trim().toUpperCase();
                String catName = parts[2].trim();
                String amountStr = parts[3].trim();
                String note = parts[4].trim();

                // Xác thực định dạng cơ bản
                LocalDate.parse(date); // Sẽ báo lỗi nếu sai YYYY-MM-DD
                if (!type.equals("INCOME") && !type.equals("EXPENSE")) {
                    throw new Exception("Lỗi dòng " + lineNum + ": Loại giao dịch phải là INCOME hoặc EXPENSE.");
                }
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    throw new Exception("Lỗi dòng " + lineNum + ": Số tiền phải lớn hơn 0.");
                }

                // Ánh xạ danh mục
                int catId = getCategoryIdByNameAndType(catName, type);
                if (catId == -1) {
                    throw new Exception("Lỗi dòng " + lineNum + ": Không tìm thấy danh mục '" + catName + "' với loại '" + type + "' trong hệ thống của bạn.");
                }

                Transaction t = new Transaction();
                t.setUserId(userId);
                t.setDate(date);
                t.setType(type);
                t.setCategoryId(catId);
                t.setCategoryName(catName);
                t.setAmount(amount);
                t.setNote(note);

                importList.add(t);
            }

            sendImportListToServer(importList);

        } catch (Exception e) {
            showAlert("Lỗi Import", "File bị sai định dạng dữ liệu:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleImportXML() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn file XML để Nhập");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("XML Files (*.xml)", "*.xml"));
        
        File file = fileChooser.showOpenDialog(ClientApp.getPrimaryStage());
        if (file == null) return;

        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(file);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("transaction");
            List<Transaction> importList = new ArrayList<>();
            int userId = ClientApp.getCurrentUser().getId();

            for (int i = 0; i < nList.getLength(); i++) {
                Element element = (Element) nList.item(i);
                String date = element.getElementsByTagName("date").item(0).getTextContent().trim();
                String type = element.getElementsByTagName("type").item(0).getTextContent().trim().toUpperCase();
                String catName = element.getElementsByTagName("category").item(0).getTextContent().trim();
                String amountStr = element.getElementsByTagName("amount").item(0).getTextContent().trim();
                String note = element.getElementsByTagName("note").item(0).getTextContent().trim();

                // Xác thực
                LocalDate.parse(date);
                if (!type.equals("INCOME") && !type.equals("EXPENSE")) {
                    throw new Exception("Lỗi phần tử " + (i+1) + ": Loại phải là INCOME hoặc EXPENSE.");
                }
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    throw new Exception("Lỗi phần tử " + (i+1) + ": Số tiền phải lớn hơn 0.");
                }

                // Ánh xạ danh mục
                int catId = getCategoryIdByNameAndType(catName, type);
                if (catId == -1) {
                    throw new Exception("Lỗi phần tử " + (i+1) + ": Không tìm thấy danh mục '" + catName + "' với loại '" + type + "' trong hệ thống.");
                }

                Transaction t = new Transaction();
                t.setUserId(userId);
                t.setDate(date);
                t.setType(type);
                t.setCategoryId(catId);
                t.setCategoryName(catName);
                t.setAmount(amount);
                t.setNote(note);

                importList.add(t);
            }

            sendImportListToServer(importList);

        } catch (Exception e) {
            showAlert("Lỗi Import XML", "File XML sai cấu trúc:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void sendImportListToServer(List<Transaction> list) {
        if (list.isEmpty()) {
            showAlert("Thông báo", "File trống hoặc không có dữ liệu giao dịch.", Alert.AlertType.WARNING);
            return;
        }

        Request req = new Request("IMPORT_TRANSACTIONS", list, ClientApp.getCurrentUser().getUsername());
        
        Task<Response> task = new Task<>() {
            @Override
            protected Response call() {
                return ClientService.getInstance().sendRequest(req);
            }
        };

        task.setOnSucceeded(event -> {
            Response res = task.getValue();
            if (res.isSuccess()) {
                showAlert("Thành công", "Đã chèn thành công " + list.size() + " giao dịch vào CSDL.", Alert.AlertType.INFORMATION);
                loadTransactionsFromServer();
            } else {
                showAlert("Thất bại", res.getMessage(), Alert.AlertType.ERROR);
            }
        });
        new Thread(task).start();
    }

    private int getCategoryIdByNameAndType(String name, String type) {
        for (Category cat : allCategories) {
            if (cat.getName().equalsIgnoreCase(name) && cat.getType().equalsIgnoreCase(type)) {
                return cat.getId();
            }
        }
        return -1;
    }

    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
