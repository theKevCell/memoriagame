module com.memoriagame {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.memoriagame to javafx.fxml;
    exports com.memoriagame;
    exports com.memoriagame.modelo;
    exports com.memoriagame.logica;
    exports com.memoriagame.persistencia;
    exports com.memoriagame.pruebas;
}