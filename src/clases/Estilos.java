package clases;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class Estilos {

    public static final String POR_DEFECTO = "32 bits";

    private static final String RAIZ = "img/piezas/";
    private static final String CLAVE = "estilo_piezas";
    private static final Map<String, Boolean> EXISTE = new ConcurrentHashMap<>();
    private static volatile String actual = validar(Configuracion.obtener(CLAVE, POR_DEFECTO));

    private Estilos() {
    }

    private static String validar(String id) {
        return disponibles().contains(id) ? id : POR_DEFECTO;
    }

    public static String actual() {
        return actual;
    }

    public static void establecer(String id) {
        actual = validar(id);
        Configuracion.establecer(CLAVE, actual);
    }

    public static String nombreVisible(String id) {
        return id.isEmpty() ? id : Character.toUpperCase(id.charAt(0)) + id.substring(1);
    }

    public static String rutaPieza(String archivo) {
        String ruta = "/" + RAIZ + actual + "/" + archivo;
        if (existe(ruta)) {
            return ruta;
        }
        return "/" + RAIZ + POR_DEFECTO + "/" + archivo;
    }

    public static boolean existePieza(String archivo) {
        return archivo.indexOf('.') > 0 && existe(rutaPieza(archivo));
    }

    private static boolean existe(String ruta) {
        return EXISTE.computeIfAbsent(ruta, r -> Estilos.class.getResource(r) != null);
    }

    public static List<String> disponibles() {
        TreeSet<String> nombres = new TreeSet<>();
        try {
            Enumeration<URL> urls = Estilos.class.getClassLoader().getResources(RAIZ);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    File[] hijos = new File(url.toURI()).listFiles(f -> f.isDirectory() && f.list() != null && f.list().length > 0);
                    if (hijos != null) {
                        for (File h : hijos) {
                            nombres.add(h.getName());
                        }
                    }
                }
            }
            File origen = new File(Estilos.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (origen.isFile()) {
                try (JarFile jar = new JarFile(origen)) {
                    Enumeration<JarEntry> entradas = jar.entries();
                    while (entradas.hasMoreElements()) {
                        JarEntry entrada = entradas.nextElement();
                        String nombre = entrada.getName();
                        if (!entrada.isDirectory() && nombre.startsWith(RAIZ)) {
                            String resto = nombre.substring(RAIZ.length());
                            int barra = resto.indexOf('/');
                            if (barra > 0) {
                                nombres.add(resto.substring(0, barra));
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (nombres.isEmpty()) {
            nombres.add(POR_DEFECTO);
        }
        return new ArrayList<>(nombres);
    }
}
