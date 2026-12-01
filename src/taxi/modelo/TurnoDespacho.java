package taxi.modelo;

import java.time.LocalDateTime;
import taxi.estructuras.ConClave;
import taxi.estructuras.Prioritario;

/** Turno de un pasajero en la fila de despacho de la central. La prioridad sale de su tipo de pasajero. */
public class TurnoDespacho implements Prioritario, ConClave {
    private final String curp;
    private final String nombre;
    private final int prioridad;
    private final LocalDateTime horaSolicitud;

    public TurnoDespacho(String curp, String nombre, int prioridad, LocalDateTime horaSolicitud) {
        this.curp = curp;
        this.nombre = nombre;
        this.prioridad = prioridad;
        this.horaSolicitud = horaSolicitud;
    }

    public String getCurp() { return curp; }
    public String getNombre() { return nombre; }
    @Override public int getPrioridad() { return prioridad; }
    public LocalDateTime getHoraSolicitud() { return horaSolicitud; }
    @Override public String getClave() { return curp; }

    public String aLinea() { return curp + "|" + horaSolicitud; }

    @Override
    public String toString() {
        return "Prioridad " + prioridad + " | " + curp + " | " + nombre + " | solicitó " + horaSolicitud.toLocalTime().withNano(0);
    }
}
