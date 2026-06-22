package com.example.baitaplonjava.client.controller;

import com.example.baitaplonjava.client.ClientApp;
import com.example.baitaplonjava.client.service.ClientService;
import com.example.baitaplonjava.model.Request;
import com.example.baitaplonjava.model.Response;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;

/**
 * Điều khiển màn hình Dashboard (Tổng quan thống kê)
 */
public class DashboardController {

    @FXML private Label lblTotalBalance;
    @FXML private Label lblMonthIncome;
    @FXML private Label lblMonthExpense;
    @FXML private PieChart expensePieChart;
    @FXML private BarChart<String, Number> compareBarChart;

    private final DecimalFormat formatter = new DecimalFormat("#,###đ");

    @FXML
    public void initialize() {
        loadDashboardStats();
    }

    private void loadDashboardStats() {
        int userId = ClientApp.getCurrentUser().getId();

        Task<Response> statsTask = new Task<>() {
            @Override
            protected Response call() {
                Request req = new Request("GET_DASHBOARD_STATS", userId, ClientApp.getCurrentUser().getUsername());
                return ClientService.getInstance().sendRequest(req);
            }
        };

        statsTask.setOnSucceeded(event -> {
            Response res = statsTask.getValue();
            if (res.isSuccess() && res.getData() instanceof Map) {
                Map<?, ?> stats = (Map<?, ?>) res.getData();
                
                double balance = (Double) stats.get("currentBalance");
                double income = (Double) stats.get("monthIncome");
                double expense = (Double) stats.get("monthExpense");
                
                // Cập nhật các Label số dư
                lblTotalBalance.setText(formatter.format(balance));
                lblMonthIncome.setText("+" + formatter.format(income));
                lblMonthExpense.setText("-" + formatter.format(expense));

                // Vẽ Biểu Đồ Tròn (PieChart)
                expensePieChart.getData().clear();
                Map<?, ?> categoryExpenses = (Map<?, ?>) stats.get("expenseByCategory");
                if (categoryExpenses != null) {
                    categoryExpenses.forEach((catName, amtObj) -> {
                        double amt = (Double) amtObj;
                        if (amt > 0) {
                            expensePieChart.getData().add(new PieChart.Data((String) catName, amt));
                        }
                    });
                }

                // Vẽ Biểu Đồ Cột (BarChart)
                compareBarChart.getData().clear();
                List<?> monthlyStatsList = (List<?>) stats.get("monthlyStats");
                if (monthlyStatsList != null) {
                    XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
                    incomeSeries.setName("Thu Nhập (Income)");
                    
                    XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
                    expenseSeries.setName("Chi Tiêu (Expense)");

                    for (Object itemObj : monthlyStatsList) {
                        Map<?, ?> item = (Map<?, ?>) itemObj;
                        String month = (String) item.get("month");
                        double incVal = (Double) item.get("income");
                        double expVal = (Double) item.get("expense");

                        incomeSeries.getData().add(new XYChart.Data<>(month, incVal));
                        expenseSeries.getData().add(new XYChart.Data<>(month, expVal));
                    }

                    compareBarChart.getData().add(incomeSeries);
                    compareBarChart.getData().add(expenseSeries);
                }
            }
        });

        new Thread(statsTask).start();
    }
}
