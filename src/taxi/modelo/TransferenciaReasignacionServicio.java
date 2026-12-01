package taxi.modelo;

import java.time.LocalDateTime;

/** Subclase: transferencia de saldo / reasignacion de servicio entre dos unidades (origen -> destino). */
public class TransferenciaReasignacionServicio extends MovimientoServicioTaxi {
    private final String folioUnidadDestino;

    public TransferenciaReasignacionServicio(int id, LocalDateTime fechaHora, double monto,
                                             String folioOrigen, String folioDestino) {
        super(id, fechaHora, monto, folioOrigen);
        this.folioUnidadDestino = folioDestino;
    }

    @Override public String getFolioUnidadDestino() { return folioUnidadDestino; }
    @Override public String getTipo() { return "Transferencia / reasignación"; }
    @Override public String getEtiquetaCorta() { return "TRANSFERENCIA"; }

    @Override
    public void validarAplicacion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        if (destino == null) {
            throw new ReglaNegocioException("El folio destino " + folioUnidadDestino + " no existe en la lista de unidades.");
        }
        if (origen.getFolioUnidad().equals(destino.getFolioUnidad())) {
            throw new ReglaNegocioException("El folio destino debe ser distinto al folio origen.");
        }
        if (origen.getEstado() == EstadoServicio.INACTIVO || destino.getEstado() == EstadoServicio.INACTIVO) {
            throw new ReglaNegocioException("No se puede transferir desde/hacia una unidad inactiva.");
        }
        if (origen.getSaldoMonedero() < getMonto()) {
            throw new ReglaNegocioException("Saldo insuficiente en la unidad origen ($"
                    + String.format("%.2f", origen.getSaldoMonedero()) + ").");
        }
    }

    @Override
    public void aplicar(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        origen.setSaldoMonedero(origen.getSaldoMonedero() - getMonto());
        destino.setSaldoMonedero(destino.getSaldoMonedero() + getMonto());
    }

    @Override
    public void validarReversion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        if (destino == null) {
            throw new ReglaNegocioException("No se puede revertir: la unidad destino ya no existe.");
        }
        if (destino.getSaldoMonedero() < getMonto()) {
            throw new ReglaNegocioException("No se puede revertir la transferencia: la unidad destino ya no tiene saldo suficiente ($"
                    + String.format("%.2f", destino.getSaldoMonedero()) + ").");
        }
    }

    @Override
    public void revertir(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        origen.setSaldoMonedero(origen.getSaldoMonedero() + getMonto());
        destino.setSaldoMonedero(destino.getSaldoMonedero() - getMonto());
    }

    @Override
    public String aLinea() { return "TRANSFERENCIA|" + lineaComun() + "|" + folioUnidadDestino; }
}
