package taxi.estructuras;

/** Convierte un elemento en el texto que se dibuja dentro de su nodo en la GUI. */
public interface Etiquetador<T> {
    String texto(T dato);
}
