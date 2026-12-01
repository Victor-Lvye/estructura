package taxi.estructuras;

/**
 * Grafo dirigido y ponderado con listas de adyacencia hechas con nodos propios.
 * Los vertices se identifican por getClave(). Las aristas repetidas acumulan su peso.
 */
public class Grafo<T extends ConClave> {

    /** Arista dirigida (nodo de la lista de adyacencia de un vertice). */
    public static class Arista<T extends ConClave> {
        private final Vertice<T> destino;
        private double peso;
        private Arista<T> siguiente;

        Arista(Vertice<T> destino, double peso) {
            this.destino = destino;
            this.peso = peso;
        }

        public Vertice<T> getDestino() { return destino; }
        public double getPeso() { return peso; }
        public Arista<T> getSiguiente() { return siguiente; }
    }

    /** Vertice (nodo de la lista de vertices). */
    public static class Vertice<T extends ConClave> {
        private final T dato;
        private Vertice<T> siguiente;
        private Arista<T> aristas;
        private boolean visitado;

        Vertice(T dato) { this.dato = dato; }

        public T getDato() { return dato; }
        public Vertice<T> getSiguiente() { return siguiente; }
        public Arista<T> getAristas() { return aristas; }
    }

    private Vertice<T> primero;
    private int numVertices;
    private int numAristas;

    public void vaciar() {
        primero = null;
        numVertices = 0;
        numAristas = 0;
    }

    public Vertice<T> buscarVertice(String clave) {
        Vertice<T> v = primero;
        while (v != null) {
            if (v.dato.getClave().equals(clave)) return v;
            v = v.siguiente;
        }
        return null;
    }

    public Vertice<T> agregarVertice(T dato) {
        Vertice<T> existente = buscarVertice(dato.getClave());
        if (existente != null) return existente;
        Vertice<T> nuevo = new Vertice<T>(dato);
        if (primero == null) {
            primero = nuevo;
        } else {
            Vertice<T> ult = primero;
            while (ult.siguiente != null) ult = ult.siguiente;
            ult.siguiente = nuevo;
        }
        numVertices++;
        return nuevo;
    }

    /** Agrega la arista origen -> destino; si ya existe suma el peso. */
    public void agregarArista(String claveOrigen, String claveDestino, double peso) {
        Vertice<T> o = buscarVertice(claveOrigen);
        Vertice<T> d = buscarVertice(claveDestino);
        if (o == null || d == null) {
            throw new IllegalArgumentException("Ambos vertices deben existir antes de crear la arista.");
        }
        Arista<T> a = o.aristas;
        Arista<T> ultima = null;
        while (a != null) {
            if (a.destino == d) {
                a.peso += peso;
                return;
            }
            ultima = a;
            a = a.siguiente;
        }
        Arista<T> nueva = new Arista<T>(d, peso);
        if (ultima == null) o.aristas = nueva; else ultima.siguiente = nueva;
        numAristas++;
    }

    public Vertice<T> getPrimerVertice() { return primero; }
    public int getNumVertices() { return numVertices; }
    public int getNumAristas() { return numAristas; }
    public boolean estaVacio() { return primero == null; }

    private void limpiarMarcas() {
        Vertice<T> v = primero;
        while (v != null) {
            v.visitado = false;
            v = v.siguiente;
        }
    }

    /** Recorrido en anchura (BFS) usando una Cola propia. Devuelve las claves en orden de visita. */
    public String bfs(String claveInicio) {
        Vertice<T> inicio = buscarVertice(claveInicio);
        if (inicio == null) throw new IllegalArgumentException("El vertice " + claveInicio + " no existe en el grafo.");
        limpiarMarcas();
        Cola<Vertice<T>> cola = new Cola<Vertice<T>>("la cola del BFS");
        StringBuilder sb = new StringBuilder();
        inicio.visitado = true;
        cola.encolar(inicio);
        while (!cola.estaVacia()) {
            Vertice<T> v = cola.desencolar();
            if (sb.length() > 0) sb.append(" -> ");
            sb.append(v.dato.getClave());
            for (Arista<T> a = v.aristas; a != null; a = a.siguiente) {
                if (!a.destino.visitado) {
                    a.destino.visitado = true;
                    cola.encolar(a.destino);
                }
            }
        }
        return sb.toString();
    }

    /** Recorrido en profundidad (DFS) iterativo usando una Pila propia. */
    public String dfs(String claveInicio) {
        Vertice<T> inicio = buscarVertice(claveInicio);
        if (inicio == null) throw new IllegalArgumentException("El vertice " + claveInicio + " no existe en el grafo.");
        limpiarMarcas();
        Pila<Vertice<T>> pila = new Pila<Vertice<T>>("la pila del DFS");
        StringBuilder sb = new StringBuilder();
        pila.push(inicio);
        while (!pila.estaVacia()) {
            Vertice<T> v = pila.pop();
            if (v.visitado) continue;
            v.visitado = true;
            if (sb.length() > 0) sb.append(" -> ");
            sb.append(v.dato.getClave());
            // se apilan en orden inverso para que el primer vecino quede en el tope
            Pila<Vertice<T>> temporal = new Pila<Vertice<T>>("pila temporal");
            for (Arista<T> a = v.aristas; a != null; a = a.siguiente) {
                if (!a.destino.visitado) temporal.push(a.destino);
            }
            while (!temporal.estaVacia()) pila.push(temporal.pop());
        }
        return sb.toString();
    }
}
