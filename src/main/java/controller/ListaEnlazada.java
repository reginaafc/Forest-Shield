package controller;

import java.util.Iterator;

class Node<T> {
    protected T data;
    protected Node<T> next;

    public Node() {
        this.next = null;
    }

    public Node(T data) {
        this.data = data;
        this.next = null;
    }

    public Node<T> getNext() {
        return this.next;
    }

    public T getData() {
        return this.data;
    }

    public void setNext(Node<T> n) {
        this.next = n;
    }
}

class LinkedList<T> implements Iterable<T> {
    Node<T> first;
    private Node<T> last;
    private int size;

    public LinkedList() {
        this.first = null;
        this.last = null;
        this.size = 0;
    }

    public void addStart(T data) {
        Node<T> newNode = new Node<>(data);
        if (empty()) {
            this.first = this.last = newNode;
        } else {
            newNode.setNext(this.first);
            this.first = newNode;
        }
        ++this.size;
    }

    public void addEnd(T data) {
        Node<T> newNode = new Node<>(data);
        if (empty()) {
            this.first = this.last = newNode;
        } else {
            this.last.setNext(newNode);
            this.last = newNode;
        }
        ++this.size;
    }

    public void addAt(T data, int pos) {
        if (pos <= this.size) {
            if (pos == 0) {
                addStart(data);
            } else if (pos == this.size) {
                addEnd(data);
            } else {
                Node<T> newNode = new Node<>(data);
                Node<T> aux = this.first;
                for (int i = 1; i < pos; i++) {
                    aux = aux.getNext();
                }
                newNode.setNext(aux.getNext());
                aux.setNext(newNode);
                ++this.size;
            }
        } else {
            System.out.println("Error, posición no válida");
        }
    }

    public T removeStart() {
        T data = null;
        if (!empty()) {
            Node<T> aux = this.first;
            this.first = this.first.getNext();
            --this.size;
            data = aux.getData();
        }
        return data;
    }

    public T removeEnd() {
        T data = null;
        if (!empty()) {
            Node<T> aux = this.first;
            while (aux.getNext() != this.last) {
                aux = aux.getNext();
            }
            data = this.last.getData();
            this.last = aux;
            this.last.setNext(null);
            --this.size;
        }
        return data;
    }

    public T remove(int pos) {
        T data = null;
        if (pos < this.size) {
            if (pos == 0) {
                data = removeStart();
            } else if (pos == this.size - 1) {
                data = removeEnd();
            } else {
                Node<T> aux = this.first;
                for (int i = 0; i < pos - 1; i++) {
                    aux = aux.getNext();
                }
                Node<T> del = aux.getNext();
                data = del.getData();
                aux.setNext(del.getNext());
                --this.size;
            }
        } else {
            System.out.println("Error, posición no válida");
        }
        return data;
    }

    public T get(int pos) {
        T ret = null;
        if (pos < this.size) {
            if (pos == this.size - 1) {
                ret = this.last.getData();
            } else {
                Node<T> node = this.first;
                for (int i = 0; i < pos; i++) {
                    node = node.getNext();
                }
                ret = node.getData();
            }
        } else {
            System.out.println("Error, posición no válida");
        }
        return ret;
    }

    public boolean find(T val) {
        Node<T> node = this.first;
        while (node != null) {
            if (node.getData().equals(val)) {
                return true;
            }
            node = node.getNext();
        }
        return false;
    }

    public int getSize() {
        return this.size;
    }

    public boolean empty() {
        return this.size <= 0;
    }

    public String toString() {
        if (empty()) {
            return "[]";
        }

        StringBuilder result = new StringBuilder("[");
        Node<T> aux = this.first;

        while (aux != null) {
            result.append(aux.getData());
            if (aux.getNext() != null) {
                result.append(", ");
            }
            aux = aux.getNext();
        }

        result.append("]");
        return result.toString();
    }

    @Override
    public Iterator<T> iterator() {
        return null;
    }
}

