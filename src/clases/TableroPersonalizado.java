package clases;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public final class TableroPersonalizado {

    public static final int LADO_MIN = 3;
    public static final int LADO_MAX = 20;

    public static final int Z_NINGUNA = 0;
    public static final int Z_VICTORIA_BLANCAS = 1;
    public static final int Z_VICTORIA_NEGRAS = 2;
    public static final int Z_VICTORIA_AMBOS = 3;
    public static final int Z_TABLAS_BLANCAS = 4;
    public static final int Z_TABLAS_NEGRAS = 5;
    public static final int Z_TABLAS_AMBOS = 6;
    public static final int Z_RIO = 7;
    public static final int Z_PALACIO_BLANCO = 8;
    public static final int Z_PALACIO_NEGRO = 9;
    public static final int Z_VACIA = 10;

    private static final String[] TOKEN_ZONA = {".", "VB", "VN", "VA", "TB", "TN", "TA", "R", "PB", "PN", "V"};
    private static final int VERSION = 1;

    public static final class FormatoInvalido extends Exception {

        private static final long serialVersionUID = 1L;

        public FormatoInvalido(String mensaje) {
            super(mensaje);
        }
    }

    public String nombre = "Mi tablero";
    public int tipo = ModosJuego.TABLERO_OCCIDENTAL;
    public int filas;
    public int columnas;

    public int[][] piezas;
    public int[][] zonas;

    public boolean enroque;
    public boolean muros;
    public boolean duck;
    public boolean voladoras;
    public int[] piezasVoladoras = {100};
    public int[] piezasPalacio = {100, 22};
    public boolean sinJaques;
    public boolean ahogadoJaque;
    public boolean jaquePerpetuo;
    public boolean dobleSalto = true;
    public boolean inverso;
    public int[] coronaciones = {5};

    /** Modo multijugador (3 a 10 jugadores). Las piezas se guardan positivas y su dueño va en "duenos". */
    public boolean multijugador;
    public ConfigMP mp = new ConfigMP(3);
    /** Número de jugador (1..N) dueño de cada pieza; 0 si no tiene (muros, casillas vacías). */
    public int[][] duenos;
    /** Fila (desde el borde de avance, 0 = último borde) en la que los peones coronan en multijugador. */
    public int filaCoronacionMP;
    public int[][] coronacionMP;

    public TableroPersonalizado() {
        this(8, 8);
    }

    public TableroPersonalizado(int filas, int columnas) {
        this.filas = acotar(filas);
        this.columnas = acotar(columnas);
        piezas = new int[this.filas][this.columnas];
        zonas = new int[this.filas][this.columnas];
        duenos = new int[this.filas][this.columnas];
        coronacionMP = new int[this.filas][this.columnas];
    }

    private static int acotar(int v) {
        return Math.max(LADO_MIN, Math.min(LADO_MAX, v));
    }


    public TableroPersonalizado copiar() {
        TableroPersonalizado t = new TableroPersonalizado(filas, columnas);
        t.nombre = nombre;
        t.tipo = tipo;
        t.piezas = copiarMatriz(piezas);
        t.zonas = copiarMatriz(zonas);
        t.enroque = enroque;
        t.muros = muros;
        t.duck = duck;
        t.voladoras = voladoras;
        t.piezasVoladoras = piezasVoladoras.clone();
        t.piezasPalacio = piezasPalacio.clone();
        t.sinJaques = sinJaques;
        t.ahogadoJaque = ahogadoJaque;
        t.jaquePerpetuo = jaquePerpetuo;
        t.dobleSalto = dobleSalto;
        t.inverso = inverso;
        t.coronaciones = coronaciones.clone();
        t.multijugador = multijugador;
        t.mp = mp.copiar();
        t.duenos = copiarMatriz(duenos);
        t.filaCoronacionMP = filaCoronacionMP;
        t.coronacionMP = copiarMatriz(coronacionMP);
        return t;
    }

    /** Copia todo el contenido de otro tablero a este (para deshacer). */
    public void copiarDe(TableroPersonalizado o) {
        nombre = o.nombre;
        tipo = o.tipo;
        filas = o.filas;
        columnas = o.columnas;
        piezas = copiarMatriz(o.piezas);
        zonas = copiarMatriz(o.zonas);
        enroque = o.enroque;
        muros = o.muros;
        duck = o.duck;
        voladoras = o.voladoras;
        piezasVoladoras = o.piezasVoladoras.clone();
        piezasPalacio = o.piezasPalacio.clone();
        sinJaques = o.sinJaques;
        ahogadoJaque = o.ahogadoJaque;
        jaquePerpetuo = o.jaquePerpetuo;
        dobleSalto = o.dobleSalto;
        inverso = o.inverso;
        coronaciones = o.coronaciones.clone();
        multijugador = o.multijugador;
        mp = o.mp.copiar();
        duenos = copiarMatriz(o.duenos);
        filaCoronacionMP = o.filaCoronacionMP;
        coronacionMP = copiarMatriz(o.coronacionMP);
    }

    public void redimensionar(int nuevasFilas, int nuevasColumnas) {
        int f = acotar(nuevasFilas);
        int c = acotar(nuevasColumnas);
        int[][] p = new int[f][c];
        int[][] z = new int[f][c];
        int[][] d = new int[f][c];
        int[][] m = new int[f][c];
        int copiarFilas = Math.min(f, filas);
        int copiarCols = Math.min(c, columnas);
        for (int k = 0; k < copiarFilas; k++) {
            int origen = filas - 1 - k;
            int destino = f - 1 - k;
            for (int j = 0; j < copiarCols; j++) {
                p[destino][j] = piezas[origen][j];
                z[destino][j] = zonas[origen][j];
                d[destino][j] = duenos[origen][j];
                m[destino][j] = coronacionMP[origen][j];
            }
        }
        filas = f;
        columnas = c;
        piezas = p;
        zonas = z;
        duenos = d;
        coronacionMP = m;
    }

    public void limpiarPiezas() {
        piezas = new int[filas][columnas];
        duenos = new int[filas][columnas];
    }

    public void limpiarZonas() {
        zonas = new int[filas][columnas];
    }

    public String nombreVariante() {
        String limpio = nombre == null ? "" : nombre.replace('"', '\'').replace("\\", "").replaceAll("\\R", " ").strip();
        return limpio.isEmpty() ? "Mi tablero" : limpio;
    }

    public boolean esDamas() {
        return tipo == ModosJuego.TABLERO_DAMAS;
    }

    public boolean esOscura(int i, int j) {
        return ((i + j) % 2 == 1) != inverso;
    }

    public static boolean esPiezaDamas(int id) {
        return id == 11 || id == 12;
    }

    public int ajustarDamas() {
        if (!esDamas()) {
            return 0;
        }
        limpiarZonas();
        int quitadas = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                int p = piezas[i][j];
                if (p != 0 && (!esPiezaDamas(Math.abs(p)) || !esOscura(i, j))) {
                    piezas[i][j] = 0;
                    quitadas++;
                }
            }
        }
        return quitadas;
    }

    public void invertir(boolean valor) {
        if (valor == inverso) {
            return;
        }
        inverso = valor;
        if (esDamas() && columnas % 2 == 0) {
            for (int[] fila : piezas) {
                for (int j = 0; j < columnas / 2; j++) {
                    int aux = fila[j];
                    fila[j] = fila[columnas - 1 - j];
                    fila[columnas - 1 - j] = aux;
                }
            }
        }
    }

    public static boolean zonaCompatible(int zona, int tipoTablero) {
        if (zona == Z_NINGUNA) {
            return true;
        }
        if (tipoTablero == ModosJuego.TABLERO_DAMAS) {
            return false;
        }
        if (zona == Z_VACIA) {
            return true;
        }
        boolean esChina = zona >= Z_RIO;
        return esChina == (tipoTablero == ModosJuego.TABLERO_XIANGQI);
    }

    /** Quita las casillas que no existen en el tipo de tablero actual (río y palacio en el occidental, etc.). */
    public int quitarZonasIncompatibles() {
        int quitadas = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (!zonaCompatible(zonas[i][j], tipo)) {
                    zonas[i][j] = Z_NINGUNA;
                    quitadas++;
                }
            }
        }
        return quitadas;
    }

    public static boolean idPermitido(int id) {
        if (id == 13 || id == 96) {
            return false;
        }
        boolean rango = (id >= 1 && id <= 37) || id == TableroLogica.ID_DRAGON || (id >= 97 && id <= 100) || id == 200 || (id >= 201 && id <= 300);
        return rango && Piezas.get(id) != null;
    }

    private static int[][] copiarMatriz(int[][] o) {
        int[][] r = new int[o.length][];
        for (int i = 0; i < o.length; i++) {
            r[i] = o[i].clone();
        }
        return r;
    }

    private int[][] celdas(int... buscadas) {
        List<int[]> r = new ArrayList<>();
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                for (int z : buscadas) {
                    if (zonas[i][j] == z) {
                        r.add(new int[]{i + 1, j + 1});
                        break;
                    }
                }
            }
        }
        return r.isEmpty() ? null : r.toArray(new int[0][]);
    }

   public ModosJuego.ConfiguracionJuego aConfiguracion() {
        ModosJuego.ConfiguracionJuego c = new ModosJuego.ConfiguracionJuego();
        c.disposicion = copiarMatriz(piezas);
        c.inverso = inverso;
        if (esDamas()) {
            c.damas = true;
            return c;
        }
        c.tipoTablero = tipo;
        c.dobleSalto = dobleSalto;
        c.permitirEnroque = enroque;
        c.muros = muros;
        c.Duck = duck;
        c.sinJaques = sinJaques;
        c.ahogadoJaque = ahogadoJaque;
        c.jaquePerpetuo = jaquePerpetuo;
        c.coronaciones = coronaciones.clone();

        c.casillaGanadoraBlanca = celdas(Z_VICTORIA_BLANCAS);
        c.casillaGanadoraNegra = celdas(Z_VICTORIA_NEGRAS);
        c.casillaGanadora = celdas(Z_VICTORIA_AMBOS);
        c.casillaTablasBlanca = celdas(Z_TABLAS_BLANCAS);
        c.casillaTablasNegra = celdas(Z_TABLAS_NEGRAS);
        c.casillaTablas = celdas(Z_TABLAS_AMBOS);

        c.casillaVacia = celdas(Z_VACIA);
        c.casillaRio = celdas(Z_RIO);
        c.casillaPalacioBlanca = celdas(Z_PALACIO_BLANCO);
        c.casillaPalacioNegra = celdas(Z_PALACIO_NEGRO);
        if (c.casillaPalacioBlanca != null || c.casillaPalacioNegra != null) {
            c.piezasPalacio = piezasPalacio.clone();
        }
        if (voladoras) {
            c.piezaVoladora = piezasVoladoras.clone();
        }
        return c;
    }

    public TableroLogica crearLogica() {
        ModosJuego.ConfiguracionJuego c = aConfiguracion();
        TableroLogica l = new TableroLogica();
        l.tableroInicial = copiarMatriz(piezas);
        l.permitirEnroque = c.permitirEnroque;
        l.reiniciarEstado();
        l.iniciarEstadoPeones(l.tableroInicial);
        l.dobleSalto = c.dobleSalto;
        l.modoDamas = c.damas;
        l.sinJaques = c.sinJaques;
        l.ahogadoJaque = c.ahogadoJaque;
        l.establecerCasillasGanadoras(c.casillaGanadora, c.casillaGanadoraBlanca, c.casillaGanadoraNegra, filas, columnas);
        l.establecerCasillasVacias(c.casillaVacia, filas, columnas);
        l.establecerCasillasTablas(c.casillaTablas, c.casillaTablasBlanca, c.casillaTablasNegra, filas, columnas);
        l.puedenEntrar = c.puedenEntrar;
        l.establecerRio(c.casillaRio, filas, columnas);
        l.establecerPalacios(c.casillaPalacioBlanca, c.casillaPalacioNegra, c.piezasPalacio, filas, columnas);
        l.piezaVoladora = c.piezaVoladora;
        l.jaquePerpetuo = c.jaquePerpetuo;
        l.coronaciones = ModosJuego.limpiarCoronaciones(c.coronaciones);
        return l;
    }

   public static TableroPersonalizado desdeConfiguracion(ModosJuego.ConfiguracionJuego c, String nombre) {
        int f = c.tablero.length;
        int co = c.tablero[0].length;
        TableroPersonalizado t = new TableroPersonalizado(f, co);
        t.nombre = nombre;
        t.tipo = c.damas ? ModosJuego.TABLERO_DAMAS : c.tipoTablero;
        t.dobleSalto = c.dobleSalto;
        t.inverso = c.inverso;
        t.coronaciones = ModosJuego.limpiarCoronaciones(c.coronaciones);
        for (int i = 0; i < t.filas; i++) {
            for (int j = 0; j < t.columnas; j++) {
                int p = c.tablero[i][j];
                if (p != 0 && idPermitido(TableroLogica.tipo(p))) {
                    t.piezas[i][j] = p;
                }
            }
        }
        t.muros = false;
        t.enroque = c.permitirEnroque;
        t.duck = c.Duck;
        t.sinJaques = c.sinJaques;
        t.ahogadoJaque = c.ahogadoJaque;
        t.jaquePerpetuo = c.jaquePerpetuo;
        t.voladoras = c.piezaVoladora != null && c.piezaVoladora.length > 0;
        if (t.voladoras) {
            t.piezasVoladoras = c.piezaVoladora.clone();
        }
        if (c.piezasPalacio != null && c.piezasPalacio.length > 0) {
            t.piezasPalacio = c.piezasPalacio.clone();
        }

        boolean[][] vb = marcas(c.casillaGanadoraBlanca, f, co);
        boolean[][] vn = marcas(c.casillaGanadoraNegra, f, co);
        boolean[][] va = marcas(c.casillaGanadora, f, co);
        boolean[][] tb = marcas(c.casillaTablasBlanca, f, co);
        boolean[][] tn = marcas(c.casillaTablasNegra, f, co);
        boolean[][] ta = marcas(c.casillaTablas, f, co);
        boolean[][] rio = marcas(c.casillaRio, f, co);
        boolean[][] pb = marcas(c.casillaPalacioBlanca, f, co);
        boolean[][] pn = marcas(c.casillaPalacioNegra, f, co);
        boolean[][] vacias = marcas(c.casillaVacia, f, co);
        for (int i = 0; i < t.filas; i++) {
            for (int j = 0; j < t.columnas; j++) {
                boolean gb = vb[i][j] || va[i][j];
                boolean gn = vn[i][j] || va[i][j];
                boolean db = tb[i][j] || ta[i][j];
                boolean dn = tn[i][j] || ta[i][j];
                int z = Z_NINGUNA;
                if (vacias[i][j]) {
                    z = Z_VACIA;
                } else if (gb || gn) {
                    z = gb && gn ? Z_VICTORIA_AMBOS : (gb ? Z_VICTORIA_BLANCAS : Z_VICTORIA_NEGRAS);
                } else if (db || dn) {
                    z = db && dn ? Z_TABLAS_AMBOS : (db ? Z_TABLAS_BLANCAS : Z_TABLAS_NEGRAS);
                } else if (rio[i][j]) {
                    z = Z_RIO;
                } else if (pb[i][j]) {
                    z = Z_PALACIO_BLANCO;
                } else if (pn[i][j]) {
                    z = Z_PALACIO_NEGRO;
                }
                t.zonas[i][j] = z;
            }
        }
        return t;
    }

    private static boolean[][] marcas(int[][] lista, int f, int c) {
        boolean[][] r = new boolean[f][c];
        if (lista != null) {
            for (int[] p : lista) {
                if (p[0] >= 1 && p[0] <= f && p[1] >= 1 && p[1] <= c) {
                    r[p[0] - 1][p[1] - 1] = true;
                }
            }
        }
        return r;
    }

     public List<String> errores() {
        List<String> r = new ArrayList<>();
        if (multijugador && !esDamas()) {
            return erroresMP();
        }
        if (esDamas()) {
            boolean blanca = false;
            boolean negra = false;
            for (int[] fila : piezas) {
                for (int p : fila) {
                    blanca |= p > 0;
                    negra |= p < 0;
                }
            }
            if (!blanca) {
                r.add("Falta una ficha blanca.");
            }
            if (!negra) {
                r.add("Falta una ficha negra.");
            }
            if (r.isEmpty() && crearLogica().generarMovimientosValidos(copiarMatriz(piezas), true).isEmpty()) {
                r.add("Las blancas no tienen ninguna jugada legal al empezar.");
            }
            return r;
        }
        boolean blancas = false;
        boolean negras = false;
        for (int[] fila : piezas) {
            for (int p : fila) {
                if (p != 0 && !TableroLogica.esBloqueador(p)) {
                    blancas |= p > 0;
                    negras |= p < 0;
                }
            }
        }
        if (!blancas) {
            r.add("Falta al menos una pieza blanca.");
        }
        if (!negras) {
            r.add("Falta al menos una pieza negra.");
        }
        if (!r.isEmpty()) {
            return r;
        }
        try {
            TableroLogica l = crearLogica();
            int[][] t = copiarMatriz(piezas);
            if (voladoras && l.piezasVoladorasEnfrentadas(t)) {
                r.add("Hay piezas voladoras enfrentadas en una columna libre.");
            } else if (l.enJaque(t, false)) {
                r.add("El rey negro empieza en jaque (las blancas mueven primero).");
            } else if (l.sinFormaDeJaque(t, true)) {
                r.add("Las blancas no tienen rey ni forma de dar jaque: empezarían perdidas.");
            } else if (l.sinFormaDeJaque(t, false)) {
                r.add("Las negras no tienen rey ni forma de dar jaque: empezarían perdidas.");
            } else if (l.generarMovimientosValidos(t, true).isEmpty()) {
                r.add("Las blancas no tienen ninguna jugada legal al empezar.");
            }
        } catch (RuntimeException e) {
            r.add("La configuración no es válida: " + e.getMessage());
        }
        return r;
    }

    /** Activa el modo multijugador: las blancas pasan a ser del jugador 1 y las negras del jugador 2. */
    public void activarMultijugador() {
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                int p = piezas[i][j];
                if (p == 0 || TableroLogica.esBloqueador(p)) {
                    piezas[i][j] = Math.abs(p);
                    duenos[i][j] = 0;
                } else {
                    duenos[i][j] = p > 0 ? 1 : 2;
                    piezas[i][j] = Math.abs(p);
                }
            }
        }
        for (int[] fila : zonas) {
            for (int j = 0; j < fila.length; j++) {
                if (fila[j] >= Z_VICTORIA_BLANCAS && fila[j] <= Z_TABLAS_AMBOS) {
                    fila[j] = Z_NINGUNA;
                }
            }
        }
        multijugador = true;
        mp.corregir();
    }

    /** Desactiva el modo multijugador: el jugador 1 vuelve a ser blancas y el resto negras. */
    public void desactivarMultijugador() {
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                int p = piezas[i][j];
                if (p != 0 && !TableroLogica.esBloqueador(p)) {
                    piezas[i][j] = duenos[i][j] == 1 ? Math.abs(p) : -Math.abs(p);
                }
                duenos[i][j] = 0;
            }
        }
        coronacionMP = new int[filas][columnas];
        multijugador = false;
    }

    /** Quita las piezas de los jugadores que ya no existen al bajar la cantidad de jugadores. Devuelve cuántas quitó. */
    public int quitarPiezasDeJugadoresSobrantes() {
        int n = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                coronacionMP[i][j] &= (1 << mp.jugadores) - 1;
                if (piezas[i][j] != 0 && duenos[i][j] > mp.jugadores) {
                    piezas[i][j] = 0;
                    duenos[i][j] = 0;
                    n++;
                }
            }
        }
        return n;
    }

    /** Cantidad de piezas (no muros) de un jugador del modo multijugador. */
    public int piezasDeJugador(int numero) {
        int n = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (piezas[i][j] != 0 && duenos[i][j] == numero && !TableroLogica.esBloqueador(piezas[i][j])) {
                    n++;
                }
            }
        }
        return n;
    }

    private int reyesDeJugador(int numero) {
        int n = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (piezas[i][j] != 0 && duenos[i][j] == numero && TableroLogica.esReal(piezas[i][j])) {
                    n++;
                }
            }
        }
        return n;
    }

    private List<String> erroresMP() {
        List<String> r = new ArrayList<>();
        mp.corregir();
        for (int k = 1; k <= mp.jugadores; k++) {
            if (piezasDeJugador(k) == 0) {
                r.add("El jugador " + k + " (" + mp.colores[k - 1].nombre + ") no tiene ninguna pieza.");
            }
        }
        if (!r.isEmpty()) {
            return r;
        }
        try {
            LogicaMP l = new LogicaMP(this, null);
            for (int k = 0; k < mp.jugadores; k++) {
                if (l.enJaque(k)) {
                    r.add("El jugador " + (k + 1) + " (" + mp.colores[k].nombre + ") empieza en jaque.");
                }
            }
            if (r.isEmpty() && l.legalesTurno.isEmpty()) {
                r.add("El jugador 1 no tiene ninguna jugada legal al empezar.");
            }
        } catch (RuntimeException e) {
            r.add("La configuración no es válida: " + e.getMessage());
        }
        return r;
    }

    private List<String> avisosMP() {
        List<String> r = new ArrayList<>();
        for (int k = 1; k <= mp.jugadores; k++) {
            int reyes = reyesDeJugador(k);
            if (reyes == 0) {
                r.add("El jugador " + k + " (" + mp.colores[k - 1].nombre + ") no tiene rey: no podrá recibir jaque mate.");
            } else if (reyes > 1) {
                r.add("El jugador " + k + " (" + mp.colores[k - 1].nombre + ") tiene más de un rey: deja solo uno para que funcionen el jaque y el jaque mate.");
            }
        }
        if (mp.hayEquipos()) {
            r.add("Hay equipos: los compañeros no se dan jaque ni se capturan entre sí.");
        }
        return r;
    }

    public List<String> avisos() {
        List<String> r = new ArrayList<>();
        if (esDamas()) {
            return r;
        }
        if (multijugador) {
            return avisosMP();
        }
        int realesBlancos = 0;
        int realesNegros = 0;
        boolean peonSinRecorrido = false;
        int libres = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                int p = piezas[i][j];
                if (p == 0) {
                    if (zonas[i][j] != Z_VACIA) {
                        libres++;
                    }
                    continue;
                }
                if (TableroLogica.esReal(p)) {
                    if (p > 0) {
                        realesBlancos++;
                    } else {
                        realesNegros++;
                    }
                }
                Pieza info = Piezas.get(TableroLogica.tipo(p));
                String tp = info == null ? null : info.getTipo();
                if (tp != null && tp.startsWith("Peón")) {
                    if ((p > 0 && i == 0) || (p < 0 && i == filas - 1)) {
                        peonSinRecorrido = true;
                    }
                }
            }
        }
        if (realesBlancos > 1 || realesNegros > 1) {
            r.add("Hay más de una pieza tipo rey por bando: tienes que dejar uno para que se activen los Jaque y Jaque Mate.");
        }
        if (peonSinRecorrido) {
            r.add("Hay un peón en la última fila de su avance: no podrá moverse hacia adelante.");
        }
        boolean pb = false;
        boolean pn = false;
        boolean algunaMeta = false;
        for (int[] fila : zonas) {
            for (int z : fila) {
                pb |= z == Z_PALACIO_BLANCO;
                pn |= z == Z_PALACIO_NEGRO;
                algunaMeta |= z >= Z_VICTORIA_BLANCAS && z <= Z_VICTORIA_AMBOS;
            }
        }
        if (realesBlancos == 0) {
            r.add("Las blancas no tienen rey: pierden sin piezas, sin jugadas o sin forma de dar jaque.");
        }
        if (realesNegros == 0) {
            r.add("Las negras no tienen rey: pierden sin piezas, sin jugadas o sin forma de dar jaque.");
        }
        if (pb != pn) {
            r.add("Solo un bando tiene palacio");
        }
        if (muros && libres < 5) {
            r.add("Casi no hay casillas libres para los muros aleatorios.");
        }
        if (algunaMeta && muros) {
            r.add("Los muros aleatorios pueden caer sobre una casilla de victoria.");
        }
        return r;
    }


    public static TableroPersonalizado desdeModo(int modo) {
        ModosJuego.ConfiguracionJuego c = new ModosJuego().gameMode(modo);
        int[][] d = c.disposicion;
        TableroPersonalizado t = new TableroPersonalizado(d.length, d[0].length);
        t.nombre = ModosJuego.nombreModo(modo);
        t.multijugador = true;
        t.coronaciones = c.coronaciones.clone();
        t.filaCoronacionMP = 0;
        t.enroque = c.permitirEnroque;
        t.dobleSalto = c.dobleSalto;
        int jugadores = 0;
        for (int i = 0; i < t.filas; i++) {
            for (int j = 0; j < t.columnas; j++) {
                if (d[i][j] != 0) {
                    t.piezas[i][j] = d[i][j] % 1000;
                    t.duenos[i][j] = d[i][j] / 1000;
                    jugadores = Math.max(jugadores, t.duenos[i][j]);
                }
            }
        }
        if (c.casillaVacia != null) {
            for (int[] v : c.casillaVacia) {
                t.zonas[v[0] - 1][v[1] - 1] = Z_VACIA;
            }
        }
        t.mp = jugadores == 4 ? ConfigMP.clasico() : new ConfigMP(jugadores);
        DireccionMP[] direcciones = {DireccionMP.ADELANTE, DireccionMP.DERECHA, DireccionMP.ATRAS, DireccionMP.IZQUIERDA};
        int[][] datos = c.jugadoresMP();
        for (int k = 0; k < jugadores; k++) {
            if (datos[k] != null) {
                t.mp.colores[k] = ColorMP.values()[datos[k][0] - 1];
                t.mp.direcciones[k] = direcciones[datos[k][1] - 1];
                t.mp.equipos[k] = datos[k][2];
            }
        }
        t.mp.corregir();
        if (c.casillaCorona != null) {
            for (int k = 0; k < Math.min(jugadores, c.casillaCorona.length); k++) {
                for (int[] p : c.casillaCorona[k]) {
                    if (t.zonas[p[0] - 1][p[1] - 1] != Z_VACIA) {
                        t.coronacionMP[p[0] - 1][p[1] - 1] |= 1 << k;
                    }
                }
            }
        }
        return t;
    }


    private static String bool(boolean b) {
        return b ? "si" : "no";
    }

    public String aTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("# NeoChess - tablero personalizado\n");
        sb.append("# Se puede editar a mano. Las lineas que empiezan con # son comentarios.\n");
        sb.append("#\n");
        sb.append("# Piezas:  b<id> = blancas, n<id> = negras, . = vacia   (ej. b100 = rey blanco)\n");
        sb.append("#          j<n>_<id> = pieza del jugador n (solo con multijugador=si, ej. j2_100 = rey del jugador 2)\n");
        sb.append("# Casillas: . ninguna | VB VN VA victoria blancas/negras/ambos | TB TN TA tablas blancas/negras/ambos\n");
        sb.append("#           R rio | PB PN palacio blanco / negro | V casilla vacia\n");
        sb.append("version=").append(VERSION).append('\n');
        sb.append("nombre=").append(nombre.replace('\n', ' ')).append('\n');
        sb.append("tipo=").append(tipo == ModosJuego.TABLERO_XIANGQI ? "chino" : esDamas() ? "damas" : "occidental").append('\n');
        sb.append("filas=").append(filas).append('\n');
        sb.append("columnas=").append(columnas).append('\n');
        sb.append("enroque=").append(bool(enroque)).append('\n');
        sb.append("muros=").append(bool(muros)).append('\n');
        sb.append("duck=").append(bool(duck)).append('\n');
        sb.append("voladoras=").append(bool(voladoras)).append('\n');
        sb.append("piezasVoladoras=").append(unir(piezasVoladoras)).append('\n');
        sb.append("piezasPalacio=").append(unir(piezasPalacio)).append('\n');
        sb.append("sinJaques=").append(bool(sinJaques)).append('\n');
        sb.append("ahogadoJaque=").append(bool(ahogadoJaque)).append('\n');
        sb.append("jaquePerpetuo=").append(bool(jaquePerpetuo)).append('\n');
        sb.append("dobleSalto=").append(bool(dobleSalto)).append('\n');
        sb.append("inverso=").append(bool(inverso)).append('\n');
        sb.append("coronaciones=").append(java.util.Arrays.stream(coronaciones)
                .mapToObj(String::valueOf).collect(java.util.stream.Collectors.joining(","))).append('\n');
        if (multijugador) {
            sb.append("multijugador=si\n");
            sb.append("jugadores=").append(mp.jugadores).append('\n');
            sb.append("coronacionFila=").append(filaCoronacionMP).append('\n');
            StringBuilder marcas = new StringBuilder();
            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < columnas; j++) {
                    if (coronacionMP[i][j] != 0) {
                        marcas.append(marcas.length() > 0 ? ";" : "").append(i).append(':').append(j)
                                .append(':').append(coronacionMP[i][j]);
                    }
                }
            }
            if (marcas.length() > 0) {
                sb.append("coronacionCasillas=").append(marcas).append('\n');
            }
            for (int k = 0; k < mp.jugadores; k++) {
                sb.append("jugador").append(k + 1).append("=ia:").append(mp.tipos[k].name().toLowerCase(Locale.ROOT))
                        .append(",color:").append(mp.colores[k].carpeta)
                        .append(",dir:").append(mp.direcciones[k].clave())
                        .append(",equipo:").append(mp.equipos[k]).append('\n');
            }
        }
        sb.append("tablero:\n");
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (j > 0) {
                    sb.append(' ');
                }
                int p = piezas[i][j];
                if (p != 0 && multijugador && duenos[i][j] > 0) {
                    sb.append('j').append(duenos[i][j]).append('_').append(Math.abs(p));
                } else {
                    sb.append(p == 0 ? "." : (p > 0 ? "b" : "n") + Math.abs(p));
                }
            }
            sb.append('\n');
        }
        sb.append("casillas:\n");
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (j > 0) {
                    sb.append(' ');
                }
                sb.append(TOKEN_ZONA[zonas[i][j]]);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String unir(int[] ids) {
        return java.util.Arrays.stream(ids).mapToObj(String::valueOf)
                .collect(java.util.stream.Collectors.joining(","));
    }

    private static int[] leerPiezas(String v, int linea, String clave) throws FormatoInvalido {
        List<Integer> ids = new ArrayList<>();
        for (String parte : v.split(",")) {
            int id;
            try {
                id = Integer.parseInt(parte.trim());
            } catch (NumberFormatException e) {
                throw new FormatoInvalido("Línea " + linea + ": \"" + parte + "\" no es un número válido para " + clave + ".");
            }
            if (!idPermitido(id)) {
                throw new FormatoInvalido("Línea " + linea + ": la pieza " + id + " no se puede usar en " + clave + ".");
            }
            ids.add(id);
        }
        return ids.stream().mapToInt(Integer::intValue).toArray();
    }

    public void guardar(File archivo) throws IOException {
        Files.writeString(archivo.toPath(), aTexto(), StandardCharsets.UTF_8);
    }

    public static TableroPersonalizado cargar(File archivo) throws IOException, FormatoInvalido {
        return desdeTexto(Files.readString(archivo.toPath(), StandardCharsets.UTF_8));
    }

    private static boolean leerBool(String v, int linea, String clave) throws FormatoInvalido {
        switch (v.toLowerCase(Locale.ROOT)) {
            case "si":
            case "sí":
            case "true":
            case "yes":
            case "1":
                return true;
            case "no":
            case "false":
            case "0":
                return false;
            default:
                throw new FormatoInvalido("Línea " + linea + ": \"" + v + "\" no es válido para " + clave + " (usa si o no).");
        }
    }

    private static int leerLado(String v, int linea, String clave) throws FormatoInvalido {
        try {
            int n = Integer.parseInt(v.trim());
            if (n < LADO_MIN || n > LADO_MAX) {
                throw new FormatoInvalido("Línea " + linea + ": " + clave + " debe estar entre " + LADO_MIN + " y " + LADO_MAX + ".");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new FormatoInvalido("Línea " + linea + ": \"" + v + "\" no es un número válido para " + clave + ".");
        }
    }

    private static void leerJugadorMP(ConfigMP cfg, String clave, String valor, int linea) throws FormatoInvalido {
        int k;
        try {
            k = Integer.parseInt(clave.substring(7));
        } catch (NumberFormatException e) {
            throw new FormatoInvalido("Línea " + linea + ": opción desconocida \"" + clave + "\".");
        }
        if (k < 1 || k > ConfigMP.MAX_JUGADORES) {
            throw new FormatoInvalido("Línea " + linea + ": el jugador debe estar entre 1 y " + ConfigMP.MAX_JUGADORES + ".");
        }
        for (String parte : valor.split(",")) {
            int dp = parte.indexOf(':');
            if (dp < 0) {
                throw new FormatoInvalido("Línea " + linea + ": se esperaba campo:valor en \"" + parte + "\".");
            }
            String campo = parte.substring(0, dp).strip().toLowerCase(Locale.ROOT);
            String v = parte.substring(dp + 1).strip().toLowerCase(Locale.ROOT);
            switch (campo) {
                case "ia":
                    cfg.tipos[k - 1] = JugadorMP.Tipo.deTexto(v);
                    break;
                case "color": {
                    ColorMP encontrado = null;
                    for (ColorMP c : ColorMP.values()) {
                        if (c.carpeta.equals(v) || c.nombre.toLowerCase(Locale.ROOT).equals(v)) {
                            encontrado = c;
                        }
                    }
                    if (encontrado == null) {
                        throw new FormatoInvalido("Línea " + linea + ": el color \"" + v + "\" no existe.");
                    }
                    cfg.colores[k - 1] = encontrado;
                    break;
                }
                case "dir":
                    cfg.direcciones[k - 1] = DireccionMP.deTexto(v);
                    break;
                case "equipo":
                    try {
                        cfg.equipos[k - 1] = Integer.parseInt(v);
                    } catch (NumberFormatException e) {
                        throw new FormatoInvalido("Línea " + linea + ": \"" + v + "\" no es un equipo válido.");
                    }
                    break;
                default:
                    throw new FormatoInvalido("Línea " + linea + ": campo desconocido \"" + campo + "\" en " + clave + ".");
            }
        }
    }

    private static int[] leerCoronaciones(String v, int linea) throws FormatoInvalido {
        List<Integer> ids = new ArrayList<>();
        for (String parte : v.split(",")) {
            if (parte.isBlank()) {
                continue;
            }
            int id;
            try {
                id = Integer.parseInt(parte.strip());
            } catch (NumberFormatException e) {
                throw new FormatoInvalido("Línea " + linea + ": \"" + parte + "\" no es un número de pieza válido.");
            }
            if (!ModosJuego.esCoronacionValida(id)) {
                throw new FormatoInvalido("Línea " + linea + ": la pieza " + id + " no sirve para coronar.");
            }
            if (!ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids.isEmpty() ? new int[]{5} : ids.stream().mapToInt(Integer::intValue).toArray();
    }

    public static TableroPersonalizado desdeTexto(String texto) throws FormatoInvalido {
        String[] lineas = texto.replace("﻿", "").split("\\R", -1);

        String nombre = null;
        String tipoTexto = "occidental";
        int filas = 8;
        int columnas = 8;
        boolean enroque = false;
        boolean muros = false;
        boolean duck = false;
        boolean voladoras = false;
        boolean sinJaques = false;
        boolean ahogadoJaque = false;
        boolean jaquePerpetuo = false;
        boolean dobleSalto = true;
        boolean inverso = false;
        int[] coronaciones = {5};
        int[] piezasVoladoras = {100};
        int[] piezasPalacio = {100, 22};
        boolean multijugador = false;
        int cantidadJugadores = 3;
        int coronacionFila = 0;
        String marcasCoronacion = "";
        ConfigMP cfgMP = new ConfigMP(3);
        boolean tieneFilas = false;
        boolean tieneColumnas = false;

        int seccion = 0; // 0 cabecera, 1 tablero, 2 casillas
        List<String[]> filasPiezas = new ArrayList<>();
        List<Integer> numerosPiezas = new ArrayList<>();
        List<String[]> filasZonas = new ArrayList<>();
        List<Integer> numerosZonas = new ArrayList<>();

        for (int n = 0; n < lineas.length; n++) {
            String l = lineas[n].strip();
            int numero = n + 1;
            if (l.isEmpty() || l.startsWith("#")) {
                continue;
            }
            if (l.equalsIgnoreCase("tablero:")) {
                seccion = 1;
                continue;
            }
            if (l.equalsIgnoreCase("casillas:")) {
                seccion = 2;
                continue;
            }
            if (seccion == 0) {
                int eq = l.indexOf('=');
                if (eq < 0) {
                    throw new FormatoInvalido("Línea " + numero + ": se esperaba clave=valor, y se encontró \"" + l + "\".");
                }
                String clave = l.substring(0, eq).strip().toLowerCase(Locale.ROOT);
                String valor = l.substring(eq + 1).strip();
                switch (clave) {
                    case "version":
                        try {
                            if (Integer.parseInt(valor) > VERSION) {
                                throw new FormatoInvalido("Línea " + numero + ": el archivo es de una versión más nueva (" + valor + ").");
                            }
                        } catch (NumberFormatException e) {
                            throw new FormatoInvalido("Línea " + numero + ": versión inválida \"" + valor + "\".");
                        }
                        break;
                    case "nombre":
                        nombre = valor;
                        break;
                    case "tipo":
                        tipoTexto = valor.toLowerCase(Locale.ROOT);
                        if (!tipoTexto.equals("occidental") && !tipoTexto.equals("chino") && !tipoTexto.equals("damas")) {
                            throw new FormatoInvalido("Línea " + numero + ": tipo debe ser occidental, chino o damas.");
                        }
                        break;
                    case "filas":
                        filas = leerLado(valor, numero, "filas");
                        tieneFilas = true;
                        break;
                    case "columnas":
                        columnas = leerLado(valor, numero, "columnas");
                        tieneColumnas = true;
                        break;
                    case "enroque":
                        enroque = leerBool(valor, numero, clave);
                        break;
                    case "muros":
                        muros = leerBool(valor, numero, clave);
                        break;
                    case "duck":
                        duck = leerBool(valor, numero, clave);
                        break;
                    case "voladoras":
                        voladoras = leerBool(valor, numero, clave);
                        break;
                    case "sinjaques":
                        sinJaques = leerBool(valor, numero, "sinJaques");
                        break;
                    case "ahogadojaque":
                        ahogadoJaque = leerBool(valor, numero, "ahogadoJaque");
                        break;
                    case "jaqueperpetuo":
                        jaquePerpetuo = leerBool(valor, numero, "jaquePerpetuo");
                        break;
                    case "doblesalto":
                        dobleSalto = leerBool(valor, numero, "dobleSalto");
                        break;
                    case "inverso":
                        inverso = leerBool(valor, numero, clave);
                        break;
                    case "piezasvoladoras":
                        piezasVoladoras = leerPiezas(valor, numero, "piezasVoladoras");
                        break;
                    case "piezaspalacio":
                        piezasPalacio = leerPiezas(valor, numero, "piezasPalacio");
                        break;
                    case "coronaciones":
                        coronaciones = leerCoronaciones(valor, numero);
                        break;
                    case "multijugador":
                        multijugador = leerBool(valor, numero, clave);
                        break;
                    case "jugadores":
                        try {
                            cantidadJugadores = Integer.parseInt(valor.trim());
                        } catch (NumberFormatException e) {
                            throw new FormatoInvalido("Línea " + numero + ": \"" + valor + "\" no es un número de jugadores válido.");
                        }
                        if (cantidadJugadores < ConfigMP.MIN_JUGADORES || cantidadJugadores > ConfigMP.MAX_JUGADORES) {
                            throw new FormatoInvalido("Línea " + numero + ": jugadores debe estar entre "
                                    + ConfigMP.MIN_JUGADORES + " y " + ConfigMP.MAX_JUGADORES + ".");
                        }
                        break;
                    case "coronacioncasillas":
                        marcasCoronacion = valor.trim();
                        break;
                    case "coronacionfila":
                        try {
                            coronacionFila = Math.max(0, Integer.parseInt(valor.trim()));
                        } catch (NumberFormatException e) {
                            throw new FormatoInvalido("Línea " + numero + ": \"" + valor + "\" no es válido para coronacionFila.");
                        }
                        break;
                    default:
                        if (clave.startsWith("jugador") && clave.length() > 7 && Character.isDigit(clave.charAt(7))) {
                            leerJugadorMP(cfgMP, clave, valor, numero);
                            break;
                        }
                        throw new FormatoInvalido("Línea " + numero + ": opción desconocida \"" + clave + "\".");
                }
            } else if (seccion == 1) {
                filasPiezas.add(l.split("\\s+"));
                numerosPiezas.add(numero);
            } else {
                filasZonas.add(l.split("\\s+"));
                numerosZonas.add(numero);
            }
        }

        if (!tieneFilas || !tieneColumnas) {
            throw new FormatoInvalido("Faltan las líneas filas= y columnas=.");
        }
        if (filasPiezas.size() != filas) {
            throw new FormatoInvalido("La sección tablero: tiene " + filasPiezas.size() + " filas y filas= dice " + filas + ".");
        }

        TableroPersonalizado t = new TableroPersonalizado(filas, columnas);
        if (nombre != null && !nombre.isEmpty()) {
            t.nombre = nombre;
        }
        t.tipo = tipoTexto.equals("chino") ? ModosJuego.TABLERO_XIANGQI
                : tipoTexto.equals("damas") ? ModosJuego.TABLERO_DAMAS : ModosJuego.TABLERO_OCCIDENTAL;
        t.dobleSalto = dobleSalto;
        t.inverso = inverso;
        t.coronaciones = coronaciones;
        t.enroque = enroque;
        t.muros = muros;
        t.duck = duck;
        t.voladoras = voladoras;
        t.piezasVoladoras = piezasVoladoras;
        t.piezasPalacio = piezasPalacio;
        t.sinJaques = sinJaques;
        t.ahogadoJaque = ahogadoJaque;
        t.jaquePerpetuo = jaquePerpetuo;
        t.multijugador = multijugador;
        t.filaCoronacionMP = coronacionFila;
        cfgMP.jugadores = cantidadJugadores;
        cfgMP.corregir();
        t.mp = cfgMP;
        for (String marca : marcasCoronacion.split(";")) {
            if (marca.isEmpty()) {
                continue;
            }
            try {
                String[] p = marca.split(":");
                t.coronacionMP[Integer.parseInt(p[0])][Integer.parseInt(p[1])] = Integer.parseInt(p[2]);
            } catch (RuntimeException e) {
                throw new FormatoInvalido("Casilla de coronación inválida: \"" + marca + "\".");
            }
        }

        for (int i = 0; i < filas; i++) {
            String[] tokens = filasPiezas.get(i);
            int linea = numerosPiezas.get(i);
            if (tokens.length != columnas) {
                throw new FormatoInvalido("Línea " + linea + ": tiene " + tokens.length + " casillas y columnas= dice " + columnas + ".");
            }
            for (int j = 0; j < columnas; j++) {
                String tk = tokens[j];
                if (tk.equals(".")) {
                    continue;
                }
                int dueno = 0;
                String numeroPieza = tk.substring(1);
                if (tk.length() >= 4 && (tk.charAt(0) == 'j' || tk.charAt(0) == 'J') && tk.indexOf('_') > 1) {
                    int guion = tk.indexOf('_');
                    try {
                        dueno = Integer.parseInt(tk.substring(1, guion));
                    } catch (NumberFormatException e) {
                        throw new FormatoInvalido("Línea " + linea + ": \"" + tk + "\" no tiene un número de jugador válido.");
                    }
                    if (dueno < 1 || dueno > ConfigMP.MAX_JUGADORES) {
                        throw new FormatoInvalido("Línea " + linea + ": el jugador de \"" + tk + "\" debe estar entre 1 y " + ConfigMP.MAX_JUGADORES + ".");
                    }
                    numeroPieza = tk.substring(guion + 1);
                } else if (tk.length() < 2 || "bBnN".indexOf(tk.charAt(0)) < 0) {
                    throw new FormatoInvalido("Línea " + linea + ": \"" + tk + "\" no es una pieza (usa b<id> o n<id>, j<n>_<id> en multijugador, o . para vacío).");
                }
                int id;
                try {
                    id = Integer.parseInt(numeroPieza);
                } catch (NumberFormatException e) {
                    throw new FormatoInvalido("Línea " + linea + ": \"" + tk + "\" no tiene un número de pieza válido.");
                }
                if (!idPermitido(id)) {
                    throw new FormatoInvalido("Línea " + linea + ": la pieza " + id + " no existe o no se puede usar en un tablero personalizado.");
                }
                if (dueno > 0) {
                    t.piezas[i][j] = id;
                    t.duenos[i][j] = dueno;
                } else if (multijugador) {
                    t.piezas[i][j] = Character.toLowerCase(tk.charAt(0)) == 'n' ? -id : id;
                } else {
                    t.piezas[i][j] = Character.toLowerCase(tk.charAt(0)) == 'b' ? id : -id;
                }
            }
        }

        try {
            TableroLogica.expandirDragones(copiarMatriz(t.piezas));
        } catch (IllegalArgumentException e) {
            throw new FormatoInvalido(e.getMessage());
        }

        if (!filasZonas.isEmpty()) {
            if (filasZonas.size() != filas) {
                throw new FormatoInvalido("La sección casillas: tiene " + filasZonas.size() + " filas y filas= dice " + filas + ".");
            }
            for (int i = 0; i < filas; i++) {
                String[] tokens = filasZonas.get(i);
                int linea = numerosZonas.get(i);
                if (tokens.length != columnas) {
                    throw new FormatoInvalido("Línea " + linea + ": tiene " + tokens.length + " casillas y columnas= dice " + columnas + ".");
                }
                for (int j = 0; j < columnas; j++) {
                    int z = -1;
                    for (int k = 0; k < TOKEN_ZONA.length; k++) {
                        if (TOKEN_ZONA[k].equalsIgnoreCase(tokens[j])) {
                            z = k;
                            break;
                        }
                    }
                    if (z < 0) {
                        throw new FormatoInvalido("Línea " + linea + ": \"" + tokens[j] + "\" no es un tipo de casilla (usa . VB VN VA TB TN TA R PB PN V).");
                    }
                    t.zonas[i][j] = z;
                }
            }
        }
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (!TableroLogica.esDragon(t.piezas[i][j])) {
                    continue;
                }
                for (int[] celda : TableroLogica.celdasDragon(i, j)) {
                    if (t.zonas[celda[0]][celda[1]] == Z_VACIA) {
                        throw new FormatoInvalido("El Dragón de la casilla {" + (i + 1) + ", " + (j + 1)
                                + "} no puede ocupar la casilla vacía {" + (celda[0] + 1) + ", " + (celda[1] + 1) + "}");
                    }
                }
            }
        }
        t.ajustarDamas();
        return t;
    }
}
