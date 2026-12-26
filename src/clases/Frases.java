package clases;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Frases {

    public static final String GENERAL = "General";

    private static final Pattern VARIABLE = Pattern.compile("@([A-Za-z0-9_]+)");
    private static final Map<String, String> ALIAS = Map.of("marcador_blango", "marcador_blanco");
    private static final Set<String> AVISADAS = ConcurrentHashMap.newKeySet();

    private final String base;
    private final Map<String, Map<String, List<String>>> cache = new ConcurrentHashMap<>();
    private final Random azar = new Random();

    public Frases(String base) {
        this.base = base.endsWith("/") ? base : base + "/";
    }

    public static final class Datos {

        public String jugador = "", modo = "", modoPas = "", leccion = "";
        public String piezaMia = "", piezaRival = "", blancasRef = "", negrasRef = "", ultimaComo = "";

        public boolean soyBlancas;
        public int victoriasJugador, victoriasMias, tablas, partidas, jugadas, ultimaJugadas;

        public Map<String, String> aMapa() {
            Map<String, String> m = new HashMap<>();
            m.put("jugador", vacio(jugador) ? "jugador" : jugador);
            m.put("modo", modo == null ? "" : modo);
            m.put("modo_pas", vacio(modoPas) ? "ninguno" : modoPas);
            m.put("marcador_blanco", String.valueOf(soyBlancas ? victoriasMias : victoriasJugador));
            m.put("marcador_negro", String.valueOf(soyBlancas ? victoriasJugador : victoriasMias));
            m.put("partidas", String.valueOf(partidas));
            m.put("jugadas", String.valueOf(jugadas));
            m.put("jugada_num", String.valueOf(jugadas / 2 + 1));
            m.put("victorias_jugador", String.valueOf(victoriasJugador));
            m.put("victorias_mias", String.valueOf(victoriasMias));
            m.put("victorias_mias_txt", victoriasMias + (victoriasMias == 1 ? " victoria" : " victorias"));
            m.put("veces_jugador", victoriasJugador + (victoriasJugador == 1 ? " vez" : " veces"));
            m.put("tablas", String.valueOf(tablas));
            m.put("tablas_txt", tablas > 0 ? " - tablas " + tablas : "");
            m.put("pieza_mia", vacio(piezaMia) ? "pieza" : piezaMia);
            m.put("pieza_rival", vacio(piezaRival) ? "pieza" : piezaRival);
            m.put("blancas_ref", blancasRef == null ? "" : blancasRef);
            m.put("negras_ref", negrasRef == null ? "" : negrasRef);
            m.put("leccion", leccion == null ? "" : leccion);
            m.put("ultima_jugadas", String.valueOf(ultimaJugadas));
            m.put("ultima_como", ultimaComo == null ? "" : ultimaComo);
            return m;
        }

        private static boolean vacio(String s) {
            return s == null || s.isBlank();
        }
    }

    public String elegir(String archivo, String seccion, Map<String, String> vars) {
        List<String> l = lista(archivo, seccion);
        if (l == null) {
            l = lista(GENERAL, seccion);
        }
        if (l == null) {
            l = lista(archivo, "general");
        }
        return l == null ? "..." : reemplazar(l.get(azar.nextInt(l.size())), vars);
    }

    public String elegirOpcional(String archivo, String seccion, Map<String, String> vars) {
        List<String> l = lista(archivo, seccion);
        return l == null ? null : reemplazar(l.get(azar.nextInt(l.size())), vars);
    }

    public boolean tiene(String archivo, String seccion) {
        return lista(archivo, seccion) != null;
    }

    public static String reemplazar(String texto, Map<String, String> vars) {
        Matcher m = VARIABLE.matcher(texto);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String nombre = m.group(1).toLowerCase();
            nombre = ALIAS.getOrDefault(nombre, nombre);
            String valor = vars.get(nombre);
            if (valor == null) {
                if (AVISADAS.add(nombre)) {
                    System.err.println("Variable de diálogo desconocida: @" + m.group(1));
                }
                valor = m.group();
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(valor));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private List<String> lista(String archivo, String seccion) {
        List<String> l = secciones(archivo).get(seccion.toLowerCase());
        return l == null || l.isEmpty() ? null : l;
    }

    private Map<String, List<String>> secciones(String archivo) {
        return cache.computeIfAbsent(archivo, this::cargar);
    }

    private Map<String, List<String>> cargar(String archivo) {
        Map<String, List<String>> secciones = new LinkedHashMap<>();
        String ruta = base + archivo + ".txt";
        try (InputStream in = Frases.class.getResourceAsStream(ruta)) {
            if (in == null) {
                System.err.println("No se encontró el archivo de diálogos: " + ruta);
                return secciones;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String seccion = "general";
            String l;
            boolean primera = true;
            while ((l = br.readLine()) != null) {
                if (primera) {
                    l = l.replace("\uFEFF", "");
                    primera = false;
                }
                l = l.trim();
                if (l.isEmpty() || l.startsWith("//")) {
                    continue;
                }
                if (l.startsWith("#")) {
                    String t = l.replaceFirst("^#+\\s*", "");
                    int fin = 0;
                    while (fin < t.length() && !Character.isWhitespace(t.charAt(fin))) {
                        fin++;
                    }
                    seccion = t.substring(0, fin).toLowerCase();
                } else if (l.startsWith("-")) {
                    String frase = l.substring(1).trim();
                    if (!frase.isEmpty()) {
                        secciones.computeIfAbsent(seccion, k -> new ArrayList<>()).add(frase);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo " + ruta + ": " + e.getMessage());
        }
        return secciones;
    }
}
