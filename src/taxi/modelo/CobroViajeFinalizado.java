package taxi.modelo;

import java.time.LocalDateTime;

/** Subclase: cobro de un viaje finalizado. Descuenta del monedero y libera la unidad si estaba en viaje. */
public class CobroViajeFinalizado extends MovimientoServicioTaxi {
    private EstadoServicio estadoPrevio;     // para poder revertir el cambio de estado

    public CobroViajeFinalizado(int id, LocalDateTime fechaHora, double monto, String folioOrigen,
                                EstadoServicio estadoPrevio) {
        super(id, fechaHora, monto, folioOrigen);
        this.estadoPrevio = estadoPrevio;
    }

    @Override public String getTipo() { return "Cobro de viaje finalizado"; }
    @Override public String getEtiquetaCorta() { return "COBRO"; }

    @Override
    public void validarAplicacion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        if (origen.getEstado() == EstadoServicio.INACTIVO || origen.getEstado() == EstadoServicio.MANTENIMIENTO) {
            throw new ReglaNegocioException("No se puede cobrar a una unidad en estado " + origen.getEstado() + ".");
        }
        if (origen.getSaldoMonedero() < getMonto()) {
            throw new ReglaNegocioException("Saldo insuficiente: la unidad tiene $"
                    + String.format("%.2f", origen.getSaldoMonedero()) + " y el cobro es de $"
                    + String.format("%.2f", getMonto()) + ".");
        }
    }

    @Override
    public void aplicar(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        estadoPrevio = origen.getEstado();
        origen.setSaldoMonedero(origen.getSaldoMonedero() - getMonto());
        if (origen.getEstado() == EstadoServicio.EN_VIAJE) origen.setEstado(EstadoServicio.DISPONIBLE);
    }

    @Override
    public void revertir(UnidadServicioTaxi origen, UnidadServicioTaxi destino) {
        origen.setSaldoMonedero(origen.getSaldoMonedero() + getMonto());
        if (estadoPrevio != null) origen.setEstado(estadoPrevio);
    }

    @Override
    public String aLinea() { return "COBRO|" + lineaComun() + "|" + (estadoPrevio == null ? "" : estadoPrevio.name()); }
}
