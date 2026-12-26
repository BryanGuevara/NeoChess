package clases;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Reglas del modo multijugador (3 a 10 jugadores, con equipos y direcciones distintas).
 *
 * El motor de {@link TableroLogica} solo entiende dos bandos (+ y -). Para cada jugador se construye
 * una "vista": el tablero rotado para que el avance del jugador sea hacia arriba, donde
 * - las piezas del jugador son positivas,
 * - las de los rivales son negativas,
 * - las de sus compañeros son un obstáculo que ni se captura ni amenaza,
 * - las piezas muertas son un obstáculo inerte que cualquiera puede capturar.
 * Así se reutilizan las reglas de todas las piezas sin tocar el motor.
 */
public class LogicaMP {

    /** Pieza inerte pero capturable (tipo 0): no se mueve ni amenaza. */
    private static final int MUERTA_VISTA = -1000;
    /** Obstáculo que no se puede capturar (el mismo que usa el motor para el pato). */
    private static final int COMPANERO_VISTA = 13;

    public static final int RONDAS_SIN_PROGRESO = 50;

    public final int filas;
    public final int cols;

    /** > 0 pieza viva (su dueño está en dueno), < 0 pieza muerta, 94 casilla inexistente. */
    public int[][] tab;
    public int[][] dueno;
    public boolean[][] movido;
    /** Casillas que no existen en el tablero (esquinas recortadas, etc.). */
    public final boolean[][] vacia;
    private TableroLogica logicaVacias;

    public final JugadorMP[] jug;
    private final TableroLogica motor = new TableroLogica();

    /** Fila (de la vista del jugador) en la que los peones coronan. 0 = el borde del tablero. */
    public int filaCoronacion;
    public int[] coronaciones;
    private String nombreVariante;
    private int[][] coronacionCeldas;

    public int turno;
    public int ronda = 1;
    public boolean huboPrimerMate;
    public boolean terminada;
    private String fenInicial = "";
    private String cabeceraPiezas = "";
    public boolean tablas;
    public boolean rendido;
    /** Números de jugador ganadores (todo el equipo) cuando terminó la partida. */
    public List<Integer> ganadores = new ArrayList<>();
    public String motivoFin = "";
    public int sinProgreso;

    /** Jugadas legales del jugador al que le toca (se calculan al cambiar de turno). */
    public List<Movimiento> legalesTurno = new ArrayList<>();

    private final List<String[]> rondas = new ArrayList<>();
    private String[] rondaActual;

    public static final class Jugada {

        public int jugador;
        public String notacion = "-";
        public boolean captura;
        public boolean jaque;
        public final List<Integer> mates = new ArrayList<>();
    }

