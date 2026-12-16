package com.memoriagame.persistencia;

import com.memoriagame.modelo.Bloque;
import com.memoriagame.modelo.Dificultad;
import com.memoriagame.modelo.EstadoPartida;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class GestorPersistencia {

    public static final String ARCHIVO_POR_DEFECTO = "partida_memoria.dat";
    private final Path rutaArchivo;

    public GestorPersistencia() {
        this(Paths.get(ARCHIVO_POR_DEFECTO));
    }

    public GestorPersistencia(Path rutaArchivo) {
        if (rutaArchivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser nula.");
        }
        this.rutaArchivo = rutaArchivo;
    }

    public void guardarPartida(EstadoPartida partida) throws PersistenciaException {
        validarEstado(partida);

        try {
            Path directorioPadre = rutaArchivo.getParent();
            if (directorioPadre != null) {
                Files.createDirectories(directorioPadre);
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(rutaArchivo))) {
                oos.writeObject(partida);
                oos.flush();
            }
        } catch (IOException e) {
            throw new PersistenciaException("Error al guardar la partida en el archivo binario.", e);
        }
    }

    public EstadoPartida cargarPartida() throws PersistenciaException {
        if (!Files.exists(rutaArchivo)) {
            throw new PersistenciaException("No hay una partida guardada");
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(rutaArchivo))) {
            Object objetoLeido = ois.readObject();

            if (!(objetoLeido instanceof EstadoPartida partida)) {
                throw new PersistenciaException("El archivo no contiene un estado de partida válido.");
            }

            validarEstado(partida);
            return partida;

        } catch (PersistenciaException e) {
            throw e;
        } catch (ClassNotFoundException | IOException e) {
            throw new PersistenciaException("El archivo guardado está dañado o tiene un formato inválido.", e);
        }
    }

    public boolean existePartidaGuardada() {
        return Files.exists(rutaArchivo);
    }

    public Path getRutaArchivo() {
        return rutaArchivo;
    }

    private void validarEstado(EstadoPartida partida) throws PersistenciaException {
        if (partida == null) {
            throw new PersistenciaException("El estado de la partida es nulo.");
        }

        Dificultad dificultad = partida.getDificultad();
        Bloque[][] tablero = partida.getTablero();

        if (dificultad == null || tablero == null) {
            throw new PersistenciaException("El estado guardado está incompleto (sin dificultad o tablero).");
        }

        if (tablero.length != dificultad.getFilas()) {
            throw new PersistenciaException("Las filas del tablero no coinciden con la dificultad.");
        }

        int bloquesEmparejados = 0;
        Map<String, Integer> conteoSimbolos = new HashMap<>();

        for (int f = 0; f < dificultad.getFilas(); f++) {
            if (tablero[f] == null || tablero[f].length != dificultad.getColumnas()) {
                throw new PersistenciaException("Las columnas del tablero no coinciden con la dificultad.");
            }
            for (int c = 0; c < dificultad.getColumnas(); c++) {
                Bloque bloque = tablero[f][c];
                if (bloque == null || bloque.getSimbolo() == null || bloque.getSimbolo().isBlank() || bloque.getEstado() == null) {
                    throw new PersistenciaException("Se encontró un bloque corrupto en el tablero guardado.");
                }
                conteoSimbolos.merge(bloque.getSimbolo(), 1, Integer::sum);
                if (bloque.estaEmparejado()) {
                    bloquesEmparejados++;
                }
            }
        }

        for (int cantidad : conteoSimbolos.values()) {
            if (cantidad != 2) {
                throw new PersistenciaException("Distribución inválida: cada símbolo debe aparecer exactamente dos veces.");
            }
        }

        int parejas = partida.getParejasEncontradas();
        if (partida.getIntentos() < 0 || parejas < 0 || parejas > dificultad.getTotalParejas()) {
            throw new PersistenciaException("Los contadores de intentos o parejas son incoherentes.");
        }

        if (bloquesEmparejados != parejas * 2) {
            throw new PersistenciaException("Los bloques visibles como emparejados no coinciden con el contador.");
        }
    }
}