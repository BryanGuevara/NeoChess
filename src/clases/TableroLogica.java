package clases;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

public class TableroLogica {

    public int[][] tablero;
    private boolean[][] peonesMovidos;
    private final Map<Integer, EstadoParca> estadosParca = new HashMap<>();

    private static final class EstadoParca {

        int contador;
        final List<Integer> almas = new ArrayList<>();

        EstadoParca copiar() {
            EstadoParca copia = new EstadoParca();
            copia.contador = contador;
            copia.almas.addAll(almas);
            return copia;
        }
    }

    public boolean reyBlancoMovido = false;
    public boolean reyNegroMovido = false;
    public boolean torreBlancaIzqMovida = false;
    public boolean torreBlancaDerMovida = false;
    public boolean torreNegraIzqMovida = false;
    public boolean torreNegraDerMovida = false;

    public boolean permitirEnroque = false;

    public boolean modoDamas = false;

    public boolean modoCementerio = false;

    public boolean sinJaques = false;

    public boolean ahogadoJaque = false;

    public int[][] metaBlanca;

    public int[][] metaNegra;

    public int[][] tablasBlanca;

    public int[][] tablasNegra;

    public int[] puedenEntrar = {20, 100, 200};

    public int[][] tableroInicial;

    public int[] coronaciones = {2, 3, 4, 5};

    public int[][] rio;

    public int[][] palacioBlanca;

    public int[][] palacioNegra;

    public int[][] centrosPalacio;

    public int[] piezasPalacio;

    public int[] piezaVoladora;

    public boolean jaquePerpetuo = false;
    public boolean dobleSalto = true;

    public static final int ID_SOLDADO = 28;

    private final Map<String, Boolean> cacheJaque = new java.util.HashMap<>();
    private boolean[][] casillasVacias;

    public static final int ID_ELEFANTE_XIANGQI = 29;

    public boolean reglasEstandar() {
        return coronacionesEstandar() && !sinJaques && !ahogadoJaque && !hayMeta() && !hayTablas()
                && !hayReglasXiangqi();
    }

    public boolean hayReglasXiangqi() {
        return rio != null || palacioBlanca != null || palacioNegra != null
                || (piezaVoladora != null && piezaVoladora.length > 0) || jaquePerpetuo;
    }

    public boolean coronacionesEstandar() {
        if (coronaciones == null || coronaciones.length != 4) {
            return false;
        }
        java.util.Set<Integer> set = new java.util.HashSet<>();
        for (int id : coronaciones) {
            set.add(id);
        }
        return set.equals(java.util.Set.of(2, 3, 4, 5));
    }

    private int promocionEfectiva(int pedida) {
        if (coronaciones == null || coronaciones.length == 0) {
            return 5;
        }
        for (int id : coronaciones) {
            if (id == pedida) {
                return pedida;
            }
        }
        for (int id : coronaciones) {
            if (id == 5) {
                return 5;
            }
        }
        return coronaciones[0];
    }

    public static class Estado {

        boolean reyBlancoMovido;
        boolean reyNegroMovido;
        boolean torreBlancaIzqMovida;
        boolean torreBlancaDerMovida;
        boolean torreNegraIzqMovida;
        boolean torreNegraDerMovida;
        boolean[][] peonesMovidos;
        Map<Integer, EstadoParca> estadosParca;
    }

    private Map<Integer, EstadoParca> copiarEstadosParca() {
        Map<Integer, EstadoParca> copia = new HashMap<>();
        estadosParca.forEach((k, v) -> copia.put(k, v.copiar()));
        return copia;
    }

    public Estado guardarEstado() {
        Estado e = new Estado();
        e.reyBlancoMovido = reyBlancoMovido;
        e.reyNegroMovido = reyNegroMovido;
        e.torreBlancaIzqMovida = torreBlancaIzqMovida;
        e.torreBlancaDerMovida = torreBlancaDerMovida;
        e.torreNegraIzqMovida = torreNegraIzqMovida;
        e.torreNegraDerMovida = torreNegraDerMovida;
        if (peonesMovidos != null) {
            e.peonesMovidos = copiarBooleanos(peonesMovidos);
        }
        e.estadosParca = copiarEstadosParca();
        return e;
    }

    public void restaurarEstado(Estado e) {
        reyBlancoMovido = e.reyBlancoMovido;
        reyNegroMovido = e.reyNegroMovido;
        torreBlancaIzqMovida = e.torreBlancaIzqMovida;
        torreBlancaDerMovida = e.torreBlancaDerMovida;
        torreNegraIzqMovida = e.torreNegraIzqMovida;
        torreNegraDerMovida = e.torreNegraDerMovida;
        if (e.peonesMovidos != null) {
            peonesMovidos = copiarBooleanos(e.peonesMovidos);
        }
        estadosParca.clear();
        if (e.estadosParca != null) {
            estadosParca.putAll(e.estadosParca);
        }
    }

    public void reiniciarEstado() {
        reyBlancoMovido = reyNegroMovido = false;
        torreBlancaIzqMovida = torreBlancaDerMovida = false;
        torreNegraIzqMovida = torreNegraDerMovida = false;
        estadosParca.clear();
        cacheJaque.clear();
        reiniciarRepeticiones();
    }

    public static int tipo(int p) {
        int id = Math.abs(p) % 1000;
        // La Hidra codifica sus bajas en el ID (970..980), pero externamente
        // sigue siendo el tipo 97 para que el resto del motor y la interfaz
        // la reconozcan como Hidra.
        return id >= 970 && id <= 980 ? 97 : id;
    }

    public static int extra(int p) {
        return Math.abs(p) / 1000;
    }

    public static int codificar(int id, int extra, int signo) {
        return signo * (id + 1000 * extra);
    }

    public static final int ZOMBI = 100;
    public static final int ID_MURO = 18;
    public static final int ID_RESORTERA = 19;
    public static final int ID_LAPIDA = 96;
    public static final int ID_CUERPO_DRAGON = 93;
    public static final int ID_DRAGON = 94;
    public static final int DRAGON_MOVIMIENTOS_SALTO = 10;

    private static final int[] POOL_ZOMBI_NORMAL = {1, 3, 4, 6, 7, 8, 12};
    private static final int[] POOL_ZOMBI_EVENTO = {2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 14, 15, 16, 17, 19, 20, 21, 22, 23, 24,
        25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 97, 98, 99, 100, 200};
    private static final int[] POOL_PROMOCION_ZOMBI = {3, 4, 6, 7, 8, 12, 14, 16, 17};

    public static boolean esZombi(int p) {
        int t = tipo(p);
        return p != 0 && t > ZOMBI && t < 200;
    }

    public static void registrarTipos(int[][] tab, java.util.Set<Integer> destino) {
        if (tab == null) {
            return;
        }
        for (int[] fila : tab) {
            for (int p : fila) {
                if (p != 0 && tipo(p) != ID_CUERPO_DRAGON) {
                    destino.add(tipoBase(tipo(p)));
                }
            }
        }
    }

    public static int tipoBase(int t) {
        return t > ZOMBI && t < 200 ? Piezas.baseDeZombi(t) : t;
    }

    private static final int[] TIPO_MOV = construirMov();

    private static int[] construirMov() {
        int[] r = new int[301];
        for (int c = 0; c < r.length; c++) {
            r[c] = calcularMov(c);
        }
        return r;
    }

    private static int calcularMov(int t) {
        if (t == 190) {
            return 200;
        }
        int b = tipoBase(t);
        if (b >= 201 && b <= 300) {
            return 1;
        }
        Pieza p = Piezas.get(b);
        if (p == null) {
            return b;
        }
        Integer vm = p.getVarianteMovimiento();
        return vm != null ? vm : Piezas.familiaDe(b);
    }

    public static int tipoMov(int t) {
        return t >= 0 && t < TIPO_MOV.length ? TIPO_MOV[t] : t;
    }

    public static int zombiDe(int pieza, int signo) {
        int t = tipo(pieza);
        if (t >= 201 && t <= 300) {
            t = 1;
        }
        int tz = t > ZOMBI && t != 200 ? t : Piezas.codigoZombi(t);
        return codificar(tz, extra(pieza), signo);
    }

    public static boolean esBloqueador(int p) {
        int t = tipo(p);
        return p != 0 && (t == 13 || t == ID_MURO || t == ID_LAPIDA);
    }

    private static final int H_PEON = 1;
    private static final int H_TORRE = 1 << 1;
    private static final int H_ALFIL = 1 << 2;
    private static final int H_CABALLO = 1 << 3;
    private static final int H_ELEFANTE = 1 << 4;
    private static final int H_CAMPEON = 1 << 5;
    private static final int H_CANON = 1 << 6;
    private static final int H_CAMELLO = 1 << 7;
    private static final int H_NIGHTRIDER = 1 << 8;
    private static final int H_CEBRA = 1 << 9;
    private static final int H_JIRAFA = 1 << 10;
    private static final int H_RESORTERA = 1 << 11;
    private static final int H_VISIR = 1 << 12;
    private static final int H_GENERAL = 1 << 13;
    private static final int H_MAQUINA = 1 << 14;
    private static final int H_HEROE = 1 << 15;
    private static final int H_PASTOR = 1 << 16;
    private static final int H_LOBO = 1 << 17;
    private static final int H_GRIFO = 1 << 18;
    private static final int H_UNICORNIO_VARIABLE = 1 << 19;
    private static final int H_UNICORNIO_FIJO = 1 << 20;

    private static final int[] PIEZA_DE_HABILIDAD = {
        1, 2, 4, 3, 6, 7, 9, 14, 15,
        16, 17, 19, 22, 21, 23, 37, 34, 36,
        41, 39, 40
    };

    /*
     * La Hidra conserva las habilidades completas en extra(p). El contador
     * de bajas se almacena en el ID interno 970..980. tipo() normaliza esos
     * códigos y expone siempre el tipo 97 al resto del programa.
     * Esto evita el desbordamiento de int y deja espacio para habilidades
     * adicionales, incluidas las dos variantes de Unicornio.
     */
    private static final int HIDRA_ID_BASE = 970;

    private static int codificarHidra(int habilidades, int bajas, int signo) {
        int contador = Math.max(0, Math.min(HIDRA_BAJAS_INMUNE, bajas));
        return codificar(HIDRA_ID_BASE + contador, habilidades, signo);
    }

    /**
     * Equivalencias de movimiento para Mimic e Hidra.
     * Formato: {ID de la pieza capturada, ID de la pieza cuyos movimientos hereda}.
     * Si una pieza no aparece aquí, utiliza sus propios movimientos.
     * Peones y muros se excluyen automáticamente, aunque se añadan por error.
     */
    private static final int[][] PIEZAS_COPIABLES = {
        {ID_DRAGON, 5},
        {99, 5}
    };

    private static boolean esPiezaNoCopiable(int t) {
        int base = tipoBase(t);
        if (base == ID_CUERPO_DRAGON || base == 13 || base == ID_LAPIDA) {
            return true;
        }
        Pieza pieza = Piezas.get(base);
        if (pieza == null || pieza.getTipo() == null) {
            return false;
        }
        String categoria = pieza.getTipo();
        return categoria.contains("Peón") || categoria.contains("Muro");
    }

    private static int movimientoCopiable(int t) {
        t = tipoBase(t);
        if (esPiezaNoCopiable(t)) {
            return 0;
        }
        for (int[] equivalencia : PIEZAS_COPIABLES) {
            if (equivalencia != null && equivalencia.length >= 2 && equivalencia[0] == t) {
                int movimiento = tipoBase(equivalencia[1]);
                return esPiezaNoCopiable(movimiento) ? 0 : movimiento;
            }
        }
        return t;
    }

    private static int habilidadesDeTipo(int t) {
        int movimiento = movimientoCopiable(t);
        if (movimiento == 0) {
            return 0;
        }
        return habilidadesDeMovimiento(movimiento);
    }

    private static int habilidadesDeMovimiento(int t) {
        return switch (t) {
            case 1, 201 ->
                H_PEON;

            case 2 ->
                H_TORRE;
            case 3 ->
                H_CABALLO;
            case 4 ->
                H_ALFIL;

            case 5 ->
                H_TORRE | H_ALFIL;

            case 6 ->
                H_ELEFANTE | H_VISIR;

            case 7 ->
                H_CAMPEON | H_MAQUINA;

            case 8 ->
                H_CABALLO | H_VISIR | H_GENERAL;

            case 9 ->
                H_CANON;

            case 10, 99 ->
                H_TORRE | H_ALFIL | H_CABALLO | H_LOBO;

            case 14 ->
                H_CAMELLO;

            case 15 ->
                H_NIGHTRIDER | H_CABALLO;

            case 16 ->
                H_CEBRA;

            case 17 ->
                H_JIRAFA | H_CABALLO;

            case 19 ->
                H_RESORTERA;

            case 20, 31, 100, 200 ->
                H_GENERAL | H_VISIR;

            case 21 ->
                H_GENERAL;
            case 22 ->
                H_VISIR;

            case 23 ->
                H_MAQUINA;

            case 32 ->
                H_ALFIL | H_CABALLO;

            case 33 ->
                H_TORRE | H_CABALLO;

            case 34 ->
                H_VISIR | H_GENERAL | H_PASTOR;

            case 36 ->
                H_LOBO;

            case 37 ->
                H_VISIR | H_GENERAL | H_HEROE;

            case 95 ->
                H_VISIR | H_GENERAL;

            case 38 ->
                H_TORRE | H_ALFIL;

            case 39 ->
                H_UNICORNIO_VARIABLE;

            case 40 ->
                H_UNICORNIO_FIJO;

            case 41 ->
                H_GRIFO;

            case ID_DRAGON ->
                H_TORRE | H_ALFIL | H_LOBO;

            case 98 ->
                H_PEON;

            default ->
                t >= 202 && t <= 300 ? H_PEON : 0;
        };
    }

    public static final int HIDRA_BAJAS_INMUNE = 10;

    public static int hidraConPasoDeRey(int signo) {
        return codificarHidra(H_VISIR | H_GENERAL, 0, signo);
    }

    public static int hidraConMascara(int habilidades, int signo) {
        return codificarHidra(habilidades, 0, signo);
    }

    public static int hidraMascara(int p) {
        int idInterno = Math.abs(p) % 1000;
        if (idInterno >= HIDRA_ID_BASE && idInterno <= HIDRA_ID_BASE + HIDRA_BAJAS_INMUNE) {
            return extra(p);
        }
        // Compatibilidad con tableros creados con el empaquetado anterior.
        return (extra(p) & 0x1FFFF) << 1;
    }

