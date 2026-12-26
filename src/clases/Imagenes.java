package clases;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public final class Imagenes {

    static {
        ImageIO.scanForPlugins();
    }

    private static final java.util.Map<String, BufferedImage> CACHE_ZOMBI = new java.util.concurrent.ConcurrentHashMap<>();

    private Imagenes() {
    }

    public static BufferedImage cuadranteDragon(BufferedImage img, int cuadrante) {
        if (img == null || cuadrante < 0) {
            return img;
        }
        int mitadAncho = img.getWidth() / 2;
        int mitadAlto = img.getHeight() / 2;
        int x = (cuadrante & 1) * mitadAncho;
        int y = (cuadrante >> 1) * mitadAlto;
        BufferedImage recorte = new BufferedImage(mitadAncho, mitadAlto, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = recorte.createGraphics();
        g.drawImage(img, 0, 0, mitadAncho, mitadAlto, x, y, x + mitadAncho, y + mitadAlto, null);
        g.dispose();
        return recorte;
    }

    public static BufferedImage cargarPieza(String ruta, boolean zombi) throws IOException {
        if (!zombi) {
            return cargar(ruta);
        }
        BufferedImage guardada = CACHE_ZOMBI.get(ruta);
        if (guardada != null) {
            return guardada;
        }
        BufferedImage filtrada = zombificar(cargar(ruta));
        CACHE_ZOMBI.put(ruta, filtrada);
        return filtrada;
    }

    private static final java.util.Map<String, BufferedImage> CACHE_TONO = new java.util.concurrent.ConcurrentHashMap<>();

    public static BufferedImage cargarPieza(String ruta, boolean zombi, int tono) throws IOException {
        if (tono == 0) {
            return cargarPieza(ruta, zombi);
        }
        String clave = ruta + "|" + tono + "|" + zombi;
        BufferedImage guardada = CACHE_TONO.get(clave);
        if (guardada != null) {
            return guardada;
        }
        BufferedImage tonalizada = tonalizar(cargarPieza(ruta, zombi), tono);
        CACHE_TONO.put(clave, tonalizada);
        return tonalizada;
    }

    public static BufferedImage cargarPieza(String ruta, boolean zombi, int tono, double escala) throws IOException {
        BufferedImage base = cargarPieza(ruta, zombi, tono);
        if (escala >= 1.0) {
            return base;
        }
        String clave = ruta + "|" + tono + "|" + zombi + "|" + escala;
        BufferedImage guardada = CACHE_TONO.get(clave);
        if (guardada != null) {
            return guardada;
        }
        int w = base.getWidth();
        int h = base.getHeight();
        int nw = Math.max(1, Math.round((float) (w * escala)));
        int nh = Math.max(1, Math.round((float) (h * escala)));
        BufferedImage reducida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = reducida.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(base, (w - nw) / 2, (h - nh) / 2, nw, nh, null);
        g.dispose();
        CACHE_TONO.put(clave, reducida);
        return reducida;
    }

    public static BufferedImage tonalizar(BufferedImage origen, int tono) {
        int w = origen.getWidth();
        int h = origen.getHeight();
        BufferedImage destino = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = origen.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    continue;
                }
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                if (tono < 0) {
                    r = r * 62 / 100;
                    g = g * 62 / 100;
                    b = b * 62 / 100;
                } else {
                    r = r + (255 - r) * 45 / 100;
                    g = g + (255 - g) * 45 / 100;
                    b = b + (255 - b) * 45 / 100;
                }
                destino.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return destino;
    }

    public static BufferedImage zombificar(BufferedImage origen) {
        int w = origen.getWidth();
        int h = origen.getHeight();
        BufferedImage destino = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = origen.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    continue;
                }
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                double l = 0.30 * r + 0.59 * g + 0.11 * b;
                int nr = (int) Math.min(255, r * 0.45 + l * 0.15);
                int ng = (int) Math.min(255, g * 0.75 + l * 0.35 + 25);
                int nb = (int) Math.min(255, b * 0.40 + l * 0.10);
                destino.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        return destino;
    }

    public static BufferedImage cargar(String ruta) throws IOException {
        try (InputStream entrada = Imagenes.class.getResourceAsStream(ruta)) {
            if (entrada == null) {
                throw new IOException("No se encontró la imagen: " + ruta);
            }
            BufferedImage imagen = ImageIO.read(entrada);
            if (imagen == null) {
                throw new IOException("Formato de imagen no soportado (¿falta la librería WebP en lib/?): " + ruta);
            }
            return imagen;
        }
    }
}
