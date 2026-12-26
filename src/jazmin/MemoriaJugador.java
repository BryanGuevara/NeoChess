package jazmin;

import inteligencia.Analisis;
import inteligencia.Carpetas;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MemoriaJugador {

    public static class Registro {

        public String white = "", black = "", resultado = "", variante = "", fecha = "", terminacion = "";
        public int jugadas;
        public String archivo = "";
    }

    public static class Resumen {

        public int total, victoriasJugador, derrotasJugador, tablas;
        public Registro ultima;
        public int resultadoUltima;
        public String leccion = "";
    }

    public static File carpetaPartidasIA() {
        return Carpetas.partidasIA();
    }

    public static File carpetaPartidasJazmin() {
        return Carpetas.partidasJazmin();
    }

    public static File carpetaExtra() {
        return Carpetas.extra();
    }

    public static File carpetaRevisionesIA() {
        return Carpetas.revisiones(carpetaPartidasIA());
    }

    public static File carpetaRevisionesJazmin() {
        return Carpetas.revisiones(carpetaPartidasJazmin());
    }

    public static Analisis crearAnalisis() {
        return new Analisis(carpetaPartidasJazmin());
    }

    private static String valor(String linea) {
        int i = linea.indexOf('"'), j = linea.lastIndexOf('"');
        return (i >= 0 && j > i) ? linea.substring(i + 1, j) : "";
    }

    static Registro leer(File archivo) {
        Registro r = new Registro();
        r.archivo = archivo.getName();
        int plies = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String l;
            while ((l = br.readLine()) != null) {
                l = l.trim();
                if (l.isEmpty()) {
                    continue;
                }
                if (l.startsWith("[")) {
                    if (l.startsWith("[White")) r.white = valor(l);
                    else if (l.startsWith("[Black")) r.black = valor(l);
                    else if (l.startsWith("[Result")) r.resultado = valor(l);
                    else if (l.startsWith("[Variant")) r.variante = valor(l);
                    else if (l.startsWith("[Date")) r.fecha = valor(l);
                    else if (l.startsWith("[Termination")) r.terminacion = valor(l);
                    continue;
                }
                l = l.replaceAll("\\{.*?\\}", "");
                for (String tok : l.split("\\s+")) {
                    if (tok.isEmpty() || tok.matches("\\d+\\.+") || tok.contains("-") && tok.matches("[0-9/]+-[0-9/]+")) {
                        continue;
                    }
                    plies++;
                }
            }
        } catch (Exception e) {
            return null;
        }
        r.jugadas = (plies + 1) / 2;
        return r;
    }

    public static Resumen cargar(String rival) {
        return cargar(rival, carpetaPartidasIA(), carpetaRevisionesIA());
    }

    public static Resumen cargarHumano(String rival) {
        return cargar(rival, carpetaPartidasJazmin(), carpetaRevisionesJazmin());
    }

    public static Resumen cargar(String rival, File carpeta, File carpetaRevisiones) {
        Resumen res = new Resumen();
        if (rival == null || rival.isBlank()) {
            return res;
        }
        File[] archivos = carpeta.listFiles((d, n) -> n.endsWith(".txt"));
        if (archivos == null) {
            return res;
        }
        List<File> lista = new ArrayList<>(List.of(archivos));
        lista.sort(Comparator.comparing(File::getName));

        for (File f : lista) {
            Registro r = leer(f);
            if (r == null) {
                continue;
            }

            boolean conBlancas = r.white.equalsIgnoreCase("Jazmin") && r.black.equalsIgnoreCase(rival);
            boolean conNegras = r.black.equalsIgnoreCase("Jazmin") && r.white.equalsIgnoreCase(rival);
            if (!conBlancas && !conNegras) {
                continue;
            }
            boolean ganaRival = (conBlancas && r.resultado.equals("0-1"))
                    || (conNegras && r.resultado.equals("1-0"));
            int resultado;
            if (r.resultado.equals("1/2-1/2")) {
                resultado = 0;
                res.tablas++;
            } else if (ganaRival) {
                resultado = 1;
                res.victoriasJugador++;
            } else {
                resultado = -1;
                res.derrotasJugador++;
            }
            res.total++;
            res.ultima = r;
            res.resultadoUltima = resultado;
        }
        if (res.ultima != null) {
            res.leccion = leerLeccion(res.ultima.archivo, carpetaRevisiones);
        }
        return res;
    }

    static String leerLeccion(String archivoPartida, File carpetaRevisiones) {
        File rev = new File(carpetaRevisiones, archivoPartida);
        if (!rev.exists()) {
            return "";
        }
        try (BufferedReader br = new BufferedReader(new FileReader(rev))) {
            String l;
            while ((l = br.readLine()) != null) {
                if (l.startsWith("LECCION:")) {
                    return l.substring(8).trim();
                }
            }
        } catch (Exception e) {
        }
        return "";
    }
}
