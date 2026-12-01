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
import taxi.estructuras.ArbolBST;
import taxi.estructuras.ConClave;
import taxi.estructuras.NodoArbol;

/** Lienzo vectorial que dibuja un arbol binario de busqueda: nodos, ramas y raiz. */
final class PanelArbol<T extends ConClave> extends JPanel {
    private static final int W = 104, H = 30, GAP = 18, DY = 68, M = 24;

    private ArbolBST<T> arbol;
    private String resaltado;

    PanelArbol() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(300, 160));
    }

    void setArbol(ArbolBST<T> arbol, String resaltado) {
        this.arbol = arbol;
        this.resaltado = resaltado;
        int n = arbol == null ? 0 : arbol.tamano();
        int h = arbol == null ? 0 : arbol.altura();
        setPreferredSize(new Dimension(Math.max(300, 2 * M + n * (W + GAP)), Math.max(160, 2 * M + h * DY + 10)));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (arbol == null || arbol.estaVacio()) {
            g.setColor(Color.GRAY);
            g.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g.drawString("Árbol vacío: el pasajero no tiene unidades de servicio.", M, M + 24);
        } else {
            dibujar(g, arbol.getRaiz(), 0, new int[]{0});
        }
        g.dispose();
    }

    /** Devuelve la coordenada X del centro del nodo. La X sale del orden inorden (no se encima nada). */
    private int dibujar(Graphics2D g, NodoArbol<T> n, int nivel, int[] contador) {
        int xi = -1, xd = -1;
        if (n.getIzquierdo() != null) xi = dibujar(g, n.getIzquierdo(), nivel + 1, contador);
        int x = M + W / 2 + contador[0]++ * (W + GAP);
        if (n.getDerecho() != null) xd = dibujar(g, n.getDerecho(), nivel + 1, contador);
        int y = M + H / 2 + nivel * DY;

        g.setStroke(new BasicStroke(1.8f));
        g.setColor(new Color(90, 90, 90));
        if (xi >= 0) g.drawLine(x, y + H / 2, xi, y + DY - H / 2);
        if (xd >= 0) g.drawLine(x, y + H / 2, xd, y + DY - H / 2);

        boolean raiz = nivel == 0;
        boolean marca = n.getDato().getClave().equals(resaltado);
        g.setColor(marca ? new Color(220, 220, 220) : raiz ? new Color(238, 238, 238) : Color.WHITE);
        g.fillRoundRect(x - W / 2, y - H / 2, W, H, 16, 16);
        g.setColor(marca ? Color.BLACK : UI.AZUL);
        g.drawRoundRect(x - W / 2, y - H / 2, W, H, 16, 16);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        String t = n.getDato().getClave();
        g.drawString(t, x - fm.stringWidth(t) / 2, y + fm.getAscent() / 2 - 1);
        if (raiz) {
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(new Color(80, 80, 80));
            g.drawString("raíz", x - W / 2, y - H / 2 - 3);
        }
        return x;
    }
}
