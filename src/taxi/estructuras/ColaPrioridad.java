package taxi.estructuras;

/**
 * Cola dinamica de prioridad basada en nodos. Se inserta ordenada por prioridad
 * (1 = primero) y, dentro del mismo nivel, conserva el orden de llegada (FIFO).
 */
public class ColaPrioridad<T extends Prioritario> {
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;
    private final String nombre;

    public ColaPrioridad(String nombre) { this.nombre = nombre; }

    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        int p = dato.getPrioridad();
        if (frente == null) {
            frente = nuevo;
            fin = nuevo;
        } else if (p < frente.getDato().getPrioridad()) {
            nuevo.setSiguiente(frente);
            frente = nuevo;
        } else {
            Nodo<T> actual = frente;
            // avanza mientras el siguiente tenga prioridad menor o IGUAL (asi se respeta FIFO por nivel)
            while (actual.getSiguiente() != null && actual.getSiguiente().getDato().getPrioridad() <= p) {
                actual = actual.getSiguiente();
            }
            nuevo.setSiguiente(actual.getSiguiente());
            actual.setSiguiente(nuevo);
            if (actual == fin) fin = nuevo;
        }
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

    public boolean contiene(Criterio<T> criterio) {
        Nodo<T> actual = frente;
        while (actual != null) {
            if (criterio.cumple(actual.getDato())) return true;
            actual = actual.getSiguiente();
        }
        return false;
    }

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
