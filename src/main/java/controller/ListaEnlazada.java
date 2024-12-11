package controller;

public class ListaEnlazada <T>{
    private class Nodo<T> {
        public T dato;
        public Nodo<T> siguiente;

        public Nodo(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int size;

    public ListaEnlazada() {
        primero = null;
        ultimo = null;
        size = 0;
    }

    public boolean isEmpty() {
        return primero == null;
    }

    public void insertar(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (isEmpty()) {
            ultimo = nuevo;
        }
        nuevo.siguiente = this.primero;
        this.primero = nuevo;
        size++;
    }

    public T remover(){
        Nodo<T> aux = this.primero;
        this.primero = this.primero.siguiente;
        size--;
        return aux.dato;
    };


}
