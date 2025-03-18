package model;

public class Node<T> {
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
