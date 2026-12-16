package com.memoriagame.controller;

import com.memoriagame.logica.JuegoMemoria;
import com.memoriagame.modelo.Bloque;
import com.memoriagame.modelo.Dificultad;
import com.memoriagame.modelo.EstadoPartida;
import com.memoriagame.modelo.ResultadoTurno;
import com.memoriagame.persistencia.GestorPersistencia;
import com.memoriagame.persistencia.PersistenciaException;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador de game-view.fxml.
 * Solo maneja la interfaz
 */
public class GameController {

    @FXML private Label nivelLabel;
    @FXML private Label intentosLabel;
    @FXML private Label parejasLabel;
    @FXML private Label mensajeLabel;
    @FXML private GridPane tableroGrid;
    @FXML private Button guardarBtn;


    private final JuegoMemoria juego = new JuegoMemoria();
    private final GestorPersistencia gestorPersistencia = new GestorPersistencia();


    private Button[][] botones;


    private final PauseTransition pausa = new PauseTransition(Duration.seconds(1));


    private static final List<String> SIMBOLOS = List.of(
            "★", "♦", "♣", "♠", "♥", "☀",
            "☾", "⚡", "✿", "♫", "⚓", "♛"
    );

    private static final List<String> IMAGENES = List.of(
            "diamonds-smile.png", "shambling-zombie.png", "skeletal-hand.png", "slime.png",
            "snake-tongue.png", "spider-eye.png", "spiked-dragon-head.png", "stitched-wound.png",
            "transfuse.png", "vampire-dracula.png", "wolf-head.png", "woman-elf-face.png"
    );

    private static final String RUTA_IMAGENES = "/com/memoriagame/image/picture/";


    private static final int COLOR_ICONO = 0x0B2A6B;

    private static final Map<String, Image> CACHE_IMAGENES = new HashMap<>();

    private static final double ALTO_TABLERO = 300;
    private static final double ANCHO_TABLERO = 700;
    private static final double ESPACIO = 8;

    private double tamanoBloque;


    //  INICIO DE PARTIDA
    public void nuevaPartida(Dificultad dificultad) {
        pausa.stop();
        juego.iniciarNuevaPartida(dificultad);
        construirTablero();
        mensajeLabel.setText("Voltea dos bloques");
        actualizarVista();
    }

    public void continuarPartida(EstadoPartida partida) {
        pausa.stop();
        juego.cargarPartida(partida);
        construirTablero();
        mensajeLabel.setText("Partida recuperada. ¡Sigue jugando!");
        actualizarVista();
    }


