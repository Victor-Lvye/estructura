package taxi.modelo;

/** Estado de una unidad / contrato de servicio. */
public enum EstadoServicio {
    DISPONIBLE("Disponible"),
    EN_VIAJE("En viaje"),
    MANTENIMIENTO("Mantenimiento"),
    INACTIVO("Inactivo");

    private final String descripcion;

    EstadoServicio(String descripcion) { this.descripcion = descripcion; }

    /** Un servicio "activo" es el que puede estar prestandose (disponible o en viaje). */
    public boolean esActivo() { return this == DISPONIBLE || this == EN_VIAJE; }

    @Override
    public String toString() { return descripcion; }
}
