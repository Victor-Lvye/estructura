import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import taxi.gui.VentanaPrincipal;
import taxi.logica.DatosEjemplo;
import taxi.logica.Sistema;

/** Genera las capturas del reporte (requiere pantalla). Uso: java -cp out Capturas carpetaSalida */
public class Capturas {
    static Robot robot;

    public static void main(String[] args) throws Exception {
        File salida = new File(args[0]);
        salida.mkdirs();
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        File datos = new File(System.getProperty("java.io.tmpdir"), "capturas_taxis_" + System.nanoTime());
        final Sistema sis = new Sistema(datos);
        DatosEjemplo.cargar(sis);
        final VentanaPrincipal[] v = new VentanaPrincipal[1];
        SwingUtilities.invokeAndWait(() -> {
            v[0] = new VentanaPrincipal(sis, null);
            v[0].setLocation(0, 0);
            v[0].setVisible(true);
            v[0].toFront();
        });
        robot = new Robot();
        Thread.sleep(1200);
        final JTabbedPane tabs = (JTabbedPane) buscar(v[0].getContentPane(), JTabbedPane.class, null);
        String[] nombres = {"01_conductores", "02_pasajeros", "03_unidades_arbol", "04_despacho", "05_movimientos_pila_grafo"};

        // recorrer circular en conductores para mostrar el resultado
        clic(v[0], "Recorrer ciclo completo");
        Thread.sleep(300);
        capturar(v[0], new File(salida, nombres[0] + ".png"));
        for (int i = 1; i < 5; i++) {
            final int idx = i;
            SwingUtilities.invokeAndWait(() -> tabs.setSelectedIndex(idx));
            Thread.sleep(600);
            if (i == 2) { clic(v[0], "Inorden"); Thread.sleep(300); }
            if (i == 3) { clic(v[0], "Consultar siguiente (peek)"); Thread.sleep(300); }
            if (i == 4) { clic(v[0], "BFS"); Thread.sleep(300); }
            capturar(v[0], new File(salida, nombres[i] + ".png"));
        }
        // validacion: campos vacios en conductores
        SwingUtilities.invokeAndWait(() -> tabs.setSelectedIndex(0));
        Thread.sleep(400);
        clicDialogo(v[0], "Insertar (ordenado)", new File(salida, "06_validacion_campos_vacios.png"));
        // duplicado: intentar insertar un RFC existente con datos validos
        // estructura vacia: vaciar y desertar
        sis.limpiarTodo();
        SwingUtilities.invokeAndWait(() -> { v[0].refrescarTodo(); tabs.setSelectedIndex(4); });
        Thread.sleep(500);
        clicDialogo(v[0], "Deserción (pop último)", new File(salida, "07_validacion_pila_vacia.png"));
        SwingUtilities.invokeAndWait(() -> tabs.setSelectedIndex(3));
        Thread.sleep(400);
        clicDialogo(v[0], "Asignar unidad / despachar frente", new File(salida, "08_validacion_fila_vacia.png"));
        System.out.println("Capturas generadas en " + salida.getAbsolutePath());
        System.exit(0);
    }

    /** Pinta la ventana en una imagen (sin depender de lo que haya encima en pantalla). */
    static void capturar(Window w, File f) throws Exception {
        capturarCon(w, null, f);
    }

    static void capturarCon(Window w, Window dialogo, File f) throws Exception {
        final BufferedImage img = new BufferedImage(w.getWidth(), w.getHeight(), BufferedImage.TYPE_INT_RGB);
        SwingUtilities.invokeAndWait(() -> {
            java.awt.Graphics2D g = img.createGraphics();
            w.paintAll(g);
            if (dialogo != null) {
                int dx = dialogo.getLocationOnScreen().x - w.getLocationOnScreen().x;
                int dy = dialogo.getLocationOnScreen().y - w.getLocationOnScreen().y;
                g.setColor(new java.awt.Color(0, 0, 0, 90));
                g.fillRect(0, 0, img.getWidth(), img.getHeight());
                g.translate(dx, dy);
                dialogo.paintAll(g);
            }
            g.dispose();
        });
        ImageIO.write(img, "png", f);
    }

    static Component buscar(Container c, Class<?> tipo, String texto) {
        for (Component k : c.getComponents()) {
            if (tipo.isInstance(k)) {
                if (texto == null || (k instanceof AbstractButton && texto.equals(((AbstractButton) k).getText()))) return k;
            }
            if (k instanceof Container) {
                Component r = buscar((Container) k, tipo, texto);
                if (r != null) return r;
            }
        }
        return null;
    }

    /** Busca un boton con ese texto SOLO en la pestana visible. */
    static AbstractButton boton(VentanaPrincipal v, String texto) {
        JTabbedPane tabs = (JTabbedPane) buscar(v.getContentPane(), JTabbedPane.class, null);
        Component sel = tabs.getSelectedComponent();
        return (AbstractButton) buscar((Container) sel, AbstractButton.class, texto);
    }

    static void clic(VentanaPrincipal v, String texto) throws Exception {
        final AbstractButton b = boton(v, texto);
        if (b == null) throw new IllegalStateException("No se encontro el boton " + texto);
        SwingUtilities.invokeAndWait(() -> b.doClick());
    }

    static void clicDialogo(VentanaPrincipal v, String texto, File destino) throws Exception {
        final AbstractButton b = boton(v, texto);
        if (b == null) throw new IllegalStateException("No se encontro el boton " + texto);
        SwingUtilities.invokeLater(() -> b.doClick());
        for (int i = 0; i < 30; i++) {
            Thread.sleep(150);
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isShowing()) {
                    Thread.sleep(300);
                    capturarConFondo(v, w, destino);
                    SwingUtilities.invokeAndWait(w::dispose);
                    Thread.sleep(300);
                    return;
                }
            }
        }
        throw new IllegalStateException("No aparecio el dialogo tras " + texto);
    }

    /** Captura la ventana principal con el dialogo encima (area de la ventana principal). */
    static void capturarConFondo(VentanaPrincipal v, Window dialogo, File f) throws Exception {
        capturarCon(v, dialogo, f);
    }
}
