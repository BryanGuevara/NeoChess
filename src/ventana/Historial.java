package ventana;

import inteligencia.Carpetas;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Lee las cabeceras de los PGN guardados para mostrar el historial en el Lobby. */
final class Historial {

    record Entrada(String blancas, String negras, String resultado, String modo, String fecha, long modificado,
            String jugadores, List<String> partes, int equipoGanador) {
    }

    private static final Map<String, String> NOMBRES = Map.ofEntries(
            Map.entry("Standard", "Standard"),
            Map.entry("AllPieces", "All Pieces"),
            Map.entry("King of the mountain", "Rey de la Montaña"),
            Map.entry("Chess960", "Chess 960"),
            Map.entry("AmazonInfection", "Amazon Infección"),
            Map.entry("FairyChess960", "Fairy Chess 960"),
            Map.entry("Duck", "Duck Chess"),
            Map.entry("Walls", "Muros"),
            Map.entry("Race", "Carrera de reyes"));

    private Historial() {
    }

    static List<Entrada> recientes(int max) {
        List<File> archivos = new ArrayList<>();
        for (File carpeta : new File[]{Carpetas.partidasMinimax(), Carpetas.partidasJazmin(), Carpetas.partidasIA(), Carpetas.partidasMP()}) {
            File[] lista = carpeta.listFiles(File::isFile);
            if (lista != null) {
                archivos.addAll(List.of(lista));
            }
        }
        archivos.sort(Comparator.comparingLong(File::lastModified).reversed());
        List<Entrada> r = new ArrayList<>();
        for (File f : archivos) {
            if (r.size() >= max) {
                break;
            }
            Entrada e = leer(f);
            if (e != null) {
                r.add(e);
            }
        }
        return r;
    }

    private static Entrada leer(File f) {
        String blancas = "", negras = "", resultado = "*", variante = "", fecha = "";
        java.util.List<String> nombresMP = new ArrayList<>();
        java.util.List<Integer> equiposMP = new ArrayList<>();
        java.util.List<String> partes = new ArrayList<>();
        int equipoGanador = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String l;
            int lineas = 0;
            while ((l = br.readLine()) != null && lineas++ < 40) {
                l = l.trim();
                if (l.startsWith("[White ")) {
                    blancas = valor(l);
                } else if (l.startsWith("[Black ")) {
                    negras = valor(l);
                } else if (l.startsWith("[Result ")) {
                    resultado = valor(l);
                } else if (l.startsWith("[Variant ")) {
                    variante = valor(l);
                } else if (l.startsWith("[Date ")) {
                    fecha = valor(l);
                } else if (l.matches("\\[J\\d+ \".*")) {
                    String v = valor(l);
                    String[] p = v.split(" - ");
                    int equipo = nombresMP.size() + 1;
                    try {
                        equipo = Integer.parseInt(p[p.length - 1].replace("Equipo", "").trim());
                    } catch (NumberFormatException ex) {
                        equipo = nombresMP.size() + 1;
                    }
                    equiposMP.add(equipo);
                    nombresMP.add(p.length > 3 ? String.join(" - ", java.util.Arrays.copyOf(p, p.length - 3)) : p[0]);
                }
            }
        } catch (Exception e) {
            return null;
        }
        String jugadores = "";
        if (!nombresMP.isEmpty()) {
            // Resultado "MP:" + nombres de los ganadores separados por " | " (vacío si todos pierden), o tablas.
            StringBuilder ganan = new StringBuilder();
            if (resultado.startsWith("J")) {
                for (String g : resultado.split("\\+")) {
                    try {
                        int n = Integer.parseInt(g.replace("J", "").trim());
                        if (n >= 1 && n <= nombresMP.size()) {
                            equipoGanador = ganan.length() > 0 ? equiposMP.get(n - 1) : equipoGanador;
                            ganan.append(ganan.length() > 0 ? " | " : "").append(nombresMP.get(n - 1));
                        }
                    } catch (NumberFormatException ex) {
                        // se ignora
                    }
                }
            }
            if (!resultado.equals("1/2-1/2")) {
                resultado = "MP:" + ganan;
            }
            jugadores = String.join("|", nombresMP);
            List<Integer> orden = new ArrayList<>();
            for (int i = 0; i < nombresMP.size(); i++) {
                orden.add(i);
            }
            orden.sort(Comparator.comparing(equiposMP::get));
            for (int i = 0; i < orden.size(); i++) {
                String union = "";
                if (i + 1 < orden.size()) {
                    union = equiposMP.get(orden.get(i)).equals(equiposMP.get(orden.get(i + 1))) ? " /" : " vs";
                }
                partes.add(nombresMP.get(orden.get(i)) + union);
            }
            blancas = nombresMP.get(0);
        } else {
            partes.add(blancas + " vs");
            partes.add(negras);
        }
        if (blancas.isEmpty() && negras.isEmpty()) {
            return null;
        }
        return new Entrada(blancas, negras, resultado, NOMBRES.getOrDefault(variante, variante.isEmpty() ? "Partida" : variante),
                fechaLegible(fecha), f.lastModified(), jugadores, partes, equipoGanador);
    }

    private static String valor(String linea) {
        int i = linea.indexOf('"');
        int j = linea.lastIndexOf('"');
        return i >= 0 && j > i ? linea.substring(i + 1, j) : "";
    }

    private static String fechaLegible(String pgn) {
        String[] p = pgn.split("\\.");
        return p.length == 3 && !p[1].contains("?") ? p[2] + "/" + p[1] + "/" + p[0] : "";
    }

    /** Texto y tipo (1 = bien, -1 = mal, 0 = neutro) del resultado desde la vista del jugador. */
    static Object[] resultadoPara(Entrada e, String jugador) {
        if (e.resultado().startsWith("MP:")) {
            String ganadores = e.resultado().substring(3);
            for (String g : ganadores.split("\\s*\\|\\s*")) {
                if (!g.isEmpty() && g.equalsIgnoreCase(jugador)) {
                    return new Object[]{"Ganada", 1};
                }
            }
            boolean juega = false;
            for (String n : e.jugadores().split("\\|")) {
                juega |= n.equalsIgnoreCase(jugador);
            }
            if (juega) {
                return new Object[]{"Perdida", -1};
            }
            if (e.equipoGanador() > 0) {
                return new Object[]{"Ganó equipo " + e.equipoGanador(), 0};
            }
            return new Object[]{ganadores.isEmpty() ? "Sin ganador" : "Ganó " + ganadores, 0};
        }
        boolean soyBlancas = e.blancas().equalsIgnoreCase(jugador);
        boolean soyNegras = e.negras().equalsIgnoreCase(jugador);
        switch (e.resultado()) {
            case "1/2-1/2":
                return new Object[]{"Tablas", 0};
            case "1-0":
                if (soyBlancas) {
                    return new Object[]{"Ganada", 1};
                }
                return soyNegras ? new Object[]{"Perdida", -1} : new Object[]{"Ganó " + e.blancas(), 0};
            case "0-1":
                if (soyNegras) {
                    return new Object[]{"Ganada", 1};
                }
                return soyBlancas ? new Object[]{"Perdida", -1} : new Object[]{"Ganó " + e.negras(), 0};
            default:
                return new Object[]{"Sin terminar", 0};
        }
    }
}
