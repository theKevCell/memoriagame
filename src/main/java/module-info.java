module com.memoriagame {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.memoriagame to javafx.fxml;
    opens com.memoriagame.controller to javafx.fxml;

    exports com.memoriagame;
    exports com.memoriagame.controller;
    exports com.memoriagame.modelo;
    exports com.memoriagame.logica;
    exports com.memoriagame.persistencia;
    exports com.memoriagame.pruebas;
}