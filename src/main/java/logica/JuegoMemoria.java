package com.memoriagame.logica;

import com.memoriagame.modelo.Bloque;
import com.memoriagame.modelo.Dificultad;
import com.memoriagame.modelo.EstadoPartida;
import com.memoriagame.modelo.ResultadoTurno;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JuegoMemoria {

    private static final List<String> SIMBOLOS_DISPONIBLES = List.of(
            "★", "♦", "♣", "♠", "♥", "☀",
            "☾", "⚡", "✿", "♫", "⚓", "♛"
    );

    private EstadoPartida partidaActual;
    private int[] primeraSeleccion;
    private int[] segundaSeleccion;
    private boolean enPausa;

    public JuegoMemoria() {
        this.partidaActual = null;
        limpiarSeleccionTemporal();
    }

    public void iniciarNuevaPartida(Dificultad dificultad) {
        if (dificultad == null) {
            throw new IllegalArgumentException("Debe seleccionar una dificultad válida.");
        }

        int totalParejas = dificultad.getTotalParejas();
        List<String> bolsaSimbolos = new ArrayList<>();

        for (int i = 0; i < totalParejas; i++) {
            String simbolo = SIMBOLOS_DISPONIBLES.get(i);
            bolsaSimbolos.add(simbolo);
            bolsaSimbolos.add(simbolo);
        }

        Collections.shuffle(bolsaSimbolos);

        int filas = dificultad.getFilas();
        int columnas = dificultad.getColumnas();
        Bloque[][] tablero = new Bloque[filas][columnas];

        int indice = 0;
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                tablero[f][c] = new Bloque(bolsaSimbolos.get(indice++));
            }
        }

        this.partidaActual = new EstadoPartida(dificultad, tablero);
        limpiarSeleccionTemporal();
    }

    public void cargarPartida(EstadoPartida partidaRecuperada) {
        if (partidaRecuperada == null) {
            throw new IllegalArgumentException("El estado de partida recuperado es nulo.");
        }
        Bloque[][] tablero = partidaRecuperada.getTablero();
        for (Bloque[] fila : tablero) {
            for (Bloque bloque : fila) {
                if (!bloque.estaEmparejado()) {
                    bloque.ocultar();
                }
            }
        }
        this.partidaActual = partidaRecuperada;
        limpiarSeleccionTemporal();
    }

    public ResultadoTurno seleccionarBloque(int fila, int columna) {
        if (partidaActual == null || partidaActual.estaTerminada() || enPausa) {
            return ResultadoTurno.CLIC_IGNORADO;
        }

        if (!esCoordenadaValida(fila, columna)) {
            return ResultadoTurno.CLIC_IGNORADO;
        }

        Bloque bloque = partidaActual.getBloque(fila, columna);

        if (!bloque.estaOculto()) {
            return ResultadoTurno.CLIC_IGNORADO;
        }

        if (primeraSeleccion == null) {
            bloque.voltear();
            primeraSeleccion = new int[]{fila, columna};
            return ResultadoTurno.PRIMER_BLOQUE;
        }

        bloque.voltear();
        partidaActual.incrementarIntentos();

        Bloque primerBloque = partidaActual.getBloque(primeraSeleccion[0], primeraSeleccion[1]);

        if (primerBloque.getSimbolo().equals(bloque.getSimbolo())) {
            primerBloque.marcarEmparejado();
            bloque.marcarEmparejado();
            partidaActual.incrementarParejasEncontradas();
            primeraSeleccion = null;

            if (partidaActual.estaTerminada()) {
                return ResultadoTurno.PARTIDA_TERMINADA;
            }
            return ResultadoTurno.PAREJA_ENCONTRADA;
        } else {
            segundaSeleccion = new int[]{fila, columna};
            enPausa = true;
            return ResultadoTurno.NO_COINCIDEN;
        }
    }

    public void finalizarPausa() {
        if (!enPausa || partidaActual == null) {
            return;
        }
        if (primeraSeleccion != null) {
            partidaActual.getBloque(primeraSeleccion[0], primeraSeleccion[1]).ocultar();
        }
        if (segundaSeleccion != null) {
            partidaActual.getBloque(segundaSeleccion[0], segundaSeleccion[1]).ocultar();
        }
        limpiarSeleccionTemporal();
    }

    public boolean puedeGuardar() {
        return partidaActual != null
                && !partidaActual.estaTerminada()
                && primeraSeleccion == null
                && !enPausa;
    }

    public EstadoPartida getPartidaActual() {
        return partidaActual;
    }

    public boolean estaEnPausa() {
        return enPausa;
    }

    private void limpiarSeleccionTemporal() {
        this.primeraSeleccion = null;
        this.segundaSeleccion = null;
        this.enPausa = false;
    }

    private boolean esCoordenadaValida(int fila, int columna) {
        Dificultad dif = partidaActual.getDificultad();
        return fila >= 0 && fila < dif.getFilas() && columna >= 0 && columna < dif.getColumnas();
    }
}