package ventana;

import clases.Imagenes;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Utilidades de dibujo compartidas por el Lobby. */
final class Ui {

    private Ui() {
    }

    static Color alfa(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    static int css(int px) {
        int dpi = java.awt.Toolkit.getDefaultToolkit().getScreenResolution();
        return Math.max(1, Math.round(px * 72f / Math.max(1, dpi)));
    }

    static Font fuente(int estilo, float tamano) {
        return new Font(Font.SANS_SERIF, estilo, Math.round(tamano));
    }

    static BufferedImage cargar(String ruta) {
        try {
            return Imagenes.cargar(ruta);
        } catch (Exception e) {
            return null;
        }
    }

    /** Quita los márgenes transparentes para que todos los iconos se vean del mismo tamaño. */
    static BufferedImage recortar(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((src.getRGB(x, y) >>> 24) > 24) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return src;
        }
        return src.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    static BufferedImage escalar(BufferedImage origen, int ancho) {
        int alto = Math.max(1, Math.round(origen.getHeight() * (float) ancho / origen.getWidth()));
        BufferedImage actual = origen;
        int w = origen.getWidth();
        int h = origen.getHeight();
        while (w / 2 >= ancho) {
            w /= 2;
            h /= 2;
            actual = paso(actual, w, h, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }
        return paso(actual, ancho, alto, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    private static BufferedImage paso(BufferedImage origen, int w, int h, Object interpolacion) {
        BufferedImage destino = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = destino.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolacion);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(origen, 0, 0, w, h, null);
        g.dispose();
        return destino;
    }
}
