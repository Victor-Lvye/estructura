package taxi.gui;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import taxi.logica.Sistema;

/** Base de los 5 modulos: guarda el sistema y avisa a la ventana para refrescar todas las vistas. */
abstract class PanelBase extends JPanel {
    protected final Sistema sis;
    protected final VentanaPrincipal ventana;

    PanelBase(Sistema sis, VentanaPrincipal ventana) {
        super(new BorderLayout(8, 8));
        this.sis = sis;
        this.ventana = ventana;
        setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    /** Vuelve a leer las estructuras y redibuja. */
    abstract void refrescar();

    /** Se llama despues de cada accion que modifica datos: refresca TODOS los modulos y guarda. */
    protected void cambio() {
        ventana.refrescarTodo();
    }
}
