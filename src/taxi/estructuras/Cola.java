package taxi.estructuras;

/** Cola dinamica (FIFO) basada en nodos con punteros al frente y al final. */
public class Cola<T> {
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;
    private final String nombre;

    public Cola(String nombre) { this.nombre = nombre; }

    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamano++;
    }

    public T desencolar() {
        exigirNoVacia();
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) fin = null;
        tamano--;
        return dato;
    }

    public T peek() {
        exigirNoVacia();
        return frente.getDato();
    }

    public void exigirNoVacia() {
        if (frente == null) {
            throw new EstructuraVaciaException("Operacion no permitida: " + nombre + " esta vacia.");
        }
    }

    public boolean estaVacia() { return frente == null; }
    public int tamano() { return tamano; }

    public void recorrer(Visitante<T> visitante) {
        Nodo<T> actual = frente;
        while (actual != null) {
            visitante.visitar(actual.getDato());
            actual = actual.getSiguiente();
        }
    }

    public String[] aTextos(Etiquetador<T> etiquetador) {
        final String[] r = new String[tamano];
        final int[] i = {0};
        recorrer(x -> r[i[0]++] = etiquetador.texto(x));
        return r;
    }
}
