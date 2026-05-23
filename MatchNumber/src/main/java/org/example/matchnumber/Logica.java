package org.example.matchnumber;

/**
 * Clase Logica
 * Maneja todas las reglas y el estado del juego.
 * No construye el tablero ni dibuja nada —
 * solo responde a las acciones del jugador y determina resultados.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 03 2026
 */
public class Logica {

    private Tablero tablero;
    private int puntaje;

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    /**
     * Crea la lógica del juego asociada al tablero dado.
     * El puntaje inicia en cero.
     *
     * @param tablero el tablero sobre el que opera esta lógica
     */
    public Logica(Tablero tablero) {
        this.tablero = tablero;
        this.puntaje = 0;
    }

    // ─────────────────────────────────────────
    //  VALIDACIÓN DE SELECCIÓN
    // ─────────────────────────────────────────

    /**
     * Valida si dos nodos seleccionados forman un movimiento legal.
     *
     * Un movimiento es válido cuando TODAS estas condiciones se cumplen:
     *   1. Ambos nodos son no nulos
     *   2. Ambos nodos están activos (no eliminados)
     *   3. Los nodos no son el mismo
     *   4. Son vecinos (adyacentes o en diagonal)
     *   5. Sus valores concuerdan (iguales o suman 10)
     *
     * @param primero  el primer nodo seleccionado
     * @param segundo  el segundo nodo seleccionado
     * @return true si el movimiento es válido
     */
    public boolean validarSeleccion(Nodo primero, Nodo segundo) {

        // Regla 1 — ninguno puede ser nulo
        if (primero == null || segundo == null) {
            return false;
        }

        // Regla 2 — ambos deben estar activos
        if (!primero.isActivo() || !segundo.isActivo()) {
            return false;
        }

        // Regla 3 — no se puede seleccionar el mismo nodo dos veces
        if (primero == segundo) {
            return false;
        }

        // Regla 4 — deben ser vecinos (usa Nodo.esVecino)
        if (!primero.esVecino(segundo)) {
            return false;
        }

        // Regla 5 — los valores deben concordar (usa Nodo.esConcordancia)
        if (!primero.esConcordancia(segundo)) {
            return false;
        }

        return true;
    }

    // ─────────────────────────────────────────
    //  ELIMINACIÓN DE PAR
    // ─────────────────────────────────────────

    /**
     * Elimina un par válido de nodos marcando ambos como inactivos
     * e incrementa el puntaje en 1.
     *
     * Solo debe llamarse después de que validarSeleccion() devuelva true.
     *
     * @param primero el primer nodo a eliminar
     * @param segundo el segundo nodo a eliminar
     */
    public void eliminarPar(Nodo primero, Nodo segundo) {
        primero.eliminar();
        segundo.eliminar();
        puntaje++;
    }

    // ─────────────────────────────────────────
    //  MOVIMIENTOS RESTANTES
    // ─────────────────────────────────────────

    /**
     * Recorre todo el tablero para determinar si existe al menos
     * un movimiento válido disponible.
     *
     * Estrategia: recorrer renglón por renglón usando abajo desde
     * la cabeza de cada renglón, y derecha dentro de cada renglón.
     * Por cada nodo activo, revisa si alguno de sus vecinos activos
     * forma un par válido con él.
     *
     * El fin de un renglón se detecta cuando actual.getDerecha()
     * es la cabeza del renglón siguiente.
     *
     * @return true si existe al menos un movimiento válido
     */
    public boolean hayMovimientosRestantes() {
        Nodo cabezaRenglon = tablero.getCabeza();

        while (cabezaRenglon != null) {
            Nodo actual = cabezaRenglon;
            Nodo cabezaSiguienteRenglon = cabezaRenglon.getAbajo();

            while (actual != null) {

                if (actual.isActivo()) {
                    ListaVecinos vecinos = actual.getVecinos();
                    Nodo eslabon = vecinos.getCabeza();
                    while (eslabon != null) {
                        Nodo vecinoReal = (Nodo) eslabon.getContenido();

                        if (actual.esConcordancia(vecinoReal)) {
                            return true;
                        }
                        eslabon = eslabon.getSiguiente();
                    }
                }

                // Avanzar a la derecha — detenerse al llegar al siguiente renglón
                Nodo siguiente = actual.getDerecha();
                if (siguiente == cabezaSiguienteRenglon || siguiente == null) {
                    break;
                }
                actual = siguiente;
            }

            cabezaRenglon = cabezaSiguienteRenglon;
        }

        return false;
    }