    public LogicaMP(TableroPersonalizado t, String nombreHumano) {
        this.filas = t.filas;
        this.cols = t.columnas;
        this.tab = copiar(t.piezas);
        this.dueno = new int[filas][cols];
        this.movido = new boolean[filas][cols];
        this.vacia = new boolean[filas][cols];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                vacia[i][j] = t.zonas[i][j] == TableroPersonalizado.Z_VACIA;
                if (vacia[i][j]) {
                    tab[i][j] = 0;
                }
                dueno[i][j] = t.duenos != null ? t.duenos[i][j] : 0;
                if (tab[i][j] != 0 && !TableroLogica.esBloqueador(tab[i][j]) && dueno[i][j] <= 0) {
                    tab[i][j] = -Math.abs(tab[i][j]);
                }
            }
        }
        TableroLogica.expandirDragones(tab);
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                if (TableroLogica.esDragon(tab[i][j])) {
                    for (int[] celda : TableroLogica.celdasDragon(i, j)) {
                        if (vacia[celda[0]][celda[1]]) {
                            throw new IllegalArgumentException("El Dragón no puede ocupar una casilla vacía del tablero");
                        }
                        dueno[celda[0]][celda[1]] = dueno[i][j];
                    }
                }
            }
        }
        ConfigMP cfg = t.mp != null ? t.mp : ConfigMP.clasico();
        this.jug = cfg.crearJugadores(nombreHumano);
        this.filaCoronacion = Math.max(0, t.filaCoronacionMP);
        this.coronaciones = ModosJuego.limpiarCoronaciones(t.coronaciones);
        this.nombreVariante = t.nombre == null || t.nombre.isBlank() ? "Multijugador" : t.nombre.replace('"', '\'');
        this.coronacionCeldas = copiar(t.coronacionMP);
        configurarMotor(t.dobleSalto);
        rondaActual = new String[jug.length];
        calcularLegalesTurno();
        fenInicial = fen();
        java.util.Set<Integer> usadas = new java.util.TreeSet<>();
        TableroLogica.registrarTipos(tab, usadas);
        cabeceraPiezas = Piezas.cabeceraPGN(usadas).trim();
    }

    private LogicaMP(LogicaMP o) {
        this.filas = o.filas;
        this.cols = o.cols;
        this.tab = copiar(o.tab);
        this.dueno = copiar(o.dueno);
        this.movido = new boolean[filas][];
        this.vacia = new boolean[filas][];
        for (int i = 0; i < filas; i++) {
            movido[i] = o.movido[i].clone();
            vacia[i] = o.vacia[i].clone();
        }
        this.jug = new JugadorMP[o.jug.length];
        for (int i = 0; i < jug.length; i++) {
            JugadorMP a = o.jug[i];
            JugadorMP b = new JugadorMP(a.numero, a.tipo, a.color, a.direccion, a.equipo);
            b.nombre = a.nombre;
            b.estado = a.estado;
            b.jugadasGracia = a.jugadasGracia;
            jug[i] = b;
        }
        this.filaCoronacion = o.filaCoronacion;
        this.coronaciones = o.coronaciones.clone();
        this.nombreVariante = o.nombreVariante;
        this.coronacionCeldas = o.coronacionCeldas;
        this.turno = o.turno;
        this.ronda = o.ronda;
        this.huboPrimerMate = o.huboPrimerMate;
        this.terminada = o.terminada;
        this.tablas = o.tablas;
        this.ganadores = new ArrayList<>(o.ganadores);
        this.sinProgreso = o.sinProgreso;
        this.rondaActual = new String[jug.length];
        configurarMotor(o.motor.dobleSalto);
        this.legalesTurno = new ArrayList<>(o.legalesTurno);
    }

    /** Copia independiente (con su propio motor) para que la IA pueda calcular en otro hilo. */
    /** Notación de una jugada antes de hacerla (sin jaque, mate ni coronación). */
    public String notacionBase(Movimiento m) {
        int pieza = tab[m.fromFila][m.fromCol];
        if (esDragonDe(turno, m.fromFila, m.fromCol)) {
            return notacionDragon(turno, m);
        }
        int destino = tab[m.toFila][m.toCol];
        boolean captura = destino != 0 && !TableroLogica.esBloqueador(destino);
        return letra(pieza) + nombreCasilla(m.fromFila, m.fromCol) + (captura ? "x" : "-") + nombreCasilla(m.toFila, m.toCol);
    }

    /** Jugadas ya hechas por un jugador (0..n-1), sin los pases, con jaque y mate quitados. */
    public List<String> jugadasDe(int p) {
        List<String> r = new ArrayList<>();
        for (String[] ronda : rondas) {
            anotar(r, ronda[p]);
        }
        anotar(r, rondaActual[p]);
        return r;
    }

    private static void anotar(List<String> destino, String t) {
        if (t != null && !t.isEmpty() && !t.equals("-")) {
            destino.add(t.replace("+", "").replace("#", ""));
        }
    }

    /** Resultado al estilo PGN: ganadores (J6+J7), "1/2-1/2" para tablas o "0-0" si todos pierden. */
    public String resultadoPGN() {
        if (!terminada) {
            return "*";
        }
        if (tablas) {
            return "1/2-1/2";
        }
        if (ganadores.isEmpty()) {
            return "0-0";
        }
        StringBuilder sb = new StringBuilder();
        for (int n : ganadores) {
            sb.append(sb.length() > 0 ? "+" : "").append("J").append(n);
        }
        return sb.toString();
    }

    /** Texto completo de la partida para guardarla en partidas/partidasMP (mismo estilo que los PGN normales). */
    public String archivoPGN(String fecha) {
        String resultado = resultadoPGN();
        StringBuilder sb = new StringBuilder();
        sb.append("[Event \"Multijugador\"]\n[Site \"Local Engine\"]\n[Date \"").append(fecha).append("\"]\n[Round \"-\"]\n");
        sb.append("[Result \"").append(resultado).append("\"]\n[Variant \"").append(nombreVariante).append("\"]\n");
        sb.append("[Board \"").append(filas).append("x").append(cols).append("\"]\n");
        sb.append("[Termination \"").append(rendido ? "Rendición" : motivoFin == null ? "" : motivoFin).append("\"]\n");
        sb.append(cabeceraPGN());
        sb.append("[FEN \"").append(fenInicial).append("\"]\n");
        sb.append(cabeceraPiezas).append("\n\n");
        for (String linea : pgn().split("\n")) {
            if (!linea.isBlank()) {
                sb.append(linea.trim()).append("\n");
            }
        }
        sb.append(resultado).append("\n");
        return sb.toString();
    }

    public LogicaMP copiar() {
        return new LogicaMP(this);
    }

    private void configurarMotor(boolean dobleSalto) {
        motor.permitirEnroque = false;
        motor.dobleSalto = dobleSalto;
        motor.coronaciones = coronaciones;
    }

    private static int[][] copiar(int[][] o) {
        int[][] r = new int[o.length][];
        for (int i = 0; i < o.length; i++) {
            r[i] = o[i].clone();
        }
        return r;
    }

    // ------------------------------------------------------------ equipos
    public boolean mismoEquipo(int a, int b) {
        return jug[a].equipo == jug[b].equipo;
    }

    public int cantidad() {
        return jug.length;
    }

    // --------------------------------------------------------------- vistas
    private final class Vista {

        final DireccionMP d;
        final int[][] t;
        final boolean[][] mov;

        Vista(int p) {
            d = jug[p].direccion;
            int fv = d.filasVista(filas, cols);
            int cv = d.colsVista(filas, cols);
            t = new int[fv][cv];
            mov = new boolean[fv][cv];
            for (int r = 0; r < filas; r++) {
                for (int c = 0; c < cols; c++) {
                    int[] q = d.aVista(r, c, filas, cols);
                    int code = tab[r][c];
                    int v;
                    if (code > 0 && !vacia[r][c] && TableroLogica.esPiezaDragon(code)) {
                        mov[q[0]][q[1]] = movido[r][c];
                        continue;
                    }
                    if (vacia[r][c]) {
                        v = TableroLogica.ID_MURO;
                    } else if (code == 0) {
                        v = 0;
                    } else if (TableroLogica.esBloqueador(code)) {
                        v = Math.abs(code);
                    } else if (code < 0) {
                        v = MUERTA_VISTA;
                    } else {
                        int o = dueno[r][c] - 1;
                        if (o == p) {
                            v = code;
                        } else if (o < 0 || o >= jug.length) {
                            v = MUERTA_VISTA;
                        } else if (mismoEquipo(o, p)) {
                            v = COMPANERO_VISTA;
                        } else {
                            v = -code;
                        }
                    }
                    t[q[0]][q[1]] = v;
                    mov[q[0]][q[1]] = movido[r][c];
                }
            }
            for (int r = 0; r < filas; r++) {
                for (int c = 0; c < cols; c++) {
                    if (tab[r][c] > 0 && !vacia[r][c] && TableroLogica.esDragon(tab[r][c])) {
                        colocarDragonEnVista(p, r, c);
                    }
                }
            }
        }

        private void colocarDragonEnVista(int p, int r, int c) {
            int[][] reales = TableroLogica.celdasDragon(r, c);
            int[][] vistas = new int[4][];
            int minF = Integer.MAX_VALUE;
            int minC = Integer.MAX_VALUE;
            for (int k = 0; k < 4; k++) {
                vistas[k] = d.aVista(reales[k][0], reales[k][1], filas, cols);
                minF = Math.min(minF, vistas[k][0]);
                minC = Math.min(minC, vistas[k][1]);
            }
            boolean completo = TableroLogica.cuerpoDragonCompleto(tab, r, c);
            int o = dueno[r][c] - 1;
            int contador = TableroLogica.contadorDragon(tab[r][c]);
            for (int k = 0; k < 4; k++) {
                int vf = vistas[k][0];
                int vc = vistas[k][1];
                int kk = (vf - minF) * 2 + (vc - minC);
                int v;
                if (!completo || o < 0 || o >= jug.length) {
                    v = MUERTA_VISTA;
                } else if (o == p) {
                    v = kk == 0 ? TableroLogica.codificar(TableroLogica.ID_DRAGON, contador, 1)
                            : TableroLogica.codificar(TableroLogica.ID_CUERPO_DRAGON, kk, 1);
                } else if (mismoEquipo(o, p)) {
                    v = COMPANERO_VISTA;
                } else {
                    v = kk == 0 ? TableroLogica.codificar(TableroLogica.ID_DRAGON, contador, -1)
                            : TableroLogica.codificar(TableroLogica.ID_CUERPO_DRAGON, kk, -1);
                }
                t[vf][vc] = v;
            }
        }

        Movimiento aVista(Movimiento m) {
            int[] a = d.aVista(m.fromFila, m.fromCol, filas, cols);
            int[] b = d.aVista(m.toFila, m.toCol, filas, cols);
            Movimiento r = new Movimiento(a[0], a[1], b[0], b[1], m.promocion);
            return r;
        }

        Movimiento aReal(Movimiento m) {
            int[] a = d.aReal(m.fromFila, m.fromCol, filas, cols);
            int[] b = d.aReal(m.toFila, m.toCol, filas, cols);
            Movimiento r = new Movimiento(a[0], a[1], b[0], b[1], m.promocion);
            return r;
        }
    }

    // ------------------------------------------------------------- consultas
    /** Casilla del rey del jugador, o null si no tiene exactamente un rey. */
    public int[] buscarRey(int p) {
        int[] r = null;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                if (tab[i][j] > 0 && dueno[i][j] == p + 1 && TableroLogica.esReal(tab[i][j])) {
                    if (r != null) {
                        return null;
                    }
                    r = new int[]{i, j};
                }
            }
        }
        return r;
    }

    /** Movimientos sin comprobar el jaque (coordenadas reales). */
    public List<Movimiento> pseudoMovimientos(int p) {
        Vista v = new Vista(p);
        motor.establecerPeonesMovidos(v.mov);
        List<Movimiento> res = new ArrayList<>();
        for (Movimiento m : motor.generarMovimientos(v.t, true)) {
            Movimiento r = v.aReal(m);
            r.promocion = 0;
            res.add(r);
        }
        return res;
    }

    private boolean atacaCasilla(int q, int fila, int col) {
        Vista v = new Vista(q);
        int[] obj = v.d.aVista(fila, col, filas, cols);
        motor.establecerPeonesMovidos(v.mov);
        for (int i = 0; i < v.t.length; i++) {
            for (int j = 0; j < v.t[i].length; j++) {
                int pieza = v.t[i][j];
                if (pieza <= 0 || TableroLogica.esBloqueador(pieza)) {
                    continue;
                }
                for (int[] d : motor.movimientosLegales(v.t, i, j, true)) {
                    if (d[0] == obj[0] && d[1] == obj[1]) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean enJaque(int p) {
        int[] rey = buscarRey(p);
        if (rey == null) {
            return false;
        }
        for (int q = 0; q < jug.length; q++) {
            if (q == p || mismoEquipo(p, q) || !jug[q].enJuego()) {
                continue;
            }
            if (atacaCasilla(q, rey[0], rey[1])) {
                return true;
            }
        }
        return false;
    }

    public boolean esCoronacion(int p, Movimiento m) {
        int pieza = tab[m.fromFila][m.fromCol];
        if (TableroLogica.tipo(pieza) != 1) {
            return false;
        }
        if (tieneCasillas(p)) {
            return (coronacionCeldas[m.toFila][m.toCol] & (1 << p)) != 0;
        }
        int[] a = jug[p].direccion.aVista(m.toFila, m.toCol, filas, cols);
        return a[0] == filaCoronacion;
    }

    /** Jugadas legales: las del motor que no dejan al propio rey en jaque. */
    public List<Movimiento> movimientosLegales(int p) {
        List<Movimiento> res = new ArrayList<>();
        if (!jug[p].enJuego()) {
            return res;
        }
        List<Movimiento> pseudo = pseudoMovimientos(p);
        boolean tieneRey = buscarRey(p) != null;
        Instantanea base = guardar();
        for (Movimiento m : pseudo) {
            if (!tieneRey) {
                res.add(m);
                continue;
            }
            Movimiento prueba = new Movimiento(m.fromFila, m.fromCol, m.toFila, m.toCol, coronacionPorDefecto());
            mover(p, prueba);
            boolean ok = !enJaque(p);
            restaurar(base);
            if (ok) {
                res.add(m);
            }
        }
        return res;
    }

    public List<Movimiento> movimientosDe(int p, int fila, int col) {
        List<Movimiento> r = new ArrayList<>();
        List<Movimiento> lista = p == turno ? legalesTurno : movimientosLegales(p);
        for (Movimiento m : lista) {
            if (m.fromFila == fila && m.fromCol == col) {
                r.add(m);
            }
        }
        return r;
    }

    private int coronacionPorDefecto() {
        for (int id : coronaciones) {
            if (id == 5) {
                return 5;
            }
        }
        return coronaciones[0];
    }

    // ------------------------------------------------- aplicar y deshacer
    public static final class Instantanea {

        final int[][] tab;
        final int[][] dueno;
        final boolean[][] movido;

        Instantanea(int[][] t, int[][] d, boolean[][] m) {
            tab = copiar(t);
            dueno = copiar(d);
            movido = new boolean[m.length][];
            for (int i = 0; i < m.length; i++) {
                movido[i] = m[i].clone();
            }
        }
    }

    public Instantanea guardar() {
        return new Instantanea(tab, dueno, movido);
    }

    public void restaurar(Instantanea s) {
        for (int i = 0; i < filas; i++) {
            System.arraycopy(s.tab[i], 0, tab[i], 0, cols);
            System.arraycopy(s.dueno[i], 0, dueno[i], 0, cols);
            System.arraycopy(s.movido[i], 0, movido[i], 0, cols);
        }
    }

    /** Aplica la jugada en el tablero sin tocar turnos ni estados (sirve también para probar jugadas). */
    public void mover(int p, Movimiento mr) {
        Vista v = new Vista(p);
        Movimiento mv = v.aVista(mr);
        int pieza = v.t[mv.fromFila][mv.fromCol];
        int[][] antes = copiar(v.t);
        motor.establecerPeonesMovidos(v.mov);
        motor.coronaciones = coronaciones;
        boolean marcadas = tieneCasillas(p);
        if (marcadas) {
            boolean[][] zona = new boolean[v.t.length][v.t[0].length];
            for (int r = 0; r < zona.length; r++) {
                for (int c = 0; c < zona[r].length; c++) {
                    int[] re = v.d.aReal(r, c, filas, cols);
                    zona[r][c] = (coronacionCeldas[re[0]][re[1]] & (1 << p)) != 0;
                }
            }
            motor.zonaCoronacion = zona;
        }
        motor.hacerMovimiento(v.t, mv);
        motor.zonaCoronacion = null;
        if (!marcadas && filaCoronacion > 0 && TableroLogica.tipo(pieza) == 1 && mv.toFila == filaCoronacion) {
            v.t[mv.toFila][mv.toCol] = coronacionValida(mr.promocion);
        }
        for (int r = 0; r < v.t.length; r++) {
            for (int c = 0; c < v.t[r].length; c++) {
                if (v.t[r][c] == antes[r][c]) {
                    continue;
                }
                int[] re = v.d.aReal(r, c, filas, cols);
                int nuevo = v.t[r][c];
                if (nuevo == 0) {
                    tab[re[0]][re[1]] = 0;
                    dueno[re[0]][re[1]] = 0;
                    movido[re[0]][re[1]] = false;
                } else if (nuevo > 0) {
                    if (TableroLogica.esPiezaDragon(nuevo)) {
                        continue;
                    }
                    tab[re[0]][re[1]] = nuevo;
                    dueno[re[0]][re[1]] = p + 1;
                    movido[re[0]][re[1]] = true;
                }
            }
        }
        for (int r = 0; r < v.t.length; r++) {
            for (int c = 0; c < v.t[r].length; c++) {
                if (v.t[r][c] > 0 && TableroLogica.esDragon(v.t[r][c])) {
                    sincronizarDragon(p, v, r, c);
                }
            }
        }
        movido[mr.toFila][mr.toCol] = true;
    }

    private void sincronizarDragon(int p, Vista v, int r, int c) {
        int[][] celdas = TableroLogica.celdasDragon(r, c);
        int[][] reales = new int[4][];
        int minF = Integer.MAX_VALUE;
        int minC = Integer.MAX_VALUE;
        for (int k = 0; k < 4; k++) {
            reales[k] = v.d.aReal(celdas[k][0], celdas[k][1], filas, cols);
            minF = Math.min(minF, reales[k][0]);
            minC = Math.min(minC, reales[k][1]);
        }
        int contador = TableroLogica.contadorDragon(v.t[r][c]);
        for (int k = 0; k < 4; k++) {
            int kk = (reales[k][0] - minF) * 2 + (reales[k][1] - minC);
            tab[reales[k][0]][reales[k][1]] = kk == 0
                    ? TableroLogica.codificar(TableroLogica.ID_DRAGON, contador, 1)
                    : TableroLogica.codificar(TableroLogica.ID_CUERPO_DRAGON, kk, 1);
            dueno[reales[k][0]][reales[k][1]] = p + 1;
            movido[reales[k][0]][reales[k][1]] = true;
        }
    }

    public int[] esquinaDragon(int p, int fila, int col) {
        int[] ancla = TableroLogica.anclaDragon(tab, fila, col);
        if (ancla == null || tab[fila][col] <= 0 || !TableroLogica.cuerpoDragonCompleto(tab, ancla[0], ancla[1])) {
            return new int[]{fila, col};
        }
        Vista v = new Vista(p);
        int[][] reales = TableroLogica.celdasDragon(ancla[0], ancla[1]);
        int minF = Integer.MAX_VALUE;
        int minC = Integer.MAX_VALUE;
        for (int[] celda : reales) {
            int[] q = v.d.aVista(celda[0], celda[1], filas, cols);
            minF = Math.min(minF, q[0]);
            minC = Math.min(minC, q[1]);
        }
        return v.d.aReal(minF, minC, filas, cols);
    }

    public List<int[]> capturasDragon(int p, Movimiento m) {
        List<int[]> res = new ArrayList<>();
        Vista v = new Vista(p);
        Movimiento mv = v.aVista(m);
        if (!TableroLogica.esDragon(v.t[mv.fromFila][mv.fromCol])) {
            return res;
        }
        motor.establecerPeonesMovidos(v.mov);
        for (int[] celda : motor.capturasDragon(v.t, mv)) {
            int[] re = v.d.aReal(celda[0], celda[1], filas, cols);
            if (tab[re[0]][re[1]] != 0 && !TableroLogica.esBloqueador(tab[re[0]][re[1]])) {
                res.add(re);
            }
        }
        return res;
    }

    public boolean esDragonDe(int p, int fila, int col) {
        return tab[fila][col] > 0 && TableroLogica.esPiezaDragon(tab[fila][col]) && dueno[fila][col] == p + 1;
    }

    private String notacionDragon(int p, Movimiento m) {
        Vista v = new Vista(p);
        Movimiento mv = v.aVista(m);
        motor.establecerPeonesMovidos(v.mov);
        boolean salto = motor.esSaltoDragon(v.t, mv);
        boolean captura = !salto && !capturasDragon(p, m).isEmpty();
        return letra(v.t[mv.fromFila][mv.fromCol]) + cuerpoDragonReal(v, mv.fromFila, mv.fromCol)
                + (salto ? "~" : captura ? "x" : "-") + cuerpoDragonReal(v, mv.toFila, mv.toCol);
    }

    private String cuerpoDragonReal(Vista v, int fila, int col) {
        int minF = Integer.MAX_VALUE;
        int minC = Integer.MAX_VALUE;
        int maxF = -1;
        int maxC = -1;
        for (int[] celda : TableroLogica.celdasDragon(fila, col)) {
            int[] re = v.d.aReal(celda[0], celda[1], filas, cols);
            minF = Math.min(minF, re[0]);
            minC = Math.min(minC, re[1]);
            maxF = Math.max(maxF, re[0]);
            maxC = Math.max(maxC, re[1]);
        }
        return "(" + nombreCasilla(maxF, minC) + "-" + nombreCasilla(minF, maxC) + ")";
    }

    private boolean tieneCasillas(int p) {
        for (int[] fila : coronacionCeldas) {
            for (int marca : fila) {
                if ((marca & (1 << p)) != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private int coronacionValida(int pedida) {
        for (int id : coronaciones) {
            if (id == pedida) {
                return pedida;
            }
        }
        return coronacionPorDefecto();
    }

    // ------------------------------------------------------------ partida
    private void calcularLegalesTurno() {
        legalesTurno = movimientosLegales(turno);
    }

    /** Juega la jugada del jugador al que le toca y avanza la partida. */
    public Jugada jugar(Movimiento m) {
        int p = turno;
        Jugada j = new Jugada();
        j.jugador = p + 1;
        int pieza = tab[m.fromFila][m.fromCol];
        int destino = tab[m.toFila][m.toCol];
        j.captura = destino != 0 && !TableroLogica.esBloqueador(destino);
        boolean peon = TableroLogica.tipo(pieza) == 1 || TableroLogica.esPeonEspecial(pieza);
        String notacion = letra(pieza) + nombreCasilla(m.fromFila, m.fromCol) + (j.captura ? "x" : "-")
                + nombreCasilla(m.toFila, m.toCol);
        if (esDragonDe(p, m.fromFila, m.fromCol)) {
            j.captura = !capturasDragon(p, m).isEmpty();
            notacion = notacionDragon(p, m);
        }
        if (esCoronacion(p, m)) {
            if (m.promocion == 0) {
                m.promocion = coronacionPorDefecto();
            }
            notacion += "=" + letraTipo(coronacionValida(m.promocion));
        }

        mover(p, m);
        sinProgreso = (j.captura || peon) ? 0 : sinProgreso + 1;

        if (jug[p].estado == JugadorMP.Estado.GRACIA) {
            jug[p].jugadasGracia--;
            if (jug[p].jugadasGracia <= 0) {
                eliminar(p);
            }
        }

        for (int k = 1; k < jug.length; k++) {
            int q = (p + k) % jug.length;
            if (jug[q].estado != JugadorMP.Estado.ACTIVO || mismoEquipo(p, q)) {
                continue;
            }
            if (enJaque(q) && movimientosLegales(q).isEmpty()) {
                j.mates.add(q + 1);
            }
        }
        List<Integer> confirmados = new ArrayList<>();
        for (int numero : j.mates) {
            int q = numero - 1;
            if (jug[q].estado == JugadorMP.Estado.ACTIVO && enJaque(q) && movimientosLegales(q).isEmpty()) {
                matar(q);
                confirmados.add(numero);
            }
        }
        j.mates.clear();
        j.mates.addAll(confirmados);

        if (!j.mates.isEmpty()) {
            notacion += "#";
        } else {
            for (int q = 0; q < jug.length; q++) {
                if (q != p && jug[q].estado == JugadorMP.Estado.ACTIVO && !mismoEquipo(p, q) && enJaque(q)) {
                    notacion += "+";
                    j.jaque = true;
                    break;
                }
            }
        }
        j.notacion = notacion;
        registrar(p, notacion);

        evaluarFin();
        if (!terminada) {
            avanzar();
        } else {
            cerrarRonda();
        }
        return j;
    }

    /** El jugador humano se rinde: la partida termina sin ganadores. */
    public void rendir() {
        if (terminada) {
            return;
        }
        terminada = true;
        rendido = true;
        motivoFin = "Rendición";
    }

    private void matar(int q) {
        JugadorMP j = jug[q];
        boolean primero = !huboPrimerMate;
        huboPrimerMate = true;
        boolean reyVivo = false;
        for (int i = 0; i < filas; i++) {
            for (int c = 0; c < cols; c++) {
                if (tab[i][c] > 0 && dueno[i][c] == q + 1) {
                    if (primero && TableroLogica.esReal(tab[i][c])) {
                        reyVivo = true;
                        continue;
                    }
                    tab[i][c] = -tab[i][c];
                    dueno[i][c] = 0;
                }
            }
        }
        if (primero && reyVivo) {
            j.estado = JugadorMP.Estado.GRACIA;
            j.jugadasGracia = JugadorMP.JUGADAS_GRACIA;
        } else {
            j.estado = JugadorMP.Estado.ELIMINADO;
        }
    }

    /** El rey del primer jugador mateado agotó sus jugadas: también se vuelve un obstáculo. */
    private void eliminar(int q) {
        for (int i = 0; i < filas; i++) {
            for (int c = 0; c < cols; c++) {
                if (tab[i][c] > 0 && dueno[i][c] == q + 1) {
                    tab[i][c] = -tab[i][c];
                    dueno[i][c] = 0;
                }
            }
        }
        jug[q].estado = JugadorMP.Estado.ELIMINADO;
    }

    private void evaluarFin() {
        TreeSet<Integer> equipos = new TreeSet<>();
        for (JugadorMP j : jug) {
            if (j.estado == JugadorMP.Estado.ACTIVO) {
                equipos.add(j.equipo);
            }
        }
        if (equipos.size() == 1) {
            terminada = true;
            int ganador = equipos.first();
            for (JugadorMP j : jug) {
                if (j.equipo == ganador) {
                    ganadores.add(j.numero);
                }
            }
            motivoFin = "Jaque mate";
        } else if (equipos.isEmpty()) {
            terminada = true;
            tablas = true;
            motivoFin = "Nadie queda en pie";
        } else if (sinProgreso >= RONDAS_SIN_PROGRESO
                * java.util.Arrays.stream(jug).filter(JugadorMP::enJuego).count()) {
            // Regla de los 50 movimientos: nadie gana y todos los que seguían en pie pierden.
            terminada = true;
            tablas = false;
            motivoFin = "Regla de los 50 movimientos: " + RONDAS_SIN_PROGRESO + " rondas sin capturas ni avances de peón";
        }
    }

    private void avanzar() {
        int pasadas = 0;
        while (true) {
            int previo = turno;
            turno = (turno + 1) % jug.length;
            if (turno <= previo) {
                cerrarRonda();
            }
            JugadorMP j = jug[turno];
            if (j.estado == JugadorMP.Estado.ELIMINADO) {
                registrar(turno, "-");
                continue;
            }
            legalesTurno = movimientosLegales(turno);
            if (legalesTurno.isEmpty()) {
                registrar(turno, "-");
                if (++pasadas >= jug.length) {
                    terminada = true;
                    tablas = true;
                    motivoFin = "Ningún jugador puede mover";
                    return;
                }
                continue;
            }
            return;
        }
    }

    // ----------------------------------------------------------- registro
    private void registrar(int p, String texto) {
        rondaActual[p] = texto;
    }

    private void cerrarRonda() {
        boolean alguno = false;
        for (String s : rondaActual) {
            alguno |= s != null;
        }
        if (!alguno) {
            return;
        }
        String[] r = rondaActual.clone();
        for (int i = 0; i < r.length; i++) {
            if (r[i] == null) {
                r[i] = "-";
            }
        }
        rondas.add(r);
        rondaActual = new String[jug.length];
        ronda++;
    }

    public String nombreCasilla(int fila, int col) {
        return "" + (char) ('a' + col) + (filas - fila);
    }

    private static String letraTipo(int tipo) {
        if (tipo == 1) {
            return "P";
        }
        Pieza p = Piezas.get(tipo);
        if (p == null || p.getNotacion() == null) {
            return "?";
        }
        String n = p.getNotacion().replace("(", "").replace(")", "").toUpperCase();
        return tipo >= 201 && tipo <= 300 ? "P(" + n + ")" : n;
    }

    public static String letra(int pieza) {
        return letraTipo(TableroLogica.tipo(pieza));
    }

    /** Texto de la partida: una línea por ronda, con "-" para quien no puede mover o ya fue eliminado. */
    public String pgn() {
        StringBuilder sb = new StringBuilder();
        List<String[]> todas = new ArrayList<>(rondas);
        boolean parcial = false;
        for (String s : rondaActual) {
            parcial |= s != null;
        }
        if (parcial) {
            String[] r = rondaActual.clone();
            for (int i = 0; i < r.length; i++) {
                if (r[i] == null) {
                    r[i] = "";
                }
            }
            todas.add(r);
        }
        int n = 1;
        for (String[] r : todas) {
            sb.append(n++).append(".");
            for (int i = 0; i < r.length; i++) {
                if (!r[i].isEmpty()) {
                    sb.append(' ').append('J').append(i + 1).append(':').append(r[i]);
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public String cabeceraPGN() {
        StringBuilder sb = new StringBuilder();
        for (JugadorMP j : jug) {
            sb.append("[J").append(j.numero).append(" \"").append(j.nombre).append(" - ").append(j.color.nombre)
                    .append(" - ").append(j.direccion.nombre).append(" - Equipo ").append(j.equipo).append("\"]\n");
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- FEN
    private static String tokenPieza(int pieza, int dueno) {
        String prefijo = pieza < 0 ? "M" : "J" + dueno;
        if (TableroLogica.esCuerpoDragon(pieza)) {
            return prefijo + "=";
        }
        if (TableroLogica.esDragon(pieza)) {
            return prefijo + letra(pieza) + "[" + TableroLogica.contadorDragon(pieza) + "]";
        }
        return prefijo + letra(pieza);
    }

    /**
     * FEN multijugador: filas separadas por "/", casillas por ",". Cada pieza lleva delante el número de
     * jugador (J1R = torre del jugador 1; MR = torre muerta), "x" es una casilla inexistente y un número
     * son casillas vacías. Después: jugador en turno y estado de cada jugador (A activo, G&lt;n&gt; rey con n
     * jugadas, E eliminado).
     */
    public String fen() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < filas; i++) {
            if (i > 0) {
                sb.append('/');
            }
            int vacias = 0;
            boolean primero = true;
            for (int j = 0; j < cols; j++) {
                int p = tab[i][j];
                String token = null;
                if (p == 0 && !vacia[i][j]) {
                    vacias++;
                    continue;
                } else if (vacia[i][j]) {
                    token = "x";
                } else if (TableroLogica.esBloqueador(p)) {
                    token = "W";
                } else {
                    token = tokenPieza(p, dueno[i][j]);
                }
                if (vacias > 0) {
                    sb.append(primero ? "" : ",").append(vacias);
                    primero = false;
                    vacias = 0;
                }
                sb.append(primero ? "" : ",").append(token);
                primero = false;
            }
            if (vacias > 0) {
                sb.append(primero ? "" : ",").append(vacias);
            }
        }
        sb.append(" J").append(turno + 1).append(' ');
        for (int k = 0; k < jug.length; k++) {
            if (k > 0) {
                sb.append(',');
            }
            JugadorMP j = jug[k];
            sb.append(j.numero).append(j.estado == JugadorMP.Estado.ACTIVO ? "A"
                    : j.estado == JugadorMP.Estado.GRACIA ? "G" + j.jugadasGracia : "E");
        }
        return sb.toString();
    }

    /** Motor que solo conoce las casillas inexistentes; sirve para dibujar el contorno del tablero. */
    public TableroLogica logicaVacias() {
        if (logicaVacias == null) {
            logicaVacias = new TableroLogica();
            List<int[]> lista = new ArrayList<>();
            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < cols; j++) {
                    if (vacia[i][j]) {
                        lista.add(new int[]{i + 1, j + 1});
                    }
                }
            }
            logicaVacias.establecerCasillasVacias(lista.isEmpty() ? null : lista.toArray(new int[0][]), filas, cols);
        }
        return logicaVacias;
    }

    public int piezasVivas(int p) {
        int n = 0;
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                if (tab[i][j] > 0 && dueno[i][j] == p + 1 && !TableroLogica.esBloqueador(tab[i][j])
                        && !TableroLogica.esCuerpoDragon(tab[i][j])) {
                    n++;
                }
            }
        }
        return n;
    }
}
