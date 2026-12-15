module com.example.gestioncanchas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.gestioncanchas to javafx.fxml;
    opens com.example.gestioncanchas.model to javafx.base;
    exports com.example.gestioncanchas;
}