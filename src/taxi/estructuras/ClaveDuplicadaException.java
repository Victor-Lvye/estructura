package taxi.estructuras;

/** Se lanza al intentar insertar una clave primaria que ya existe. */
public class ClaveDuplicadaException extends RuntimeException {
    public ClaveDuplicadaException(String mensaje) {
        super(mensaje);
    }
}
