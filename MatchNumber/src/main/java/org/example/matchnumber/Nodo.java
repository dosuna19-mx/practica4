package org.example.matchnumber;

/**
 * Clase Nodo
 * Modela una casilla en la lista enlazada de 8 direcciones.
 * Implementa Comparable para identificar qué casillas concuerdan.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 04 2026
 */
public class Nodo<T> implements Comparable<Nodo> {

    private int numero;
    private boolean activo;
    private boolean visible;

    private Nodo arriba,       abajo,
            izquierda,    derecha,
            abajoDerecha, abajoIzquierda,
            arribaDerecha, arribaIzquierda;
    private T contenido;
    private Nodo<T> siguiente;

    // Constructor para Listas Simples (usado por ListaSimple)
    public Nodo() {
        this.activo = true;
    }

    // Getters y Setters del puntero de lista (indispensable)
    public Nodo<T> getSiguiente() { return siguiente; }
    public void setSiguiente(Nodo<T> siguiente) { this.siguiente = siguiente; }

    public T getContenido() { return contenido; }
    public void setContenido(T contenido) { this.contenido = contenido; }


    //  CONSTRUCTOR

    public Nodo(int numero) {
        this.numero = numero;
        this.activo = true;
        arriba          = null;
        abajo           = null;
        izquierda       = null;
        derecha         = null;
        abajoDerecha    = null;
        abajoIzquierda  = null;
        arribaDerecha   = null;
        arribaIzquierda = null;
    }

    /**
     * Marca este nodo como inactivo (eliminado).
     * NO reasigna ningún puntero — los vecinos simplemente
     * saltarán los nodos inactivos al consultar vecindad.
     */
    public void eliminar() {
        this.activo = false;
    }

    /**
     * Devuelve si el nodo recibido es el vecino activo más cercano
     * en alguna de las 8 direcciones desde este nodo.
     *
     */
    public boolean esVecino(Nodo entrada) {
        if (entrada == null || !entrada.isActivo()) {
            return false;
        }
        return entrada == activoMasCercano(arriba,          "arriba")          ||
                entrada == activoMasCercano(abajo,           "abajo")           ||
                entrada == activoMasCercano(izquierda,       "izquierda")       ||
                entrada == activoMasCercano(derecha,         "derecha")         ||
                entrada == activoMasCercano(arribaIzquierda, "arribaIzquierda") ||
                entrada == activoMasCercano(arribaDerecha,   "arribaDerecha")   ||
                entrada == activoMasCercano(abajoIzquierda,  "abajoIzquierda")  ||
                entrada == activoMasCercano(abajoDerecha,    "abajoDerecha");
    }

    /**
     * Recorre una dirección desde el nodo dado, saltando nodos
     * inactivos, y devuelve el primer nodo activo encontrado.
     *
     * La cadena de dirección indica qué puntero seguir en cada
     * nodo sucesivo para continuar moviéndose en el mismo sentido.
     *
     * @param inicio     el vecino inmediato en la dirección
     * @param direccion  nombre de la dirección que se recorre
     * @return el primer nodo activo en esa dirección, o null
     */
    private Nodo activoMasCercano(Nodo inicio, String direccion) {
        Nodo actual = inicio;
        while (actual != null && !actual.isActivo()) {
            switch (direccion) {
                case "arriba"          -> actual = actual.getArriba();
                case "abajo"           -> actual = actual.getAbajo();
                case "izquierda"       -> actual = actual.getIzquierda();
                case "derecha"         -> actual = actual.getDerecha();
                case "arribaIzquierda" -> actual = actual.getArribaIzquierda();
                case "arribaDerecha"   -> actual = actual.getArribaDerecha();
                case "abajoIzquierda"  -> actual = actual.getAbajoIzquierda();
                case "abajoDerecha"    -> actual = actual.getAbajoDerecha();
                default                -> { return null; }
            }
        }
        return actual;
    }

    /**
     * Devuelve si este nodo y el nodo recibido tienen el mismo
     * valor, O si sus valores suman 10.
     *
     * @param entrada el nodo a comparar
     * @return true si los nodos concuerdan según las reglas del juego
     */
    public boolean esConcordancia(Nodo entrada) {
        if (entrada == null || !entrada.isActivo()) {
            return false;
        }
        return this.numero == entrada.numero ||
                this.numero + entrada.numero == 10;
    }

    /**
     * Compara este nodo con otro por su valor numérico.
     * Requerido por la interfaz Comparable.
     * Si compareTo devuelve 0, los valores son iguales
     *
     * @param otro el nodo a comparar
     * @return negativo, cero, o positivo según el contrato de Comparable
     */
    @Override
    public int compareTo(Nodo otro) {
        return Integer.compare(this.numero, otro.numero);
    }

    /**
     * Construye y devuelve una ListaVecinos con todos los vecinos
     * activos más cercanos de este nodo en las 8 direcciones.
     * La lista se crea de nuevo en cada llamada — no persiste.
     *
     * @return ListaVecinos con todos los nodos vecinos activos
     */
    public ListaVecinos getVecinos() {
        ListaVecinos vecinos = new ListaVecinos();

        Nodo n;
        n = activoMasCercano(arriba,          "arriba");          if (n != null) vecinos.agregar(n);
        n = activoMasCercano(arribaDerecha,   "arribaDerecha");   if (n != null) vecinos.agregar(n);
        n = activoMasCercano(derecha,         "derecha");         if (n != null) vecinos.agregar(n);
        n = activoMasCercano(abajoDerecha,    "abajoDerecha");    if (n != null) vecinos.agregar(n);
        n = activoMasCercano(abajo,           "abajo");           if (n != null) vecinos.agregar(n);
        n = activoMasCercano(abajoIzquierda,  "abajoIzquierda");  if (n != null) vecinos.agregar(n);
        n = activoMasCercano(izquierda,       "izquierda");       if (n != null) vecinos.agregar(n);
        n = activoMasCercano(arribaIzquierda, "arribaIzquierda"); if (n != null) vecinos.agregar(n);

        return vecinos;
    }

    //  GETTERS Y SETTERS

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Nodo getArriba() { return arriba; }
    public void setArriba(Nodo arriba) { this.arriba = arriba; }

    public Nodo getAbajo() { return abajo; }
    public void setAbajo(Nodo abajo) { this.abajo = abajo; }

    public Nodo getIzquierda() { return izquierda; }
    public void setIzquierda(Nodo izquierda) { this.izquierda = izquierda; }

    public Nodo getDerecha() { return derecha; }
    public void setDerecha(Nodo derecha) { this.derecha = derecha; }

    public Nodo getArribaIzquierda() { return arribaIzquierda; }
    public void setArribaIzquierda(Nodo arribaIzquierda) { this.arribaIzquierda = arribaIzquierda; }

    public Nodo getArribaDerecha() { return arribaDerecha; }
    public void setArribaDerecha(Nodo arribaDerecha) { this.arribaDerecha = arribaDerecha; }

    public Nodo getAbajoIzquierda() { return abajoIzquierda; }
    public void setAbajoIzquierda(Nodo abajoIzquierda) { this.abajoIzquierda = abajoIzquierda; }

    public Nodo getAbajoDerecha() { return abajoDerecha; }
    public void setAbajoDerecha(Nodo abajoDerecha) { this.abajoDerecha = abajoDerecha; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }



    // ─────────────────────────────────────────
    //  UTILIDAD
    // ─────────────────────────────────────────

    @Override
    public String toString() {
        return activo ? String.valueOf(numero) : "X";
    }
}