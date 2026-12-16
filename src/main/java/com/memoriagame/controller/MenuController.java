package com.memoriagame.controller;

import com.memoriagame.modelo.Dificultad;
import com.memoriagame.modelo.EstadoPartida;
import com.memoriagame.persistencia.GestorPersistencia;
import com.memoriagame.persistencia.PersistenciaException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;

import java.io.IOException;

/**
 * Controla menu-view.fxml y difficult-view.fxml.
 */
public class MenuController {


    @FXML private Button newGamebtn;
    @FXML private Button continueGamebtn;


    @FXML private Button easybtn;
    @FXML private Button mediumbtn;
    @FXML private Button hardbtn;

    private final GestorPersistencia gestorPersistencia = new GestorPersistencia();

    @FXML
    private void onNuevaPartida(ActionEvent evento) {
        cambiarVista(evento, "difficult-view.fxml");
    }

    @FXML
    private void onContinuarPartida(ActionEvent evento) {
        try {
            EstadoPartida partida = gestorPersistencia.cargarPartida();

            FXMLLoader loader = cambiarVista(evento, "game-view.fxml");
            if (loader != null) {
                GameController juego = loader.getController();
                juego.continuarPartida(partida);
            }

        } catch (PersistenciaException e) {
            // "No hay una partida guardada" o "archivo inválido"
            mostrarMensaje(Alert.AlertType.WARNING, e.getMessage());
        }
    }


    @FXML
    private void onFacil(ActionEvent evento) {
        iniciarJuego(evento, Dificultad.FACIL);
    }

    @FXML
    private void onIntermedio(ActionEvent evento) {
        iniciarJuego(evento, Dificultad.INTERMEDIO);
    }

    @FXML
    private void onAvanzado(ActionEvent evento) {
        iniciarJuego(evento, Dificultad.AVANZADO);
    }

    private void iniciarJuego(ActionEvent evento, Dificultad dificultad) {
        FXMLLoader loader = cambiarVista(evento, "game-view.fxml");
        if (loader != null) {
            GameController juego = loader.getController();
            juego.nuevaPartida(dificultad);
        }
    }

    private FXMLLoader cambiarVista(ActionEvent evento, String archivoFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/memoriagame/view/" + archivoFxml));
            Parent raiz = loader.load();
            ((Node) evento.getSource()).getScene().setRoot(raiz);
            return loader;
        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje(Alert.AlertType.ERROR, "No se pudo abrir " + archivoFxml);
            return null;
        }
    }

    private void mostrarMensaje(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}