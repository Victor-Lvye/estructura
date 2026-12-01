package taxi.modelo;

/** Error de validacion o de regla de negocio con un mensaje comprensible para el usuario. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
