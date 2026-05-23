package org.example.matchnumber;

import java.util.Random;

public class Tablero {

    private Nodo cabeza;
    private int renglones;
    private int columnas;
    private Random random;
    private ListaSimple controlFilas;

    public Tablero(int renglones, int columnas) {
        this.renglones = renglones;
        this.columnas  = columnas;
        this.random    = new Random();
        this.controlFilas = new ListaSimple(renglones);
        construirCuadricula();
    }

    private void construirCuadricula() {
        Nodo cabezaPrimerRenglon = construirRenglon();
        cabeza = cabezaPrimerRenglon;

        // Consultar la lista simple para saber si el renglón 0 es visible
        boolean esVisible = controlFilas.esRenglonVisible(0);
        asignarVisibilidadRenglon(cabezaPrimerRenglon, esVisible);

        Nodo cabezaRenglonAnterior = cabezaPrimerRenglon;
        for (int i = 1; i < renglones; i++) {
            Nodo cabezaRenglonNuevo = construirRenglon();
            enlazarExtremosRenglon(cabezaRenglonAnterior, cabezaRenglonNuevo);
            enlazarRenglones(cabezaRenglonAnterior, cabezaRenglonNuevo);

            // Consultar la lista simple para determinar visibilidad
            esVisible = controlFilas.esRenglonVisible(i);
            asignarVisibilidadRenglon(cabezaRenglonNuevo, esVisible);

            cabezaRenglonAnterior = cabezaRenglonNuevo;
        }
    }

    /**
     * Asigna visibilidad a todos los nodos de un renglón.
     */
    private void asignarVisibilidadRenglon(Nodo cabezaRenglon, boolean visible) {
        Nodo actual = cabezaRenglon;
        Nodo siguienteRenglon = cabezaRenglon.getAbajo();

        while (actual != null) {
            actual.setVisible(visible);
            Nodo siguiente = actual.getDerecha();
            if (siguiente == siguienteRenglon || siguiente == null) break;
            actual = siguiente;
        }
    }

    /**
     * Muestra el siguiente renglón oculto.
     * Usa la lista simple para marcar el renglón como visible,
     * luego actualiza los nodos del tablero.
     */
    public void mostrarSiguienteRenglonOculto() {
        // Delegar a la lista simple
        boolean seEncontroOculto = controlFilas.mostrarSiguienteOculto();
        if (seEncontroOculto) {
            // Actualizar los nodos del tablero según la lista
            sincronizarVisibilidadConLista();
        }
    }

    /**
     * Sincroniza la visibilidad de los nodos del tablero
     * con el estado de la lista simple de control.
     */
    private void sincronizarVisibilidadConLista() {
        Nodo filaActual = cabeza;
        int indiceRenglon = 0;

        while (filaActual != null) {
            boolean debeSerVisible = controlFilas.esRenglonVisible(indiceRenglon);
            asignarVisibilidadRenglon(filaActual, debeSerVisible);

            filaActual = filaActual.getAbajo();
            indiceRenglon++;
        }
    }

    /**
     * Verifica si todos los renglones están visibles.
     * Consulta la lista simple.
     */
    public boolean todosLosRenglonesVisibles() {
        return controlFilas.todosSonVisibles();
    }

    /**
     * Devuelve cuántos renglones están actualmente visibles.
     */
    public int contarRenglonesVisibles() {
        return controlFilas.contarVisibles();
    }

    private Nodo construirRenglon() {
        Nodo cabezaRenglon = new Nodo(numeroAleatorio());
        Nodo actual = cabezaRenglon;

        for (int i = 1; i < columnas; i++) {
            Nodo nuevoNodo = new Nodo(numeroAleatorio());
            actual.setDerecha(nuevoNodo);
            nuevoNodo.setIzquierda(actual);
            actual = nuevoNodo;
        }

        return cabezaRenglon;
    }

    private void enlazarExtremosRenglon(Nodo cabezaRenglonSuperior, Nodo cabezaRenglonInferior) {
        Nodo ultimoDelSuperior = cabezaRenglonSuperior;

        while (ultimoDelSuperior.getDerecha() != null
                && ultimoDelSuperior.getDerecha() != cabezaRenglonInferior) {
            ultimoDelSuperior = ultimoDelSuperior.getDerecha();
        }

        ultimoDelSuperior.setDerecha(cabezaRenglonInferior);
        cabezaRenglonInferior.setIzquierda(ultimoDelSuperior);
    }

    private void enlazarRenglones(Nodo cabezaSuperior, Nodo cabezaInferior) {
        Nodo superior = cabezaSuperior;
        Nodo inferior = cabezaInferior;

        while (superior != null && inferior != null) {
            superior.setAbajo(inferior);
            inferior.setArriba(superior);

            Nodo inferiorDerecha = inferior.getDerecha();
            if (inferiorDerecha != null && inferiorDerecha != cabezaSuperior) {
                superior.setAbajoDerecha(inferiorDerecha);
                inferiorDerecha.setArribaIzquierda(superior);
            }

            Nodo inferiorIzquierda = inferior.getIzquierda();
            if (inferiorIzquierda != null
                    && inferiorIzquierda != cabezaSuperior
                    && inferior != cabezaInferior) {  // ← Cambiado por esta condición directa
                superior.setAbajoIzquierda(inferiorIzquierda);
                inferiorIzquierda.setArribaDerecha(superior);
            }

            Nodo siguienteSuperior = superior.getDerecha();
            Nodo siguienteInferior = inferior.getDerecha();

            if (siguienteSuperior == cabezaInferior || siguienteInferior == cabezaSuperior) {
                break;
            }

            superior = siguienteSuperior;
            inferior = siguienteInferior;
        }
    }

    private int numeroAleatorio() {
        return random.nextInt(9) + 1;
    }

    public Nodo getCabeza() { return cabeza; }
    public int getRenglones() { return renglones; }
    public int getColumnas() { return columnas; }
}