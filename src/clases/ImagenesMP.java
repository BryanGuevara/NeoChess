package clases;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Imágenes de las piezas del modo multijugador: la pieza blanca del tema elegido con un filtro de color.
 * Las piezas muertas (eliminadas) reutilizan las piezas negras del modo normal.
 */
public final class ImagenesMP {

    private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> EXISTE = new ConcurrentHashMap<>();

    private ImagenesMP() {
    }

    /** Ya no hay carpeta "piezas MP": se usa la pieza blanca del tema elegido con un filtro de color. */
    public static boolean existe(Pieza p, ColorMP color) {
        if (p == null || p.getImagen() == null) {
            return false;
        }
        String ruta = p.getImg(false);
        return ruta != null && EXISTE.computeIfAbsent(ruta, r -> ImagenesMP.class.getResource(r) != null);
    }

    /** Imagen de la pieza (por id de tipo) en el color del jugador: la pieza blanca del tema con el filtro de color. */
    public static BufferedImage pieza(int tipo, ColorMP color) throws java.io.IOException {
        String clave = tipo + "|" + color.name() + "|" + Estilos.actual();
        BufferedImage guardada = CACHE.get(clave);
        if (guardada != null) {
            return guardada;
        }
        Pieza p = Piezas.get(tipo);
        if (p == null) {
            throw new java.io.IOException("Pieza desconocida: " + tipo);
        }
        BufferedImage img = esOscuro(color.color)
                ? filtrarOscuro(Imagenes.cargarPieza(p.getImg(true), false), color.color)
                : filtrar(Imagenes.cargarPieza(p.getImg(false), false), color.color);
        CACHE.put(clave, img);
        return img;
    }

    /** Imagen de una pieza muerta (obstáculo capturable): la pieza negra del modo normal. */
    public static BufferedImage muerta(int tipo) throws java.io.IOException {
        String clave = "muerta|" + tipo + "|" + Estilos.actual();
        BufferedImage guardada = CACHE.get(clave);
        if (guardada != null) {
            return guardada;
        }
        Pieza p = Piezas.get(tipo);
        if (p == null) {
            throw new java.io.IOException("Pieza desconocida: " + tipo);
        }
        BufferedImage img = Imagenes.cargarPieza(p.getImg(true), false);
        CACHE.put(clave, img);
        return img;
    }

    /** Luminosidad (0..1) por debajo de la cual el color se aplica sobre la pieza negra en vez de la blanca. */
    private static final double UMBRAL_OSCURO = 0.30;

    static boolean esOscuro(java.awt.Color c) {
        return (0.30 * c.getRed() + 0.59 * c.getGreen() + 0.11 * c.getBlue()) / 255.0 < UMBRAL_OSCURO;
    }

    /**
     * Filtro para colores muy oscuros: parte de la pieza negra y colorea su parte oscura con el color elegido;
     * el contorno sigue siendo más oscuro y los brillos se aclaran.
     */
    static BufferedImage filtrarOscuro(BufferedImage origen, java.awt.Color color) {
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
                double l = (0.30 * ((argb >> 16) & 0xFF) + 0.59 * ((argb >> 8) & 0xFF) + 0.11 * (argb & 0xFF)) / 255.0;
                double k = Math.min(1.25, 0.30 + 2.4 * l);
                double luz = Math.max(0, (l - 0.55) / 0.45) * 0.45;
                int r = (int) Math.min(255, color.getRed() * k + 255 * luz);
                int g = (int) Math.min(255, color.getGreen() * k + 255 * luz);
                int b = (int) Math.min(255, color.getBlue() * k + 255 * luz);
                destino.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return destino;
    }

    /**
     * Filtro de color: cambia el blanco de la pieza por el color del jugador. El relleno claro toma el color
     * completo, las sombras y el contorno se oscurecen y los brillos aclaran un poco.
     */
    static BufferedImage filtrar(BufferedImage origen, java.awt.Color color) {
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
                double l = (0.30 * ((argb >> 16) & 0xFF) + 0.59 * ((argb >> 8) & 0xFF) + 0.11 * (argb & 0xFF)) / 255.0;
                double k = Math.min(1.0, 0.12 + 0.95 * l);
                double luz = Math.max(0, (l - 0.88) / 0.12) * 0.35;
                int r = (int) Math.min(255, color.getRed() * k + 255 * luz);
                int g = (int) Math.min(255, color.getGreen() * k + 255 * luz);
                int b = (int) Math.min(255, color.getBlue() * k + 255 * luz);
                destino.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return destino;
    }
}
