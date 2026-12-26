package clases;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

final class Traslapes {

    private static final int LADO = 15;
    private static final int CENTRO = LADO / 2;
    private static final int CASILLAS = LADO * LADO;
    private static final int PIEZA_OBSTACULO = 2;

    private static final TableroLogica LOGICA = new TableroLogica();
    private static final List<int[][]> ESCENARIOS = crearEscenarios();
    private static final Map<Integer, BitSet> FIRMAS = new ConcurrentHashMap<>();
    private static final Map<List<Integer>, List<Integer>> RESUELTOS = new ConcurrentHashMap<>();

    private Traslapes() {
    }

    static List<Integer> resumir(List<Integer> adquiridas) {
        return new ArrayList<>(RESUELTOS.computeIfAbsent(List.copyOf(adquiridas), Traslapes::calcular));
    }

    private static List<Integer> calcular(List<Integer> adquiridas) {
        BitSet union = new BitSet();
        for (int id : adquiridas) {
            union.or(firma(id));
        }

        LinkedHashSet<Integer> candidatas = new LinkedHashSet<>(adquiridas);
        for (Pieza pieza : Piezas.getAll()) {
            int id = pieza.getId();
            if (puedeResumir(pieza) && !firma(id).isEmpty() && cubre(union, firma(id))
                    && adquiridas.stream().filter(a -> cubre(firma(id), firma(a))).count() >= 2) {
                candidatas.add(id);
            }
        }

        List<Integer> orden = new ArrayList<>(candidatas);
        List<Integer> quedan = new ArrayList<>();
        for (int i = 0; i < orden.size(); i++) {
            if (!sobra(orden, i)) {
                quedan.add(orden.get(i));
            }
        }
        return quedan;
    }

    private static boolean sobra(List<Integer> orden, int i) {
        BitSet propia = firma(orden.get(i));
        for (int j = 0; j < orden.size(); j++) {
            BitSet otra = firma(orden.get(j));
            if (i != j && cubre(otra, propia) && (j < i || !cubre(propia, otra))) {
                return true;
            }
        }
        return false;
    }

    private static boolean puedeResumir(Pieza pieza) {
        String tipo = pieza.getTipo();
        return pieza.getId() < 100 && tipo != null && pieza.isJugable()
                && !tipo.contains("Rey") && !tipo.contains("Boss")
                && !tipo.contains("Muro") && !tipo.contains("Peón");
    }

    private static boolean cubre(BitSet mayor, BitSet menor) {
        BitSet resto = (BitSet) menor.clone();
        resto.andNot(mayor);
        return resto.isEmpty();
    }

    private static BitSet firma(int id) {
        return FIRMAS.computeIfAbsent(id, Traslapes::calcularFirma);
    }

    private static BitSet calcularFirma(int id) {
        BitSet firma = new BitSet();
        for (int e = 0; e < ESCENARIOS.size(); e++) {
            int[][] tab = copiar(ESCENARIOS.get(e));
            tab[CENTRO][CENTRO] = id;

            List<int[]> desplazamientos = new ArrayList<>();
            LOGICA.generar(desplazamientos, tab, CENTRO, CENTRO, 1, id, true, false);
            anotar(firma, desplazamientos, e * 2);

            List<int[]> disparos = new ArrayList<>();
            for (int[][][] ataque : LOGICA.ataquesArtilleriaDe(id)) {
                List<int[]> objetivos = new ArrayList<>();
                LOGICA.artilleria(objetivos, tab, CENTRO, CENTRO, ataque, 1);
                disparos.addAll(objetivos);
            }
            anotar(firma, disparos, e * 2 + 1);
        }
        return firma;
    }

    private static void anotar(BitSet firma, List<int[]> casillas, int bloque) {
        for (int[] c : casillas) {
            firma.set(bloque * CASILLAS + c[0] * LADO + c[1]);
        }
    }

    private static int[][] copiar(int[][] origen) {
        int[][] copia = new int[origen.length][];
        for (int i = 0; i < origen.length; i++) {
            copia[i] = origen[i].clone();
        }
        return copia;
    }

    private static List<int[][]> crearEscenarios() {
        List<int[][]> escenarios = new ArrayList<>();
        escenarios.add(new int[LADO][LADO]);
        for (int p = 0; p < CASILLAS; p++) {
            for (int valor : new int[]{PIEZA_OBSTACULO, -PIEZA_OBSTACULO}) {
                int[][] tab = new int[LADO][LADO];
                tab[p / LADO][p % LADO] = valor;
                escenarios.add(tab);
            }
        }
        Random azar = new Random(1);
        for (int k = 0; k < 300; k++) {
            int[][] tab = new int[LADO][LADO];
            for (int i = 0; i < LADO; i++) {
                for (int j = 0; j < LADO; j++) {
                    if (azar.nextInt(4) == 0) {
                        tab[i][j] = azar.nextBoolean() ? PIEZA_OBSTACULO : -PIEZA_OBSTACULO;
                    }
                }
            }
            escenarios.add(tab);
        }
        return escenarios;
    }
}
