# Bloques de Memoria — Miniproyecto 3

Juego de memoria para un jugador desarrollado en **Java 17** y **JavaFX**, con arquitectura desacoplada (backend en Java puro e interfaz gráfica en JavaFX) y persistencia de partidas mediante serialización binaria (`ObjectOutputStream` / `ObjectInputStream`).

## Requisitos del sistema
- **JDK 17** o superior
- **Apache Maven** (incluido mediante `./mvnw` o `mvnw.cmd`)
- **JavaFX 21** (gestionado automáticamente por Maven en `pom.xml`)

## Estructura del proyecto (`com.memoriagame`)
- `modelo`: Clases del dominio (`Dificultad`, `Bloque`, `EstadoPartida` que implementa `Serializable`, y `ResultadoTurno`).
- `logica`: `JuegoMemoria`, encargada de mezclar parejas, validar clics, controlar turnos, bloquear entradas durante la pausa de 1 segundo y verificar la condición de victoria.
- `persistencia`: `GestorPersistencia` y `PersistenciaException`, responsables de guardar y cargar el archivo binario `partida_memoria.dat` con `try-with-resources` y validación de integridad.
- `pruebas`: `PruebasBackend`, suite de pruebas automatizadas para verificar las reglas del juego y la serialización.

## Instrucciones de ejecución

### Ejecutar la aplicación principal (JavaFX)
Desde la terminal en la raíz del proyecto:
```bash
./mvnw clean javafx:run
