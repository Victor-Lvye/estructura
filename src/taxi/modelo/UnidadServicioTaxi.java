package taxi.modelo;

import taxi.estructuras.ConClave;

/**
 * CLASE BASE de la jerarquia de unidades / contratos de servicio (Nivel 1).
 * Clave primaria = folio de 10 digitos. Liga un pasajero (CURP) con un conductor (RFC).
 */
public abstract class UnidadServicioTaxi implements ConClave {
    private final String folioUnidad;
    private String placas;
    private String modeloVehiculo;
    private String zonaBase;
    private double saldoMonedero;
    private EstadoServicio estado;
    private final String curpPasajero;
    private final String rfcConductor;
    private long ordenAlta;          // consecutivo de alta (define la forma del arbol BST del pasajero)

    protected UnidadServicioTaxi(String folioUnidad, String placas, String modeloVehiculo, String zonaBase,
                                 double saldoMonedero, EstadoServicio estado,
                                 String curpPasajero, String rfcConductor) {
        this.folioUnidad = folioUnidad;
        this.placas = placas;
        this.modeloVehiculo = modeloVehiculo;
        this.zonaBase = zonaBase;
        this.saldoMonedero = saldoMonedero;
        this.estado = estado;
        this.curpPasajero = curpPasajero;
        this.rfcConductor = rfcConductor;
    }

    public String getFolioUnidad() { return folioUnidad; }
    public String getPlacas() { return placas; }
    public void setPlacas(String placas) { this.placas = placas; }
    public String getModeloVehiculo() { return modeloVehiculo; }
    public void setModeloVehiculo(String modeloVehiculo) { this.modeloVehiculo = modeloVehiculo; }
    public String getZonaBase() { return zonaBase; }
    public void setZonaBase(String zonaBase) { this.zonaBase = zonaBase; }
    public double getSaldoMonedero() { return saldoMonedero; }
    public void setSaldoMonedero(double saldoMonedero) { this.saldoMonedero = saldoMonedero; }
    public EstadoServicio getEstado() { return estado; }
    public void setEstado(EstadoServicio estado) { this.estado = estado; }
    public String getCurpPasajero() { return curpPasajero; }
    public String getRfcConductor() { return rfcConductor; }
    public long getOrdenAlta() { return ordenAlta; }
    public void setOrdenAlta(long ordenAlta) { this.ordenAlta = ordenAlta; }

    @Override
    public String getClave() { return folioUnidad; }

    /** Nombre de la modalidad (polimorfismo). */
    public abstract String getModalidad();

    /** Tarifa de referencia de la modalidad (polimorfismo). */
    public abstract double getTarifaReferencia();

    /** Texto con los atributos especificos de la subclase. */
    public abstract String detalleEspecifico();

    /** Linea de archivo; cada subclase aporta su etiqueta y campos propios. */
    public abstract String aLinea();

    protected String lineaComun() {
        return String.join("|", folioUnidad, placas, modeloVehiculo, zonaBase,
                Double.toString(saldoMonedero), estado.name(), curpPasajero, rfcConductor,
                Long.toString(ordenAlta));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return folioUnidad.equals(((UnidadServicioTaxi) o).folioUnidad);
    }

    @Override
    public int hashCode() { return folioUnidad.hashCode(); }

    @Override
    public String toString() {
        return getModalidad() + " folio " + folioUnidad + " | Placas " + placas + " | " + modeloVehiculo
                + " | Zona " + zonaBase + " | Saldo $" + String.format("%.2f", saldoMonedero)
                + " | " + estado + " | Pasajero " + curpPasajero + " | Conductor " + rfcConductor
                + " | " + detalleEspecifico();
    }
}
