package org.example.matchnumber;

/**
 * Clase ParNodos
 * Contenedor simple que agrupa dos nodos que concuerdan.
 * Se usa como tipo de retorno de Logica.obtenerPista() para
 * poder devolver ambos nodos de un par válido a la vez.
 *
 * No forma parte del tablero permanente — solo existe
 * mientras se comunica una pista a la interfaz gráfica.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 02 2026
 */
public class ParNodos {

    private Nodo primero;
    private Nodo segundo;

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    /**
     * Crea un par con los dos nodos que concuerdan.
     *
     * @param primero el primer nodo del par
     * @param segundo el segundo nodo del par
     */
    public ParNodos(Nodo primero, Nodo segundo) {
        this.primero = primero;
        this.segundo = segundo;
    }

    // ─────────────────────────────────────────
    //  GETTERS
    // ─────────────────────────────────────────

    /**
     * Devuelve el primer nodo del par.
     *
     * @return primer Nodo
     */
    public Nodo getPrimero() { return primero; }

    /**
     * Devuelve el segundo nodo del par.
     *
     * @return segundo Nodo
     */
    public Nodo getSegundo() { return segundo; }

    // ─────────────────────────────────────────
    //  UTILIDAD
    // ─────────────────────────────────────────

    /**
     * Devuelve una representación en texto del par.
     * Muestra el valor de cada nodo separados por " | ".
     * Útil para depurar el estado de una pista en consola.
     *
     * @return texto con los valores del par
     */
    @Override
    public String toString() {
        return "[" + primero + " | " + segundo + "]";
    }
}