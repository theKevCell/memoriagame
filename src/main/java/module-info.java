module com.memoriagame {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.memoriagame to javafx.fxml;
    exports com.memoriagame;
}