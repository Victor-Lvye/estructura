package taxi.logica;

import taxi.modelo.ReglaNegocioException;

/**
 * Validaciones de entrada (formato, vacios, rangos). Todas lanzan ReglaNegocioException con un
 * mensaje claro. No usa java.util.regex: se apoya en String.matches.
 */
public final class Validador {
    public static final double MONTO_MAXIMO = 1000000;

    private static final String RE_RFC =
            "[A-ZÑ&]{4}[0-9]{2}(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01])[A-Z0-9]{3}";
    private static final String RE_CURP =
            "[A-Z][AEIOUX][A-Z]{2}[0-9]{2}(0[1-9]|1[0-2])(0[1-9]|[12][0-9]|3[01])[HM]"
            + "(AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)"
            + "[B-DF-HJ-NP-TV-Z]{3}[0-9A-Z][0-9]";

    private Validador() { }

    /** Texto obligatorio, sin el separador de archivo '|'. */
    public static String requerido(String campo, String valor) {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) throw new ReglaNegocioException("El campo \"" + campo + "\" es obligatorio y no puede estar vacío.");
        if (v.indexOf('|') >= 0) throw new ReglaNegocioException("El campo \"" + campo + "\" no puede contener el carácter '|'.");
        return v;
    }

    /** Nombres: solo letras, espacios, punto, apostrofe y guion. */
    public static String nombre(String campo, String valor) {
        String v = requerido(campo, valor);
        if (!v.matches("[\\p{L} .'-]+")) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" solo admite letras y espacios (sin números ni símbolos).");
        }
        return v;
    }

    public static String rfc(String valor) {
        String v = requerido("RFC", valor).toUpperCase();
        if (!v.matches(RE_RFC)) {
            throw new ReglaNegocioException("RFC inválido. Formato de persona física: 4 letras + 6 dígitos de fecha (AAMMDD) + 3 de homoclave. Ej.: PEGJ850312AB1");
        }
        return v;
    }

    public static String curp(String valor) {
        String v = requerido("CURP", valor).toUpperCase();
        if (!v.matches(RE_CURP)) {
            throw new ReglaNegocioException("CURP inválida. Debe tener 18 caracteres con el formato oficial. Ej.: GOMA900515HJCRRL09");
        }
        return v;
    }

    public static String telefono(String valor) {
        String v = requerido("Teléfono", valor);
        if (!v.matches("[0-9]{10}")) throw new ReglaNegocioException("El teléfono debe tener exactamente 10 dígitos.");
        return v;
    }

    public static String correo(String valor) {
        String v = requerido("Correo", valor);
        if (!v.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            throw new ReglaNegocioException("Correo electrónico inválido (ejemplo: usuario@dominio.com).");
        }
        return v;
    }

    public static String placas(String valor) {
        String v = requerido("Placas", valor).toUpperCase();
        if (!v.matches("[A-Z0-9-]{5,8}")) {
            throw new ReglaNegocioException("Placas inválidas: use de 5 a 8 caracteres (letras, números o guion). Ej.: JAL-1234");
        }
        return v;
    }

    public static String folio(String valor) {
        String v = valor == null ? "" : valor.trim();
        if (!v.matches("[0-9]{10}")) throw new ReglaNegocioException("El folio debe tener exactamente 10 dígitos numéricos.");
        return v;
    }

    /** Numero decimal >= 0. */
    public static double noNegativo(String campo, String valor) {
        double d = decimal(campo, valor);
        if (d < 0) throw new ReglaNegocioException("El campo \"" + campo + "\" no puede ser negativo.");
        if (d > MONTO_MAXIMO) throw new ReglaNegocioException("El campo \"" + campo + "\" excede el máximo permitido ($" + (long) MONTO_MAXIMO + ").");
        return d;
    }

    /** Numero decimal > 0. */
    public static double positivo(String campo, String valor) {
        double d = noNegativo(campo, valor);
        if (d <= 0) throw new ReglaNegocioException("El campo \"" + campo + "\" debe ser mayor a cero.");
        return d;
    }

    public static int entero(String campo, String valor, int min, int max) {
        String v = requerido(campo, valor);
        int n;
        try {
            n = Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe ser un número entero.");
        }
        if (n < min || n > max) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe estar entre " + min + " y " + max + ".");
        }
        return n;
    }

    private static double decimal(String campo, String valor) {
        String v = requerido(campo, valor);
        double d;
        try {
            d = Double.parseDouble(v);
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe ser numérico (ej. 150.50).");
        }
        if (Double.isNaN(d) || Double.isInfinite(d)) throw new ReglaNegocioException("El campo \"" + campo + "\" no es un número válido.");
        return d;
    }
}
