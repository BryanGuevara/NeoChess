package clases;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class IconoVentana {

    public static final String PEON = "peon_blanco.webp";

    private static final String RUTA_MADERA = "/img/piezas/Madera/";
    private static final String RUTA_RESPALDO = "/img/piezas/" + Estilos.POR_DEFECTO + "/";
    private static final int[] TAMANIOS = {16, 24, 32, 48, 64, 128};
    private static final Map<String, List<Image>> CACHE = new ConcurrentHashMap<>();

    private IconoVentana() {
    }

    public static String paraModo(int idModo) {
        switch (idModo) {
            case 1:
                return "rey_blanca.webp";
            case 2:
                return "canion_blanca.webp";
            case 3:
                return "amazona_blanca.webp";
            case 4:
                return "elefante_blanca.webp";
            case 5:
                return "caballo_blanco.webp";
            case 6:
                return "centauro_blanca.webp";
            case 7:
                return "duck_yellow.webp";
            case 8:
                return "amazona_infected_negra.webp";
            case 9:
                return "mimic_negro.webp";
            case 10:
                return "amazona_infected_blanca.webp";
            case 11:
                return "hidra_negra.webp";
            case 12:
                return "ficha_blanca.webp";
            case 13:
                return "hidra_blanca.webp";
            case 14:
                return "lapida_blanca.webp";
            case 23:
                return "rey_blanca.webp";
            case 101:
                return "dama_blanca.webp";
            case 102:
                return "caballo_negro.webp";
            case 103:
                return "torre_blanca.webp";
            default:
                return PEON;
        }
    }

    public static void aplicar(Window ventana, String archivoPieza) {
        if (ventana == null) {
            return;
        }
        List<Image> iconos = CACHE.computeIfAbsent(archivoPieza, IconoVentana::crear);
        if (!iconos.isEmpty()) {
            ventana.setIconImages(iconos);
        }
    }

    public static void aplicarModo(Window ventana, int idModo) {
        aplicar(ventana, paraModo(idModo));
    }

    private static List<Image> crear(String archivo) {
        List<Image> lista = new ArrayList<>();
        BufferedImage origen = cargarOrigen(archivo);
        if (origen == null) {
            return lista;
        }
        for (int lado : TAMANIOS) {
            lista.add(escalar(origen, lado));
        }
        return lista;
    }

    private static BufferedImage cargarOrigen(String archivo) {
        for (String carpeta : new String[]{RUTA_MADERA, RUTA_RESPALDO}) {
            try {
                return Imagenes.cargar(carpeta + archivo);
            } catch (Exception e) {

            }
        }
        return null;
    }

    private static BufferedImage escalar(BufferedImage origen, int lado) {
        double factor = Math.min((double) lado / origen.getWidth(), (double) lado / origen.getHeight());
        int ancho = Math.max(1, (int) Math.round(origen.getWidth() * factor));
        int alto = Math.max(1, (int) Math.round(origen.getHeight() * factor));

        BufferedImage actual = origen;
        int w = origen.getWidth();
        int h = origen.getHeight();
        while (w / 2 >= ancho && h / 2 >= alto) {
            w /= 2;
            h /= 2;
            actual = pasar(actual, w, h);
        }
        actual = pasar(actual, ancho, alto);

        BufferedImage lienzo = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = lienzo.createGraphics();
        g.drawImage(actual, (lado - ancho) / 2, (lado - alto) / 2, null);
        g.dispose();
        return lienzo;
    }

    private static BufferedImage pasar(BufferedImage origen, int w, int h) {
        BufferedImage destino = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = destino.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(origen, 0, 0, w, h, null);
        g.dispose();
        return destino;
    }
}
