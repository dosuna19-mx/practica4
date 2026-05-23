package org.example.matchnumber;

public class Pila<T> {
    private T[] pila;
    private int tope;

    public Pila(int t) {
        this.pila = (T[])(new Object[t]);
        this.tope = -1;
    }

    public void push(T dato) {
        if (this.tope < this.pila.length - 1) {
            this.pila[++this.tope] = dato;
            System.out.println("Elemento " + String.valueOf(dato) + " agregado.");
        } else {
            System.out.println("Error: Desbordamiento ");
        }

    }

    public T pop() {
        if (this.tope == -1) {
            System.out.println("Error: Pila vacía");
            return null;
        } else {
            T valor = (T)this.pila[this.tope];
            --this.tope;
            return valor;
        }
    }

    public T verDatoTope() {
        return (T)(this.tope >= 0 ? this.pila[this.tope] : null);
    }

    public int getIndiceTope() {
        return this.tope;
    }
}