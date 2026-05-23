package org.example.matchnumber;

/**
 * Clase MatchNumber
 * Controlador principal de una sesión de juego.
 * Coordina Tablero y Logica — la interfaz gráfica solo habla con esta clase.
 *
 * Responsabilidades:
 *   - Inicializar el tablero y la lógica con las dimensiones del jugador
 *   - Procesar los movimientos del jugador y actualizar el estado del juego
 *   - Exponer puntaje, pares pendientes, pistas y estado actual a la interfaz
 *
 * @author Cecilia M. Curlango Rosas
 * @version 02 2026
 */
public class MatchNumber {

    // Dimensiones mínimas del tablero según las reglas del juego
    public static final int MIN_RENGLONES = 4;
    public static final int MIN_COLUMNAS  = 10;

    private Tablero     tablero;
    private Logica      logica;
    private EstadoJuego estado;
    private Pila<ParNodos> historialMovimientos;

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    /**
     * Inicializa una nueva sesión de juego con las dimensiones dadas.
     * Aplica las dimensiones mínimas antes de construir el tablero.
     *
     * @param renglones número de renglones (mínimo 4)
     * @param columnas  número de columnas (mínimo 10)
     */
    public MatchNumber(int renglones, int columnas) {
        int renglonesSeguro = Math.max(renglones, MIN_RENGLONES);
        int columnasSeguro  = Math.max(columnas,  MIN_COLUMNAS);

        this.tablero = new Tablero(renglonesSeguro, columnasSeguro);
        this.logica  = new Logica(tablero);
        this.estado  = EstadoJuego.JUGANDO;

        // Inicializar historial con capacidad suficiente
        int capacidadMaxima = (renglonesSeguro * columnasSeguro) / 2;
        this.historialMovimientos = new Pila<>(capacidadMaxima);
    }

    //  PROCESAMIENTO DE MOVIMIENTOS

    /**
     * Procesa un intento de movimiento del jugador.
     *
     * Flujo:
     *   1. Si el juego no está activo, ignorar
     *   2. Validar la selección mediante Logica
     *   3. Si es válida, eliminar el par y actualizar el estado
     *   4. Verificar si el juego terminó
     *
     * @param primero el primer nodo seleccionado por el jugador
     * @param segundo el segundo nodo seleccionado por el jugador
     * @return true si el movimiento fue válido y procesado
     */
    public boolean procesarMovimiento(Nodo primero, Nodo segundo) {
        if (estado != EstadoJuego.JUGANDO) {
            return false;
        }

        if (!logica.validarSeleccion(primero, segundo)) {
            return false;
        }

        // Guardar el movimiento ANTES de eliminarlo
        historialMovimientos.push(new ParNodos(primero, segundo));

        logica.eliminarPar(primero, segundo);
        actualizarEstado();
        return true;
    }

    /**
     * Evalúa el tablero después de cada movimiento para determinar
     * si el juego debe continuar o terminar.
     *
     * Verifica en orden:
     *   1. ¿No hay más movimientos válidos? → SIN_MOVIMIENTOS o COMPLETADO
     *   2. ¿El tablero está completamente vacío? → COMPLETADO
     *   3. En cualquier otro caso → sigue JUGANDO
     */
    private void actualizarEstado() {
        if (!logica.hayMovimientosRestantes()) {
            if (tableroVacio()) {
                estado = EstadoJuego.COMPLETADO;
            } else {
                estado = EstadoJuego.SIN_MOVIMIENTOS;
            }
        }
    }

    public boolean deshacerMovimiento() {
        if (historialMovimientos.getIndiceTope() < 0) {
            return false; // No hay movimientos para deshacer
        }

        ParNodos ultimoMovimiento = historialMovimientos.pop();
        if (ultimoMovimiento == null) {
            return false;
        }

        // Reactivar los nodos
        Nodo primero = ultimoMovimiento.getPrimero();
        Nodo segundo = ultimoMovimiento.getSegundo();

        primero.setActivo(true);
        segundo.setActivo(true);

        // Decrementar el puntaje en la lógica
        logica.decrementarPuntaje();

        // Si el juego había terminado, volver a estado JUGANDO
        if (estado != EstadoJuego.JUGANDO) {
            estado = EstadoJuego.JUGANDO;
        }

        return true;
    }

    /**
     * Verifica si hay movimientos disponibles para deshacer
     */
    public boolean hayMovimientosParaDeshacer() {
        return historialMovimientos.getIndiceTope() >= 0;
    }

    /**
     * Devuelve si todos los nodos del tablero están inactivos.
     * Recorre el tablero renglón por renglón buscando cualquier nodo activo.
     *
     * @return true si no quedan nodos activos
     */
    private boolean tableroVacio() {
        Nodo cabezaRenglon = tablero.getCabeza();

        while (cabezaRenglon != null) {
            Nodo actual  = cabezaRenglon;
            Nodo siguienteRenglon = cabezaRenglon.getAbajo();

            while (actual != null) {
                if (actual.isActivo()) {
                    return false; // Encontró un nodo activo — no está vacío
                }
                Nodo siguiente = actual.getDerecha();
                if (siguiente == siguienteRenglon || siguiente == null) {
                    break;
                }
                actual = siguiente;
            }

            cabezaRenglon = siguienteRenglon;
        }

        return true;
    }

    // ─────────────────────────────────────────
    //  PISTA
    // ─────────────────────────────────────────

    /**
     * Devuelve una pista para el jugador: un par válido que existe
     * en el tablero actual. Devuelve null si no hay movimientos disponibles.
     *
     * La interfaz recibe el ParNodos y resalta ambas casillas.
     *
     * @return ParNodos con dos nodos que concuerdan, o null
     */
    public ParNodos obtenerPista() {
        return logica.obtenerPista();
    }

    // ─────────────────────────────────────────
    //  INFORMACIÓN PARA LA INTERFAZ
    // ─────────────────────────────────────────

    /**
     * Devuelve cuántos pares han sido eliminados hasta ahora.
     * Usado por la interfaz para mostrar "concordancias encontradas".
     *
     * @return número de pares eliminados
     */
    public int getPuntaje() {
        return logica.getPuntaje();
    }

    /**
     * Devuelve cuántos pares válidos quedan en el tablero.
     * Usado por la interfaz para mostrar "concordancias pendientes".
     *
     * @return número de pares válidos restantes
     */
    public int getParesRestantes() {
        return logica.contarParesRestantes();
    }

    /**
     * Devuelve el estado actual del juego.
     * La interfaz usa esto para decidir qué mostrar:
     * seguir jugando, mostrar mensaje de sin movimientos,
     * o mostrar pantalla de victoria.
     *
     * @return estado actual como EstadoJuego
     */
    public EstadoJuego getEstado() {
        return estado;
    }

    /**
     * Devuelve si el juego todavía está activo.
     *
     * @return true si el estado es JUGANDO
     */
    public boolean estaJugando() {
        return estado == EstadoJuego.JUGANDO;
    }

    /**
     * Devuelve el tablero. Usado por la interfaz para construir
     * la cuadrícula visual recorriendo los nodos desde la cabeza.
     *
     * @return el Tablero de esta sesión
     */
    public Tablero getTablero() {
        return tablero;
    }
}