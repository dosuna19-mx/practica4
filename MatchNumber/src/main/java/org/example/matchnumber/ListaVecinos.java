package org.example.matchnumber;

/**
 * Clase ListaVecinos
 * Lista enlazada simple que agrupa referencias a los nodos
 * vecinos activos de una casilla determinada del tablero.
 *
 * Se crea de forma temporal cada vez que se llama getVecinos()
 * en un Nodo — no persiste como parte de la estructura del tablero.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 02 2026
 */
public class ListaVecinos {
    private Nodo<Nodo<Integer>> cabeza;
    private int tamanio;

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    /**
     * Crea una lista vacía.
     * La cabeza inicia en null y el tamaño en 0.
     */
    public ListaVecinos() {
        this.cabeza  = null;
        this.tamanio = 0;
    }

    // ─────────────────────────────────────────
    //  MÉTODOS PRINCIPALES
    // ─────────────────────────────────────────

    /**
     * Agrega un Nodo del tablero al final de esta lista.
     * Recorre la lista hasta el último elemento y enlaza
     * el nuevo NodoVecino al final.
     *
     */
    public void agregar(Nodo<Integer> nodoDelTablero) {
        Nodo<Nodo<Integer>> nuevoEslabon = new Nodo<>();
        nuevoEslabon.setContenido(nodoDelTablero);
        // ...  de inserción normal usando getSiguiente() ...
        if (cabeza == null) {
            // Lista vacía — el nuevo nodo se convierte en la cabeza
            cabeza = nuevoEslabon;
        } else {
            // Recorrer hasta el final y enlazar
            Nodo actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevoEslabon);
        }
        tamanio++;
    }

    /**
     * Devuelve la cabeza de la lista para que el llamador
     * pueda recorrerla manualmente con getSiguiente().
     *
     * @return el primer NodoVecino, o null si la lista está vacía
     */
    public Nodo getCabeza() {
        return cabeza;
    }

    /**
     * Devuelve la cantidad de vecinos en esta lista.
     *
     * @return tamaño de la lista
     */
    public int getTamanio() {
        return tamanio;
    }

    /**
     * Devuelve si la lista no tiene ningún vecino.
     *
     * @return true si la lista está vacía
     */
    public boolean estaVacia() {
        return cabeza == null;
    }
}