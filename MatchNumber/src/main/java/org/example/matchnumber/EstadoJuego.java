package org.example.matchnumber;

/**
 * Enumeración EstadoJuego
 * Representa los posibles estados de una sesión de juego.
 *
 * JUGANDO      — la partida está activa y hay movimientos disponibles
 * SIN_MOVIMIENTOS — no quedan movimientos válidos, el juego terminó
 * COMPLETADO   — todos los pares fueron eliminados exitosamente
 *
 * Se usa en MatchNumber para determinar qué acción tomar
 * después de cada movimiento del jugador.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 02 2026
 */
public enum EstadoJuego {
    JUGANDO,
    SIN_MOVIMIENTOS,
    COMPLETADO
}