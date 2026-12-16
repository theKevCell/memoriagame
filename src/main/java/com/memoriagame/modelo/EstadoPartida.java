package com.memoriagame.modelo;

import java.io.Serializable;

public class EstadoPartida implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Dificultad dificultad;
    private final Bloque[][] tablero;
    private int intentos;
    private int parejasEncontradas;

    public EstadoPartida(Dificultad dificultad, Bloque[][] tablero) {
        this.dificultad = dificultad;
        this.tablero = tablero;
        this.intentos = 0;
        this.parejasEncontradas = 0;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public Bloque[][] getTablero() {
        return tablero;
    }

    public Bloque getBloque(int fila, int columna) {
        return tablero[fila][columna];
    }

    public int getIntentos() {
        return intentos;
    }

    public void incrementarIntentos() {
        this.intentos++;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public void incrementarParejasEncontradas() {
        this.parejasEncontradas++;
    }

    public int getTotalParejas() {
        return dificultad.getTotalParejas();
    }

    public boolean estaTerminada() {
        return parejasEncontradas >= dificultad.getTotalParejas();
    }
}