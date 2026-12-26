package clases;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.Point2D;
import javax.swing.Icon;
import javax.swing.JButton;

public class Casilla extends JButton {

    public enum Marca {
        NINGUNA, PUNTO, ANILLO
    }

    public int fila;
    public int col;
    public boolean inversa;
    public boolean seleccionada = false;
    public Marca marca = Marca.NINGUNA;
    public Color colorMarca = new Color(0, 0, 0, 90);
    public boolean enJaque = false;
    public String etiquetaFila;
    public String etiquetaColumna;
    public Color colorEtiqueta = Color.GRAY;

    public BufferedImage textura;

    public String[] insignias;
    public boolean insigniaNegra;

    public Color resalte;

    public int[] marco;
    public java.util.List<Color> coronaciones;

    public int tipoTablero = 1;
    public int filasTablero;
    public int columnasTablero;
    public Color colorLinea = Color.BLACK;

    public boolean rio;
    public boolean rioArriba;
    public boolean rioAbajo;

    public int[][] centrosPalacio;

    public boolean vacia;
    public boolean contornoVacia;
    public boolean vaciaArriba;
    public boolean vaciaAbajo;
    public boolean vaciaIzquierda;
    public boolean vaciaDerecha;

    public Casilla(int fila, int col) {
        this.fila = fila;
        this.col = col;
        setOpaque(true);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setRolloverEnabled(false);
    }