    //  TABLERO
    private void construirTablero() {
        EstadoPartida partida = juego.getPartidaActual();
        Dificultad dificultad = partida.getDificultad();
        int filas = dificultad.getFilas();
        int columnas = dificultad.getColumnas();

        // El tamaño del bloque se ajusta para que quepa cualquier nivel
        tamanoBloque = Math.min(100, Math.min(
                (ALTO_TABLERO - ESPACIO * (filas - 1)) / filas,
                (ANCHO_TABLERO - ESPACIO * (columnas - 1)) / columnas));

        tableroGrid.getChildren().clear();
        tableroGrid.setHgap(ESPACIO);
        tableroGrid.setVgap(ESPACIO);
        botones = new Button[filas][columnas];

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Button boton = new Button();
                boton.getStyleClass().add("memory-card");
                boton.setMinSize(tamanoBloque, tamanoBloque);
                boton.setPrefSize(tamanoBloque, tamanoBloque);
                boton.setMaxSize(tamanoBloque, tamanoBloque);
                // inline: tiene prioridad sobre el CSS
                boton.setStyle("-fx-font-size: " + (int) (tamanoBloque * 0.4) + "px;");

                final int fila = f;
                final int columna = c;
                boton.setOnAction(e -> onBloqueClic(fila, columna));

                botones[f][c] = boton;
                tableroGrid.add(boton, c, f);
            }
        }
    }

    private void onBloqueClic(int fila, int columna) {
        ResultadoTurno resultado = juego.seleccionarBloque(fila, columna);

        switch (resultado) {
            case CLIC_IGNORADO -> {
                if (juego.estaEnPausa()) {
                    mensajeLabel.setText("Espera un momento...");
                }
                return;
            }
            case PRIMER_BLOQUE -> mensajeLabel.setText("Elige el segundo bloque");
            case PAREJA_ENCONTRADA -> mensajeLabel.setText("¡Pareja encontrada!");
            case NO_COINCIDEN -> {
                mensajeLabel.setText("No coinciden...");
                pausa.setOnFinished(e -> {
                    juego.finalizarPausa();
                    mensajeLabel.setText("Voltea dos bloques");
                    actualizarVista();
                });
                pausa.playFromStart();
            }
            case PARTIDA_TERMINADA -> {
                actualizarVista();
                int intentos = juego.getPartidaActual().getIntentos();
                mensajeLabel.setText("¡Completaste el tablero!");
                mostrarMensaje(Alert.AlertType.INFORMATION, "¡Lo lograste!",
                        "Encontraste todas las parejas en " + intentos + " intentos.");
                return;
            }
        }
        actualizarVista();
    }


    private void actualizarVista() {
        EstadoPartida partida = juego.getPartidaActual();
        if (partida == null) {
            return;
        }

        for (int f = 0; f < botones.length; f++) {
            for (int c = 0; c < botones[f].length; c++) {
                Button boton = botones[f][c];
                Bloque bloque = partida.getBloque(f, c);
                boton.getStyleClass().removeAll("flipped", "matched");

                switch (bloque.getEstado()) {
                    case OCULTO -> {
                        boton.setGraphic(null);
                        boton.setText("?");
                    }
                    case VOLTEADO -> {
                        boton.getStyleClass().add("flipped");
                        mostrarSimbolo(boton, bloque.getSimbolo());
                    }
                    case EMPAREJADO -> {
                        boton.getStyleClass().add("matched");
                        mostrarSimbolo(boton, bloque.getSimbolo());
                    }
                }
            }
        }

        nivelLabel.setText("Nivel: " + partida.getDificultad().getNombre());
        intentosLabel.setText("Intentos: " + partida.getIntentos());
        parejasLabel.setText("Parejas: " + partida.getParejasEncontradas() + " / " + partida.getTotalParejas());
        guardarBtn.setDisable(!juego.puedeGuardar());
    }

    private void mostrarSimbolo(Button boton, String simbolo) {
        Image imagen = obtenerImagen(simbolo);
        if (imagen == null) {

            boton.setGraphic(null);
            boton.setText(simbolo);
            return;
        }
        ImageView vista = new ImageView(imagen);
        vista.setFitWidth(tamanoBloque * 0.72);
        vista.setFitHeight(tamanoBloque * 0.72);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        boton.setText("");
        boton.setGraphic(vista);
    }


    //  IMÁGENES

    private Image obtenerImagen(String simbolo) {
        int indice = SIMBOLOS.indexOf(simbolo);
        if (indice < 0 || indice >= IMAGENES.size()) {
            return null;
        }
        return CACHE_IMAGENES.computeIfAbsent(IMAGENES.get(indice), this::cargarImagen);
    }

    private Image cargarImagen(String archivo) {
        try (InputStream entrada = getClass().getResourceAsStream(RUTA_IMAGENES + archivo)) {
            if (entrada == null) {
                System.err.println("No se encontró la imagen: " + archivo);
                return null;
            }
            Image original = new Image(entrada, 160, 160, true, true);
            int ancho = (int) original.getWidth();
            int alto = (int) original.getHeight();

            PixelReader lector = original.getPixelReader();
            WritableImage resultado = new WritableImage(ancho, alto);
            PixelWriter escritor = resultado.getPixelWriter();

            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    int argb = lector.getArgb(x, y);
                    int alfaOriginal = (argb >>> 24) & 0xFF;
                    int brillo = Math.max((argb >> 16) & 0xFF, Math.max((argb >> 8) & 0xFF, argb & 0xFF));
                    int alfa = brillo * alfaOriginal / 255;   // blanco = visible, negro = transparente
                    escritor.setArgb(x, y, (alfa << 24) | COLOR_ICONO);
                }
            }
            return resultado;
        } catch (IOException e) {
            System.err.println("Error leyendo la imagen " + archivo + ": " + e.getMessage());
            return null;
        }
    }


    //  BOTONES DE ACCIÓN
    @FXML
    private void onGuardar(ActionEvent evento) {
        if (!juego.puedeGuardar()) {
            return;
        }
        try {
            gestorPersistencia.guardarPartida(juego.getPartidaActual());
            mensajeLabel.setText("Partida guardada");
            mostrarMensaje(Alert.AlertType.INFORMATION, "Guardado",
                    "La partida se guardó correctamente.");
        } catch (PersistenciaException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void onContinuar(ActionEvent evento) {
        try {
            EstadoPartida partida = gestorPersistencia.cargarPartida();
            continuarPartida(partida);
        } catch (PersistenciaException e) {
            mostrarMensaje(Alert.AlertType.WARNING, "No se pudo continuar", e.getMessage());
        }
    }

    @FXML
    private void onNuevaPartida(ActionEvent evento) {
        pausa.stop();
        cambiarVista("difficult-view.fxml");
    }

    @FXML
    private void onMenu(ActionEvent evento) {
        pausa.stop();
        cambiarVista("menu-view.fxml");
    }


    //  UTILIDADES
    private void cambiarVista(String archivoFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/memoriagame/view/" + archivoFxml));
            Parent raiz = loader.load();
            tableroGrid.getScene().setRoot(raiz);
        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "No se pudo abrir " + archivoFxml);
        }
    }

    private void mostrarMensaje(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}