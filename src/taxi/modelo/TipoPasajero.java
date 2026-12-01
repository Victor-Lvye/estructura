package taxi.modelo;

/** Tipo de pasajero; define la prioridad en la fila de despacho (1 = mas alta). */
public enum TipoPasajero {
    ADULTO_MAYOR_MOVILIDAD("Adulto Mayor / Movilidad Reducida", 1),
    CORPORATIVO_VIP("Cliente Corporativo / Suscripción VIP", 2),
    GENERAL("Pasajero General", 3);

    private final String descripcion;
    private final int prioridad;

    TipoPasajero(String descripcion, int prioridad) {
        this.descripcion = descripcion;
        this.prioridad = prioridad;
    }

    public String getDescripcion() { return descripcion; }
    public int getPrioridad() { return prioridad; }

    @Override
    public String toString() { return descripcion; }
}
