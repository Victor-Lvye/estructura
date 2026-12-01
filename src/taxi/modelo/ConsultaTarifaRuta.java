package taxi.modelo;

import java.time.LocalDateTime;

/** Subclase: consulta de tarifa/ruta. No modifica saldos; el monto es la tarifa estimada consultada. */
public class ConsultaTarifaRuta extends MovimientoServicioTaxi {
    private final String ruta;

    public ConsultaTarifaRuta(int id, LocalDateTime fechaHora, double monto, String folioOrigen, String ruta) {
        super(id, fechaHora, monto, folioOrigen);
        this.ruta = ruta;
    }

    public String getRuta() { return ruta; }

    @Override public String getTipo() { return "Consulta de tarifa/ruta"; }
    @Override public String getEtiquetaCorta() { return "CONSULTA"; }

    @Override
    public void validarAplicacion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new ReglaNegocioException("Indique la ruta consultada (origen - destino).");
        }
    }

    @Override public void aplicar(UnidadServicioTaxi origen, UnidadServicioTaxi destino) { }
    @Override public void revertir(UnidadServicioTaxi origen, UnidadServicioTaxi destino) { }

    @Override
    public String aLinea() { return "CONSULTA|" + lineaComun() + "|" + ruta; }

    @Override
    public String toString() { return super.toString() + " | Ruta: " + ruta; }
}
