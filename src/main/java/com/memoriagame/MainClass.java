package com.memoriagame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MainClass extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Font.loadFont(MainClass.class.getResourceAsStream(
                "/com/memoriagame/font/LuckiestGuy-Regular.ttf"), 14);

        FXMLLoader loader = new FXMLLoader(
                MainClass.class.getResource("/com/memoriagame/view/menu-view.fxml"));
        Scene scene = new Scene(loader.load(), 800, 600);

        stage.setTitle("Bloques de Memoria");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}