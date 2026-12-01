package taxi.estructuras;

/**
 * Arbol binario de busqueda (BST) generico, ordenado por getClave().
 * No se auto-balancea: busqueda/insercion = O(h); O(log n) si esta balanceado y O(n) en el peor caso.
 */
public class ArbolBST<T extends ConClave> {
    private NodoArbol<T> raiz;
    private int tamano;

    public void insertar(T dato) {
        String k = dato.getClave();
        NodoArbol<T> nuevo = new NodoArbol<T>(dato);
        if (raiz == null) {
            raiz = nuevo;
            tamano++;
            return;
        }
        NodoArbol<T> actual = raiz;
        while (true) {
            int c = k.compareTo(actual.getDato().getClave());
            if (c == 0) throw new ClaveDuplicadaException("El arbol ya contiene la clave " + k + ".");
            if (c < 0) {
                if (actual.getIzquierdo() == null) { actual.setIzquierdo(nuevo); break; }
                actual = actual.getIzquierdo();
            } else {
                if (actual.getDerecho() == null) { actual.setDerecho(nuevo); break; }
                actual = actual.getDerecho();
            }
        }
        tamano++;
    }

    public T buscar(String clave) {
        NodoArbol<T> actual = raiz;
        while (actual != null) {
            int c = clave.compareTo(actual.getDato().getClave());
            if (c == 0) return actual.getDato();
            actual = c < 0 ? actual.getIzquierdo() : actual.getDerecho();
        }
        return null;
    }

    /** Elimina un nodo (0, 1 o 2 hijos; con 2 hijos usa el sucesor inorden). Devuelve true si existia. */
    public boolean eliminar(String clave) {
        int antes = tamano;
        raiz = eliminar(raiz, clave);
        return tamano < antes;
    }

    private NodoArbol<T> eliminar(NodoArbol<T> nodo, String clave) {
        if (nodo == null) return null;
        int c = clave.compareTo(nodo.getDato().getClave());
        if (c < 0) {
            nodo.setIzquierdo(eliminar(nodo.getIzquierdo(), clave));
        } else if (c > 0) {
            nodo.setDerecho(eliminar(nodo.getDerecho(), clave));
        } else {
            tamano--;
            if (nodo.getIzquierdo() == null) return nodo.getDerecho();
            if (nodo.getDerecho() == null) return nodo.getIzquierdo();
            NodoArbol<T> sucesor = nodo.getDerecho();
            while (sucesor.getIzquierdo() != null) sucesor = sucesor.getIzquierdo();
            nodo.setDato(sucesor.getDato());
            tamano++;                                   // se compensa porque la llamada de abajo resta otra vez
            nodo.setDerecho(eliminar(nodo.getDerecho(), sucesor.getDato().getClave()));
        }
        return nodo;
    }

    public int altura() { return altura(raiz); }

    private int altura(NodoArbol<T> n) {
        if (n == null) return 0;
        int a = altura(n.getIzquierdo());
        int b = altura(n.getDerecho());
        return 1 + (a > b ? a : b);
    }

    public int tamano() { return tamano; }
    public boolean estaVacio() { return raiz == null; }
    public NodoArbol<T> getRaiz() { return raiz; }

    // ------------------------------------------------------------ recorridos
    public void inorden(Visitante<T> v) { inorden(raiz, v); }
    public void preorden(Visitante<T> v) { preorden(raiz, v); }
    public void postorden(Visitante<T> v) { postorden(raiz, v); }

    private void inorden(NodoArbol<T> n, Visitante<T> v) {
        if (n == null) return;
        inorden(n.getIzquierdo(), v);
        v.visitar(n.getDato());
        inorden(n.getDerecho(), v);
    }

    private void preorden(NodoArbol<T> n, Visitante<T> v) {
        if (n == null) return;
        v.visitar(n.getDato());
        preorden(n.getIzquierdo(), v);
        preorden(n.getDerecho(), v);
    }

    private void postorden(NodoArbol<T> n, Visitante<T> v) {
        if (n == null) return;
        postorden(n.getIzquierdo(), v);
        postorden(n.getDerecho(), v);
        v.visitar(n.getDato());
    }
}
