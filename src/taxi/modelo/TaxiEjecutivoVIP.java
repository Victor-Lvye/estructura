package taxi.modelo;

/** Subclase de UnidadServicioTaxi: taxi ejecutivo VIP. */
public class TaxiEjecutivoVIP extends UnidadServicioTaxi {
    private boolean aireAcondicionado;
    private boolean wifiABordo;
    private double tarifaPreferencial;

    public TaxiEjecutivoVIP(String folio, String placas, String modelo, String zona, double saldo,
                            EstadoServicio estado, String curp, String rfc,
                            boolean aireAcondicionado, boolean wifiABordo, double tarifaPreferencial) {
        super(folio, placas, modelo, zona, saldo, estado, curp, rfc);
        this.aireAcondicionado = aireAcondicionado;
        this.wifiABordo = wifiABordo;
        this.tarifaPreferencial = tarifaPreferencial;
    }

    public boolean isAireAcondicionado() { return aireAcondicionado; }
    public void setAireAcondicionado(boolean v) { this.aireAcondicionado = v; }
    public boolean isWifiABordo() { return wifiABordo; }
    public void setWifiABordo(boolean v) { this.wifiABordo = v; }
    public double getTarifaPreferencial() { return tarifaPreferencial; }
    public void setTarifaPreferencial(double t) { this.tarifaPreferencial = t; }

    @Override
    public String getModalidad() { return "Taxi Ejecutivo VIP"; }

    @Override
    public double getTarifaReferencia() { return tarifaPreferencial; }

    @Override
    public String detalleEspecifico() {
        return "A/C " + (aireAcondicionado ? "sí" : "no") + ", WiFi " + (wifiABordo ? "sí" : "no")
                + ", tarifa pref. $" + String.format("%.2f", tarifaPreferencial);
    }

    @Override
    public String aLinea() {
        return "VIP|" + lineaComun() + "|" + aireAcondicionado + "|" + wifiABordo + "|" + tarifaPreferencial;
    }
}
