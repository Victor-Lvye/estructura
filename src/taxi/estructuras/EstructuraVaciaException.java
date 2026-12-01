package taxi.estructuras;

/** Se lanza al operar (pop, desencolar, buscar...) sobre una estructura vacia. */
public class EstructuraVaciaException extends RuntimeException {
    public EstructuraVaciaException(String mensaje) {
        super(mensaje);
    }
}