    public static int hidraBajas(int p) {
        int idInterno = Math.abs(p) % 1000;
        if (idInterno >= HIDRA_ID_BASE && idInterno <= HIDRA_ID_BASE + HIDRA_BAJAS_INMUNE) {
            return idInterno - HIDRA_ID_BASE;
        }
        return (extra(p) >>> 17) & 0xF;
    }

    public static boolean hidraInmune(int p) {
        return tipo(p) == 97 && hidraBajas(p) >= HIDRA_BAJAS_INMUNE;
    }

    private static int habilidadesDe(int caida) {
        int ct = tipoBase(tipo(caida));
        if (esPiezaNoCopiable(ct)) {
            return 0;
        }
        if (ct >= 25 && ct <= ID_ELEFANTE_XIANGQI) {
            ct = Piezas.familiaDe(ct);
        }
        return switch (ct) {
            case 97 ->
                hidraMascara(caida);
            case 98 ->
                H_PEON | extra(caida);
            default ->
                habilidadesDeTipo(ct);
        };
    }

    public static String insigniaPropia(int pieza) {
        int t = tipo(pieza);
        if (t > 100 && t < 200) {
            t = Piezas.baseDeZombi(t);
        } else if (t > 201 && t <= 300) {
            t -= 200;
        }
        Pieza p = Piezas.get(t);
        return p == null ? null : p.getInsignia();
    }

    public static String[] insignias(int pieza) {
        int t = tipo(pieza);
        if (pieza == 0) {
            return null;
        }
        String propia = insigniaPropia(pieza);
        if (t >= 202 && t <= 300) {
            return propia == null ? new String[]{"P"} : new String[]{propia, "P"};
        }
        if (propia != null) {
            return new String[]{propia};
        }
        if (t != 97 && t != 98) {
            return null;
        }
        int m = t == 97 ? hidraMascara(pieza) : extra(pieza);
        List<Integer> adquiridas = new ArrayList<>();
        for (int b = 1; b < PIEZA_DE_HABILIDAD.length; b++) {
            if ((m & (1 << b)) != 0) {
                adquiridas.add(PIEZA_DE_HABILIDAD[b]);
            }
        }
        if (adquiridas.isEmpty()) {
            return t == 98 || (m & H_PEON) != 0 ? new String[]{"P"} : null;
        }
        List<Integer> ids = Traslapes.resumir(adquiridas);
        ids.sort((a, b) -> valorInsignia(b) - valorInsignia(a));
        String[] res = new String[Math.min(5, ids.size())];
        for (int i = 0; i < res.length; i++) {
            String texto = insigniaPropia(ids.get(i));
            res[i] = texto != null ? texto : Piezas.get(ids.get(i)).getNotacion();
        }
        return res;
    }

    /**
     * Insignias visibles para una pieza situada en una casilla concreta.
     */
    public String[] insigniasEnCasilla(int pieza, int fila, int col, int columnas) {
        if (pieza == 0) {
            return null;
        }
        if (tipo(pieza) != 95) {
            return insignias(pieza);
        }
        EstadoParca estado = estadosParca.get(fila * columnas + col);
        if (estado == null || estado.almas.isEmpty()) {
            return null;
        }
        int cantidad = Math.min(5, estado.almas.size());
        String[] visibles = new String[cantidad];
        // La cola se dibuja de izquierda a derecha, por eso se invierte:
        // el alma más próxima a salir queda en el extremo derecho.
        for (int i = 0; i < cantidad; i++) {
            int alma = estado.almas.get(cantidad - 1 - i);
            Pieza piezaAlma = Piezas.get(tipo(alma));
            String propia = insigniaPropia(alma);
            visibles[i] = propia != null ? propia : piezaAlma == null ? "?" : piezaAlma.getNotacion();
        }
        return visibles;
    }

