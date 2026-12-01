package taxi.estructuras;

/**
 * Pila dinamica (LIFO) basada en nodos. Si se crea con capacidad > 0 queda ACOTADA:
 * al hacer push de un elemento extra se descarta el mas antiguo (el de la base).
 */
public class Pila<T> {
    private Nodo<T> tope;
    private int tamano;
    private final int capacidad;      // 0 = sin limite
    private final String nombre;

    public Pila(String nombre) { this(nombre, 0); }

    public Pila(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    /** Apila. Devuelve el elemento descartado de la base (si la pila estaba llena) o null. */
    public T push(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        nuevo.setSiguiente(tope);
        tope = nuevo;
        tamano++;
        if (capacidad > 0 && tamano > capacidad) {
            Nodo<T> actual = tope;
            while (actual.getSiguiente().getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            T descartado = actual.getSiguiente().getDato();
            actual.setSiguiente(null);
            tamano--;
            return descartado;
        }
        return null;
    }

    public T pop() {
        exigirNoVacia();
        T dato = tope.getDato();
        tope = tope.getSiguiente();
        tamano--;
        return dato;
    }

    public T peek() {
        exigirNoVacia();
        return tope.getDato();
    }

    public void exigirNoVacia() {
        if (tope == null) {
            throw new EstructuraVaciaException("Operacion no permitida: " + nombre + " esta vacia.");
        }
    }

    public boolean estaVacia() { return tope == null; }
    public int tamano() { return tamano; }
    public int getCapacidad() { return capacidad; }

    public void vaciar() {
        tope = null;
        tamano = 0;
    }

    /** Elimina de cualquier posicion los elementos que cumplan el criterio. Devuelve cuantos quito. */
    public int eliminarSi(Criterio<T> criterio) {
        int quitados = 0;
        Nodo<T> anterior = null;
        Nodo<T> actual = tope;
        while (actual != null) {
            Nodo<T> sig = actual.getSiguiente();
            if (criterio.cumple(actual.getDato())) {
                if (anterior == null) tope = sig; else anterior.setSiguiente(sig);
                tamano--;
                quitados++;
            } else {
                anterior = actual;
            }
            actual = sig;
        }
        return quitados;
    }

    /** Recorre del tope hacia la base. */
    public void recorrer(Visitante<T> visitante) {
        Nodo<T> actual = tope;
        while (actual != null) {
            visitante.visitar(actual.getDato());
            actual = actual.getSiguiente();
        }
    }

    /** Textos del tope hacia la base (para dibujarla). */
    public String[] aTextos(Etiquetador<T> etiquetador) {
        final String[] r = new String[tamano];
        final int[] i = {0};
        recorrer(x -> r[i[0]++] = etiquetador.texto(x));
        return r;
    }
}
