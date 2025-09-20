module com.isimm.stock {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires com.jfoenix;
    requires org.json;
    requires javafx.swing;


    exports com.isimm.stock.controller; // 👈 OBLIGATOIRE pour FXMLLoader
    opens com.isimm.stock.controller to javafx.fxml; // 👈 Nécessaire si tu charges FXML avec des contrôleurs

    exports com.isimm.stock;
}
