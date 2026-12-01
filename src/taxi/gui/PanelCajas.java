package taxi.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JPanel;

/**
 * Dibuja una estructura lineal como cajas con flechas: lista circular (con la flecha de regreso
 * ultimo -> primero), cola (frente/final) o pila (tope/base). Cada caja admite hasta 3 lineas de texto.
 */
final class PanelCajas extends JPanel {
    enum Modo { LISTA_CIRCULAR, COLA, PILA }

    private static final int W = 158, H = 62, GAP = 46, M = 22;

    private final Modo modo;
    private final String mensajeVacio;
    private String[] textos = new String[0];
    private int resaltado = -1;

    PanelCajas(Modo modo, String mensajeVacio) {
        this.modo = modo;
        this.mensajeVacio = mensajeVacio;
        setBackground(Color.WHITE);
        setDatos(new String[0], -1);
    }

    void setDatos(String[] t, int resaltado) {
        this.textos = t;
        this.resaltado = resaltado;
        int n = Math.max(1, t.length);
        if (modo == Modo.PILA) {
            setPreferredSize(new Dimension(W + 2 * M + 90, 2 * M + 30 + n * (H + 10)));
        } else {
            setPreferredSize(new Dimension(2 * M + n * W + (n - 1) * GAP, modo == Modo.LISTA_CIRCULAR ? 150 : 120));
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        if (textos.length == 0) {
            g.setColor(Color.GRAY);
            g.setFont(new Font("SansSerif", Font.ITALIC, 13));
            g.drawString(mensajeVacio, M, M + 24);
            g.dispose();
            return;
        }
        if (modo == Modo.PILA) pintarPila(g); else pintarHorizontal(g);
        g.dispose();
    }

    private void pintarHorizontal(Graphics2D g) {
        int y = 38;
        int n = textos.length;
        for (int i = 0; i < n; i++) {
            int x = M + i * (W + GAP);
            caja(g, x, y, textos[i], i == resaltado, colorCaja(i));
            if (i < n - 1) flecha(g, x + W, y + H / 2, x + W + GAP - 2, y + H / 2, new Color(60, 60, 60));
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(UI.AZUL);
        if (modo == Modo.LISTA_CIRCULAR) {
            g.drawString(n == 1 ? "PRIMERO = ÚLTIMO" : "PRIMERO", M + 4, y - 8);
            if (n > 1) g.drawString("ÚLTIMO", M + (n - 1) * (W + GAP) + 4, y - 8);
            // flecha de regreso: ultimo.siguiente -> primero
            int xu = M + (n - 1) * (W + GAP) + W / 2;
            int xp = M + W / 2;
            int yb = y + H;
            g.setColor(new Color(70, 70, 70));
            g.setStroke(new BasicStroke(2f));
            Path2D.Float ruta = new Path2D.Float();
            ruta.moveTo(xu, yb);
            ruta.lineTo(xu, yb + 24);
            ruta.lineTo(xp, yb + 24);
            ruta.lineTo(xp, yb + 3);
            g.draw(ruta);
            punta(g, xp, yb + 2, xp, yb + 24);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            String txt = "↻ último.siguiente → primero (circular)";
            FontMetrics fm = g.getFontMetrics();
            int cx = (xu + xp) / 2;
            g.drawString(txt, Math.max(M, cx - fm.stringWidth(txt) / 2), yb + 40);
        } else {
            g.drawString("FRENTE ▶", M + 4, y - 8);
            if (n > 1) g.drawString("FINAL", M + (n - 1) * (W + GAP) + 4, y - 8);
            else g.drawString("(frente = final)", M + 80, y - 8);
        }
    }

    private void pintarPila(Graphics2D g) {
        int n = textos.length;
        int x = M + 60;
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(UI.AZUL);
        g.drawString("TOPE ▶", M - 6, M + 30 + H / 2 + 4);
        for (int i = 0; i < n; i++) {
            int y = M + 20 + i * (H + 10);
            caja(g, x, y, textos[i], i == resaltado, colorCaja(i));
        }
        g.setColor(UI.AZUL);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("BASE", x + W / 2 - 14, M + 20 + n * (H + 10) + 12);
    }

    private Color colorCaja(int i) {
        if (modo == Modo.PILA) return i == 0 ? new Color(238, 238, 238) : Color.WHITE;
        if (modo == Modo.COLA) return i == 0 ? new Color(238, 238, 238) : Color.WHITE;
        return Color.WHITE;
    }

    private void caja(Graphics2D g, int x, int y, String texto, boolean resaltar, Color relleno) {
        g.setColor(resaltar ? new Color(220, 220, 220) : relleno);
        g.fillRoundRect(x, y, W, H, 14, 14);
        g.setColor(resaltar ? Color.BLACK : UI.AZUL);
        g.setStroke(new BasicStroke(resaltar ? 3f : 1.6f));
        g.drawRoundRect(x, y, W, H, 14, 14);
        g.setStroke(new BasicStroke(1f));
        String[] lineas = texto.split("\n");
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        FontMetrics fm = g.getFontMetrics();
        int alto = lineas.length * fm.getHeight();
        int ty = y + (H - alto) / 2 + fm.getAscent();
        for (int i = 0; i < lineas.length; i++) {
            g.setColor(i == 0 ? Color.BLACK : new Color(60, 60, 60));
            if (i == 0) g.setFont(new Font("SansSerif", Font.BOLD, 11)); else g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            fm = g.getFontMetrics();
            String s = recortar(lineas[i], fm, W - 10);
            g.drawString(s, x + (W - fm.stringWidth(s)) / 2, ty + i * fm.getHeight());
        }
    }

    private static String recortar(String s, FontMetrics fm, int ancho) {
        if (fm.stringWidth(s) <= ancho) return s;
        while (s.length() > 1 && fm.stringWidth(s + "…") > ancho) s = s.substring(0, s.length() - 1);
        return s + "…";
    }

    private void flecha(Graphics2D g, int x1, int y1, int x2, int y2, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(1.8f));
        g.drawLine(x1, y1, x2, y2);
        punta(g, x2, y2, x1, y1);
        g.setStroke(new BasicStroke(1f));
    }

    /** Punta de flecha en (x,y) viniendo desde (xo,yo). */
    static void punta(Graphics2D g, int x, int y, int xo, int yo) {
        double ang = Math.atan2(y - yo, x - xo);
        int l = 9;
        Path2D.Float p = new Path2D.Float();
        p.moveTo(x, y);
        p.lineTo(x - l * Math.cos(ang - 0.45), y - l * Math.sin(ang - 0.45));
        p.lineTo(x - l * Math.cos(ang + 0.45), y - l * Math.sin(ang + 0.45));
        p.closePath();
        g.fill(p);
    }
}
