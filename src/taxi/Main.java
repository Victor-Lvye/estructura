package taxi;

import java.io.File;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import taxi.gui.VentanaPrincipal;
import taxi.logica.Sistema;

/** Punto de entrada. Imprime los nombres del equipo al inicio y al cerrar (requisito del video). */
public class Main {
    public static void main(String[] args) {
        Equipo.imprimir();                                   // primera instruccion: nombres del equipo
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println();
            Equipo.imprimir();                               // ultima instruccion: nombres del equipo
        }));
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // si Nimbus no esta disponible se usa el aspecto por defecto
        }
        final Sistema sis = new Sistema(new File("datos"));
        final String mensaje = sis.cargar();                 // lee los archivos si existen y valida los enlaces
        if (mensaje != null) System.out.println(mensaje);
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(sis, mensaje).setVisible(true));
    }
}
