package taxi.gui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Panel de formulario "etiqueta: campo" en dos columnas. */
final class Formulario extends JPanel {
    private int fila = 0;

    Formulario() {
        super(new GridBagLayout());
    }

    <C extends JComponent> C agregar(String etiqueta, C componente) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.insets = new Insets(2, 2, 2, 4);
        g.gridx = 0;
        g.anchor = GridBagConstraints.EAST;
        add(new JLabel(etiqueta), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        add(componente, g);
        fila++;
        return componente;
    }

    /** Componente que ocupa las dos columnas. */
    void agregarAncho(JComponent componente) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila;
        g.gridx = 0;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(2, 2, 2, 2);
        add(componente, g);
        fila++;
    }
}
