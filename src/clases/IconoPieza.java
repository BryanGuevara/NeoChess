package clases;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

public final class IconoPieza implements Icon {

    private final BufferedImage origen;
    private final int margen;
    private BufferedImage escalada;
    private int ladoEscalada;

    public IconoPieza(BufferedImage origen) {
        this(origen, 0);
    }

    public IconoPieza(BufferedImage origen, int margen) {
        this.origen = origen;
        this.margen = margen;
    }

    @Override
    public int getIconWidth() {
        return origen.getWidth();
    }

    @Override
    public int getIconHeight() {
        return origen.getHeight();
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        int lado = Math.min(c.getWidth(), c.getHeight()) - margen;
        if (lado <= 0) {
            return;
        }
        BufferedImage imagen = escaladaA(lado);
        int px = (c.getWidth() - lado) / 2;
        int py = (c.getHeight() - lado) / 2;
        g.drawImage(imagen, px, py, null);
    }

    private synchronized BufferedImage escaladaA(int lado) {
        if (escalada == null || ladoEscalada != lado) {
            escalada = escalar(origen, lado);
            ladoEscalada = lado;
        }
        return escalada;
    }

    private static BufferedImage escalar(BufferedImage fuente, int lado) {
        BufferedImage actual = fuente;
        int ancho = actual.getWidth();
        int alto = actual.getHeight();
        while (ancho > lado * 2 || alto > lado * 2) {
            ancho = Math.max(lado, ancho / 2);
            alto = Math.max(lado, alto / 2);
            actual = paso(actual, ancho, alto);
        }
        return paso(actual, lado, lado);
    }

    private static BufferedImage paso(BufferedImage fuente, int ancho, int alto) {
        BufferedImage destino = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = destino.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(fuente, 0, 0, ancho, alto, null);
        g.dispose();
        return destino;
    }
}
