package taxi;

/**
 * DATOS DEL EQUIPO. Edite estas constantes antes de grabar el video: los nombres se muestran
 * en la ventana y se imprimen en la consola como primera y ultima instruccion del programa.
 * (Ordenados alfabeticamente por primer apellido, como pide el reporte.)
 */
public final class Equipo {
    public static final String NUMERO_EQUIPO = "XX";
    public static final String MATERIA = "Estructuras de Datos (IH060)";
    public static final String[] INTEGRANTES = {
        "Geovani Gael Carmona Barbosa",
        "Manuel Ángel Espinoza López",
        "Victor Manuel Leyva Perez"
    };

    private Equipo() { }

    public static String resumen() {
        StringBuilder sb = new StringBuilder("Equipo " + NUMERO_EQUIPO + ": ");
        for (int i = 0; i < INTEGRANTES.length; i++) {
            if (i > 0) sb.append(" | ");
            sb.append(INTEGRANTES[i]);
        }
        return sb.toString();
    }

    public static void imprimir() {
        System.out.println("==================================================================");
        System.out.println(MATERIA + " - Proyecto Final: Servicio de Taxis");
        for (String n : INTEGRANTES) System.out.println("  " + n);
        System.out.println("==================================================================");
    }
}
