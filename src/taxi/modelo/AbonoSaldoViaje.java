package taxi.modelo;

import java.time.LocalDateTime;

/** Subclase: abono / recarga de saldo al monedero de la unidad. */
public class AbonoSaldoViaje extends MovimientoServicioTaxi {

    public AbonoSaldoViaje(int id, LocalDateTime fechaHora, double monto, String folioOrigen) {
        super(id, fechaHora, monto, folioOrigen);
    }

    @Override public String getTipo() { return "Abono de saldo"; }
    @Override public String getEtiquetaCorta() { return "ABONO"; }

    @Override
    public void validarAplicacion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        if (origen.getEstado() == EstadoServicio.INACTIVO) {
            throw new ReglaNegocioException("No se puede abonar a una unidad inactiva.");
        }
    }

    @Override
    public void aplicar(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        origen.setSaldoMonedero(origen.getSaldoMonedero() + getMonto());
    }

    @Override
    public void validarReversion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        if (origen.getSaldoMonedero() < getMonto()) {
            throw new ReglaNegocioException("No se puede revertir el abono: el saldo actual de la unidad ($"
                    + String.format("%.2f", origen.getSaldoMonedero()) + ") es menor al monto abonado.");
        }
    }

    @Override
    public void revertir(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        origen.setSaldoMonedero(origen.getSaldoMonedero() - getMonto());
    }

    @Override
    public String aLinea() { return "ABONO|" + lineaComun(); }
}
