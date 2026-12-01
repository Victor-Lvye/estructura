package taxi.modelo;

/** Subclase de Persona: conductor / operador de taxi. Clave primaria = RFC. */
public class ConductorTaxi extends Persona {
    private final String rfc;
    private String numeroLicencia;
    private String baseAsignada;
    private double salario;

    public ConductorTaxi(String rfc, String nombre, String apellidos, String telefono, String correo,
                         String numeroLicencia, String baseAsignada, double salario) {
        super(nombre, apellidos, telefono, correo);
        this.rfc = rfc;
        this.numeroLicencia = numeroLicencia;
        this.baseAsignada = baseAsignada;
        this.salario = salario;
    }

    public String getRfc() { return rfc; }
    public String getNumeroLicencia() { return numeroLicencia; }
    public void setNumeroLicencia(String numeroLicencia) { this.numeroLicencia = numeroLicencia; }
    public String getBaseAsignada() { return baseAsignada; }
    public void setBaseAsignada(String baseAsignada) { this.baseAsignada = baseAsignada; }
    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }

    @Override
    public String getClave() { return rfc; }

    @Override
    public String aLinea() {
        return String.join("|", rfc, getNombre(), getApellidos(), getTelefono(), getCorreo(),
                numeroLicencia, baseAsignada, Double.toString(salario));
    }

    @Override
    public String toString() {
        return "Conductor " + super.toString() + " | Licencia " + numeroLicencia
                + " | Base " + baseAsignada + " | Salario $" + String.format("%.2f", salario);
    }
}