    private static int valorInsignia(int id) {
        try {
            return Integer.parseInt(Piezas.get(id).getValor().trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private static void registrarBaja(int[][] tab, int caida) {
        int ct = tipo(caida);
        if (caida == 0 || esBloqueador(caida) || (esRealTipo(ct) && tipoBase(ct) != 34)) {
            return;
        }
        int signo = caida > 0 ? 1 : -1;
        int habilidades = habilidadesDe(caida);
        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab[i].length; j++) {
                int p = tab[i][j];
                if (p != 0 && tipo(p) == 97 && p * signo > 0) {
                    int bajas = Math.min(HIDRA_BAJAS_INMUNE, hidraBajas(p) + 1);
                    int mascara = hidraMascara(p) | habilidades;
                    tab[i][j] = codificarHidra(mascara, bajas, signo);
                }
            }
        }
    }

    public boolean esDuck(int pieza) {
        return esBloqueador(pieza);
    }

    private static boolean enemigo(int valor, int signo) {
        return valor != 0 && !esBloqueador(valor) && valor * signo < 0 && !hidraInmune(valor);
    }

    private static boolean libreOEnemigo(int valor, int signo) {
        return valor == 0 || enemigo(valor, signo);
    }

    private static int valorHabilidades(int mascara) {
        int v = 0;
        for (int b = 1; b < PIEZA_DE_HABILIDAD.length; b++) {
            if ((mascara & (1 << b)) != 0) {
                v += valorPieza(PIEZA_DE_HABILIDAD[b]);
            }
        }
        if ((mascara & (H_TORRE | H_ALFIL)) == (H_TORRE | H_ALFIL)) {
            v += Math.max(0, valorPieza(5) - valorPieza(2) - valorPieza(4));
        }
        return v;
    }

    public static int valorPieza(int pieza) {
        int t = tipo(pieza);

        if (t == 190 || t == 191) {
            return 270;
        }

        if (t > ZOMBI && t < 200) {
            return valorPieza(
                    codificar(Piezas.baseDeZombi(t), extra(pieza), 1)
            ) * 9 / 10;
        }

        if (t >= 25 && t <= 30) {
            return valorPieza(
                    codificar(Piezas.familiaDe(t), extra(pieza), 1)
            );
        }

        if (t >= 201 && t <= 300) {
            return 100;
        }

        return switch (t) {

            case ID_CUERPO_DRAGON ->
                0;

            case ID_DRAGON ->
                1300;

            case 97 -> {
                int v = 900 + valorHabilidades(hidraMascara(pieza)) / 2;

                if ((hidraMascara(pieza) & H_PEON) != 0) {
                    v += 50;
                }

                if (hidraInmune(pieza)) {
                    v += 600;
                }

                yield v;
            }

            case 98 ->
                900 + valorHabilidades(extra(pieza)) * 2 / 5;

            case 99 ->
                1200 + (extra(pieza) >= 5 ? 150 : 0);

            default -> {
                String valorTexto = Piezas.get(t).getValor();

                if (valorTexto == null || valorTexto.equals("???")) {
                    yield 0;
                }

                if (valorTexto.equals("∞")) {
                    yield 20000;
                }

                yield (int) Math.round(
                Double.parseDouble(valorTexto) * 100
                );
            }
        };
    }

    public static String nombrePieza(int pieza) {
        int t = tipo(pieza);
        Pieza p = Piezas.get(t);
        if (p == null) {
            return "pieza";
        }
        return p.getNombre();
    }

    public int[][] copiarTablero(int[][] original) {
        int[][] copia = new int[original.length][original[0].length];
        for (int i = 0; i < original.length; i++) {
            System.arraycopy(original[i], 0, copia[i], 0, original[i].length);
        }
        return copia;
    }

    private boolean[][] copiarBooleanos(boolean[][] original) {
        boolean[][] copia = new boolean[original.length][];
        for (int i = 0; i < original.length; i++) {
            copia[i] = original[i].clone();
        }
        return copia;
    }

    public void hacerMovimiento(int[][] tab, Movimiento m) {

        int pieza = tab[m.fromFila][m.fromCol];
        int destino = tab[m.toFila][m.toCol];

        int size = tab.length;
        int cols = tab[0].length;
        int signo = pieza > 0 ? 1 : -1;
        int t = tipo(pieza);
        int df = m.toFila - m.fromFila;
        int dc = m.toCol - m.fromCol;
        int tb = tipoBase(t);
        int capturaZombi = 0;

        if (t == ID_DRAGON) {
            moverDragon(tab, m, pieza, signo);
            return;
        }
        if (esPiezaDragon(destino) && destino * signo < 0) {
            destino = retirarDragon(tab, m.toFila, m.toCol);
        }

        if (puedeDisparar(pieza) && destino != 0 && enemigo(destino, signo) && esDisparo(tab, m)) {
            registrarBaja(tab, destino);
            tab[m.toFila][m.toCol] = 0;
            if (modoCementerio) {
                consecuenciaCaptura(tab, destino, pieza, signo, m.toFila, m.toCol);
            }
            return;
        }

        if (m.capturadas != null) {
            for (int i = 0; i + 1 < m.capturadas.length; i += 2) {
                int cf = m.capturadas[i], cc = m.capturadas[i + 1];
                if (tab[cf][cc] != 0) {
                    int capturada = tab[cf][cc];
                    boolean eraDragon = esPiezaDragon(capturada);
                    if (eraDragon) {
                        capturada = retirarDragon(tab, cf, cc);
                    }
                    if (t == 95 && !eraDragon && enemigo(capturada, signo)) {
                        int clave = m.fromFila * cols + m.fromCol;
                        EstadoParca estado = estadosParca.computeIfAbsent(clave, k -> new EstadoParca());
                        boolean yaTeniaAlmas = !estado.almas.isEmpty();
                        estado.almas.add(capturada);
                        if (yaTeniaAlmas) {
                            estado.contador++;
                        } else {
                            estado.contador = 0;
                        }
                    }
                    registrarBaja(tab, capturada);
                    tab[cf][cc] = 0;
                }
            }
            if (t == 95 || (m.fromFila == m.toFila && m.fromCol == m.toCol)) {
                return;
            }
        } else if ((tb == 11 || tb == 12) && Math.abs(df) >= 2 && Math.abs(df) == Math.abs(dc)) {
            int sf = Integer.signum(df), sc = Integer.signum(dc);
            int f = m.fromFila + sf, c = m.fromCol + sc;
            while (f != m.toFila || c != m.toCol) {
                if (enemigo(tab[f][c], signo)) {
                    registrarBaja(tab, tab[f][c]);
                    tab[f][c] = 0;
                }
                f += sf;
                c += sc;
            }
        }

        if (t == 100 && df == 0 && Math.abs(dc) == 2) {

            int filaBase = (pieza > 0) ? size - 1 : 0;

            if (dc == 2) {
                tab[filaBase][m.toCol] = pieza;
                tab[filaBase][m.toCol - 1] = (pieza > 0) ? 2 : -2;
                tab[filaBase][m.fromCol] = 0;
                tab[filaBase][cols - 1] = 0;
                if (pieza > 0) {
                    reyBlancoMovido = true;
                    torreBlancaDerMovida = true;
                } else {
                    reyNegroMovido = true;
                    torreNegraDerMovida = true;
                }
                return;
            }

            tab[filaBase][m.toCol] = pieza;
            tab[filaBase][m.toCol + 1] = (pieza > 0) ? 2 : -2;
            tab[filaBase][m.fromCol] = 0;
            tab[filaBase][0] = 0;
            if (pieza > 0) {
                reyBlancoMovido = true;
                torreBlancaIzqMovida = true;
            } else {
                reyNegroMovido = true;
                torreNegraIzqMovida = true;
            }
            return;
        }
        if (t == 100) {
            if (pieza > 0) {
                reyBlancoMovido = true;
            } else {
                reyNegroMovido = true;
            }
        }

        if (t == 2) {
            if (pieza > 0) {
                if (m.fromFila == size - 1 && m.fromCol == 0) {
                    torreBlancaIzqMovida = true;
                }
                if (m.fromFila == size - 1 && m.fromCol == cols - 1) {
                    torreBlancaDerMovida = true;
                }
            } else {
                if (m.fromFila == 0 && m.fromCol == 0) {
                    torreNegraIzqMovida = true;
                }
                if (m.fromFila == 0 && m.fromCol == cols - 1) {
                    torreNegraDerMovida = true;
                }
            }
        }

        if (tipo(destino) == 2) {
            if (m.toFila == size - 1 && m.toCol == 0) {
                torreBlancaIzqMovida = true;
            }
            if (m.toFila == size - 1 && m.toCol == cols - 1) {
                torreBlancaDerMovida = true;
            }
            if (m.toFila == 0 && m.toCol == 0) {
                torreNegraIzqMovida = true;
            }
            if (m.toFila == 0 && m.toCol == cols - 1) {
                torreNegraDerMovida = true;
            }
        }

        int nueva = pieza;

        if (t == 99) {
            int est = extra(pieza);
            boolean canon = false;
            int pf = 0, pc = 0;
            if (est >= 5 && (df == 0 || dc == 0)) {
                int sf = Integer.signum(df), sc = Integer.signum(dc);
                int f = m.fromFila + sf, c = m.fromCol + sc;
                int pantallas = 0;
                while (f != m.toFila || c != m.toCol) {
                    if (tab[f][c] != 0) {
                        pantallas++;
                        pf = f;
                        pc = c;
                    }
                    f += sf;
                    c += sc;
                }
                canon = pantallas == 1;
            }
            if (canon) {
                int sp = tab[pf][pc];
                if (enemigo(sp, signo) && !esReal(sp) && tipo(sp) != 97 && !esPiezaDragon(sp)) {
                    tab[pf][pc] = signo;
                }
                est = 0;
            } else {
                est = Math.min(5, est + 1);
            }
            nueva = codificar(99, est, signo);
        }

        if (t == 98 && destino != 0 && !esDuck(destino)) {
            nueva = codificar(98, extra(pieza) | habilidadesDe(destino), signo);
        }

        if (destino != 0 && !esDuck(destino) && destino * signo < 0) {
            registrarBaja(tab, destino);
            capturaZombi = destino;
        }

        tab[m.toFila][m.toCol] = nueva;
        tab[m.fromFila][m.fromCol] = 0;

        if (peonesMovidos != null) {
            boolean esPeon = tipoMov(t) == 1 || t == 97 || t == 98;

            peonesMovidos[m.toFila][m.toCol] = esPeon;
            peonesMovidos[m.fromFila][m.fromCol] = false;

            if (esPeon) {
                peonesMovidos[m.toFila][m.toCol] = true;
            }
        }

        if (t == 1) {
            if (enCoronacion(pieza, m, size)) {
                tab[m.toFila][m.toCol] = promocionEfectiva(m.promocion) * signo;
            }
        }
        if (t == 35) {
            if (enCoronacion(pieza, m, size)) {
                tab[m.toFila][m.toCol] = 36 * signo;
            }
        }

        if (t >= 201 && t <= 300) {
            if (enCoronacion(pieza, m, size)) {
                tab[m.toFila][m.toCol] = codificar(destinoCoronacionEspecial(t), 0, signo);
            }
        }

        if (t == 98) {
            if (enCoronacion(pieza, m, size)) {
                int mascara = extra(nueva) | H_TORRE | H_ALFIL;
                tab[m.toFila][m.toCol] = codificar(98, mascara, signo);
            }
        }

        if (tb == 11) {
            if (enCoronacion(pieza, m, size)) {
                tab[m.toFila][m.toCol] = (t == 11 ? 12 : ZOMBI + 12) * signo;
            }
        }

        if (t == ZOMBI + 1) {
            if (enCoronacion(pieza, m, size)) {
                int prom = m.promocion != 0 ? tipoBase(m.promocion) : 3;
                tab[m.toFila][m.toCol] = codificar(ZOMBI + prom, 0, signo);
            }
        }

        if (modoCementerio && capturaZombi != 0) {
            consecuenciaCaptura(tab, capturaZombi, pieza, signo, m.toFila, m.toCol);
        }

        if (t == 95) {
            int claveOrigen = m.fromFila * cols + m.fromCol;
            int claveDestino = m.toFila * cols + m.toCol;
            EstadoParca estado = estadosParca.remove(claveOrigen);
            if (estado != null && !estado.almas.isEmpty()) {
                estado.contador++;
                if (estado.contador >= 5) {
                    int alma = estado.almas.remove(0);
                    if (tab[m.fromFila][m.fromCol] == 0) {
                        tab[m.fromFila][m.fromCol] = Math.abs(alma) * signo;
                    }
                    estado.contador = 0;
                }
                if (!estado.almas.isEmpty()) {
                    estadosParca.put(claveDestino, estado);
                }
            }
        }
    }

    public static boolean esDragon(int p) {
        return tipo(p) == ID_DRAGON;
    }

    public static boolean esCuerpoDragon(int p) {
        return tipo(p) == ID_CUERPO_DRAGON;
    }

    public static boolean esPiezaDragon(int p) {
        int t = tipo(p);
        return t == ID_DRAGON || t == ID_CUERPO_DRAGON;
    }

    private static final int[] DRAGON_DF = {0, 0, 1, 1};
    private static final int[] DRAGON_DC = {0, 1, 0, 1};

    private static boolean enTablero(int[][] tab, int fila, int col) {
        return fila >= 0 && fila < tab.length && col >= 0 && col < tab[fila].length;
    }

    public static int[][] celdasDragon(int filaAncla, int colAncla) {
        return new int[][]{
            {filaAncla, colAncla}, {filaAncla, colAncla + 1},
            {filaAncla + 1, colAncla}, {filaAncla + 1, colAncla + 1}
        };
    }

    public static int[] anclaDragon(int[][] tab, int fila, int col) {
        if (!enTablero(tab, fila, col)) {
            return null;
        }
        int p = tab[fila][col];
        int t = tipo(p);
        if (t == ID_DRAGON) {
            return new int[]{fila, col};
        }
        if (t == ID_CUERPO_DRAGON) {
            int k = extra(p) & 3;
            return new int[]{fila - DRAGON_DF[k], col - DRAGON_DC[k]};
        }
        return null;
    }

    public static int contadorDragon(int p) {
        return esDragon(p) ? Math.min(DRAGON_MOVIMIENTOS_SALTO, extra(p)) : 0;
    }

    public static void colocarDragon(int[][] tab, int filaAncla, int colAncla, int signo, int contador) {
        int[][] celdas = celdasDragon(filaAncla, colAncla);
        for (int k = 0; k < 4; k++) {
            tab[celdas[k][0]][celdas[k][1]] = k == 0
                    ? codificar(ID_DRAGON, contador, signo)
                    : codificar(ID_CUERPO_DRAGON, k, signo);
        }
    }

    public static boolean cuerpoDragonCompleto(int[][] tab, int filaAncla, int colAncla) {
        if (!enTablero(tab, filaAncla, colAncla) || !esDragon(tab[filaAncla][colAncla])) {
            return false;
        }
        int signo = tab[filaAncla][colAncla] > 0 ? 1 : -1;
        int[][] celdas = celdasDragon(filaAncla, colAncla);
        for (int k = 1; k < 4; k++) {
            if (!enTablero(tab, celdas[k][0], celdas[k][1])
                    || tab[celdas[k][0]][celdas[k][1]] != codificar(ID_CUERPO_DRAGON, k, signo)) {
                return false;
            }
        }
        return true;
    }

    public static int retirarDragon(int[][] tab, int fila, int col) {
        int[] ancla = anclaDragon(tab, fila, col);
        if (ancla == null) {
            return 0;
        }
        int signo = tab[fila][col] > 0 ? 1 : -1;
        int canonica = enTablero(tab, ancla[0], ancla[1]) && esDragon(tab[ancla[0]][ancla[1]])
                ? tab[ancla[0]][ancla[1]]
                : codificar(ID_DRAGON, 0, signo);
        for (int[] c : celdasDragon(ancla[0], ancla[1])) {
            if (enTablero(tab, c[0], c[1]) && esPiezaDragon(tab[c[0]][c[1]])
                    && (tab[c[0]][c[1]] > 0) == (signo > 0)) {
                tab[c[0]][c[1]] = 0;
            }
        }
        return canonica;
    }

    private static final class Deslizamiento {

        final int fila;
        final int col;
        final List<int[]> frente;
        final List<int[]> capturas;

        Deslizamiento(int fila, int col, List<int[]> frente, List<int[]> capturas) {
            this.fila = fila;
            this.col = col;
            this.frente = frente;
            this.capturas = capturas;
        }
    }

    private int pasoDragon(int[][] tab, int signo, int nf, int nc, int d0, int d1,
            List<int[]> frente, List<int[]> capturas) {
        frente.clear();
        capturas.clear();
        if (nf < 0 || nc < 0 || nf + 1 >= tab.length || nc + 1 >= tab[nf].length) {
            return 0;
        }
        int filaFrente = d0 > 0 ? nf + 1 : nf;
        int colFrente = d1 > 0 ? nc + 1 : nc;
        boolean diagonal = d0 != 0 && d1 != 0;
        for (int[] celda : celdasDragon(nf, nc)) {
            int r = celda[0];
            int c = celda[1];
            boolean nueva = (d0 != 0 && r == filaFrente) || (d1 != 0 && c == colFrente);
            if (!nueva) {
                continue;
            }
            if (!dentro(tab, r, c)) {
                return 0;
            }
            boolean esquina = r == filaFrente && c == colFrente;
            int v = tab[r][c];
            if (v == 0) {
                if (!diagonal || esquina) {
                    frente.add(new int[]{r, c});
                }
                continue;
            }
            if (enemigo(v, signo) && (!diagonal || esquina)) {
                frente.add(new int[]{r, c});
                capturas.add(new int[]{r, c});
                continue;
            }
            return 0;
        }
        return capturas.isEmpty() ? 1 : 2;
    }

    private List<Deslizamiento> deslizamientosDragon(int[][] tab, int fila, int col, int signo) {
        List<Deslizamiento> res = new ArrayList<>();
        List<int[]> frente = new ArrayList<>();
        List<int[]> capturas = new ArrayList<>();
        for (int[] d : D_DAMA) {
            int nf = fila;
            int nc = col;
            while (true) {
                nf += d[0];
                nc += d[1];
                int r = pasoDragon(tab, signo, nf, nc, d[0], d[1], frente, capturas);
                if (r == 0) {
                    break;
                }
                res.add(new Deslizamiento(nf, nc, new ArrayList<>(frente), new ArrayList<>(capturas)));
                if (r == 2) {
                    break;
                }
            }
        }
        return res;
    }

    private List<int[]> capturasDeslizamiento(int[][] tab, int fila, int col, int nf, int nc, int signo) {
        int df = nf - fila;
        int dc = nc - col;
        if ((df == 0 && dc == 0) || (df != 0 && dc != 0 && Math.abs(df) != Math.abs(dc))) {
            return null;
        }
        int d0 = Integer.signum(df);
        int d1 = Integer.signum(dc);
        int k = Math.max(Math.abs(df), Math.abs(dc));
        List<int[]> frente = new ArrayList<>();
        List<int[]> capturas = new ArrayList<>();
        int af = fila;
        int ac = col;
        for (int s = 1; s <= k; s++) {
            af += d0;
            ac += d1;
            int r = pasoDragon(tab, signo, af, ac, d0, d1, frente, capturas);
            if (r == 0 || (r == 2 && s < k)) {
                return null;
            }
        }
        return capturas;
    }

    public boolean esSaltoDragon(int[][] tab, Movimiento m) {
        int pieza = tab[m.fromFila][m.fromCol];
        if (!esDragon(pieza)) {
            return false;
        }
        return capturasDeslizamiento(tab, m.fromFila, m.fromCol, m.toFila, m.toCol, pieza > 0 ? 1 : -1) == null;
    }

    public List<int[]> capturasDragon(int[][] tab, Movimiento m) {
        int pieza = tab[m.fromFila][m.fromCol];
        if (!esDragon(pieza)) {
            return new ArrayList<>();
        }
        List<int[]> c = capturasDeslizamiento(tab, m.fromFila, m.fromCol, m.toFila, m.toCol, pieza > 0 ? 1 : -1);
        return c == null ? new ArrayList<>() : c;
    }

    private boolean espacioLibreDragon(int[][] tab, int fila, int col) {
        for (int[] c : celdasDragon(fila, col)) {
            if (!dentro(tab, c[0], c[1]) || tab[c[0]][c[1]] != 0) {
                return false;
            }
        }
        return true;
    }

    private void destinosDragon(List<int[]> out, int[][] tab, int fila, int col, int signo, boolean conSalto) {
        Set<Integer> vistos = new java.util.HashSet<>();
        for (Deslizamiento d : deslizamientosDragon(tab, fila, col, signo)) {
            out.add(new int[]{d.fila, d.col});
            vistos.add(d.fila * 1000 + d.col);
        }
        if (!conSalto) {
            return;
        }
        for (int f = 0; f + 1 < tab.length; f++) {
            for (int c = 0; c + 1 < tab[f].length; c++) {
                if ((f == fila && c == col) || vistos.contains(f * 1000 + c)) {
                    continue;
                }
                if (espacioLibreDragon(tab, f, c)) {
                    out.add(new int[]{f, c});
                }
            }
        }
    }

    private List<int[]> ataquesDragon(int[][] tab, int fila, int col) {
        List<int[]> res = new ArrayList<>();
        int signo = tab[fila][col] > 0 ? 1 : -1;
        for (Deslizamiento d : deslizamientosDragon(tab, fila, col, signo)) {
            res.addAll(d.frente);
        }
        return res;
    }

    private void moverDragon(int[][] tab, Movimiento m, int pieza, int signo) {
        List<int[]> capturas = capturasDeslizamiento(tab, m.fromFila, m.fromCol, m.toFila, m.toCol, signo);
        boolean salto = capturas == null;
        int contador = contadorDragon(pieza);
        retirarDragon(tab, m.fromFila, m.fromCol);
        if (!salto) {
            for (int[] cap : capturas) {
                int v = tab[cap[0]][cap[1]];
                if (v == 0) {
                    continue;
                }
                int caida = esPiezaDragon(v) ? retirarDragon(tab, cap[0], cap[1]) : v;
                registrarBaja(tab, caida);
                tab[cap[0]][cap[1]] = 0;
                if (modoCementerio) {
                    consecuenciaCaptura(tab, caida, pieza, signo, cap[0], cap[1]);
                }
            }
        }
        colocarDragon(tab, m.toFila, m.toCol, signo,
                salto ? 0 : Math.min(DRAGON_MOVIMIENTOS_SALTO, contador + 1));
        if (peonesMovidos != null) {
            peonesMovidos[m.toFila][m.toCol] = false;
            peonesMovidos[m.fromFila][m.fromCol] = false;
        }
    }

    public static int cuadranteDragon(int pieza) {
        int t = tipo(pieza);
        if (t == ID_DRAGON) {
            return 0;
        }
        if (t == ID_CUERPO_DRAGON) {
            return extra(pieza) & 3;
        }
        return -1;
    }

    public static String fenDragon(int pieza) {
        if (esCuerpoDragon(pieza)) {
            return "=";
        }
        return (pieza > 0 ? "Dr" : "dr") + "[" + contadorDragon(pieza) + "]";
    }

    public static void expandirDragones(int[][] tab) {
        for (int f = 0; f < tab.length; f++) {
            for (int c = 0; c < tab[f].length; c++) {
                int p = tab[f][c];
                if (!esDragon(p)) {
                    continue;
                }
                if (f + 1 >= tab.length || c + 1 >= tab[f].length) {
                    throw new IllegalArgumentException("El Dragón de la casilla {" + (f + 1) + ", " + (c + 1)
                            + "} no cabe en el tablero: necesita un espacio de 2×2 hacia abajo y a la derecha");
                }
                int[][] celdas = celdasDragon(f, c);
                for (int k = 1; k < 4; k++) {
                    if (tab[celdas[k][0]][celdas[k][1]] != 0) {
                        throw new IllegalArgumentException("El Dragón de la casilla {" + (f + 1) + ", " + (c + 1)
                                + "} necesita libres las casillas {" + (celdas[k][0] + 1) + ", " + (celdas[k][1] + 1) + "}");
                    }
                }
                colocarDragon(tab, f, c, p > 0 ? 1 : -1, 0);
            }
        }
    }

    private static String casillaDragon(int[][] tab, int fila, int col) {
        return "" + (char) ('a' + col) + (tab.length - fila);
    }

    public String notacionDragon(int[][] tab, Movimiento m) {
        int pieza = tab[m.fromFila][m.fromCol];
        boolean salto = esSaltoDragon(tab, m);
        boolean captura = !salto && !capturasDragon(tab, m).isEmpty();
        String origen = "(" + casillaDragon(tab, m.fromFila + 1, m.fromCol) + "-" + casillaDragon(tab, m.fromFila, m.fromCol + 1) + ")";
        String destino = "(" + casillaDragon(tab, m.toFila + 1, m.toCol) + "-" + casillaDragon(tab, m.toFila, m.toCol + 1) + ")";
        String union = salto ? "~" : captura ? "x" : "-";
        return Piezas.get(ID_DRAGON).getNotacion() + origen + union + destino;
    }

    private void consecuenciaCaptura(int[][] tab, int caida, int capturador, int signo, int filaCaptura, int colCaptura) {
        if (esPiezaDragon(caida)) {
            return;
        }
        if (esZombi(capturador)) {
            engendrarZombiCaptura(tab, caida, signo, filaCaptura, colCaptura);
        } else {
            resucitarPieza(tab, caida, colCaptura);
        }
    }

    public void iniciarEstadoPeones(int[][] tab) {
        peonesMovidos = new boolean[tab.length][tab[0].length];
    }

    /**
     * Usado por el modo multijugador: cada vista rotada trae su propia matriz
     * de "ya se movió".
     */
    public void establecerPeonesMovidos(boolean[][] movidos) {
        peonesMovidos = movidos;
    }

    private static boolean hayLapida(int[][] tab, int signo) {
        for (int[] fila : tab) {
            for (int p : fila) {
                if (p != 0 && tipo(p) == ID_LAPIDA && p * signo > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private void resucitarPieza(int[][] tab, int caida, int colCaptura) {
        if (caida == 0 || esZombi(caida) || esBloqueador(caida) || tableroInicial == null) {
            return;
        }
        int signoVictima = caida > 0 ? 1 : -1;
        if (!hayLapida(tab, signoVictima)) {
            return;
        }
        int size = tab.length;
        int cols = tab[0].length;
        int t = tipo(caida);
        int mejorFila = -1;
        int mejorCol = -1;
        int distancia = Integer.MAX_VALUE;
        for (int i = 0; i < tableroInicial.length && i < size; i++) {
            for (int j = 0; j < tableroInicial[i].length && j < cols; j++) {
                int p = tableroInicial[i][j];
                if (p != 0 && tipo(p) == t && p * signoVictima > 0 && tab[i][j] == 0 && !esVacia(i, j)) {
                    int d = Math.abs(j - colCaptura);
                    if (d < distancia) {
                        distancia = d;
                        mejorFila = i;
                        mejorCol = j;
                    }
                }
            }
        }
        if (mejorFila < 0) {
            int filaBase = filaBaseDe(t, signoVictima, size, cols);
            for (int j = 0; j < cols; j++) {
                if (tab[filaBase][j] == 0 && !esVacia(filaBase, j)) {
                    int d = Math.abs(j - colCaptura);
                    if (d < distancia) {
                        distancia = d;
                        mejorFila = filaBase;
                        mejorCol = j;
                    }
                }
            }
        }
        if (mejorFila >= 0) {
            colocarZombi(tab, mejorFila, mejorCol, zombiDe(caida, signoVictima));
        }
    }

    private int filaBaseDe(int t, int signo, int size, int cols) {
        int rey = -1;
        int homePieza = -1;
        for (int i = 0; i < tableroInicial.length && i < size; i++) {
            for (int j = 0; j < tableroInicial[i].length && j < cols; j++) {
                int p = tableroInicial[i][j];
                if (p != 0 && p * signo > 0) {
                    if (tipo(p) == t && homePieza < 0) {
                        homePieza = i;
                    }
                    if (tipo(p) == 100 && rey < 0) {
                        rey = i;
                    }
                }
            }
        }
        if (homePieza >= 0) {
            return homePieza;
        }
        if (rey >= 0) {
            return rey;
        }
        return signo > 0 ? size - 1 : 0;
    }

    private void engendrarZombiCaptura(int[][] tab, int caida, int signo, int filaCaptura, int colCaptura) {
        int size = tab.length;
        int cols = tab[0].length;
        int fila = size - 1 - filaCaptura;
        int mejor = -1;
        int distancia = Integer.MAX_VALUE;
        for (int c = 0; c < cols; c++) {
            if (tab[fila][c] == 0 && !esVacia(fila, c)) {
                int d = Math.abs(c - colCaptura);
                if (d < distancia) {
                    distancia = d;
                    mejor = c;
                }
            }
        }
        if (mejor >= 0) {
            colocarZombi(tab, fila, mejor, zombiDe(caida, signo));
        }
    }

    private static void colocarZombi(int[][] tab, int fila, int col, int zombi) {
        int signo = zombi > 0 ? 1 : -1;
        if (tipo(zombi) == ZOMBI + 1 && ((signo > 0 && fila == 0) || (signo < 0 && fila == tab.length - 1))) {
            zombi = codificar(ZOMBI + 3, 0, signo);
        }
        tab[fila][col] = zombi;
    }

    int generarEspera = 0;

    public List<int[]> generarZombiesLapidas(int[][] tab, int signo, boolean evento, java.util.Random azar) {

        List<int[]> creados = new ArrayList<>();
        if (generarEspera <= 2 && modoCementerio == true) {

            generarEspera++;

        } else {
            int size = tab.length;
            int cols = tab[0].length;
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < cols; j++) {
                    int p = tab[i][j];
                    if (p == 0 || tipo(p) != ID_LAPIDA || p * signo < 0) {
                        continue;
                    }
                    List<int[]> libres = new ArrayList<>();
                    for (int di = -1; di <= 1; di++) {
                        for (int dj = -1; dj <= 1; dj++) {
                            int x = i + di, y = j + dj;
                            if ((di != 0 || dj != 0) && dentro(tab, x, y) && tab[x][y] == 0) {
                                libres.add(new int[]{x, y});
                            }
                        }
                    }
                    if (libres.isEmpty()) {
                        continue;
                    }
                    if (evento) {
                        for (int[] c : libres) {
                            int id = POOL_ZOMBI_EVENTO[azar.nextInt(POOL_ZOMBI_EVENTO.length)];
                            colocarZombi(tab, c[0], c[1], codificar(ZOMBI + id, 0, signo));
                            creados.add(c);
                        }
                    } else {
                        int[] c = libres.get(azar.nextInt(libres.size()));
                        int id = POOL_ZOMBI_NORMAL[azar.nextInt(POOL_ZOMBI_NORMAL.length)];
                        colocarZombi(tab, c[0], c[1], codificar(ZOMBI + id, 0, signo));
                        creados.add(c);
                    }
                }
            }
            generarEspera = 0;
        }
        return creados;
    }

    public static String letraNotacion(int pieza) {
        Pieza d = Piezas.get(tipo(pieza));
        return d != null && d.getNotacion() != null ? d.getNotacion() : "";
    }

    public static String marcasCambios(int[][] antes, int[][] despues, Movimiento m) {
        if (antes == null || despues == null) {
            return "";
        }
        if (m != null) {
            int p = antes[m.fromFila][m.fromCol];
            if (tipo(p) == 100 && m.fromFila == m.toFila && Math.abs(m.toCol - m.fromCol) == 2) {
                return "";
            }
        }
        int size = despues.length;
        int cols = despues[0].length;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < cols; j++) {
                if (m != null && i == m.toFila && j == m.toCol) {
                    continue;
                }
                int d = despues[i][j];
                int a = antes[i][j];
                if (d == 0 || tipo(d) == 13 || esPiezaDragon(d)) {
                    continue;
                }
                boolean nueva = a == 0 || tipo(a) != tipo(d) || (a > 0) != (d > 0);
                if (nueva) {
                    sb.append('@').append(letraNotacion(d)).append((char) ('a' + j)).append(size - i);
                }
            }
        }
        return sb.toString();
    }

    public static String insertarMarcas(String mov, String marcas) {
        if (marcas == null || marcas.isEmpty()) {
            return mov;
        }
        int d = mov.indexOf('θ');
        return d >= 0 ? mov.substring(0, d) + marcas + mov.substring(d) : mov + marcas;
    }

    public boolean esPromocionZombi(int[][] tab, Movimiento m) {
        int p = tab[m.fromFila][m.fromCol];
        return tipo(p) == ZOMBI + 1
                && ((p > 0 && m.toFila == 0) || (p < 0 && m.toFila == tab.length - 1));
    }

    public int promocionZombiAzar(java.util.Random azar) {
        return POOL_PROMOCION_ZOMBI[azar.nextInt(POOL_PROMOCION_ZOMBI.length)];
    }

    public boolean[][] zonaCoronacion;

    private boolean enCoronacion(int pieza, Movimiento m, int size) {
        if (zonaCoronacion != null) {
            return zonaCoronacion[m.toFila][m.toCol];
        }
        return (pieza > 0 && m.toFila == 0) || (pieza < 0 && m.toFila == size - 1);
    }

    public boolean esCoronacion(int[][] tab, Movimiento m) {
        int p = tab[m.fromFila][m.fromCol];
        int t = tipo(p);
        return t == 1
                && ((p > 0 && m.toFila == 0) || (p < 0 && m.toFila == tab.length - 1));
    }

    public static void validarCasillasGanadoras(int[][] casillas, int filas, int cols) {
        if (casillas == null) {
            return;
        }
        for (int[] c : casillas) {
            if (c == null || c.length != 2 || c[0] < 1 || c[0] > filas || c[1] < 1 || c[1] > cols) {
                throw new IllegalArgumentException("Casilla inválida: cada casilla debe ser {fila, columna} con fila entre 1 y "
                        + filas + " y columna entre 1 y " + cols);
            }
        }
    }

    public void establecerCasillasGanadoras(int[][] comun, int[][] blanca, int[][] negra, int filas, int cols) {
        validarCasillasGanadoras(comun, filas, cols);
        validarCasillasGanadoras(blanca, filas, cols);
        validarCasillasGanadoras(negra, filas, cols);
        metaBlanca = unirCasillas(comun, blanca);
        metaNegra = unirCasillas(comun, negra);
        tablasBlanca = null;
        tablasNegra = null;
    }

    public void establecerCasillasVacias(int[][] casillas, int filas, int cols) {
        casillasVacias = null;
        cacheJaque.clear();
        if (casillas == null) {
            return;
        }
        validarCasillasGanadoras(casillas, filas, cols);
        casillasVacias = new boolean[filas][cols];
        for (int[] c : casillas) {
            casillasVacias[c[0] - 1][c[1] - 1] = true;
        }
    }

    public boolean esVacia(int fila, int col) {
        return casillasVacias != null && fila >= 0 && fila < casillasVacias.length
                && col >= 0 && col < casillasVacias[fila].length && casillasVacias[fila][col];
    }

    private boolean dentro(int[][] tab, int fila, int col) {
        return fila >= 0 && fila < tab.length && col >= 0 && col < tab[fila].length && !esVacia(fila, col);
    }

    public void establecerCasillasTablas(int[][] comun, int[][] blanca, int[][] negra, int filas, int cols) {
        validarCasillasGanadoras(comun, filas, cols);
        validarCasillasGanadoras(blanca, filas, cols);
        validarCasillasGanadoras(negra, filas, cols);
        int[][] tb = unirCasillas(comun, blanca);
        int[][] tn = unirCasillas(comun, negra);
        for (int[][] lista : new int[][][]{tb, tn}) {
            if (lista == null) {
                continue;
            }
            for (int[] c : lista) {
                if (contiene(metaBlanca, c[0], c[1]) || contiene(metaNegra, c[0], c[1])) {
                    throw new IllegalArgumentException("La casilla {" + (c[0] + 1) + ", " + (c[1] + 1)
                            + "} no puede ser a la vez meta ganadora y casilla de tablas");
                }
            }
        }
        tablasBlanca = tb;
        tablasNegra = tn;
    }

    private static int[][] unirCasillas(int[][] a, int[][] b) {
        List<int[]> r = new ArrayList<>();
        for (int[][] lista : new int[][][]{a, b}) {
            if (lista == null) {
                continue;
            }
            for (int[] c : lista) {
                int[] x = {c[0] - 1, c[1] - 1};
                boolean repetida = false;
                for (int[] y : r) {
                    if (y[0] == x[0] && y[1] == x[1]) {
                        repetida = true;
                        break;
                    }
                }
                if (!repetida) {
                    r.add(x);
                }
            }
        }
        return r.isEmpty() ? null : r.toArray(new int[0][]);
    }

    private static boolean contiene(int[][] lista, int fila, int col) {
        if (lista == null) {
            return false;
        }
        for (int[] c : lista) {
            if (c[0] == fila && c[1] == col) {
                return true;
            }
        }
        return false;
    }

    public void establecerRio(int[][] casillas, int filas, int cols) {
        validarCasillasGanadoras(casillas, filas, cols);
        rio = unirCasillas(casillas, null);
    }

    public void establecerPalacios(int[][] blanca, int[][] negra, int[] piezas, int filas, int cols) {
        validarCasillasGanadoras(blanca, filas, cols);
        validarCasillasGanadoras(negra, filas, cols);
        palacioBlanca = unirCasillas(blanca, null);
        palacioNegra = unirCasillas(negra, null);
        piezasPalacio = piezas;
        List<int[]> centros = new ArrayList<>();
        for (int[][] palacio : new int[][][]{palacioBlanca, palacioNegra}) {
            if (palacio == null) {
                continue;
            }
            for (int[] c : palacio) {
                boolean centro = true;
                for (int df = -1; df <= 1 && centro; df++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        if (!contiene(palacio, c[0] + df, c[1] + dc)) {
                            centro = false;
                            break;
                        }
                    }
                }
                if (centro) {
                    centros.add(new int[]{c[0], c[1]});
                }
            }
        }
        centrosPalacio = centros.isEmpty() ? null : centros.toArray(new int[0][]);
    }

