package clases;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

public final class Configuracion {

    private static final Properties PROPIEDADES = new Properties();
    private static final File ARCHIVO = new File(System.getProperty("neochess.config",
            System.getProperty("user.home") + File.separator + ".neochess" + File.separator + "config.properties"));

    static {
        if (ARCHIVO.isFile()) {
            try (InputStream entrada = new FileInputStream(ARCHIVO)) {
                PROPIEDADES.load(entrada);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static final String IA_MINIMAX = "MiniMax";
    public static final String IA_JAZMIN = "Jazmin";
    public static final String[] IAS = {IA_MINIMAX, IA_JAZMIN};

    private Configuracion() {
    }

    public static String nombreJugador() {
        String n = obtener("nombre_jugador", "Bryan").trim();
        return n.isEmpty() ? "Jugador" : n;
    }

    public static void establecerNombreJugador(String nombre) {
        String n = nombre == null ? "" : nombre.trim();
        if (!n.isEmpty()) {
            establecer("nombre_jugador", n);
        }
    }

    public static String ia() {
        return IA_JAZMIN.equalsIgnoreCase(obtener("ia", IA_MINIMAX)) ? IA_JAZMIN : IA_MINIMAX;
    }

    public static void establecerIA(String ia) {
        establecer("ia", IA_JAZMIN.equalsIgnoreCase(ia) ? IA_JAZMIN : IA_MINIMAX);
    }

    public static synchronized String obtener(String clave, String porDefecto) {
        return PROPIEDADES.getProperty(clave, porDefecto);
    }

    public static synchronized void establecer(String clave, String valor) {
        PROPIEDADES.setProperty(clave, valor);
        File carpeta = ARCHIVO.getParentFile();
        if (carpeta != null) {
            carpeta.mkdirs();
        }
        try (OutputStream salida = new FileOutputStream(ARCHIVO)) {
            PROPIEDADES.store(salida, "NeoChess");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
