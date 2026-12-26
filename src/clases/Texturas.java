package clases;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class Texturas {

    public enum Tipo {
        CLARA("clara"), OBSCURA("obscura"), DUCK("duck");

        private final String archivo;

        Tipo(String archivo) {
            this.archivo = archivo;
        }
    }

    private static final String RAIZ = "/img/temas/";
    private static final Map<String, Optional<BufferedImage>> CACHE = new ConcurrentHashMap<>();

    private Texturas() {
    }

    public static BufferedImage obtener(Tema tema, Tipo tipo) {
        String ruta = RAIZ + tema.carpeta() + "/" + tipo.archivo + ".webp";
        return CACHE.computeIfAbsent(ruta, r -> {
            try {
                return Optional.of(Imagenes.cargar(r));
            } catch (Exception e) {
                System.err.println("Textura de casilla no disponible, se usa el color del tema: " + r);
                return Optional.empty();
            }
        }).orElse(null);
    }
}
