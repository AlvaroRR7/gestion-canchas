module com.example.gestioncanchas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.gestioncanchas to javafx.fxml;
    exports com.example.gestioncanchas;
}