package inteligencia;

import clases.LogicaMP;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Memoria de las IAs del modo multijugador: lee las partidas guardadas en partidas/partidasMP y recuerda,
 * para cada tablero y asiento, qué jugadas abrieron los jugadores que ganaron (o empataron). Las IAs la consultan
 * al elegir jugada para repetir aperturas que ya funcionaron.
 */
public final class MemoriaMP {

    /** Cuántas jugadas propias de cada jugador se recuerdan. */
    private static final int PROFUNDIDAD = 12;

    private static final MemoriaMP VACIA = new MemoriaMP();
    private static MemoriaMP cache;
    private static long firma = Long.MIN_VALUE;

    /** clave (tablero|jugadores|asiento|jugadas previas) -> jugada siguiente -> puntos. */
    private final Map<String, Map<String, Double>> libro = new HashMap<>();
    private int partidas;

    private MemoriaMP() {
    }

    public int partidas() {
        return partidas;
    }

    /** Memoria actual; se vuelve a leer solo si cambió la carpeta. */
    public static synchronized MemoriaMP consultar() {
        File carpeta = Carpetas.partidasMP();
        File[] archivos = carpeta.listFiles((d, n) -> n.endsWith(".txt"));
        if (archivos == null) {
            return VACIA;
        }
        long f = archivos.length;
        for (File a : archivos) {
            f = f * 31 + a.lastModified();
        }
        if (cache == null || f != firma) {
            MemoriaMP m = new MemoriaMP();
            for (File a : archivos) {
                m.leer(a);
            }
            cache = m;
            firma = f;
        }
        return cache;
    }

    public static String clave(LogicaMP l, int jugador, List<String> propias) {
        int n = Math.min(propias.size(), PROFUNDIDAD);
        return l.filas + "x" + l.cols + "|" + l.cantidad() + "|" + jugador + "|" + String.join(" ", propias.subList(0, n));
    }

    /** Puntos extra para una jugada que ya ganó partidas en esta misma situación (0 si no hay datos). */
    public double bono(LogicaMP l, int jugador, List<String> propias, String jugadaBase) {
        if (propias.size() >= PROFUNDIDAD) {
            return 0;
        }
        Map<String, Double> m = libro.get(clave(l, jugador, propias));
        if (m == null) {
            return 0;
        }
        Double v = m.get(jugadaBase);
        return v == null ? 0 : Math.min(3.0, v * 1.5);
    }

    private static String valor(String l) {
        int i = l.indexOf('"');
        int j = l.lastIndexOf('"');
        return i >= 0 && j > i ? l.substring(i + 1, j) : "";
    }

    private void leer(File f) {
        String tablero = "", resultado = "";
        int jugadores = 0;
        List<List<String>> jugadas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String l;
            while ((l = br.readLine()) != null) {
                l = l.trim();
                if (l.isEmpty()) {
                    continue;
                }
                if (l.startsWith("[")) {
                    if (l.startsWith("[Board ")) {
                        tablero = valor(l);
                    } else if (l.matches("\\[J\\d+ .*")) {
                        jugadores++;
                    } else if (l.startsWith("[Result ")) {
                        resultado = valor(l);
                    }
                    continue;
                }
                if (jugadores <= 0) {
                    return;
                }
                while (jugadas.size() < jugadores) {
                    jugadas.add(new ArrayList<>());
                }
                for (String tok : l.split("\\s+")) {
                    if (tok.length() > 3 && tok.charAt(0) == 'J' && tok.indexOf(':') > 1) {
                        int k = parse(tok.substring(1, tok.indexOf(':'))) - 1;
                        String mov = tok.substring(tok.indexOf(':') + 1).replace("+", "").replace("#", "");
                        if (k >= 0 && k < jugadores && !mov.isEmpty() && !mov.equals("-")) {
                            jugadas.get(k).add(mov);
                        }
                    }
                }
            }
        } catch (Exception e) {
            return;
        }
        if (jugadores <= 0 || tablero.isEmpty() || resultado.equals("0-0") || resultado.equals("*")) {
            return;
        }
        boolean tablas = resultado.equals("1/2-1/2");
        List<Integer> gana = new ArrayList<>();
        if (resultado.startsWith("J")) {
            for (String g : resultado.split("\\+")) {
                gana.add(parse(g.replace("J", "").trim()));
            }
        }
        if (!tablas && gana.isEmpty()) {
            return;
        }
        partidas++;
        for (int k = 0; k < jugadores && k < jugadas.size(); k++) {
            double peso = tablas ? 0.3 : gana.contains(k + 1) ? 1.0 : 0;
            if (peso == 0) {
                continue;
            }
            List<String> propias = jugadas.get(k);
            for (int i = 0; i < propias.size() && i < PROFUNDIDAD; i++) {
                String c = tablero + "|" + jugadores + "|" + (k + 1) + "|" + String.join(" ", propias.subList(0, i));
                libro.computeIfAbsent(c, x -> new HashMap<>()).merge(propias.get(i), peso, Double::sum);
            }
        }
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
