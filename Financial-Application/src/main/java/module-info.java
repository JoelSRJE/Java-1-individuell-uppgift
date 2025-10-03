module com.example.financialapplication {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens com.example.financialapplication to javafx.fxml;
    exports com.example.financialapplication;
    exports com.example.financialapplication.Controllers;
    opens com.example.financialapplication.Controllers to javafx.fxml;
}