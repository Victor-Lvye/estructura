package taxi.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import taxi.estructuras.ConClave;

/**
 * CLASE BASE de los movimientos de servicio (Nivel 1). Clave = fecha-hora + id, de modo que la
 * lista circular ordenada por clave queda en orden cronologico.
 * Cada subclase define polimorficamente como se valida, aplica y revierte su efecto en las unidades.
 */
public abstract class MovimientoServicioTaxi implements ConClave {
    private static final DateTimeFormatter FORMATO_CLAVE = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    public static final DateTimeFormatter FORMATO_VISTA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final int idMovimiento;
    private final LocalDateTime fechaHora;
    private final double monto;
    private final String folioUnidadOrigen;

    protected MovimientoServicioTaxi(int idMovimiento, LocalDateTime fechaHora, double monto, String folioUnidadOrigen) {
        this.idMovimiento = idMovimiento;
        this.fechaHora = fechaHora;
        this.monto = monto;
        this.folioUnidadOrigen = folioUnidadOrigen;
    }

    public int getIdMovimiento() { return idMovimiento; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public double getMonto() { return monto; }
    public String getFolioUnidadOrigen() { return folioUnidadOrigen; }
    /** Solo las transferencias tienen destino; para el resto es null. */
    public String getFolioUnidadDestino() { return null; }

    @Override
    public String getClave() {
        return FORMATO_CLAVE.format(fechaHora) + String.format("%06d", idMovimiento);
    }

    public boolean involucra(String folio) {
        return folio.equals(folioUnidadOrigen) || folio.equals(getFolioUnidadDestino());
    }

    public abstract String getTipo();
    public abstract String getEtiquetaCorta();

    /** Lanza ReglaNegocioException si el movimiento no se puede aplicar a estas unidades. */
    public abstract void validarAplicacion(UnidadServicioTaxi origen, UnidadServicioTaxi destino);
    public abstract void aplicar(UnidadServicioTaxi origen, UnidadServicioTaxi destino);

    /** Lanza ReglaNegocioException si revertirlo dejaria saldos/estados invalidos. */
    public void validarReversion(UnidadServicioTaxi origen, UnidadServicioTaxi destino) { }
    public abstract void revertir(UnidadServicioTaxi origen, UnidadServicioTaxi destino);

    public abstract String aLinea();

    protected String lineaComun() {
        return idMovimiento + "|" + fechaHora + "|" + monto + "|" + folioUnidadOrigen;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return getClave().equals(((MovimientoServicioTaxi) o).getClave());
    }

    @Override
    public int hashCode() { return getClave().hashCode(); }

    @Override
    public String toString() {
        return "#" + idMovimiento + " " + getTipo() + " | " + FORMATO_VISTA.format(fechaHora)
                + " | $" + String.format("%.2f", monto) + " | Unidad " + folioUnidadOrigen
                + (getFolioUnidadDestino() != null ? " -> " + getFolioUnidadDestino() : "");
    }
}
