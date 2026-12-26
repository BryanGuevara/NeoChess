package inteligencia;

import java.io.File;

public final class Carpetas {

    private Carpetas() {
    }

    public static File raiz() {
        File f = new File("src/partidas");
        if (!f.exists() && new File("src").isDirectory()) {
            f.mkdirs();
        }
        if (!f.exists()) {
            f = new File(carpetaDelPrograma(), "partidas");
            f.mkdirs();
        }
        return f;
    }

    private static File carpetaDelPrograma() {
        try {
            File origen = new File(Carpetas.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (origen.isFile()) {
                return origen.getParentFile();
            }
        } catch (Exception e) {
            return new File(".");
        }
        return new File(".");
    }

    private static File subcarpeta(String nombre) {
        File f = new File(raiz(), nombre);
        f.mkdirs();
        return f;
    }

    public static File partidasMinimax() {
        return subcarpeta("partidas_Minimax");
    }

    public static File partidasJazmin() {
        return subcarpeta("partidas_Jazmin");
    }

    public static File partidasIA() {
        return subcarpeta("partidas_IA");
    }

    /** Partidas del modo multijugador (src/partidas/partidasMP). */
    public static File partidasMP() {
        return subcarpeta("partidasMP");
    }

    public static File extra() {
        return subcarpeta("partidas_extra");
    }

    public static File revisiones(File carpetaPartidas) {
        File f = new File(carpetaPartidas, "revisiones");
        f.mkdirs();
        return f;
    }
}
