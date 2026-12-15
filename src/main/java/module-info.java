module com.example.gestioncanchas {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.gestioncanchas to javafx.fxml;
    exports com.example.gestioncanchas;
}