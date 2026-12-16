module com.memoriagame {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens com.memoriagame to javafx.fxml;
    exports com.memoriagame;
    exports com.memoriagame.modelo;
    exports com.memoriagame.logica;
    exports com.memoriagame.persistencia;
    exports com.memoriagame.pruebas;
}