    private static Color conAlfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa);
    }

    private void pintarMarco(Graphics2D g2, int w, int h, int lado) {
        if (marco == null) {
            return;
        }
        int t = Math.max(3, Math.round(lado * 0.08f));
        pintarCapa(g2, w, h, t + 2, true);
        pintarCapa(g2, w, h, t, false);
    }

    private void pintarCoronaciones(Graphics2D g2, int lado) {
        if (coronaciones == null) {
            return;
        }
        int d = Math.max(5, Math.round(lado * 0.17f));
        for (int i = 0; i < coronaciones.size(); i++) {
            int x = 2 + (i % 5) * (d + 1);
            int y = 2 + (i / 5) * (d + 1);
            g2.setColor(coronaciones.get(i));
            g2.fillRect(x, y, d, d);
            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, d, d);
        }
    }

    private static Color colorMarco(int v, boolean halo) {
        switch (v) {
            case 1:
                return halo ? new Color(0, 0, 0, 140) : new Color(255, 255, 255);
            case 3:
                return halo ? new Color(0, 0, 0, 140) : new Color(205, 205, 205);
            case 4:
                return halo ? new Color(255, 255, 255, 110) : new Color(85, 85, 85);
            default:
                return halo ? new Color(255, 255, 255, 80) : new Color(0, 0, 0);
        }
    }

    private void pintarCapa(Graphics2D g2, int w, int h, int t, boolean halo) {
        boolean arriba = marco[0] != 0;
        boolean derecha = marco[1] != 0;
        boolean abajo = marco[2] != 0;
        boolean izquierda = marco[3] != 0;
        int l = izquierda ? t : 0;
        int r = derecha ? t : 0;
        int a = arriba ? t : 0;
        int b = abajo ? t : 0;
        if (arriba) {
            g2.setColor(colorMarco(marco[0], halo));
            g2.fillPolygon(new int[]{0, w, w - r, l}, new int[]{0, 0, t, t}, 4);
        }
        if (abajo) {
            g2.setColor(colorMarco(marco[2], halo));
            g2.fillPolygon(new int[]{0, w, w - r, l}, new int[]{h, h, h - t, h - t}, 4);
        }
        if (izquierda) {
            g2.setColor(colorMarco(marco[3], halo));
            g2.fillPolygon(new int[]{0, 0, t, t}, new int[]{0, h, h - b, a}, 4);
        }
        if (derecha) {
            g2.setColor(colorMarco(marco[1], halo));
            g2.fillPolygon(new int[]{w, w, w - t, w - t}, new int[]{0, h, h - b, a}, 4);
        }
        if (marco[4] != 0) {
            g2.setColor(colorMarco(marco[4], halo));
            g2.fillRect(0, 0, t, t);
        }
        if (marco[5] != 0) {
            g2.setColor(colorMarco(marco[5], halo));
            g2.fillRect(w - t, 0, t, t);
        }
        if (marco[6] != 0) {
            g2.setColor(colorMarco(marco[6], halo));
            g2.fillRect(w - t, h - t, t, t);
        }
        if (marco[7] != 0) {
            g2.setColor(colorMarco(marco[7], halo));
            g2.fillRect(0, h - t, t, t);
        }
    }

    private boolean esXiangqi() {
        return tipoTablero == 2 && filasTablero > 1 && columnasTablero > 1;
    }

    private void pintarXiangqi(Graphics2D g2, int w, int h, int lado) {
        float grosor = Math.max(1.5f, lado * 0.03f);
        float cx = w / 2f;
        float cy = h / 2f;
        int filas = filasTablero;
        int cols = columnasTablero;
        boolean borde = col == 0 || col == cols - 1;

        g2.setColor(colorLinea);
        g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));

        if (col > 0 && !vaciaIzquierda) {
            g2.draw(new java.awt.geom.Line2D.Float(0, cy, cx, cy));
        }
        if (col < cols - 1 && !vaciaDerecha) {
            g2.draw(new java.awt.geom.Line2D.Float(cx, cy, w, cy));
        }
        if (fila > 0 && !vaciaArriba && !(rio && rioArriba && !borde)) {
            g2.draw(new java.awt.geom.Line2D.Float(cx, 0, cx, cy));
        }
        if (fila < filas - 1 && !vaciaAbajo && !(rio && rioAbajo && !borde)) {
            g2.draw(new java.awt.geom.Line2D.Float(cx, cy, cx, h));
        }

        if (centrosPalacio != null) {
            for (int[] centro : centrosPalacio) {
                if (Math.abs(fila - centro[0]) > 2 || Math.abs(col - centro[1]) > 2) {
                    continue;
                }
                float ox = (centro[1] - col + 0.5f) * w;
                float oy = (centro[0] - fila + 0.5f) * h;
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        g2.draw(new java.awt.geom.Line2D.Float(ox, oy, ox + sx * w, oy + sy * h));
                    }
                }
            }
        }

        float grosorMarco = grosor * 1.8f;
        float ins = Math.max(2f, lado * 0.03f) + grosorMarco / 2f;
        float ext = grosorMarco / 2f;
        g2.setStroke(new BasicStroke(grosorMarco, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        float x0 = col == 0 ? ins - ext : 0;
        float x1 = col == cols - 1 ? w - ins + ext : w;
        float y0 = fila == 0 ? ins - ext : 0;
        float y1 = fila == filas - 1 ? h - ins + ext : h;
        if (fila == 0) {
            g2.draw(new java.awt.geom.Line2D.Float(x0, ins, x1, ins));
        }
        if (fila == filas - 1) {
            g2.draw(new java.awt.geom.Line2D.Float(x0, h - ins, x1, h - ins));
        }
        if (col == 0) {
            g2.draw(new java.awt.geom.Line2D.Float(ins, y0, ins, y1));
        }
        if (col == cols - 1) {
            g2.draw(new java.awt.geom.Line2D.Float(w - ins, y0, w - ins, y1));
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private void pintarVacia(Graphics2D g2, int w, int h, int lado) {
        if (contornoVacia) {
            g2.setColor(conAlfa(Temas.actual().texto(), 70));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
            g2.drawRect(3, 3, w - 7, h - 7);
        }
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, Math.round(lado * 0.17f))));
        g2.setColor(Temas.actual().texto());
        FontMetrics fm = g2.getFontMetrics();
        if (etiquetaFila != null) {
            g2.drawString(etiquetaFila, 3, fm.getAscent() + 1);
        }
        if (etiquetaColumna != null) {
            g2.drawString(etiquetaColumna, w - fm.stringWidth(etiquetaColumna) - 3, h - fm.getDescent() - 1);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        int lado = Math.min(w, h);
        if (vacia) {
            pintarVacia(g2, w, h, lado);
            g2.dispose();
            return;
        }
        if (resalte != null) {
            g2.setColor(resalte);
            g2.fillRect(0, 0, w, h);
        } else if (textura != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(textura, 0, 0, w, h, null);
        } else {
            g2.setColor(getBackground());
            g2.fillRect(0, 0, w, h);
        }

        if (esXiangqi()) {
            pintarXiangqi(g2, w, h, lado);
        }

        Point2D centro = new Point2D.Float(w / 2f, h / 2f);
        if (enJaque) {
            g2.setPaint(new RadialGradientPaint(centro, Math.max(w, h) * 0.62f,
                    new float[]{0f, 0.25f, 0.7f, 1f},
                    new Color[]{new Color(255, 0, 0, 235), new Color(231, 0, 0, 170), new Color(169, 0, 0, 0), new Color(158, 0, 0, 0)}));
            g2.fillRect(0, 0, w, h);
        }
        if (marca == Marca.ANILLO) {
            g2.setPaint(new RadialGradientPaint(centro, Math.max(w, h) * 0.72f,
                    new float[]{0f, 0.74f, 0.84f, 1f},
                    new Color[]{conAlfa(colorMarca, 0), conAlfa(colorMarca, 0), conAlfa(colorMarca, 150), conAlfa(colorMarca, 205)}));
            g2.fillRect(0, 0, w, h);
        } else if (marca == Marca.PUNTO) {
            int d = Math.round(lado * 0.30f);
            g2.setColor(colorMarca);
            g2.fillOval((w - d) / 2, (h - d) / 2, d, d);
        }

        Icon icono = getIcon();
        if (icono != null) {
            icono.paintIcon(this, g2, (w - icono.getIconWidth()) / 2, (h - icono.getIconHeight()) / 2);
        } else {
            String texto = getText();
            if (texto != null && !texto.isEmpty()) {
                g2.setFont(getFont());
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(texto, (w - fm.stringWidth(texto)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
        }

        if (icono != null) {
            Insignias.pintar(g2, insignias, insigniaNegra, (w - lado) / 2, (h - lado) / 2, lado);
        }

        pintarMarco(g2, w, h, lado);
        pintarCoronaciones(g2, lado);

        if (etiquetaFila != null || etiquetaColumna != null) {
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, Math.round(lado * 0.17f))));
            g2.setColor(colorEtiqueta);
            FontMetrics fm = g2.getFontMetrics();
            int mx = esXiangqi() ? Math.round(lado * 0.10f) + 3 : 3;
            if (etiquetaFila != null) {
                g2.drawString(etiquetaFila, mx, fm.getAscent() + 1 + (mx - 3));
            }
            if (etiquetaColumna != null) {
                g2.drawString(etiquetaColumna, w - fm.stringWidth(etiquetaColumna) - mx, h - fm.getDescent() - 1 - (mx - 3));
            }
        }
        g2.dispose();
    }
}
