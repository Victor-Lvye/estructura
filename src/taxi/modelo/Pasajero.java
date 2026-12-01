package taxi.modelo;

import java.time.LocalDate;

/** Subclase de Persona: pasajero / cliente. Clave primaria = CURP. */
public class Pasajero extends Persona {
    private final String curp;
    private TipoPasajero tipoPasajero;
    private String direccionFrecuente;
    private final LocalDate fechaRegistro;

    public Pasajero(String curp, String nombre, String apellidos, String telefono, String correo,
                    TipoPasajero tipoPasajero, String direccionFrecuente, LocalDate fechaRegistro) {
        super(nombre, apellidos, telefono, correo);
        this.curp = curp;
        this.tipoPasajero = tipoPasajero;
        this.direccionFrecuente = direccionFrecuente;
        this.fechaRegistro = fechaRegistro;
    }

    public String getCurp() { return curp; }
    public TipoPasajero getTipoPasajero() { return tipoPasajero; }
    public void setTipoPasajero(TipoPasajero tipoPasajero) { this.tipoPasajero = tipoPasajero; }
    public String getDireccionFrecuente() { return direccionFrecuente; }
    public void setDireccionFrecuente(String direccionFrecuente) { this.direccionFrecuente = direccionFrecuente; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }

    @Override
    public String getClave() { return curp; }

    @Override
    public String aLinea() {
        return String.join("|", curp, getNombre(), getApellidos(), getTelefono(), getCorreo(),
                tipoPasajero.name(), direccionFrecuente, fechaRegistro.toString());
    }

    @Override
    public String toString() {
        return "Pasajero " + super.toString() + " | " + tipoPasajero
                + " | Dirección " + direccionFrecuente + " | Registro " + fechaRegistro;
    }
}
