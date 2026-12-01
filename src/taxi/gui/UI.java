package taxi.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

/** Utilidades de interfaz compartidas por todos los paneles. */
final class UI {
    static final Color AZUL = new Color(70, 70, 70);
    static final Color AMARILLO = new Color(255, 196, 0);

    private UI() { }

    interface Accion { void ejecutar(); }

    /** Envuelve una accion: cualquier error de validacion/regla se muestra como aviso comprensible. */
    static ActionListener seguro(Component padre, Accion accion) {
        return e -> {
            try {
                accion.ejecutar();
            } catch (RuntimeException ex) {
                aviso(padre, ex.getMessage() != null ? ex.getMessage() : ex.toString());
            }
        };
    }

    static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Aviso / Validación", JOptionPane.WARNING_MESSAGE);
    }

    static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    static JButton boton(String texto, ActionListener accion) {
        JButton b = new JButton(texto);
        b.addActionListener(accion);
        b.setFocusPainted(false);
        return b;
    }

    static JTextField campo(int columnas) {
        JTextField t = new JTextField(columnas);
        t.setMinimumSize(new Dimension(60, t.getPreferredSize().height));
        return t;
    }

    static JTextArea areaSalida(int filas) {
        JTextArea a = new JTextArea(filas, 40);
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        a.setBackground(new Color(250, 250, 244));
        return a;
    }

    static JScrollPane scroll(Component c, String titulo) {
        JScrollPane sp = new JScrollPane(c);
        if (titulo != null) sp.setBorder(titulo(titulo));
        return sp;
    }

    static TitledBorder titulo(String texto) {
        TitledBorder b = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(AZUL, 1), texto);
        b.setTitleColor(AZUL);
        b.setTitleFont(b.getTitleFont().deriveFont(Font.PLAIN));
        return b;
    }

    /** Envuelve un componente para que conserve su alto natural (no se estire). */
    static javax.swing.JPanel arriba(JComponent c) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.BorderLayout());
        p.add(c, java.awt.BorderLayout.NORTH);
        return p;
    }

    static void conTitulo(JComponent c, String texto) {
        c.setBorder(BorderFactory.createCompoundBorder(titulo(texto), BorderFactory.createEmptyBorder(4, 6, 6, 6)));
    }

    /** Clave (primer "palabra") del item seleccionado de un combo con formato "CLAVE - descripcion". */
    static String clave(JComboBox<String> combo) {
        Object o = combo.getSelectedItem();
        if (o == null) return null;
        String s = o.toString();
        int i = s.indexOf(' ');
        return i < 0 ? s : s.substring(0, i);
    }

    /** Rellena el combo conservando (si sigue existiendo) la clave seleccionada. */
    static void llenarCombo(JComboBox<String> combo, String[] items) {
        String previa = clave(combo);
        combo.removeAllItems();
        int elegir = -1;
        for (int i = 0; i < items.length; i++) {
            combo.addItem(items[i]);
            if (previa != null && items[i].startsWith(previa + " ")) elegir = i;
        }
        if (elegir >= 0) combo.setSelectedIndex(elegir);
        else if (items.length > 0) combo.setSelectedIndex(0);
    }

    static void seleccionar(JComboBox<String> combo, String clave) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(clave + " ")) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
