package taxi.estructuras;

/** Interfaz funcional propia para recorrer una estructura (reemplaza a java.util.function). */
public interface Visitante<T> {
    void visitar(T dato);
}