    public boolean esRio(int fila, int col) {
        return contiene(rio, fila, col);
    }

    public boolean esPalacio(boolean blancas, int fila, int col) {
        return contiene(blancas ? palacioBlanca : palacioNegra, fila, col);
    }

    public boolean haCruzadoRio(boolean blanco, int fila) {
        if (rio == null) {
            return false;
        }
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int[] c : rio) {
            min = Math.min(min, c[0]);
            max = Math.max(max, c[0]);
        }
        return blanco ? fila <= min : fila >= max;
    }

    private static boolean enLista(int[] lista, int t) {
        if (lista == null) {
            return false;
        }
        for (int x : lista) {
            if (x == t) {
                return true;
            }
        }
        return false;
    }

    private boolean saleDelPalacio(int[][] tab, Movimiento m) {
        int p = tab[m.fromFila][m.fromCol];
        if (!enLista(piezasPalacio, tipo(p))) {
            return false;
        }
        int[][] palacio = p > 0 ? palacioBlanca : palacioNegra;
        return palacio != null && !contiene(palacio, m.toFila, m.toCol);
    }

    public boolean piezasVoladorasEnfrentadas(int[][] tab) {
        if (piezaVoladora == null || piezaVoladora.length == 0) {
            return false;
        }
        for (int j = 0; j < tab[0].length; j++) {
            int previa = 0;
            for (int i = 0; i < tab.length; i++) {
                int p = tab[i][j];
                if (esVacia(i, j)) {
                    previa = 0;
                    continue;
                }
                if (p == 0) {
                    continue;
                }
                if (previa != 0 && previa * p < 0
                        && enLista(piezaVoladora, tipo(previa)) && enLista(piezaVoladora, tipo(p))) {
                    return true;
                }
                previa = p;
            }
        }
        return false;
    }

    public static final int REP_NADA = 0;
    public static final int REP_PIERDEN_BLANCAS = 1;
    public static final int REP_PIERDEN_NEGRAS = 2;
    public static final int REP_TABLAS = 3;

    private final List<String> repClaves = new ArrayList<>();
    private final List<Boolean> repMovioBlancas = new ArrayList<>();
    private final List<Boolean> repDioJaque = new ArrayList<>();

    public void reiniciarRepeticiones() {
        repClaves.clear();
        repMovioBlancas.clear();
        repDioJaque.clear();
    }

    public void registrarRepeticion(int[][] tab, boolean turnoBlancas) {
        if (!jaquePerpetuo) {
            return;
        }
        StringBuilder sb = new StringBuilder(tab.length * tab[0].length * 3 + 2);
        sb.append(turnoBlancas ? 'w' : 'b');
        for (int[] fila : tab) {
            for (int p : fila) {
                sb.append(p).append(',');
            }
        }
        repClaves.add(sb.toString());
        repMovioBlancas.add(!turnoBlancas);
        repDioJaque.add(enJaque(tab, turnoBlancas));
    }

    public int resultadoRepeticion() {
        int n = repClaves.size();
        if (!jaquePerpetuo || n < 5) {
            return REP_NADA;
        }
        String actual = repClaves.get(n - 1);
        int vistas = 0;
        int inicio = -1;
        for (int i = n - 1; i >= 0; i--) {
            if (repClaves.get(i).equals(actual)) {
                vistas++;
                if (vistas == 3) {
                    inicio = i;
                    break;
                }
            }
        }
        if (inicio < 0) {
            return REP_NADA;
        }
        boolean hayBlancas = false;
        boolean hayNegras = false;
        boolean blancasSiempre = true;
        boolean negrasSiempre = true;
        for (int i = inicio + 1; i < n; i++) {
            if (repMovioBlancas.get(i)) {
                hayBlancas = true;
                blancasSiempre &= repDioJaque.get(i);
            } else {
                hayNegras = true;
                negrasSiempre &= repDioJaque.get(i);
            }
        }
        boolean perpetuoBlancas = hayBlancas && blancasSiempre;
        boolean perpetuoNegras = hayNegras && negrasSiempre;
        if (perpetuoBlancas && perpetuoNegras) {
            return REP_TABLAS;
        }
        if (perpetuoBlancas) {
            return REP_PIERDEN_BLANCAS;
        }
        if (perpetuoNegras) {
            return REP_PIERDEN_NEGRAS;
        }
        return REP_NADA;
    }

    public boolean hayMeta() {
        return metaBlanca != null || metaNegra != null;
    }

    public boolean hayTablas() {
        return tablasBlanca != null || tablasNegra != null;
    }

    public boolean esMetaDe(boolean blancas, int fila, int col) {
        return contiene(blancas ? metaBlanca : metaNegra, fila, col);
    }

    public boolean esTablasDe(boolean blancas, int fila, int col) {
        return contiene(blancas ? tablasBlanca : tablasNegra, fila, col);
    }

    public boolean esCasillaTablas(int fila, int col) {
        return contiene(tablasBlanca, fila, col) || contiene(tablasNegra, fila, col);
    }

    public boolean puedeEntrar(int tipoPieza) {
        if (puedenEntrar == null) {
            return true;
        }
        for (int t : puedenEntrar) {
            if (t == tipoPieza) {
                return true;
            }
        }
        return false;
    }

    private boolean entradaProhibida(int[][] tab, Movimiento m) {
        return esCasillaTablas(m.toFila, m.toCol) && !puedeEntrar(tipo(tab[m.fromFila][m.fromCol]));
    }

    private static final boolean[] ES_REAL = construirReales();

    private static boolean[] construirReales() {
        boolean[] r = new boolean[301];
        for (int id : Piezas.getIds()) {
            Pieza p = Piezas.get(id);
            if (id >= 0 && id < r.length && p != null && p.getTipo().contains("Rey")) {
                r[id] = true;
            }
        }
        return r;
    }

    public static boolean esRealTipo(int t) {
        return t >= 0 && t < ES_REAL.length && ES_REAL[t];
    }

    public static boolean esReal(int pieza) {
        return esRealTipo(tipo(pieza));
    }

    public static boolean esPeonEspecial(int pieza) {
        int t = tipo(pieza);
        return t >= 201 && t <= 300;
    }

    public static int destinoCoronacionEspecial(int t) {
        if (t == 201) {
            return 20;
        }
        if (t == 300) {
            return 200;
        }
        return t - 200;
    }

    public static double escalaPieza(int pieza) {
        int t = tipo(pieza);
        return t >= 202 && t <= 300 ? 0.5 : 1.0;
    }

    public static int contarReales(int[][] tab, int signo) {
        int n = 0;
        for (int[] fila : tab) {
            for (int p : fila) {
                if (p * signo > 0 && esReal(p)) {
                    n++;
                }
            }
        }
        return n;
    }

    public static int tonoPieza(int pieza) {

        return 0;
    }

    public boolean reyLlegoACasillaGanadora(int[][] tab, Movimiento m, boolean jugador) {
        if (m == null || !hayMeta()) {
            return false;
        }
        int p = tab[m.toFila][m.toCol];
        if (p * (jugador ? 1 : -1) <= 0 || !esReal(p)) {
            return false;
        }
        return esMetaDe(jugador, m.toFila, m.toCol);
    }

    public boolean reyLlegoACasillaTablas(int[][] tab, Movimiento m, boolean jugador) {
        if (m == null || !hayTablas()) {
            return false;
        }
        if (tab[m.toFila][m.toCol] != (jugador ? 100 : -100)) {
            return false;
        }
        return esTablasDe(jugador, m.toFila, m.toCol);
    }

    public int[] marcoMeta(int fila, int col) {
        int[] marco = marcoDe(metaBlanca, metaNegra, 1, 2, fila, col);
        if (marco != null) {
            return marco;
        }
        return marcoDe(tablasBlanca, tablasNegra, 3, 4, fila, col);
    }

    private static int[] marcoDe(int[][] listaBlanca, int[][] listaNegra, int codBlanco, int codNegro, int fila, int col) {
        if (listaBlanca == null && listaNegra == null) {
            return null;
        }
        int[] marco = new int[8];
        boolean[][] lado = new boolean[3][4];
        boolean[][] esquina = new boolean[3][4];
        for (int k = 1; k <= 2; k++) {
            int[][] lista = k == 1 ? listaBlanca : listaNegra;
            if (!contiene(lista, fila, col)) {
                continue;
            }
            boolean arriba = contiene(lista, fila - 1, col);
            boolean derecha = contiene(lista, fila, col + 1);
            boolean abajo = contiene(lista, fila + 1, col);
            boolean izquierda = contiene(lista, fila, col - 1);
            lado[k][0] = !arriba;
            lado[k][1] = !derecha;
            lado[k][2] = !abajo;
            lado[k][3] = !izquierda;
            esquina[k][0] = arriba && izquierda && !contiene(lista, fila - 1, col - 1);
            esquina[k][1] = arriba && derecha && !contiene(lista, fila - 1, col + 1);
            esquina[k][2] = abajo && derecha && !contiene(lista, fila + 1, col + 1);
            esquina[k][3] = abajo && izquierda && !contiene(lista, fila + 1, col - 1);
        }
        boolean alguno = false;
        for (int i = 0; i < 4; i++) {
            marco[i] = codigoMarco(resolverColor(lado[1][i], lado[2][i], i == 0 || i == 1), codBlanco, codNegro);
            marco[4 + i] = codigoMarco(resolverColor(esquina[1][i], esquina[2][i], i == 0 || i == 1), codBlanco, codNegro);
            if (marco[i] != 0 || marco[4 + i] != 0) {
                alguno = true;
            }
        }
        return alguno ? marco : null;
    }

    private static int codigoMarco(int color, int codBlanco, int codNegro) {
        return color == 1 ? codBlanco : (color == 2 ? codNegro : 0);
    }

    private static int resolverColor(boolean blanco, boolean negro, boolean ganaBlanco) {
        if (blanco && negro) {
            return ganaBlanco ? 1 : 2;
        }
        if (blanco) {
            return 1;
        }
        return negro ? 2 : 0;
    }

    public boolean daJaque(int[][] tab, Movimiento m, boolean jugador) {
        int[][] copia = copiarTablero(tab);
        Estado estado = guardarEstado();
        hacerMovimiento(copia, m);
        boolean r = enJaque(copia, !jugador);
        restaurarEstado(estado);
        return r;
    }

    private boolean coronacionSinJaque(int[][] tab, Movimiento m, boolean jugador) {
        if (coronaciones == null || coronaciones.length <= 1 || !esCoronacion(tab, m)) {
            return false;
        }
        for (int id : coronaciones) {
            Movimiento v = new Movimiento(m.fromFila, m.fromCol, m.toFila, m.toCol, id);
            if (!daJaque(tab, v, jugador)) {
                return true;
            }
        }
        return false;
    }

    public List<Movimiento> generarMovimientosValidos(int[][] tab, boolean jugador) {

        if (modoDamas) {
            return generarMovimientosDamas(tab, jugador);
        }

        List<Movimiento> validos = new ArrayList<>();

        boolean conTablas = hayTablas();
        boolean conPalacios = piezasPalacio != null && (palacioBlanca != null || palacioNegra != null);

        for (Movimiento m : generarMovimientos(tab, jugador)) {

            if (conTablas && entradaProhibida(tab, m)) {
                continue;
            }
            if (conPalacios && saleDelPalacio(tab, m)) {
                continue;
            }

            int[][] copia = copiarTablero(tab);
            Estado estado = guardarEstado();

            hacerMovimiento(copia, m);

            if (!enJaque(copia, jugador) && !piezasVoladorasEnfrentadas(copia)) {
                if (!sinJaques || !enJaque(copia, !jugador) || coronacionSinJaque(tab, m, jugador)) {
                    validos.add(m);
                }
            }

            restaurarEstado(estado);
        }

        for (int f = 0; f < tab.length; f++) {
            for (int c = 0; c < tab[f].length; c++) {
                int pieza = tab[f][c];
                if (tipo(pieza) != 35 || (pieza > 0) != jugador) {
                    continue;
                }
                final int origenF = f, origenC = c;
                List<Movimiento> movimientosOveja = validos.stream()
                        .filter(m -> m.fromFila == origenF && m.fromCol == origenC).toList();
                boolean tieneSeguro = movimientosOveja.stream()
                        .anyMatch(m -> !casillaAmenazada(tab, m.toFila, m.toCol, jugador ? -1 : 1));
                if (tieneSeguro) {
                    validos.removeIf(m -> m.fromFila == origenF && m.fromCol == origenC
                            && casillaAmenazada(tab, m.toFila, m.toCol, jugador ? -1 : 1));
                }
            }
        }

        return validos;
    }

    private List<Movimiento> generarMovimientosDamas(int[][] tab, boolean jugador) {

        int n = tab.length;
        int cols = tab[0].length;
        int signo = jugador ? 1 : -1;
        List<Movimiento> capturas = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                int p = tab[i][j];
                if (p * signo <= 0) {
                    continue;
                }
                int t = tipo(p);
                if (t != 11 && t != 12) {
                    continue;
                }
                int[][] copia = copiarTablero(tab);
                copia[i][j] = 0;
                cadenasCaptura(copia, i, j, i, j, t == 12, signo, new boolean[n][cols],
                        new ArrayList<>(), new ArrayList<>(), capturas);
            }
        }

        List<Movimiento> res = new ArrayList<>();

        if (!capturas.isEmpty()) {
            int max = 0;
            for (Movimiento m : capturas) {
                max = Math.max(max, m.capturadas.length / 2);
            }
            java.util.Set<Integer> vistos = new java.util.HashSet<>();
            for (Movimiento m : capturas) {
                if (m.capturadas.length / 2 != max) {
                    continue;
                }
                int clave = ((m.fromFila * cols + m.fromCol) * n + m.toFila) * cols + m.toCol;
                if (vistos.add(clave)) {
                    res.add(m);
                }
            }
            return res;
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                int p = tab[i][j];
                if (p * signo <= 0 || (tipo(p) != 11 && tipo(p) != 12)) {
                    continue;
                }
                for (int[] d : movimientosLegales(tab, i, j)) {
                    res.add(new Movimiento(i, j, d[0], d[1]));
                }
            }
        }
        return res;
    }

    private void cadenasCaptura(int[][] t, int oi, int oj, int fila, int col, boolean corona, int signo,
            boolean[][] capt, List<int[]> cap, List<int[]> ruta, List<Movimiento> salida) {

        int n = t.length;
        int cols = t[0].length;
        boolean extendio = false;

        for (int[] d : D_ALFIL) {
            int x = fila + d[0], y = col + d[1];
            if (corona) {
                while (x >= 0 && x < n && y >= 0 && y < cols && t[x][y] == 0) {
                    x += d[0];
                    y += d[1];
                }
            }
            if (x < 0 || x >= n || y < 0 || y >= cols || capt[x][y] || !enemigo(t[x][y], signo)) {
                continue;
            }
            int x2 = x + d[0], y2 = y + d[1];
            while (x2 >= 0 && x2 < n && y2 >= 0 && y2 < cols && t[x2][y2] == 0) {
                extendio = true;
                capt[x][y] = true;
                cap.add(new int[]{x, y});
                ruta.add(new int[]{x2, y2});
                cadenasCaptura(t, oi, oj, x2, y2, corona, signo, capt, cap, ruta, salida);
                cap.remove(cap.size() - 1);
                ruta.remove(ruta.size() - 1);
                capt[x][y] = false;
                if (!corona) {
                    break;
                }
                x2 += d[0];
                y2 += d[1];
            }
        }

        if (!extendio && !cap.isEmpty()) {
            Movimiento m = new Movimiento(oi, oj, fila, col);
            m.capturadas = aplanar(cap);
            m.ruta = aplanar(ruta);
            salida.add(m);
        }
    }

    private static int[] aplanar(List<int[]> pares) {
        int[] r = new int[pares.size() * 2];
        for (int i = 0; i < pares.size(); i++) {
            r[2 * i] = pares.get(i)[0];
            r[2 * i + 1] = pares.get(i)[1];
        }
        return r;
    }

    public List<Movimiento> generarMovimientosConCoronaciones(int[][] tab, boolean jugador) {

        List<Movimiento> base = generarMovimientosValidos(tab, jugador);
        if (coronaciones == null || coronaciones.length <= 1) {
            return base;
        }

        List<Movimiento> lista = new ArrayList<>(base.size() + 8);
        for (Movimiento m : base) {
            if (esCoronacion(tab, m)) {
                for (int id : coronaciones) {
                    Movimiento v = new Movimiento(m.fromFila, m.fromCol, m.toFila, m.toCol, id);
                    if (!sinJaques || !daJaque(tab, v, jugador)) {
                        lista.add(v);
                    }
                }
            } else {
                lista.add(m);
            }
        }
        return lista;
    }

    public List<Movimiento> generarMovimientos(int[][] tab, boolean jugador) {

        List<Movimiento> lista = new ArrayList<>();

        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab[i].length; j++) {

                int pieza = tab[i][j];

                if (pieza == 0 || esDuck(pieza)) {
                    continue;
                }
                if ((jugador && pieza < 0) || (!jugador && pieza > 0)) {
                    continue;
                }

                if (tipo(pieza) == 95) {
                    List<int[]> objetivos = new ArrayList<>();
                    parcaAtaques(objetivos, tab, i, j, pieza > 0 ? 1 : -1);
                    for (int[] objetivo : objetivos) {
                        Movimiento disparo = new Movimiento(i, j, objetivo[0], objetivo[1]);
                        disparo.capturadas = new int[]{objetivo[0], objetivo[1]};
                        lista.add(disparo);
                    }
                }
                for (int[] m : movimientosLegales(tab, i, j)) {
                    lista.add(new Movimiento(i, j, m[0], m[1]));
                }
            }
        }

        return lista;
    }

    public boolean enJaque(int[][] tab, boolean jugador) {

        int signo = jugador ? 1 : -1;
        int nr = 0;
        int rf = -1;
        int rc = -1;

        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab[i].length; j++) {
                int p = tab[i][j];
                if (p * signo > 0 && esReal(p)) {
                    nr++;
                    if (nr > 1) {
                        return false;
                    }
                    rf = i;
                    rc = j;
                }
            }
        }
        if (nr != 1) {
            return false;
        }

        boolean conTablas = hayTablas();

        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab[i].length; j++) {

                int pieza = tab[i][j];

                if (pieza == 0 || esDuck(pieza)) {
                    continue;
                }
                if (pieza * signo > 0) {
                    continue;
                }

                boolean entra = !conTablas || puedeEntrar(tipo(pieza));

                for (int[] m : ataques(tab, i, j)) {
                    if (m[0] == rf && m[1] == rc && (entra || !esCasillaTablas(m[0], m[1]))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public List<int[]> realesEnJaque(int[][] tab, boolean jugador) {
        List<int[]> res = new ArrayList<>();
        int signo = jugador ? 1 : -1;
        if (contarReales(tab, signo) != 1) {
            return res;
        }
        boolean conTablas = hayTablas();
        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab[i].length; j++) {
                int objetivo = tab[i][j];
                if (objetivo * signo <= 0 || !esReal(objetivo)) {
                    continue;
                }
                boolean atacado = false;
                for (int a = 0; a < tab.length && !atacado; a++) {
                    for (int b = 0; b < tab[a].length && !atacado; b++) {
                        int pieza = tab[a][b];
                        if (pieza == 0 || esDuck(pieza) || pieza * signo > 0) {
                            continue;
                        }
                        if (conTablas && esCasillaTablas(i, j) && !puedeEntrar(tipo(pieza))) {
                            continue;
                        }
                        for (int[] m : ataques(tab, a, b)) {
                            if (m[0] == i && m[1] == j) {
                                atacado = true;
                                break;
                            }
                        }
                    }
                }
                if (atacado) {
                    res.add(new int[]{i, j});
                }
            }
        }
        return res;
    }

    private List<int[]> ataques(int[][] tab, int fila, int col) {
        int t = tipoMov(tipo(tab[fila][col]));
        if (t == ID_CUERPO_DRAGON) {
            return new ArrayList<>();
        }
        if (t == ID_DRAGON) {
            return ataquesDragon(tab, fila, col);
        }
        if (t == 95) {
            List<int[]> lista = new ArrayList<>();
            int signo = tab[fila][col] > 0 ? 1 : -1;
            parcaAtaques(lista, tab, fila, col, signo);
            parcaDesplazamientos(lista, tab, fila, col, signo);
            return lista;
        }
        if (t == 35) {
            List<int[]> lista = new ArrayList<>();
            oveja(lista, tab, fila, col, tab[fila][col] > 0 ? 1 : -1);
            return lista;
        }
        if (t == 11 || t == 12) {
            List<int[]> lista = new ArrayList<>();
            int signo = tab[fila][col] > 0 ? 1 : -1;
            int size = tab.length;
            int cols = tab[0].length;
            int[][] dirs = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
            for (int[] d : dirs) {
                int x = fila + d[0], y = col + d[1];
                while (dentro(tab, x, y)) {
                    if (tab[x][y] != 0) {
                        if (enemigo(tab[x][y], signo)) {
                            int x2 = x + d[0], y2 = y + d[1];
                            if (dentro(tab, x2, y2) && tab[x2][y2] == 0) {
                                lista.add(new int[]{x, y});
                            }
                        }
                        break;
                    }
                    if (t == 11) {
                        break;
                    }
                    x += d[0];
                    y += d[1];
                }
            }
            return lista;
        }
        return movimientosLegales(tab, fila, col, true);
    }

    private boolean casillaSegura(int[][] tab, boolean jugador, int fila, int col) {
        int[][] copia = copiarTablero(tab);
        int rey = jugador ? 100 : -100;
        for (int i = 0; i < copia.length; i++) {
            for (int j = 0; j < copia[i].length; j++) {
                if (copia[i][j] == rey) {
                    copia[i][j] = 0;
                }
            }
        }
        copia[fila][col] = rey;
        return !enJaque(copia, jugador);
    }

    public List<int[]> movimientosLegales(int[][] tab, int fila, int col) {
        return movimientosLegales(tab, fila, col, false);
    }

    private static final int[][] D_TORRE = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private static final int[][] D_ALFIL = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    private static final int[][] D_DAMA = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    private static final int[][] SALTO_CABALLO
            = {{-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}};

    private static final int[][] SALTO_ELEFANTE
            = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1},
            {2, 2}, {2, -2}, {-2, 2}, {-2, -2}};

    private static final int[][] SALTO_UNICORNIO
            = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1},
            {2, 2}, {2, -2}, {-2, 2}, {-2, -2},
            {3, 3}, {3, -3}, {-3, 3}, {-3, -3}};

    private static final int[][] SALTO_UNICORNIO_
            = {{3, 3}, {3, -3}, {-3, 3}, {-3, -3}};

    private static final int[][] SALTO_CAMELLO = {{-3, -1}, {-3, 1}, {-1, -3}, {-1, 3}, {1, -3}, {1, 3}, {3, -1}, {3, 1}};

    private static final int[][] SALTO_CEBRA = {{-3, -2}, {-3, 2}, {-2, -3}, {-2, 3}, {2, -3}, {2, 3}, {3, -2}, {3, 2}};

    private static final int[][] SALTO_JIRAFA = {{-4, -1}, {-4, 1}, {-1, -4}, {-1, 4}, {1, -4}, {1, 4}, {4, -1}, {4, 1},
    {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}};

    private static final int[][] SALTO_CAMPEON = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {2, 2}, {2, -2}, {-2, 2}, {-2, -2}};

    private static final int[][] SALTO_MAQUINA = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}};

    private static final int[][] D_EXPLORADOR = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    private static final int[][][] ATAQUE_PASTOR = {
        {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}},
        {{0, 2, 1}},
        {{0, 1, 0}}};

    private static final int[][][] ATAQUE_HEROE = {
        {{1, 0}, {-1, 0}, {0, 1}, {0, -1}},
        {{0, 0, 1}},
        {{0, 0, 1}}};

    private static final int[][][] ATAQUE_RESORTERA = {
        {{1, 0}, {-1, 0}, {0, 1}, {0, -1}},
        {{1, 1, 2}, {0, 0, 1}},
        {{0, 1, 0}}};

    public List<int[]> movimientosLegales(int[][] tab, int fila, int col, boolean ignorarEnroque) {
        return movimientosLegales(tab, fila, col, ignorarEnroque, true);
    }

    private List<int[]> movimientosLegales(int[][] tab, int fila, int col, boolean ignorarEnroque, boolean conArtilleria) {

        List<int[]> out = new ArrayList<>();
        int pieza = tab[fila][col];

        if (pieza == 0 || esDuck(pieza)) {
            return out;
        }

        int signo = pieza > 0 ? 1 : -1;
        int t = tipoMov(tipo(pieza));
        int est = extra(pieza);

        if (t == ID_CUERPO_DRAGON) {
            return out;
        }
        if (t == ID_DRAGON) {
            destinosDragon(out, tab, fila, col, signo, contadorDragon(pieza) >= DRAGON_MOVIMIENTOS_SALTO);
            return out;
        }
        if (t == 95) {
            parcaDesplazamientos(out, tab, fila, col, signo);
            return out;
        }
        if (t == 97 || t == 98) {
            int mascara = t == 97 ? hidraMascara(pieza) : est | H_PEON;
            generarHabilidades(out, tab, fila, col, signo, mascara, conArtilleria);
            return sinDuplicados(out);
        }
        if (t == 99) {

            generar(out, tab, fila, col, signo, 10, true, conArtilleria);
            if (est >= 5) {
                canon(out, tab, fila, col, signo, true);
            }
            aplicarConfiguracionCapturaArtilleria(out, tab, fila, col, pieza, signo, conArtilleria);
            return sinDuplicados(out);
        }
        generar(out, tab, fila, col, signo, t, ignorarEnroque, conArtilleria);
        aplicarConfiguracionCapturaArtilleria(out, tab, fila, col, pieza, signo, conArtilleria);
        return out;
    }

    private void generarHabilidades(List<int[]> out, int[][] tab, int fila, int col, int signo,
            int mascara, boolean conArtilleria) {

        if ((mascara & H_PEON) != 0) {
            peon(out, tab, fila, col, signo);
        }
        for (int b = 1; b < PIEZA_DE_HABILIDAD.length; b++) {
            int bit = 1 << b;
            if ((mascara & bit) == 0 || bit == H_HEROE || bit == H_PASTOR) {
                continue;
            }
            if (bit == H_RESORTERA) {
                lineales(out, tab, fila, col, D_TORRE, signo);
            } else {
                generar(out, tab, fila, col, signo, PIEZA_DE_HABILIDAD[b], true, conArtilleria);
            }
        }
        if (!conArtilleria) {
            return;
        }
        if ((mascara & H_HEROE) != 0) {
            artilleria(out, tab, fila, col, ATAQUE_HEROE, signo);
        }
        if ((mascara & H_RESORTERA) != 0) {
            artilleria(out, tab, fila, col, ATAQUE_RESORTERA, signo);
        }
        if ((mascara & H_PASTOR) != 0) {
            artilleria(out, tab, fila, col, ATAQUE_PASTOR, signo);
        }
    }

    private void aplicarConfiguracionCapturaArtilleria(
            List<int[]> movimientos,
            int[][] tab,
            int fila,
            int col,
            int pieza,
            int signo,
            boolean conArtilleria) {

        List<int[][][]> ataques = ataquesArtilleriaDe(pieza);
        int[][][] ataque = ataques.size() == 1 ? ataques.get(0) : null;
        if (ataque == null || ataque.length < 3
                || ataque[2] == null || ataque[2].length == 0
                || ataque[2][0] == null || ataque[2][0].length < 3
                || ataque[2][0][2] != 0) {
            return;
        }

        List<int[]> objetivosArtilleria = new ArrayList<>();
        if (conArtilleria) {
            artilleria(objetivosArtilleria, tab, fila, col, ataque, signo);
        }

        movimientos.removeIf(destino -> {
            int objetivo = tab[destino[0]][destino[1]];
            return enemigo(objetivo, signo)
                    && !listaTiene(objetivosArtilleria, destino[0], destino[1]);
        });
    }

    private static List<int[]> sinDuplicados(List<int[]> lista) {
        Set<Integer> vistos = new LinkedHashSet<>();
        List<int[]> res = new ArrayList<>();
        for (int[] m : lista) {
            if (vistos.add(m[0] * 1000 + m[1])) {
                res.add(m);
            }
        }
        return res;
    }

    void generar(List<int[]> out, int[][] tab, int fila, int col, int signo, int t, boolean ignorarEnroque, boolean conArtilleria) {
        switch (t) {
            case 1 ->
                peon(out, tab, fila, col, signo);
            case 2 ->
                lineales(out, tab, fila, col, D_TORRE, signo);
            case 3 ->
                saltos(out, tab, fila, col, SALTO_CABALLO, signo);
            case 4 ->
                lineales(out, tab, fila, col, D_ALFIL, signo);
            case 5 ->
                lineales(out, tab, fila, col, D_DAMA, signo);
            case 6 ->
                saltos(out, tab, fila, col, SALTO_ELEFANTE, signo);
            case 7 ->
                saltos(out, tab, fila, col, SALTO_CAMPEON, signo);
            case 8 -> {
                saltos(out, tab, fila, col, D_DAMA, signo);
                saltos(out, tab, fila, col, SALTO_CABALLO, signo);
            }
            case 9 ->
                canon(out, tab, fila, col, signo, false);
            case 10 -> {
                lineales(out, tab, fila, col, D_DAMA, signo);
                saltos(out, tab, fila, col, SALTO_CABALLO, signo);
            }
            case 11 ->
                ficha(out, tab, fila, col, signo);
            case 12 ->
                corona(out, tab, fila, col, signo);
            case 14 ->
                saltos(out, tab, fila, col, SALTO_CAMELLO, signo);
            case 15 ->
                lineales(out, tab, fila, col, SALTO_CABALLO, signo);
            case 16 ->
                saltos(out, tab, fila, col, SALTO_CEBRA, signo);
            case 17 ->
                saltos(out, tab, fila, col, SALTO_JIRAFA, signo);
            case 19 -> {
                lineales(out, tab, fila, col, D_TORRE, signo);
                if (conArtilleria) {
                    artilleria(out, tab, fila, col, ATAQUE_RESORTERA, signo);
                }
            }
            case 21 ->
                saltos(out, tab, fila, col, D_TORRE, signo);
            case 22 ->
                saltos(out, tab, fila, col, D_ALFIL, signo);
            case 23 ->
                saltos(out, tab, fila, col, SALTO_MAQUINA, signo);
            case 24 ->
                explorador(out, tab, fila, col, signo, extra(tab[fila][col]) > 0);
            case 26 ->
                caballoXiangqi(out, tab, fila, col, signo);
            case 27 ->
                jirafaTamerlan(out, tab, fila, col, signo);
            case ID_ELEFANTE_XIANGQI ->
                elefanteXiangqi(out, tab, fila, col, signo);
            case 31 ->
                saltos(out, tab, fila, col, D_DAMA, signo);
            case 32 -> {
                lineales(out, tab, fila, col, D_ALFIL, signo);
                saltos(out, tab, fila, col, SALTO_CABALLO, signo);
            }
            case 33 -> {
                lineales(out, tab, fila, col, D_TORRE, signo);
                saltos(out, tab, fila, col, SALTO_CABALLO, signo);
            }
            case 34 -> {
                saltos(out, tab, fila, col, D_DAMA, signo);
                if (conArtilleria) {
                    artilleria(out, tab, fila, col, ATAQUE_PASTOR, signo);
                }
            }
            case 35 ->
                oveja(out, tab, fila, col, signo);
            case 36 ->
                linealesLimitados(out, tab, fila, col, D_DAMA, signo, 3);
            case 37 -> {
                saltos(out, tab, fila, col, D_DAMA, signo);
                if (conArtilleria) {
                    artilleria(out, tab, fila, col, ATAQUE_HEROE, signo);
                }
            }
            case 38, 40 ->
                saltos(out, tab, fila, col, SALTO_UNICORNIO_, signo);

            case 39 ->
                saltos(out, tab, fila, col, SALTO_UNICORNIO, signo);

            case 41 -> {
                lineales(out, tab, fila, col, D_DAMA, signo);
                saltos(out, tab, fila, col, SALTO_UNICORNIO, signo);
                saltos(out, tab, fila, col, SALTO_CEBRA, signo);
            }
            case 100 ->
                rey(out, tab, fila, col, signo, ignorarEnroque);
            case 200, 20 ->
                saltos(out, tab, fila, col, D_DAMA, signo);
            default -> {
            }
        }
    }

    private void oveja(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int[][] dirs = {{-1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}};
        for (int[] d : dirs) {
            int f = fila + d[0] * signo;
            int c = col + d[1];
            if (dentro(tab, f, c)
                    && libreOEnemigo(tab[f][c], signo)) {
                out.add(new int[]{f, c});
            }
        }
    }

    private void linealesLimitados(List<int[]> out, int[][] tab, int fila, int col,
            int[][] dirs, int signo, int limite) {
        for (int[] d : dirs) {
            for (int n = 1; n <= limite; n++) {
                int f = fila + d[0] * n, c = col + d[1] * n;
                if (!dentro(tab, f, c)) {
                    break;
                }
                if (tab[f][c] == 0) {
                    out.add(new int[]{f, c});
                } else {
                    if (enemigo(tab[f][c], signo)) {
                        out.add(new int[]{f, c});
                    }
                    break;
                }
            }
        }
    }

    private boolean casillaAmenazada(int[][] tab, int fila, int col, int signoAtacante) {
        for (int f = 0; f < tab.length; f++) {
            for (int c = 0; c < tab[f].length; c++) {
                int p = tab[f][c];
                if (p == 0 || p * signoAtacante <= 0 || esDuck(p)) {
                    continue;
                }
                List<int[]> ataques;
                int t = tipoMov(tipo(p));
                if (t == 35) {
                    ataques = new ArrayList<>();
                    oveja(ataques, tab, f, c, signoAtacante);
                } else if (t == 95) {
                    ataques = new ArrayList<>();
                    parcaAtaques(ataques, tab, f, c, signoAtacante);
                    parcaDesplazamientos(ataques, tab, f, c, signoAtacante);
                } else {
                    ataques = movimientosLegales(tab, f, c, true, true);
                }
                if (listaTiene(ataques, fila, col)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void parcaAtaques(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        for (int[] d : D_DAMA) {
            int f = fila + d[0], c = col + d[1];
            if (dentro(tab, f, c)
                    && enemigo(tab[f][c], signo)) {
                out.add(new int[]{f, c});
            }
        }
    }

    private void parcaDesplazamientos(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        for (int[] d : D_DAMA) {
            int f1 = fila + d[0], c1 = col + d[1];
            int f2 = fila + 2 * d[0], c2 = col + 2 * d[1];

            if (!dentro(tab, f1, c1)) {
                continue;
            }
            if (tab[f1][c1] != 0) {
                continue;
            }

            out.add(new int[]{f1, c1});

            if (!dentro(tab, f2, c2)) {
                continue;
            }

            if (libreOEnemigo(tab[f2][c2], signo)) {
                out.add(new int[]{f2, c2});
            }
        }
    }

    private void soldado(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        int x = fila - signo;
        if (dentro(tab, x, col) && libreOEnemigo(tab[x][col], signo)) {
            out.add(new int[]{x, col});
        }
        if (haCruzadoRio(signo > 0, fila)) {
            for (int dc = -1; dc <= 1; dc += 2) {
                int y = col + dc;
                if (dentro(tab, fila, y) && libreOEnemigo(tab[fila][y], signo)) {
                    out.add(new int[]{fila, y});
                }
            }
        }
    }

    private void peon(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        if (tipoBase(tipo(tab[fila][col])) == ID_SOLDADO) {
            soldado(out, tab, fila, col, signo);
            return;
        }
        int size = tab.length;
        int cols = tab[0].length;
        int dir = -signo;

        if (dentro(tab, fila + dir, col) && tab[fila + dir][col] == 0) {
            out.add(new int[]{fila + dir, col});

            if (dobleSalto
                    && peonesMovidos != null
                    && !peonesMovidos[fila][col]) {

                if (dentro(tab, fila + 2 * dir, col)
                        && tab[fila + 2 * dir][col] == 0) {

                    out.add(new int[]{fila + 2 * dir, col});
                }
            }
        }
        if (fila + dir >= 0 && fila + dir < size) {
            if (col - 1 >= 0 && enemigo(tab[fila + dir][col - 1], signo)) {
                out.add(new int[]{fila + dir, col - 1});
            }
            if (col + 1 < cols && enemigo(tab[fila + dir][col + 1], signo)) {
                out.add(new int[]{fila + dir, col + 1});
            }
        }
    }

    private void saltos(List<int[]> out, int[][] tab, int fila, int col, int[][] offs, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] s : offs) {
            int x = fila + s[0], y = col + s[1];
            if (dentro(tab, x, y) && libreOEnemigo(tab[x][y], signo)) {
                out.add(new int[]{x, y});
            }
        }
    }

    private void caballoXiangqi(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : D_TORRE) {
            int pf = fila + d[0];
            int pc = col + d[1];
            if (!dentro(tab, pf, pc) || tab[pf][pc] != 0) {
                continue;
            }
            int[][] destinos = d[0] != 0
                    ? new int[][]{{pf + d[0], pc - 1}, {pf + d[0], pc + 1}}
                    : new int[][]{{pf - 1, pc + d[1]}, {pf + 1, pc + d[1]}};
            for (int[] dest : destinos) {
                if (dentro(tab, dest[0], dest[1])
                        && libreOEnemigo(tab[dest[0]][dest[1]], signo)) {
                    out.add(new int[]{dest[0], dest[1]});
                }
            }
        }
    }

    private void elefanteXiangqi(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : D_ALFIL) {
            int f = fila + 2 * d[0];
            int c = col + 2 * d[1];
            if (!dentro(tab, f, c)) {
                continue;
            }
            if (!dentro(tab, fila + d[0], col + d[1]) || tab[fila + d[0]][col + d[1]] != 0 || haCruzadoRio(signo > 0, f)) {
                continue;
            }
            if (libreOEnemigo(tab[f][c], signo)) {
                out.add(new int[]{f, c});
            }
        }
    }

    private void jirafaTamerlan(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : D_ALFIL) {
            int f1 = fila + d[0];
            int c1 = col + d[1];
            if (!dentro(tab, f1, c1) || tab[f1][c1] != 0) {
                continue;
            }
            recorridoJirafa(out, tab, f1, c1, d[0], 0, signo);
            recorridoJirafa(out, tab, f1, c1, 0, d[1], signo);
        }
    }

    private void recorridoJirafa(List<int[]> out, int[][] tab, int f, int c, int df, int dc, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int k = 1;; k++) {
            int x = f + df * k;
            int y = c + dc * k;
            if (!dentro(tab, x, y)) {
                break;
            }
            int v = tab[x][y];
            if (k >= 3 && libreOEnemigo(v, signo)) {
                out.add(new int[]{x, y});
            }
            if (v != 0) {
                break;
            }
        }
    }

    private void deslizarLibre(List<int[]> out, int[][] tab, int fila, int col, int[][] dirs) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : dirs) {
            int x = fila + d[0], y = col + d[1];
            while (dentro(tab, x, y) && tab[x][y] == 0) {
                out.add(new int[]{x, y});
                x += d[0];
                y += d[1];
            }
        }
    }

    private static boolean listaTiene(List<int[]> lista, int fila, int col) {
        for (int[] c : lista) {
            if (c[0] == fila && c[1] == col) {
                return true;
            }
        }
        return false;
    }

    void artilleria(
            List<int[]> out,
            int[][] tab,
            int fila,
            int col,
            int[][][] ataque,
            int signo) {

        int[][] dirs = ataque[0];
        int[][] reglas = ataque[1];
        int tipoAtaque = ataque[2][0][0];
        int sinergia = ataque[2][0][1];
        int size = tab.length;
        int cols = tab[0].length;
        int maxN = 0;

        if (tipoAtaque != 0 && tipoAtaque != 1) {
            return;
        }

        for (int[] regla : reglas) {
            if (regla != null && regla.length >= 3) {
                maxN = Math.max(maxN, regla[2]);
            }
        }

        if (maxN < 1) {
            return;
        }

        List<int[]> desplazamientos = new ArrayList<>(out);

        for (int[] d : dirs) {
            List<int[]> piezas = new ArrayList<>();
            int x = fila + d[0];
            int y = col + d[1];

            while (dentro(tab, x, y)
                    && piezas.size() < maxN) {
                if (tab[x][y] != 0) {
                    piezas.add(new int[]{x, y});
                }
                x += d[0];
                y += d[1];
            }

            int[] objetivo = null;

            for (int[] regla : reglas) {
                if (regla == null || regla.length < 3) {
                    continue;
                }

                int modo = regla[0];
                int alcance = regla[1];
                int n = regla[2];

                if (modo == 0 || n < 1 || piezas.size() < n) {
                    continue;
                }

                int[] candidato = piezas.get(n - 1);
                if (!enemigo(tab[candidato[0]][candidato[1]], signo)) {
                    continue;
                }

                if (modo == 1) {
                    int[] pantalla = n == 1
                            ? new int[]{fila, col}
                            : piezas.get(n - 2);

                    int distancia = Math.max(
                            Math.abs(candidato[0] - pantalla[0]),
                            Math.abs(candidato[1] - pantalla[1]));

                    if (distancia > alcance) {
                        continue;
                    }
                } else if (modo != 2) {
                    continue;
                }

                objetivo = candidato;
                break;
            }

            if (objetivo == null) {
                for (int[] regla : reglas) {
                    if (regla == null || regla.length < 3) {
                        continue;
                    }

                    int modo = regla[0];
                    int alcance = regla[1];
                    int n = regla[2];

                    if (modo != 0 || n < 1 || piezas.size() < n) {
                        continue;
                    }

                    int[] candidato = piezas.get(n - 1);
                    int distancia = Math.max(
                            Math.abs(candidato[0] - fila),
                            Math.abs(candidato[1] - col));

                    if (alcance > 0 && distancia > alcance) {
                        continue;
                    }

                    if (enemigo(tab[candidato[0]][candidato[1]], signo)) {
                        objetivo = candidato;
                        break;
                    }
                }
            }

            if (objetivo == null) {
                continue;
            }

            if (sinergia == 0
                    && listaTiene(desplazamientos, objetivo[0], objetivo[1])) {
                continue;
            }

            if (!listaTiene(out, objetivo[0], objetivo[1])) {
                out.add(new int[]{objetivo[0], objetivo[1]});
            }
        }
    }

    List<int[][][]> ataquesArtilleriaDe(int pieza) {
        int t = tipoMov(tipo(pieza));
        List<int[][][]> ataques = new ArrayList<>();

        if (t == 97 || t == 98) {
            int mascara = t == 97 ? hidraMascara(pieza) : extra(pieza);
            if ((mascara & H_RESORTERA) != 0) {
                ataques.add(ATAQUE_RESORTERA);
            }
            if ((mascara & H_PASTOR) != 0) {
                ataques.add(ATAQUE_PASTOR);
            }
            if ((mascara & H_HEROE) != 0) {
                ataques.add(ATAQUE_HEROE);
            }
        } else if (t == ID_RESORTERA) {
            ataques.add(ATAQUE_RESORTERA);
        } else if (t == 34) {
            ataques.add(ATAQUE_PASTOR);
        } else if (t == 37) {
            ataques.add(ATAQUE_HEROE);
        }
        return ataques;
    }

    private boolean puedeDisparar(int pieza) {
        return !ataquesArtilleriaDe(pieza).isEmpty();
    }

    private boolean esDisparo(int[][] tab, Movimiento m) {
        int pieza = tab[m.fromFila][m.fromCol];
        if (pieza == 0 || !puedeDisparar(pieza)) {
            return false;
        }

        int signo = pieza > 0 ? 1 : -1;

        for (int[][][] ataque : ataquesArtilleriaDe(pieza)) {
            List<int[]> objetivos = new ArrayList<>();
            artilleria(objetivos, tab, m.fromFila, m.fromCol, ataque, signo);

            if (!listaTiene(objetivos, m.toFila, m.toCol)) {
                continue;
            }

            int sinergia = ataque[2][0][1];
            if (sinergia == 1) {
                return true;
            }
            if (sinergia == 0) {
                List<int[]> normales = movimientosLegales(tab, m.fromFila, m.fromCol, true, false);
                if (!listaTiene(normales, m.toFila, m.toCol)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void lineales(List<int[]> out, int[][] tab, int fila, int col, int[][] dirs, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : dirs) {
            int x = fila + d[0], y = col + d[1];
            while (dentro(tab, x, y)) {
                if (tab[x][y] == 0) {
                    out.add(new int[]{x, y});
                } else {
                    if (enemigo(tab[x][y], signo)) {
                        out.add(new int[]{x, y});
                    }
                    break;
                }
                x += d[0];
                y += d[1];
            }
        }
    }

    private void canon(List<int[]> out, int[][] tab, int fila, int col, int signo, boolean soloCapturas) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : D_TORRE) {
            int x = fila + d[0], y = col + d[1];
            boolean salto = false;
            while (dentro(tab, x, y)) {
                if (!salto) {
                    if (tab[x][y] == 0) {
                        if (!soloCapturas) {
                            out.add(new int[]{x, y});
                        }
                    } else {
                        salto = true;
                    }
                } else if (tab[x][y] != 0) {
                    if (enemigo(tab[x][y], signo)) {
                        out.add(new int[]{x, y});
                    }
                    break;
                }
                x += d[0];
                y += d[1];
            }
        }
    }

    private void ficha(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        int dir = -signo;
        for (int dc = -1; dc <= 1; dc += 2) {
            int x = fila + dir, y = col + dc;
            if (dentro(tab, x, y) && tab[x][y] == 0) {
                out.add(new int[]{x, y});
            }
        }
        for (int[] d : D_ALFIL) {
            int x = fila + d[0], y = col + d[1];
            int x2 = fila + 2 * d[0], y2 = col + 2 * d[1];
            if (dentro(tab, x2, y2)
                    && enemigo(tab[x][y], signo) && tab[x2][y2] == 0) {
                out.add(new int[]{x2, y2});
            }
        }
    }

    private void corona(List<int[]> out, int[][] tab, int fila, int col, int signo) {
        int size = tab.length;
        int cols = tab[0].length;
        for (int[] d : D_ALFIL) {
            int x = fila + d[0], y = col + d[1];
            while (dentro(tab, x, y) && tab[x][y] == 0) {
                out.add(new int[]{x, y});
                x += d[0];
                y += d[1];
            }
            if (dentro(tab, x, y) && enemigo(tab[x][y], signo)) {
                int x2 = x + d[0], y2 = y + d[1];
                while (dentro(tab, x2, y2) && tab[x2][y2] == 0) {
                    out.add(new int[]{x2, y2});
                    x2 += d[0];
                    y2 += d[1];
                }
            }
        }
    }

    private void rey(List<int[]> out, int[][] tab, int fila, int col, int signo, boolean ignorarEnroque) {
        int size = tab.length;
        int cols = tab[0].length;
        boolean jugador = signo > 0;

        saltos(out, tab, fila, col, D_DAMA, signo);

        if (!ignorarEnroque && permitirEnroque) {

            int filaBase = jugador ? size - 1 : 0;
            boolean reyMovido = jugador ? reyBlancoMovido : reyNegroMovido;

            if (!reyMovido && fila == filaBase && col == 4 && !enJaque(tab, jugador)) {

                if ((jugador ? !torreBlancaDerMovida : !torreNegraDerMovida)
                        && tab[filaBase][cols - 1] == (jugador ? 2 : -2)
                        && col + 2 < cols
                        && dentro(tab, filaBase, col + 1) && tab[filaBase][col + 1] == 0
                        && dentro(tab, filaBase, col + 2) && tab[filaBase][col + 2] == 0
                        && casillaSegura(tab, jugador, filaBase, col + 1)
                        && casillaSegura(tab, jugador, filaBase, col + 2)) {
                    out.add(new int[]{filaBase, col + 2});
                }

                if ((jugador ? !torreBlancaIzqMovida : !torreNegraIzqMovida)
                        && tab[filaBase][0] == (jugador ? 2 : -2)
                        && col - 3 >= 0
                        && dentro(tab, filaBase, col - 1) && tab[filaBase][col - 1] == 0
                        && dentro(tab, filaBase, col - 2) && tab[filaBase][col - 2] == 0
                        && dentro(tab, filaBase, col - 3) && tab[filaBase][col - 3] == 0
                        && casillaSegura(tab, jugador, filaBase, col - 1)
                        && casillaSegura(tab, jugador, filaBase, col - 2)) {
                    out.add(new int[]{filaBase, col - 2});
                }
            }
        }
    }

    private void explorador(List<int[]> out, int[][] tab, int fila, int col, int signo, boolean movido) {

        if (movido) {
            lineales(out, tab, fila, col, D_EXPLORADOR, signo);
            return;
        }

        int size = tab.length;
        int cols = tab[0].length;

        for (int[] d : D_EXPLORADOR) {

            int intermedioF = fila + d[0];
            int intermedioC = col + d[1];

            if (!dentro(tab, intermedioF, intermedioC)
                    || tab[intermedioF][intermedioC] != 0) {
                continue;
            }

            int x = fila + 2 * d[0];
            int y = col + 2 * d[1];

            while (dentro(tab, x, y)) {

                if (tab[x][y] == 0) {
                    out.add(new int[]{x, y});
                } else {
                    if (enemigo(tab[x][y], signo)) {
                        out.add(new int[]{x, y});
                    }
                    break;
                }

                x += d[0];
                y += d[1];
            }
        }
    }

    public boolean sinRey(int[][] tab, boolean jugador) {
        return !modoDamas && contarReales(tab, jugador ? 1 : -1) == 0;
    }

    public static boolean sinPiezas(int[][] tab, boolean jugador) {
        int signo = jugador ? 1 : -1;
        for (int[] fila : tab) {
            for (int p : fila) {
                if (p * signo > 0 && !esBloqueador(p)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean sinFormaDeJaque(int[][] tab, boolean jugador) {
        return sinRey(tab, jugador) && !sinJaques && contarReales(tab, jugador ? -1 : 1) > 0
                && !puedeDarJaque(tab, jugador);
    }

    public boolean perdioSinRey(int[][] tab, boolean jugador) {
        return sinRey(tab, jugador) && (sinPiezas(tab, jugador) || sinFormaDeJaque(tab, jugador));
    }

    public String motivoSinRey(int[][] tab, boolean jugador) {
        if (sinPiezas(tab, jugador)) {
            return "se quedó sin piezas";
        }
        if (sinFormaDeJaque(tab, jugador)) {
            return "ya no tiene forma de dar jaque";
        }
        return "se quedó sin jugadas legales";
    }

    private boolean puedeDarJaque(int[][] tab, boolean jugador) {
        int signo = jugador ? 1 : -1;
        int filas = tab.length;
        int cols = tab[0].length;
        int[][] base = new int[filas][cols];
        int ocupadas = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                if (tab[i][j] != 0) {
                    ocupadas++;
                }
            }
        }
        boolean[][] zonaRival = new boolean[filas][cols];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                int p = tab[i][j];
                if (p * signo < 0 && esReal(p)) {
                    for (int[] e : alcance(base, p, i, j)) {
                        zonaRival[e[1]][e[2]] = true;
                    }
                }
            }
        }
        boolean hayPantalla = ocupadas >= 3;
        String zona = java.util.Arrays.deepToString(zonaRival);
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                int p = tab[i][j];
                if (p * signo <= 0) {
                    continue;
                }
                int t = tipo(p);
                if (t == ID_LAPIDA || t == ID_DRAGON) {
                    return true;
                }
                if (t == ID_CUERPO_DRAGON || esBloqueador(p)) {
                    continue;
                }
                if (t >= 97 && t <= 99) {
                    return true;
                }
                String clave = p + ":" + i + "," + j + ":" + hayPantalla + ":" + zona;
                Boolean puede = cacheJaque.get(clave);
                if (puede == null) {
                    puede = amenazaZona(base, p, i, j, zonaRival, hayPantalla);
                    cacheJaque.put(clave, puede);
                }
                if (puede) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<int[]> alcance(int[][] base, int pieza, int fila, int col) {
        List<int[]> estados = new ArrayList<>();
        java.util.Set<String> vistos = new java.util.HashSet<>();
        estados.add(new int[]{pieza, fila, col});
        vistos.add(pieza + ":" + fila + "," + col);
        int signo = pieza > 0 ? 1 : -1;
        int ultima = signo > 0 ? 0 : base.length - 1;
        for (int k = 0; k < estados.size(); k++) {
            int[] e = estados.get(k);
            int[][] t = copiarTablero(base);
            t[e[1]][e[2]] = e[0];
            int[][] palacio = signo > 0 ? palacioBlanca : palacioNegra;
            boolean encerrada = enLista(piezasPalacio, tipo(e[0])) && palacio != null;
            for (int[] d : movimientosLegales(t, e[1], e[2], true)) {
                if (encerrada && !contiene(palacio, d[0], d[1])) {
                    continue;
                }
                List<Integer> destinos = new ArrayList<>();
                int tp = tipo(e[0]);
                if (d[0] == ultima && tp == 1) {
                    for (int id : coronaciones) {
                        destinos.add(codificar(id, 0, signo));
                    }
                } else if (d[0] == ultima && tp == 35) {
                    destinos.add(36 * signo);
                } else if (d[0] == ultima && tp >= 201 && tp <= 300) {
                    destinos.add(codificar(destinoCoronacionEspecial(tp), 0, signo));
                } else if (d[0] == ultima && tp == ZOMBI + 1) {
                    for (int id : POOL_PROMOCION_ZOMBI) {
                        destinos.add(codificar(ZOMBI + id, 0, signo));
                    }
                } else {
                    destinos.add(e[0]);
                }
                for (int destino : destinos) {
                    if (vistos.add(destino + ":" + d[0] + "," + d[1])) {
                        estados.add(new int[]{destino, d[0], d[1]});
                    }
                }
            }
        }
        return estados;
    }

    private boolean amenazaZona(int[][] base, int pieza, int fila, int col, boolean[][] zona, boolean hayPantalla) {
        int rival = pieza > 0 ? -100 : 100;
        for (int[] e : alcance(base, pieza, fila, col)) {
            if (esReal(e[0]) && !esReal(pieza)) {
                return true;
            }
            int[][] t = copiarTablero(base);
            t[e[1]][e[2]] = e[0];
            for (int i = 0; i < t.length; i++) {
                for (int j = 0; j < t[0].length; j++) {
                    if (!zona[i][j] || (i == e[1] && j == e[2])) {
                        continue;
                    }
                    t[i][j] = rival;
                    boolean atacada = atacaCasilla(t, e[1], e[2], i, j)
                            || (hayPantalla && atacaConPantalla(t, e[1], e[2], i, j));
                    t[i][j] = base[i][j];
                    if (atacada) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean atacaCasilla(int[][] t, int fila, int col, int f, int c) {
        for (int[] a : ataques(t, fila, col)) {
            if (a[0] == f && a[1] == c) {
                return true;
            }
        }
        return false;
    }

    private boolean atacaConPantalla(int[][] t, int fila, int col, int f, int c) {
        int df = f - fila;
        int dc = c - col;
        if (df != 0 && dc != 0 && Math.abs(df) != Math.abs(dc)) {
            return false;
        }
        int x = fila + Integer.signum(df);
        int y = col + Integer.signum(dc);
        while (x != f || y != c) {
            if (t[x][y] == 0) {
                t[x][y] = ID_MURO;
                boolean atacada = atacaCasilla(t, fila, col, f, c);
                t[x][y] = 0;
                if (atacada) {
                    return true;
                }
            }
            x += Integer.signum(df);
            y += Integer.signum(dc);
        }
        return false;
    }

    public boolean esJaqueMate(int[][] tab, boolean jugador) {
        if (modoDamas) {
            return generarMovimientosValidos(tab, jugador).isEmpty();
        }
        if (sinRey(tab, jugador)) {
            return perdioSinRey(tab, jugador) || generarMovimientosValidos(tab, jugador).isEmpty();
        }
        return enJaque(tab, jugador)
                && generarMovimientosValidos(tab, jugador).isEmpty();
    }

    public boolean esAhogado(int[][] tab, boolean jugador) {
        if (modoDamas || sinRey(tab, jugador)) {
            return false;
        }
        return !enJaque(tab, jugador)
                && generarMovimientosValidos(tab, jugador).isEmpty();
    }

    public boolean materialInsuficiente(int[][] tab) {
        if (modoDamas || modoCementerio || hayMeta() || sinRey(tab, true) || sinRey(tab, false)) {
            return false;
        }
        int menores = 0;
        for (int[] fila : tab) {
            for (int p : fila) {
                if (p == 0) {
                    continue;
                }
                int t = tipo(p);
                if (t == 100 || esBloqueador(p)) {
                    continue;
                }
                if (t == 3 || t == 4) {
                    menores++;
                } else {
                    return false;
                }
            }
        }
        return menores <= 1;
    }

    public static class UndoMovimiento {

        int[][] copia;

        boolean reyBlancoMovido;
        boolean reyNegroMovido;
        boolean torreBlancaIzqMovida;
        boolean torreBlancaDerMovida;
        boolean torreNegraIzqMovida;
        boolean torreNegraDerMovida;
        boolean[][] peonesMovidos;
        Map<Integer, EstadoParca> estadosParca;
    }

    public UndoMovimiento hacerMovimientoConUndo(int[][] tab, Movimiento m) {

        UndoMovimiento u = new UndoMovimiento();
        u.copia = copiarTablero(tab);
        u.reyBlancoMovido = reyBlancoMovido;
        u.reyNegroMovido = reyNegroMovido;
        u.torreBlancaIzqMovida = torreBlancaIzqMovida;
        u.torreBlancaDerMovida = torreBlancaDerMovida;
        u.torreNegraIzqMovida = torreNegraIzqMovida;
        u.torreNegraDerMovida = torreNegraDerMovida;
        if (peonesMovidos != null) {
            u.peonesMovidos = copiarBooleanos(peonesMovidos);
        }
        u.estadosParca = copiarEstadosParca();
        hacerMovimiento(tab, m);

        return u;
    }

    public void deshacerMovimiento(int[][] tab, UndoMovimiento u) {

        for (int i = 0; i < tab.length; i++) {
            System.arraycopy(u.copia[i], 0, tab[i], 0, tab[i].length);
        }
        reyBlancoMovido = u.reyBlancoMovido;
        reyNegroMovido = u.reyNegroMovido;
        torreBlancaIzqMovida = u.torreBlancaIzqMovida;
        torreBlancaDerMovida = u.torreBlancaDerMovida;
        torreNegraIzqMovida = u.torreNegraIzqMovida;
        torreNegraDerMovida = u.torreNegraDerMovida;
        if (u.peonesMovidos != null) {
            peonesMovidos = copiarBooleanos(u.peonesMovidos);
        }
        estadosParca.clear();
        if (u.estadosParca != null) {
            estadosParca.putAll(u.estadosParca);
        }
    }
}
