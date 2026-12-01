package taxi.modelo;

import taxi.estructuras.ConClave;

/**
 * CLASE BASE de la jerarquia de personas (Nivel 1 de herencia).
 * La clave primaria la define cada subclase (RFC del conductor, CURP del pasajero).
 */
public abstract class Persona implements ConClave {
    private String nombre;
    private String apellidos;
    private String telefono;
    private String correo;

    protected Persona(String nombre, String apellidos, String telefono, String correo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombreCompleto() { return nombre + " " + apellidos; }

    /** Campos propios de la subclase, listos para guardar en archivo. */
    public abstract String aLinea();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return getClave().equals(((Persona) o).getClave());
    }

    @Override
    public int hashCode() { return getClave().hashCode(); }

    @Override
    public String toString() {
        return getClave() + " - " + getNombreCompleto() + " (" + telefono + ", " + correo + ")";
    }
}
