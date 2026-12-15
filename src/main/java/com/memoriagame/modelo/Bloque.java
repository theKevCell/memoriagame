package com.memoriagame.modelo;

import java.io.Serializable;

public class Bloque implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Estado {
        OCULTO,
        VOLTEADO,
        EMPAREJADO
    }

    private final String simbolo;
    private Estado estado;

    public Bloque(String simbolo) {
        if (simbolo == null || simbolo.isBlank()) {
            throw new IllegalArgumentException("El símbolo del bloque no puede estar vacío.");
        }
        this.simbolo = simbolo;
        this.estado = Estado.OCULTO;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public Estado getEstado() {
        return estado;
    }

    public void voltear() {
        if (this.estado == Estado.OCULTO) {
            this.estado = Estado.VOLTEADO;
        }
    }

    public void ocultar() {
        if (this.estado == Estado.VOLTEADO) {
            this.estado = Estado.OCULTO;
        }
    }

    public void marcarEmparejado() {
        this.estado = Estado.EMPAREJADO;
    }

    public boolean estaOculto() {
        return this.estado == Estado.OCULTO;
    }

    public boolean estaEmparejado() {
        return this.estado == Estado.EMPAREJADO;
    }
}