package taxi.modelo;

/** Subclase de UnidadServicioTaxi: taxi estandar. */
public class TaxiEstandar extends UnidadServicioTaxi {
    private double tarifaBanderazo;
    private int capacidadPasajeros;

    public TaxiEstandar(String folio, String placas, String modelo, String zona, double saldo,
                        EstadoServicio estado, String curp, String rfc,
                        double tarifaBanderazo, int capacidadPasajeros) {
        super(folio, placas, modelo, zona, saldo, estado, curp, rfc);
        this.tarifaBanderazo = tarifaBanderazo;
        this.capacidadPasajeros = capacidadPasajeros;
    }

    public double getTarifaBanderazo() { return tarifaBanderazo; }
    public void setTarifaBanderazo(double t) { this.tarifaBanderazo = t; }
    public int getCapacidadPasajeros() { return capacidadPasajeros; }
    public void setCapacidadPasajeros(int c) { this.capacidadPasajeros = c; }

    @Override
    public String getModalidad() { return "Taxi Estándar"; }

    @Override
    public double getTarifaReferencia() { return tarifaBanderazo; }

    @Override
    public String detalleEspecifico() {
        return "Banderazo $" + String.format("%.2f", tarifaBanderazo) + ", capacidad " + capacidadPasajeros;
    }

    @Override
    public String aLinea() {
        return "ESTANDAR|" + lineaComun() + "|" + tarifaBanderazo + "|" + capacidadPasajeros;
    }
}
