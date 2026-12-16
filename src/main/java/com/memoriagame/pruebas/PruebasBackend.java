package com.memoriagame.pruebas;

import com.memoriagame.logica.JuegoMemoria;
import com.memoriagame.modelo.Bloque;
import com.memoriagame.modelo.Dificultad;
import com.memoriagame.modelo.EstadoPartida;
import com.memoriagame.modelo.ResultadoTurno;
import com.memoriagame.persistencia.GestorPersistencia;
import com.memoriagame.persistencia.PersistenciaException;

import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class PruebasBackend {

    public static void main(String[] args) throws Exception {
        ejecutarP01();
        ejecutarP02();
        ejecutarP03();
        System.out.println("\nTODAS LAS PRUEBAS DEL BACKEND (P01, P02, P03) PASARON EXITOSAMENTE.");
    }

    // P01: Niveles, parejas exactas, coincidencias, errores de selección y clics durante la pausa
    private static void ejecutarP01() {
        JuegoMemoria juego = new JuegoMemoria();

        for (Dificultad dif : Dificultad.values()) {
            juego.iniciarNuevaPartida(dif);
            EstadoPartida estado = juego.getPartidaActual();
            Map<String, Integer> conteo = new HashMap<>();

            for (int f = 0; f < dif.getFilas(); f++) {
                for (int c = 0; c < dif.getColumnas(); c++) {
                    conteo.merge(estado.getBloque(f, c).getSimbolo(), 1, Integer::sum);
                }
            }
            verificar(conteo.size() == dif.getTotalParejas(), "Cantidad de símbolos únicos incorrecta en " + dif);
            for (int repeticiones : conteo.values()) {
                verificar(repeticiones == 2, "Cada símbolo debe aparecer exactamente 2 veces en " + dif);
            }
        }

        juego.iniciarNuevaPartida(Dificultad.FACIL);
        EstadoPartida estado = juego.getPartidaActual();

        verificar(juego.seleccionarBloque(0, 0) == ResultadoTurno.PRIMER_BLOQUE, "Debe voltear primer bloque");
        verificar(!juego.puedeGuardar(), "No debe permitir guardar con un bloque pendiente");
        verificar(juego.seleccionarBloque(0, 0) == ResultadoTurno.CLIC_IGNORADO, "Debe ignorar clic repetido");
        verificar(estado.getIntentos() == 0, "Clic repetido no debe sumar intentos");

        String simboloPrimero = estado.getBloque(0, 0).getSimbolo();
        int[] distinto = buscarBloque(estado, simboloPrimero, false, 0, 0);
        verificar(juego.seleccionarBloque(distinto[0], distinto[1]) == ResultadoTurno.NO_COINCIDEN, "Debe indicar NO_COINCIDEN");
        verificar(estado.getIntentos() == 1, "Debe sumar 1 intento al voltear el segundo bloque");
        verificar(juego.estaEnPausa() && !juego.puedeGuardar(), "Debe bloquear selección y guardado durante pausa");

        int[] tercero = buscarBloque(estado, simboloPrimero, true, 0, 0);
        verificar(juego.seleccionarBloque(tercero[0], tercero[1]) == ResultadoTurno.CLIC_IGNORADO, "Debe ignorar clic en pausa");

        juego.finalizarPausa();
        verificar(estado.getBloque(0, 0).estaOculto(), "Primer bloque debe ocultarse tras pausa");
        verificar(estado.getBloque(distinto[0], distinto[1]).estaOculto(), "Segundo bloque debe ocultarse tras pausa");
        verificar(juego.puedeGuardar(), "Debe habilitar guardar entre intentos");

        completarTodasLasParejas(juego);
        verificar(estado.estaTerminada(), "La partida debe quedar terminada");
        System.out.println("[OK] P01: Niveles, parejas, clics repetidos, pausa y fin de partida verificados.");
    }

    // P02: Guardar entre intentos, simular cierre/reapertura, recuperar y completar tablero
    private static void ejecutarP02() throws Exception {
        Path archivoTemporal = Files.createTempFile("prueba_p02_", ".dat");
        Files.deleteIfExists(archivoTemporal);

        try {
            GestorPersistencia persistencia = new GestorPersistencia(archivoTemporal);
            JuegoMemoria sesion1 = new JuegoMemoria();
            sesion1.iniciarNuevaPartida(Dificultad.INTERMEDIO);

            EstadoPartida estado1 = sesion1.getPartidaActual();
            String simboloObjetivo = estado1.getBloque(0, 0).getSimbolo();
            int[] pareja = buscarBloque(estado1, simboloObjetivo, true, 0, 0);

            sesion1.seleccionarBloque(0, 0);
            ResultadoTurno res = sesion1.seleccionarBloque(pareja[0], pareja[1]);
            verificar(res == ResultadoTurno.PAREJA_ENCONTRADA, "Debe encontrar la primera pareja");
            verificar(sesion1.puedeGuardar(), "Debe permitir guardar tras encontrar pareja");

            persistencia.guardarPartida(estado1);

            JuegoMemoria sesion2 = new JuegoMemoria();
            EstadoPartida recuperado = persistencia.cargarPartida();
            sesion2.cargarPartida(recuperado);

            verificar(recuperado.getDificultad() == Dificultad.INTERMEDIO, "Debe conservar dificultad");
            verificar(recuperado.getIntentos() == 1, "Debe conservar intentos");
            verificar(recuperado.getParejasEncontradas() == 1, "Debe conservar parejas encontradas");
            verificar(recuperado.getBloque(0, 0).estaEmparejado(), "Pareja encontrada debe seguir visible");

            completarTodasLasParejas(sesion2);
            verificar(sesion2.getPartidaActual().estaTerminada(), "Debe poder completarse la partida recuperada");
            System.out.println("[OK] P02: Guardado binario, recuperación tras cierre y finalización verificados.");
        } finally {
            Files.deleteIfExists(archivoTemporal);
        }
    }

    // P03: Continuar sin archivo guardado y con archivos inválidos/corruptos
    private static void ejecutarP03() throws Exception {
        Path archivoInexistente = Files.createTempDirectory("prueba_p03_").resolve("no_existe.dat");
        GestorPersistencia persistencia = new GestorPersistencia(archivoInexistente);

        boolean falloSinArchivo = false;
        try {
            persistencia.cargarPartida();
        } catch (PersistenciaException e) {
            falloSinArchivo = "No hay una partida guardada".equals(e.getMessage());
        }
        verificar(falloSinArchivo, "Debe lanzar mensaje exacto 'No hay una partida guardada'");

        Files.writeString(archivoInexistente, "datos corruptos no binarios");
        boolean falloCorrupto = false;
        try {
            persistencia.cargarPartida();
        } catch (PersistenciaException e) {
            falloCorrupto = true;
        }
        verificar(falloCorrupto, "Debe detectar archivo corrupto");

        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(archivoInexistente))) {
            oos.writeObject("Objeto equivocado");
        }
        boolean falloTipoIncorrecto = false;
        try {
            persistencia.cargarPartida();
        } catch (PersistenciaException e) {
            falloTipoIncorrecto = true;
        }
        verificar(falloTipoIncorrecto, "Debe rechazar objetos que no sean EstadoPartida");

        JuegoMemoria juego = new JuegoMemoria();
        juego.iniciarNuevaPartida(Dificultad.FACIL);
        verificar(juego.getPartidaActual() != null, "Debe permitir iniciar partida nueva tras error");

        Files.deleteIfExists(archivoInexistente);
        Files.deleteIfExists(archivoInexistente.getParent());
        System.out.println("[OK] P03: Manejo de archivo inexistente, corrupto e inválido verificado.");
    }

    private static int[] buscarBloque(EstadoPartida estado, String simbolo, boolean igual, int excluirF, int excluirC) {
        Dificultad dif = estado.getDificultad();
        for (int f = 0; f < dif.getFilas(); f++) {
            for (int c = 0; c < dif.getColumnas(); c++) {
                if (f == excluirF && c == excluirC) continue;
                Bloque b = estado.getBloque(f, c);
                if (b.estaOculto() && (b.getSimbolo().equals(simbolo) == igual)) {
                    return new int[]{f, c};
                }
            }
        }
        throw new IllegalStateException("No se encontró el bloque solicitado.");
    }

    private static void completarTodasLasParejas(JuegoMemoria juego) {
        EstadoPartida estado = juego.getPartidaActual();
        Dificultad dif = estado.getDificultad();

        for (int f = 0; f < dif.getFilas(); f++) {
            for (int c = 0; c < dif.getColumnas(); c++) {
                Bloque b = estado.getBloque(f, c);
                if (b.estaOculto()) {
                    int[] pareja = buscarBloque(estado, b.getSimbolo(), true, f, c);
                    juego.seleccionarBloque(f, c);
                    juego.seleccionarBloque(pareja[0], pareja[1]);
                }
            }
        }
    }

    private static void verificar(boolean condicion, String mensajeError) {
        if (!condicion) {
            throw new AssertionError(mensajeError);
        }
    }
}