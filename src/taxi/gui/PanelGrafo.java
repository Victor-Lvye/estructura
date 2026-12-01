package taxi.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import taxi.estructuras.ConClave;
import taxi.estructuras.Grafo;

/** Lienzo vectorial del grafo dirigido y ponderado: vertices en circulo y aristas con flecha y peso. */
final class PanelGrafo<T extends ConClave> extends JPanel {
    private static final int W = 100, H = 28;

    private Grafo<T> grafo;

    PanelGrafo() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(380, 300));
    }

    void setGrafo(Grafo<T> grafo) {
        this.grafo = grafo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (grafo == null || grafo.estaVacio()) {
            g.setColor(Color.GRAY);
            g.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g.drawString("Grafo vacío: registre transferencias / reasignaciones entre unidades.", 14, 30);
            g.dispose();
            return;
        }
        int n = grafo.getNumVertices();
        @SuppressWarnings("unchecked")
        Grafo.Vertice<T>[] v = (Grafo.Vertice<T>[]) new Grafo.Vertice[n];
        int[] px = new int[n];
        int[] py = new int[n];
        int i = 0;
        for (Grafo.Vertice<T> x = grafo.getPrimerVertice(); x != null; x = x.getSiguiente()) v[i++] = x;
        int cx = getWidth() / 2, cy = getHeight() / 2;
        int rx = Math.max(40, getWidth() / 2 - W / 2 - 14);
        int ry = Math.max(40, getHeight() / 2 - H / 2 - 22);
        for (i = 0; i < n; i++) {
            if (n == 1) { px[i] = cx; py[i] = cy; continue; }
            double a = -Math.PI / 2 + 2 * Math.PI * i / n;
            px[i] = cx + (int) Math.round(rx * Math.cos(a));
            py[i] = cy + (int) Math.round(ry * Math.sin(a));
        }
        // aristas primero
        for (i = 0; i < n; i++) {
            for (Grafo.Arista<T> a = v[i].getAristas(); a != null; a = a.getSiguiente()) {
                int j = indice(v, a.getDestino());
                if (j >= 0) arista(g, px[i], py[i], px[j], py[j], a.getPeso());
            }
        }
        // vertices encima
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        for (i = 0; i < n; i++) {
            g.setColor(Color.WHITE);
            g.fillRoundRect(px[i] - W / 2, py[i] - H / 2, W, H, 16, 16);
            g.setColor(UI.AZUL);
            g.setStroke(new BasicStroke(1.8f));
            g.drawRoundRect(px[i] - W / 2, py[i] - H / 2, W, H, 16, 16);
            g.setColor(Color.BLACK);
            String t = v[i].getDato().getClave();
            g.drawString(t, px[i] - fm.stringWidth(t) / 2, py[i] + fm.getAscent() / 2 - 1);
        }
        g.dispose();
    }

    private static int indice(Grafo.Vertice<?>[] v, Grafo.Vertice<?> x) {
        for (int i = 0; i < v.length; i++) if (v[i] == x) return i;
        return -1;
    }

    /** Dibuja origen -> destino desplazada hacia un lado para distinguir A->B de B->A. */
    private void arista(Graphics2D g, int x1, int y1, int x2, int y2, double peso) {
        double dx = x2 - x1, dy = y2 - y1;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 1) return;
        double ux = dx / len, uy = dy / len;
        double nx = -uy * 7, ny = ux * 7;                       // desplazamiento perpendicular
        double sx = Math.min(Math.abs(ux) < 1e-6 ? 1e9 : (W / 2.0 + 2) / Math.abs(ux),
                             Math.abs(uy) < 1e-6 ? 1e9 : (H / 2.0 + 2) / Math.abs(uy));
        int ax = (int) Math.round(x1 + ux * sx + nx), ay = (int) Math.round(y1 + uy * sx + ny);
        int bx = (int) Math.round(x2 - ux * sx + nx), by = (int) Math.round(y2 - uy * sx + ny);
        g.setColor(new Color(70, 70, 70));
        g.setStroke(new BasicStroke(1.8f));
        g.drawLine(ax, ay, bx, by);
        PanelCajas.punta(g, bx, by, ax, ay);
        String t = String.format("$%.2f", peso);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g.getFontMetrics();
        int mx = (ax + bx) / 2 + (int) Math.round(nx * 0.9), my = (ay + by) / 2 + (int) Math.round(ny * 0.9);
        g.setColor(new Color(255, 255, 255, 220));
        g.fillRect(mx - fm.stringWidth(t) / 2 - 2, my - fm.getAscent() + 1, fm.stringWidth(t) + 4, fm.getHeight() - 2);
        g.setColor(Color.BLACK);
        g.drawString(t, mx - fm.stringWidth(t) / 2, my);
    }
}
