package taxi.estructuras;

/** Predicado propio para filtrar / buscar / eliminar por condicion. */
public interface Criterio<T> {
    boolean cumple(T dato);
}
