package taxi.estructuras;

/**
 * Nodo generico de enlace simple. Es la unidad basica de memoria dinamica:
 * Pila, Cola, ColaPrioridad y ListaCircularOrdenada se construyen con estos nodos.
 */
public class Nodo<T> {
    private T dato;
    private Nodo<T> siguiente;

    public Nodo(T dato) {
        this.dato = dato;
    }

    public T getDato() { return dato; }
    public void setDato(T dato) { this.dato = dato; }
    public Nodo<T> getSiguiente() { return siguiente; }
    public void setSiguiente(Nodo<T> siguiente) { this.siguiente = siguiente; }
}
