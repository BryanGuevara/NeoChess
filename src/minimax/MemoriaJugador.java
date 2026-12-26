package minimax;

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

    public static File carpetaRaiz() {
        return Carpetas.raiz();
    }

    public static File carpetaPartidas() {
        return Carpetas.partidasMinimax();
    }

    public static File carpetaPartidasJazmin() {
        return Carpetas.partidasJazmin();
    }

    public static File carpetaPartidasIA() {
        return Carpetas.partidasIA();
    }

    public static File carpetaExtra() {
        return Carpetas.extra();
    }

    public static File carpetaRevisiones() {
        return Carpetas.revisiones(carpetaPartidas());
    }

    public static File carpetaRevisiones(File carpetaPartidas) {
        return Carpetas.revisiones(carpetaPartidas);
    }

    public static Analisis crearAnalisis() {
        return new Analisis(carpetaPartidas());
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

    public static Resumen cargar(String nombre) {
        return cargar(nombre, carpetaPartidas());
    }

    public static Resumen cargar(String nombre, File carpeta) {
        return cargar(nombre, carpeta, true);
    }

    public static Resumen cargar(String nombre, File carpeta, boolean leerLeccion) {
        Resumen res = new Resumen();
        if (nombre == null || nombre.isBlank()) {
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
            boolean blancas = r.white.equalsIgnoreCase(nombre) && r.black.equalsIgnoreCase("MiniMax");
            boolean negras = r.black.equalsIgnoreCase(nombre) && r.white.equalsIgnoreCase("MiniMax");
            if (!blancas && !negras) {
                continue;
            }
            int resultado;
            if (r.terminacion.toLowerCase().contains("resign")) {
                resultado = -1;
                res.derrotasJugador++;
            } else if (r.resultado.equals("1/2-1/2")) {
                resultado = 0;
                res.tablas++;
            } else if ((blancas && r.resultado.equals("1-0")) || (negras && r.resultado.equals("0-1"))) {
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
        if (res.ultima != null && leerLeccion) {
            res.leccion = leerLeccion(res.ultima.archivo, carpeta);
        }
        return res;
    }

    static String leerLeccion(String archivoPartida, File carpetaPartidas) {
        File rev = new File(carpetaRevisiones(carpetaPartidas), archivoPartida);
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
