package taxi.estructuras;

/**
 * Lista dinamica CIRCULAR ORDENADA por clave (orden lexicografico de getClave()).
 * Solo se guarda el puntero "ultimo": ultimo.siguiente es siempre el primero, asi la
 * lista es circular y todos los recorridos usan el contador "tamano" para no ciclar sin fin.
 */
public class ListaCircularOrdenada<T extends ConClave> {
    private Nodo<T> ultimo;      // ultimo.getSiguiente() == primero
    private Nodo<T> cursor;      // nodo de navegacion ciclica (siguiente / anterior)
    private int tamano;
    private final String nombre;

    public ListaCircularOrdenada(String nombre) { this.nombre = nombre; }

    // ------------------------------------------------------------ insertar
    public void insertar(T dato) {
        String k = dato.getClave();
        if (buscarNodo(k) != null) {
            throw new ClaveDuplicadaException("Ya existe un registro con la clave " + k + " en " + nombre + ".");
        }
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (ultimo == null) {                       // lista vacia: se apunta a si mismo
            nuevo.setSiguiente(nuevo);
            ultimo = nuevo;
            cursor = nuevo;
        } else {
            Nodo<T> primero = ultimo.getSiguiente();
            if (k.compareTo(primero.getDato().getClave()) < 0) {   // nuevo primero
                nuevo.setSiguiente(primero);
                ultimo.setSiguiente(nuevo);
            } else {
                Nodo<T> previo = primero;
                while (previo != ultimo && previo.getSiguiente().getDato().getClave().compareTo(k) < 0) {
                    previo = previo.getSiguiente();
                }
                nuevo.setSiguiente(previo.getSiguiente());
                previo.setSiguiente(nuevo);
                if (previo == ultimo) ultimo = nuevo;           // nuevo ultimo (sigue apuntando al primero)
            }
        }
        tamano++;
    }

    // ------------------------------------------------------------ buscar
    public T buscar(String clave) {
        Nodo<T> n = buscarNodo(clave);
        return n == null ? null : n.getDato();
    }

    private Nodo<T> buscarNodo(String clave) {
        if (ultimo == null) return null;
        Nodo<T> actual = ultimo.getSiguiente();
        for (int i = 0; i < tamano; i++) {          // maximo una vuelta
            int c = actual.getDato().getClave().compareTo(clave);
            if (c == 0) return actual;
            if (c > 0) return null;                 // esta ordenada: ya nos pasamos
            actual = actual.getSiguiente();
        }
        return null;
    }

    // ------------------------------------------------------------ eliminar
    /** Elimina por clave reajustando los punteros circulares. Devuelve el dato o null si no existe. */
    public T eliminar(String clave) {
        exigirNoVacia();
        Nodo<T> previo = ultimo;
        Nodo<T> actual = ultimo.getSiguiente();
        for (int i = 0; i < tamano; i++) {
            if (actual.getDato().getClave().equals(clave)) {
                if (tamano == 1) {
                    ultimo = null;
                    cursor = null;
                } else {
                    previo.setSiguiente(actual.getSiguiente());
                    if (actual == ultimo) ultimo = previo;
                    if (cursor == actual) cursor = actual.getSiguiente();
                }
                tamano--;
                return actual.getDato();
            }
            previo = actual;
            actual = actual.getSiguiente();
        }
        return null;
    }

    // ------------------------------------------------------------ recorrido y navegacion
    /** Recorre UNA vuelta completa empezando por el primero. */
    public void recorrer(Visitante<T> visitante) {
        if (ultimo == null) return;
        Nodo<T> actual = ultimo.getSiguiente();
        for (int i = 0; i < tamano; i++) {
            visitante.visitar(actual.getDato());
            actual = actual.getSiguiente();
        }
    }

    public T primero() {
        exigirNoVacia();
        return ultimo.getSiguiente().getDato();
    }

    public T ultimo() {
        exigirNoVacia();
        return ultimo.getDato();
    }

    public T actual() {
        exigirNoVacia();
        asegurarCursor();
        return cursor.getDato();
    }

    /** Avanza el cursor; despues del ultimo vuelve al primero (navegacion ciclica). */
    public T siguiente() {
        exigirNoVacia();
        asegurarCursor();
        cursor = cursor.getSiguiente();
        return cursor.getDato();
    }

    /** Retrocede el cursor; antes del primero salta al ultimo. */
    public T anterior() {
        exigirNoVacia();
        asegurarCursor();
        Nodo<T> p = cursor;
        for (int i = 0; i < tamano && p.getSiguiente() != cursor; i++) {
            p = p.getSiguiente();
        }
        cursor = p;
        return cursor.getDato();
    }

    public void irAlInicio() {
        exigirNoVacia();
        cursor = ultimo.getSiguiente();
    }

    /** Coloca el cursor sobre la clave indicada (si existe). */
    public boolean irA(String clave) {
        Nodo<T> n = buscarNodo(clave);
        if (n == null) return false;
        cursor = n;
        return true;
    }

    /** Posicion (0..tamano-1) del cursor, o -1 si la lista esta vacia. */
    public int indiceCursor() {
        if (ultimo == null) return -1;
        asegurarCursor();
        Nodo<T> actual = ultimo.getSiguiente();
        for (int i = 0; i < tamano; i++) {
            if (actual == cursor) return i;
            actual = actual.getSiguiente();
        }
        return -1;
    }

    private void asegurarCursor() {
        if (cursor == null && ultimo != null) cursor = ultimo.getSiguiente();
    }

    // ------------------------------------------------------------ utilidades
    public void exigirNoVacia() {
        if (ultimo == null) {
            throw new EstructuraVaciaException("Operacion no permitida: " + nombre + " esta vacia.");
        }
    }

    public boolean estaVacia() { return ultimo == null; }
    public int tamano() { return tamano; }

    public void vaciar() {
        ultimo = null;
        cursor = null;
        tamano = 0;
    }

    /** Devuelve una NUEVA lista circular ordenada con los elementos que cumplen el criterio. */
    public ListaCircularOrdenada<T> filtrar(Criterio<T> criterio) {
        final ListaCircularOrdenada<T> r = new ListaCircularOrdenada<T>(nombre + " (filtrada)");
        recorrer(x -> { if (criterio.cumple(x)) r.insertar(x); });
        return r;
    }

    public int contar(Criterio<T> criterio) {
        final int[] n = {0};
        recorrer(x -> { if (criterio.cumple(x)) n[0]++; });
        return n[0];
    }

    public String[] aTextos(Etiquetador<T> etiquetador) {
        final String[] r = new String[tamano];
        final int[] i = {0};
        recorrer(x -> r[i[0]++] = etiquetador.texto(x));
        return r;
    }

    /** Verifica que los enlaces sean circulares y que el orden por clave sea estricto (usado al cargar archivos). */
    public boolean enlacesValidos() {
        if (ultimo == null) return tamano == 0;
        Nodo<T> actual = ultimo.getSiguiente();
        String previa = null;
        for (int i = 0; i < tamano; i++) {
            if (actual == null) return false;
            String k = actual.getDato().getClave();
            if (previa != null && previa.compareTo(k) >= 0) return false;
            previa = k;
            actual = actual.getSiguiente();
        }
        return actual == ultimo.getSiguiente();     // tras una vuelta debemos estar en el primero
    }
}
