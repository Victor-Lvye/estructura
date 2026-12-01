package taxi.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import taxi.Equipo;
import taxi.logica.DatosEjemplo;
import taxi.logica.Sistema;

/** Ventana unica con los 5 modulos. Despues de cada accion se refrescan y guardan todas las estructuras. */
public class VentanaPrincipal extends JFrame {
    private final Sistema sis;
    private final PanelBase[] paneles;
    private final JLabel lblEstado = new JLabel(" ");
    private final JLabel lblReloj = new JLabel();

    public VentanaPrincipal(Sistema sis, String mensajeCarga) {
        super("Servicio de Taxis — Sistema integral con estructuras dinámicas propias");
        this.sis = sis;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        paneles = new PanelBase[]{
            new PanelConductores(sis, this),
            new PanelPasajeros(sis, this),
            new PanelUnidades(sis, this),
            new PanelDespacho(sis, this),
            new PanelMovimientos(sis, this)
        };
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Conductores (Lista circular · RFC)", paneles[0]);
        tabs.addTab("2. Pasajeros (Lista circular · CURP)", paneles[1]);
        tabs.addTab("3. Unidades + Árbol BST", paneles[2]);
        tabs.addTab("4. Despacho (Fila de prioridad)", paneles[3]);
        tabs.addTab("5. Movimientos · Pila · Grafo", paneles[4]);
        tabs.addChangeListener(e -> ((PanelBase) tabs.getSelectedComponent()).refrescar());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(crearEncabezado(), BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
        lblEstado.setBorder(new EmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblEstado, BorderLayout.SOUTH);

        Timer reloj = new Timer(1000, e -> lblReloj.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss"))));
        reloj.setInitialDelay(0);
        reloj.start();

        setMinimumSize(new Dimension(1100, 680));
        setSize(1360, 820);
        setLocationRelativeTo(null);
        lblEstado.setText(mensajeCarga != null ? mensajeCarga
                : "Sin datos previos. Use \"Cargar datos de ejemplo\" o capture desde cero. Carpeta de datos: "
                + sis.getCarpetaDatos().getAbsolutePath());
        refrescarTodo();
    }

    private JPanel crearEncabezado() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(238, 238, 238));
        p.setBorder(new EmptyBorder(6, 12, 6, 12));
        JLabel titulo = new JLabel("Servicio de Taxis");
        titulo.setForeground(Color.BLACK);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        JLabel equipo = new JLabel(Equipo.MATERIA + "  |  " + Equipo.resumen());
        equipo.setForeground(new Color(60, 60, 60));
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(equipo, BorderLayout.SOUTH);
        p.add(textos, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        lblReloj.setForeground(Color.BLACK);
        lblReloj.setFont(lblReloj.getFont().deriveFont(Font.BOLD, 14f));
        derecha.add(lblReloj);
        JButton ejemplo = UI.boton("Ejemplo pequeño", UI.seguro(this, () -> {
            DatosEjemplo.cargar(sis);
            lblEstado.setText("Datos de ejemplo cargados (los registros que ya existían se omitieron).");
            refrescarTodo();
        }));
        JButton grande = UI.boton("Ejemplo grande (+10)", UI.seguro(this, () -> {
            DatosEjemplo.cargarGrande(sis);
            lblEstado.setText("Ejemplo grande cargado: más de 10 movimientos (la pila conserva solo los últimos 10).");
            refrescarTodo();
        }));
        JButton limpiar = UI.boton("Limpiar todo", UI.seguro(this, () -> {
            if (UI.confirmar(this, "¿Vaciar TODAS las estructuras y los archivos de datos?")) {
                sis.limpiarTodo();
                lblEstado.setText("Todas las estructuras fueron vaciadas.");
                refrescarTodo();
            }
        }));
        derecha.add(ejemplo);
        derecha.add(grande);
        derecha.add(limpiar);
        p.add(derecha, BorderLayout.EAST);
        return p;
    }

    /** Refresca TODAS las vistas (visores, arbol, grafo) y guarda los archivos. */
    public void refrescarTodo() {
        if (paneles == null) return;
        for (PanelBase p : paneles) p.refrescar();
        try {
            sis.guardar();
        } catch (IOException e) {
            lblEstado.setText("No se pudo guardar en archivos: " + e.getMessage());
        }
    }
}
