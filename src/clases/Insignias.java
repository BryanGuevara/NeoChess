package clases;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

public final class Insignias {

    private Insignias() {
    }

    public static void pintar(Graphics2D g, String[] textos, boolean negra, int x, int y, int lado) {
        if (textos == null || textos.length == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int d = Math.max(7, Math.min(Math.round(lado * 0.27f), (lado - 2) / textos.length));
        int cx = x + (lado - d * textos.length) / 2;
        int cy = y + lado - d - 1;
        g2.setStroke(new BasicStroke(Math.max(1f, d * 0.08f)));
        for (String texto : textos) {
            g2.setColor(negra ? new Color(35, 35, 35) : Color.WHITE);
            g2.fillOval(cx, cy, d, d);
            g2.setColor(negra ? Color.WHITE : new Color(35, 35, 35));
            g2.drawOval(cx, cy, d - 1, d - 1);
            float tam = d * (texto.length() > 1 ? 0.52f : 0.68f);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 1).deriveFont(tam));
            FontMetrics fm = g2.getFontMetrics();
            if (texto.codePointAt(0) > 127) {
                TextLayout trazo = new TextLayout(texto, g2.getFont(), g2.getFontRenderContext());
                Rectangle2D caja = trazo.getBounds();
                trazo.draw(g2, (float) (cx + (d - caja.getWidth()) / 2 - caja.getX()),
                        (float) (cy + (d - caja.getHeight()) / 2 - caja.getY()));
            } else {
                g2.drawString(texto, cx + (d - fm.stringWidth(texto)) / 2f, cy + (d + fm.getAscent() - fm.getDescent()) / 2f);
            }
            cx += d;
        }
        g2.dispose();
    }

    public static BufferedImage propia(BufferedImage img, int pieza) {
        if (TableroLogica.insigniaPropia(pieza) == null) {
            return img;
        }
        return sobre(img, TableroLogica.insignias(pieza), pieza < 0);
    }

    public static BufferedImage sobre(BufferedImage img, String[] textos, boolean negra) {
        if (img == null || textos == null) {
            return img;
        }
        int lado = Math.max(img.getWidth(), img.getHeight());
        BufferedImage copia = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copia.createGraphics();
        g.drawImage(img, (lado - img.getWidth()) / 2, (lado - img.getHeight()) / 2, null);
        pintar(g, textos, negra, 0, 0, lado);
        g.dispose();
        return copia;
    }
}