    /**
     * Encuentra y devuelve el primer par válido encontrado en el tablero.
     * Usa la misma estrategia de recorrido que hayMovimientosRestantes(),
     * pero en lugar de devolver true/false, devuelve el par real
     * envuelto en un ParNodos.
     *
     * La interfaz gráfica recibe el ParNodos y resalta ambas casillas.
     *
     * @return un ParNodos con dos vecinos que concuerdan,
     *         o null si no existe ningún movimiento válido
     */
    public ParNodos obtenerPista() {
        Nodo cabezaRenglon = tablero.getCabeza();

        while (cabezaRenglon != null) {
            Nodo actual = cabezaRenglon;
            Nodo cabezaSiguienteRenglon = cabezaRenglon.getAbajo();

            while (actual != null) {

                if (actual.isActivo()) {
                    ListaVecinos vecinos = actual.getVecinos();
                    Nodo nodoVecino = vecinos.getCabeza();

                    while (nodoVecino != null) {
                        Nodo vecino = (Nodo) nodoVecino.getContenido();
                        if (actual.esConcordancia(vecino)) {
                            // Par encontrado — devolverlo inmediatamente
                            return new ParNodos(actual, vecino);
                        }
                        nodoVecino = nodoVecino.getSiguiente();
                    }
                }

                Nodo siguiente = actual.getDerecha();
                if (siguiente == cabezaSiguienteRenglon || siguiente == null) {
                    break;
                }
                actual = siguiente;
            }

            cabezaRenglon = cabezaSiguienteRenglon;
        }

        return null; // No hay pista disponible
    }


    /**
     * Cuenta cuántos pares válidos existen actualmente en el tablero.
     * Cada par se cuenta una sola vez — para evitar contar (A,B) y (B,A)
     * como dos pares distintos, solo se cuenta cuando el vecino viene
     * DESPUÉS del nodo actual en el orden de recorrido.
     *
     * Este conteo disminuye conforme se eliminan pares, permitiendo
     * mostrar las "concordancias pendientes" en la interfaz.
     *
     * @return número de pares válidos restantes
     */
    public int contarParesRestantes() {
        int conteo = 0;
        Nodo cabezaRenglon = tablero.getCabeza();

        while (cabezaRenglon != null) {
            Nodo actual = cabezaRenglon;
            Nodo cabezaSiguienteRenglon = cabezaRenglon.getAbajo();

            while (actual != null) {

                if (actual.isActivo()) {
                    ListaVecinos vecinos = actual.getVecinos();
                    Nodo nodoVecino = vecinos.getCabeza();

                    while (nodoVecino != null) {
                        Nodo vecino = (Nodo) nodoVecino.getContenido();

                        // Contar el par solo si el vecino viene después
                        // del nodo actual en el orden de recorrido,
                        // para no contar el mismo par dos veces.
                        if (actual.esConcordancia(vecino) &&
                                esPosteriorEnRecorrido(actual, vecino)) {
                            conteo++;
                        }

                        nodoVecino = nodoVecino.getSiguiente();
                    }
                }

                Nodo siguiente = actual.getDerecha();
                if (siguiente == cabezaSiguienteRenglon || siguiente == null) {
                    break;
                }
                actual = siguiente;
            }

            cabezaRenglon = cabezaSiguienteRenglon;
        }

        return conteo;
    }

    /**
     * Auxiliar de contarParesRestantes().
     * Devuelve true si el candidato viene DESPUÉS del nodo de referencia
     * en el orden de recorrido (derecha, abajo, abajoDerecha, abajoIzquierda).
     * Esto asegura que cada par se cuente una sola vez.
     *
     * @param referencia el nodo actual siendo evaluado
     * @param candidato  el vecino siendo comparado
     * @return true si candidato viene después de referencia en el recorrido
     */
    private boolean esPosteriorEnRecorrido(Nodo referencia, Nodo candidato) {
        return candidato == referencia.getDerecha()       ||
                candidato == referencia.getAbajo()         ||
                candidato == referencia.getAbajoDerecha()  ||
                candidato == referencia.getAbajoIzquierda();
    }

    /**
     * Devuelve el puntaje actual (pares eliminados hasta ahora).
     *
     * @return puntaje
     */
    public int getPuntaje() {
        return puntaje;
    }

    /**
     * Decrementa el puntaje en 1.
     * Se usa cuando se deshace un movimiento.
     */
    public void decrementarPuntaje() {
        if (puntaje > 0) {
            puntaje--;
        }
    }

    /**
     * Devuelve el tablero asociado a esta lógica.
     *
     * @return tablero
     */
    public Tablero getTablero() {
        return tablero;
    }
}