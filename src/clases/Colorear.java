package clases;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Colorear {

    public static BufferedImage aplicarTema(BufferedImage img, String tema) {
        if (img == null || tema == null) return img;

        switch (tema.toLowerCase()) {
            case "invertir":
                return invertir(img);

            case "cristal":
                // Filtro azul vibrante usando multiplicación
                return aplicarMultiplicacion(img, new Color(50, 180, 255));

            case "metal":
                // Filtro cobre/oro usando multiplicación
                return aplicarMultiplicacion(img, new Color(212, 175, 55));

            default:
                return img;
        }
    }

    /**
     * Inversión tradicional (Negativo puro).
     * El blanco se vuelve negro y el negro se vuelve blanco.
     */
    public static BufferedImage invertir(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage salida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int rgb = img.getRGB(x, y);
                int a = (rgb >> 24) & 0xff;

                if (a == 0) continue; // Mantener transparencia

                int r = 255 - ((rgb >> 16) & 0xff);
                int g = 255 - ((rgb >> 8) & 0xff);
                int b = 255 - (rgb & 0xff);

                int nuevo = (a << 24) | (r << 16) | (g << 8) | b;
                salida.setRGB(x, y, nuevo);
            }
        }
        return salida;
    }

    /**
     * Multiplicación de color.
     * Ideal para teñir piezas sin perder las sombras y relieves.
     */
    public static BufferedImage aplicarMultiplicacion(BufferedImage img, Color filtro) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage salida = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int rgb = img.getRGB(x, y);
                int a = (rgb >> 24) & 0xff;

                if (a == 0) continue;

                int r = ((rgb >> 16) & 0xff) * filtro.getRed() / 255;
                int g = ((rgb >> 8) & 0xff) * filtro.getGreen() / 255;
                int b = (rgb & 0xff) * filtro.getBlue() / 255;

                salida.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return salida;
    }
}