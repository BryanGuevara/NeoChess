package clases;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Colorear {

    public static BufferedImage aplicarTema(BufferedImage img, String tema) {
        if (img == null || tema == null) return img;

        switch (tema.toLowerCase()) {
            case "cristal":
                return aplicarMultiplicacion(img, new Color(50, 180, 255));

            case "metal":
                return aplicarMultiplicacion(img, new Color(212, 175, 55));

            default:
                return img;
        }
    }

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