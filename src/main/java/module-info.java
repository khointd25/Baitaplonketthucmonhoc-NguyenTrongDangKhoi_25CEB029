module com.example.baitaplonjava {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires java.sql;

    // Cho phép JavaFX phản chiếu và khởi chạy lớp ClientApp
    exports com.example.baitaplonjava.client;
    opens com.example.baitaplonjava.client to javafx.graphics, javafx.fxml;

    // Cho phép JavaFX tải các file FXML và liên kết với các lớp Controller
    exports com.example.baitaplonjava.client.controller;
    opens com.example.baitaplonjava.client.controller to javafx.fxml;

    // Cho phép TableView của JavaFX lấy dữ liệu từ các lớp Model bằng cơ chế Reflection
    exports com.example.baitaplonjava.model;
    opens com.example.baitaplonjava.model to javafx.base, javafx.fxml;
}