package org.example.matchnumber;

/**
 * Clase ListaSimple
 * Lista simple que controla qué renglones del tablero están visibles.
 * Cada nodo representa una fila completa del tablero.
 *
 */
public class ListaSimple<T> {
    private Nodo<Integer> cabeza;
    private int totalRenglones;

    /**
     * Crea una lista de control con el número de renglones especificado.
     * Por defecto, solo los primeros 4 renglones son visibles.
     */
    public ListaSimple(int totalRenglones) {
        this.totalRenglones = totalRenglones;
        this.cabeza = null;
        inicializarLista();
    }

    /**
     * Inserta un nuevo nodo al final de la lista.
     */
    private void insertarFinal(int numeroRenglon, boolean visible) {
        Nodo<Integer> nuevo = new Nodo<>(numeroRenglon);
        nuevo.setVisible(visible);
        // ... enlazar usando setSiguiente() ...
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevo);
        }
    }

    public T eliminarFinal(){
        T dato = (T) cabeza.getContenido();
        if (cabeza == null) {
            System.out.println("Lista Vacía.");
            return null;
        } else {
            if (cabeza.getSiguiente() == null) {
                cabeza = null;
                return dato;
            } else {
                return null;
            }
        }
    }


    /**
     * Construye la lista simple con un nodo por cada renglón del tablero.
     * Los primeros 4 se marcan como visibles, el resto como ocultos.
     */
    private void inicializarLista() {
        for (int i = 0; i < totalRenglones; i++) {
            boolean esVisible = i < 4; // Solo las primeras 4 filas visibles
            insertarFinal(i, esVisible);
        }
    }

    /**
     * Marca como visible el primer renglón oculto que encuentre.
     * Recorre la lista simple buscando el primer nodo con visible=false.
     *
     * @return true si se encontró y marcó un renglón oculto
     */
    public boolean mostrarSiguienteOculto() {
        Nodo actual = cabeza;

        while (actual != null) {
            if (!actual.isVisible()) {
                actual.setVisible(true);
                return true;
            }
            actual = actual.getSiguiente();
        }

        return false; // No hay más renglones ocultos
    }

    /**
     * Verifica si un renglón específico es visible.
     *
     * @param numeroRenglon el índice del renglón (0-based)
     * @return true si el renglón está marcado como visible
     */
    public boolean esRenglonVisible(int numeroRenglon) {
        Nodo actual = cabeza;

        while (actual != null) {
            if (actual.getNumero() == numeroRenglon) {
                return actual.isVisible();
            }
            actual = actual.getSiguiente();
        }

        return false;
    }

    /**
     * Cuenta cuántos renglones están actualmente visibles.
     *
     * @return cantidad de renglones visibles
     */
    public int contarVisibles() {
        int conteo = 0;
        Nodo actual = cabeza;

        while (actual != null) {
            if (actual.isVisible()) {
                conteo++;
            }
            actual = actual.getSiguiente();
        }

        return conteo;
    }

    /**
     * Verifica si todos los renglones ya están visibles.
     *
     * @return true si no hay renglones ocultos
     */
    public boolean todosSonVisibles() {
        return contarVisibles() == totalRenglones;
    }

}