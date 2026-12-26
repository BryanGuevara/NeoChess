package motor;

import static motor.Posicion.*;

import java.util.Random;

public final class Motor {

    public static final int INF = 32000;
    public static final int MATE = 30000;
    public static final int MATE_MIN = MATE - 256;
    public static final int TABLAS = MATE + 100;
    static final int MAXPLY = 128;

    private static final int TT_NADA = 0, TT_EXACTO = 1, TT_INFERIOR = 2, TT_SUPERIOR = 3;
    private static final int[] VALOR_MVV = {100, 320, 330, 500, 900, 0};
    private static final int[][] LMR = new int[64][64];

    static {
        for (int d = 1; d < 64; d++) {
            for (int m = 1; m < 64; m++) {
                LMR[d][m] = (int) (0.75 + Math.log(d) * Math.log(m) / 2.25);
            }
        }
    }

    public interface Escucha {

        void info(int prof, int puntos, long nodos, long ms, int[] pv, int pvLong);
    }

    public static final class Limites {

        public int profMax = MAXPLY - 8;
        public long nodosMax = 0;
        public long tiempoSuave = 0;
        public long tiempoDuro = 0;
        public boolean infinito = false;

        public static Limites tiempoFijo(long ms) {
            Limites l = new Limites();
            l.tiempoSuave = l.tiempoDuro = Math.max(1, ms);
            return l;
        }

        public static Limites profundidad(int d) {
            Limites l = new Limites();
            l.profMax = d;
            return l;
        }

        public static Limites reloj(long tiempo, long incremento, int movsHastaControl) {
            Limites l = new Limites();
            int mov = movsHastaControl > 0 ? Math.min(movsHastaControl, 40) : 30;
            long base = tiempo / mov + incremento * 3 / 4;
            long margen = 40;
            l.tiempoSuave = Math.max(5, Math.min(base, tiempo / 3));
            l.tiempoDuro = Math.max(10, Math.min(Math.min(base * 4, tiempo / 2), tiempo - margen));
            if (l.tiempoSuave > l.tiempoDuro) {
                l.tiempoSuave = l.tiempoDuro;
            }
            return l;
        }
    }

    public static final class Resultado {

        public int mejor = Mov.NINGUNO;
        public int ponder = Mov.NINGUNO;
        public int puntos;
        public int prof;
        public long nodos;
        public long ms;
    }

    public final Posicion pos;
    private final Evaluacion ev = new Evaluacion();
    private Escucha escucha;

    private long[] ttClave;
    private int[] ttMov;
    private int[] ttPunt;
    private byte[] ttProf;
    private byte[] ttTipo;
    private byte[] ttEdad;
    private int ttMascara;
    private byte edad;

    private volatile boolean parar;
    private long nodos;
    private long inicio;
    private long tiempoDuro;
    private long nodosMax;
    private int profRaiz;
    private final int[][] pvTabla = new int[MAXPLY + 2][MAXPLY + 2];
    private final int[] pvLong = new int[MAXPLY + 2];
    private final int[][] matadores = new int[MAXPLY + 2][2];
    private final int[][][] historial = new int[2][64][64];
    private final int[] contra = new int[64 * 64];
    private final int[] movPila = new int[MAXPLY + 2];
    private final int[] evalPila = new int[MAXPLY + 2];
    private final int[][] listaMov = new int[MAXPLY + 2][256];
    private final int[][] puntMov = new int[MAXPLY + 2][256];
    private final int[][] quietos = new int[MAXPLY + 2][64];

    private int nivel = 20;
    private int ladoRaiz;
    private final Random azar = new Random();

    public Motor(int hashMB) {
        pos = new Posicion();
        setHash(hashMB);
    }

    public Motor(Posicion p, int hashMB) {
        pos = p;
        setHash(hashMB);
    }

    public void setEscucha(Escucha e) {
        this.escucha = e;
    }

    public void setNivel(int n) {
        this.nivel = Math.max(0, Math.min(20, n));
    }

    public int getNivel() {
        return nivel;
    }

    public void setHash(int mb) {
        long entradas = Math.max(1, (long) mb) * 1024L * 1024L / 24L;
        int potencia = 1;
        while ((long) potencia * 2 <= entradas && potencia < (1 << 26)) {
            potencia *= 2;
        }
        ttClave = new long[potencia];
        ttMov = new int[potencia];
        ttPunt = new int[potencia];
        ttProf = new byte[potencia];
        ttTipo = new byte[potencia];
        ttEdad = new byte[potencia];
        ttMascara = potencia - 1;
    }

    public void nuevaPartida() {
        java.util.Arrays.fill(ttClave, 0L);
        java.util.Arrays.fill(ttTipo, (byte) 0);
        for (int[][] a : historial) {
            for (int[] b : a) {
                java.util.Arrays.fill(b, 0);
            }
        }
        java.util.Arrays.fill(contra, 0);
        for (int[] k : matadores) {
            k[0] = k[1] = 0;
        }
    }

    public void detener() {
        parar = true;
    }

    public long nodosUltimaBusqueda() {
        return nodos;
    }

    public int evaluarEstatico() {
        return ev.evaluar(pos);
    }

    private int valorTablas() {
        return pos.turno == ladoRaiz ? -TABLAS : TABLAS;
    }

    private boolean sinLegales() {
        return pos.legales(new int[256]) == 0;
    }

    public Resultado buscar(Limites lim) {
        Resultado res = new Resultado();
        ladoRaiz = pos.turno;
        parar = false;
        nodos = 0;
        inicio = System.currentTimeMillis();
        edad++;
        tiempoDuro = lim.tiempoDuro;
        nodosMax = lim.nodosMax;
        for (int i = 0; i < MAXPLY + 2; i++) {
            matadores[i][0] = matadores[i][1] = 0;
        }

        int[] legales = new int[256];
        int nLegales = pos.legales(legales);
        if (nLegales == 0) {
            res.puntos = pos.enJaque() ? -MATE : 0;
            return res;
        }
        res.mejor = legales[0];
        if (nLegales == 1 && !lim.infinito && lim.profMax >= MAXPLY - 8) {
            res.mejor = legales[0];
            res.prof = 0;
            res.puntos = ev.evaluar(pos);
            return res;
        }

        int profTope = Math.min(lim.profMax, MAXPLY - 8);
        if (nivel < 20) {
            profTope = Math.min(profTope, PROF_NIVEL[nivel]);
        }

        int ultimoPuntos = 0;
        int mejorEstable = res.mejor;
        for (int d = 1; d <= profTope; d++) {
            profRaiz = d;
            int puntos;
            if (d < 5) {
                puntos = buscar(-INF, INF, d, 0, false);
            } else {
                int delta = 25;
                int alfa = Math.max(-INF, ultimoPuntos - delta);
                int beta = Math.min(INF, ultimoPuntos + delta);
                while (true) {
                    puntos = buscar(alfa, beta, d, 0, false);
                    if (parar) {
                        break;
                    }
                    if (puntos <= alfa) {
                        beta = (alfa + beta) / 2;
                        alfa = Math.max(-INF, puntos - delta);
                    } else if (puntos >= beta) {
                        beta = Math.min(INF, puntos + delta);
                    } else {
                        break;
                    }
                    delta += delta / 2 + 5;
                    if (delta > 600) {
                        alfa = -INF;
                        beta = INF;
                    }
                }
            }
            if (parar && d > 1) {
                break;
            }
            ultimoPuntos = puntos;
            if (pvLong[0] > 0 && pvTabla[0][0] != 0) {
                mejorEstable = pvTabla[0][0];
                res.mejor = mejorEstable;
                res.ponder = pvLong[0] > 1 ? pvTabla[0][1] : Mov.NINGUNO;
                res.puntos = puntos;
                res.prof = d;
                if (escucha != null) {
                    escucha.info(d, puntos, nodos, System.currentTimeMillis() - inicio, pvTabla[0], pvLong[0]);
                }
            }
            if (parar) {
                break;
            }
            long t = System.currentTimeMillis() - inicio;
            if (!lim.infinito) {
                if (lim.tiempoSuave > 0 && t * 2 > lim.tiempoSuave) {
                    break;
                }
                if (Math.abs(puntos) >= MATE_MIN && d >= 6 + Math.max(0, MATE - Math.abs(puntos)) / 2) {
                    break;
                }
            }
        }

        if (nivel < 15 && !lim.infinito) {
            int[] r = elegirConRuido(legales, nLegales, Math.max(1, Math.min(res.prof, profTope)));
            if (r != null) {
                res.mejor = r[0];
                res.puntos = r[1];
                res.ponder = Mov.NINGUNO;
            }
        }
        res.nodos = nodos;
        res.ms = System.currentTimeMillis() - inicio;
        return res;
    }

    private static final int[] PROF_NIVEL = {1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 8, 9, 10, 12, 14, 16, 20, MAXPLY - 8};

    private int[] elegirConRuido(int[] legales, int n, int prof) {
        parar = false;
        tiempoDuro = 0;
        nodosMax = 0;
        int ruido = (16 - nivel) * 14;
        int mejorMov = 0;
        int mejorVal = -INF * 2;
        int mejorPuntos = 0;
        for (int i = 0; i < n; i++) {
            if (!pos.hacer(legales[i])) {
                continue;
            }
            movPila[0] = legales[i];
            profRaiz = prof;
            int p = -buscar(-INF, INF, Math.max(0, prof - 1), 1, true);
            pos.deshacer();
            int val = p + azar.nextInt(ruido + 1);
            if (val > mejorVal) {
                mejorVal = val;
                mejorMov = legales[i];
                mejorPuntos = p;
            }
        }
        return mejorMov == 0 ? null : new int[]{mejorMov, mejorPuntos};
    }

    private void revisarTiempo() {
        if (parar) {
            return;
        }
        if (nodosMax > 0 && nodos >= nodosMax) {
            parar = true;
            return;
        }
        if (tiempoDuro > 0 && System.currentTimeMillis() - inicio >= tiempoDuro) {
            parar = true;
        }
    }

    private static int haciaTT(int punt, int ply) {
        if (punt >= MATE_MIN) {
            return punt + ply;
        }
        if (punt <= -MATE_MIN) {
            return punt - ply;
        }
        return punt;
    }

    private static int desdeTT(int punt, int ply) {
        if (punt >= MATE_MIN) {
            return punt - ply;
        }
        if (punt <= -MATE_MIN) {
            return punt + ply;
        }
        return punt;
    }

    private void guardarTT(long clave, int mov, int punt, int prof, int tipo, int ply) {
        int i = (int) (clave & ttMascara);
        if (ttClave[i] == clave) {
            if (mov == 0) {
                mov = ttMov[i];
            }
            if (tipo != TT_EXACTO && prof < ttProf[i] - 3 && ttEdad[i] == edad) {
                return;
            }
        } else if (ttTipo[i] != TT_NADA && ttEdad[i] == edad && prof < ttProf[i] - 2) {
            return;
        }
        ttClave[i] = clave;
        ttMov[i] = mov;
        ttPunt[i] = haciaTT(punt, ply);
        ttProf[i] = (byte) prof;
        ttTipo[i] = (byte) tipo;
        ttEdad[i] = edad;
    }

    private int puntuar(int m, int ply, int movTT, int prev) {
        if (m == movTT) {
            return 10_000_000;
        }
        final int from = Mov.desde(m), to = Mov.hasta(m), promo = Mov.promo(m);
        final int pieza = pos.mailbox[from];
        final int tipo = pieza % 6;
        final int victima = pos.mailbox[to];
        final boolean paso = tipo == PEON && to == pos.alPaso && victima < 0;
        if (victima >= 0 || paso) {
            int vt = paso ? PEON : victima % 6;
            int s = 1_000_000 + VALOR_MVV[vt] * 10 - tipo;
            if (promo == 4) {
                s += 500_000;
            }
            if (VALOR_SEE[vt] < VALOR_SEE[tipo] && pos.see(m) < 0) {
                s -= 3_000_000;
            }
            return s;
        }
        if (promo != 0) {
            return promo == 4 ? 900_000 : -4_000_000 + promo;
        }
        if (m == matadores[ply][0]) {
            return 800_000;
        }
        if (m == matadores[ply][1]) {
            return 790_000;
        }
        if (prev != 0 && m == contra[(prev & 63) * 64 + ((prev >> 6) & 63)]) {
            return 700_000;
        }
        return historial[pieza / 6][from][to];
    }

    private static void seleccionar(int[] mv, int[] pt, int i, int n) {
        int mejor = i;
        for (int j = i + 1; j < n; j++) {
            if (pt[j] > pt[mejor]) {
                mejor = j;
            }
        }
        if (mejor != i) {
            int t = mv[i];
            mv[i] = mv[mejor];
            mv[mejor] = t;
            t = pt[i];
            pt[i] = pt[mejor];
            pt[mejor] = t;
        }
    }

    private int buscar(int alfa, int beta, int prof, int ply, boolean nuloOk) {
        pvLong[ply] = ply;
        final boolean pv = beta - alfa > 1;
        final boolean raiz = ply == 0;
        final boolean enJaque = pos.enJaque();
        if (enJaque && ply < 2 * profRaiz + 4) {
            prof++;
        }
        if (prof <= 0) {
            return quiesce(alfa, beta, ply);
        }
        nodos++;
        if ((nodos & 2047) == 0) {
            revisarTiempo();
        }
        if (parar) {
            return 0;
        }

        if (!raiz) {
            if (pos.medio >= 100 && enJaque && sinLegales()) {
                return -MATE + ply;
            }
            if (pos.medio >= 100 || pos.repetida() || pos.materialInsuficiente()) {
                return valorTablas();
            }
            if (ply >= MAXPLY - 2) {
                return enJaque ? 0 : ev.evaluar(pos);
            }
            alfa = Math.max(alfa, -MATE + ply);
            beta = Math.min(beta, MATE - ply - 1);
            if (alfa >= beta) {
                return alfa;
            }
        }

        final int us = pos.turno;
        final long clave = pos.hash;
        final int idx = (int) (clave & ttMascara);
        int movTT = 0;
        if (ttClave[idx] == clave && ttTipo[idx] != TT_NADA) {
            movTT = ttMov[idx];
            if (!pv && ttProf[idx] >= prof) {
                int p = desdeTT(ttPunt[idx], ply);
                int t = ttTipo[idx];
                if (t == TT_EXACTO || (t == TT_INFERIOR && p >= beta) || (t == TT_SUPERIOR && p <= alfa)) {
                    return p;
                }
            }
        }

        int eval;
        boolean mejorando = false;
        if (enJaque) {
            eval = -INF;
            evalPila[ply] = INF;
        } else {
            eval = ev.evaluar(pos);
            evalPila[ply] = eval;
            mejorando = ply >= 2 && eval > evalPila[ply - 2];
        }

        if (!pv && !enJaque && Math.abs(beta) < MATE_MIN) {

            if (prof <= 7 && eval - 85 * prof + (mejorando ? 40 : 0) >= beta) {
                return eval;
            }

            if (prof <= 2 && eval + 280 * prof < alfa) {
                int q = quiesce(alfa, beta, ply);
                if (q <= alfa) {
                    return q;
                }
            }

            if (nuloOk && prof >= 3 && eval >= beta && pos.tieneMaterialNoPeon(us)) {
                int R = 3 + prof / 4 + Math.min((eval - beta) / 200, 3);
                pos.hacerNulo();
                movPila[ply] = 0;
                int p = -buscar(-beta, -beta + 1, prof - 1 - R, ply + 1, false);
                pos.deshacerNulo();
                if (parar) {
                    return 0;
                }
                if (p >= beta) {
                    return p >= MATE_MIN ? beta : p;
                }
            }
        }

        if (movTT == 0 && prof >= 5 && pv) {
            prof--;
        }

        final int[] mv = listaMov[ply];
        final int[] pt = puntMov[ply];
        final int n = pos.generar(mv, false);
        final int prev = ply > 0 ? movPila[ply - 1] : 0;
        for (int i = 0; i < n; i++) {
            pt[i] = puntuar(mv[i], ply, movTT, prev);
        }

        final int alfaOriginal = alfa;
        int mejorPuntos = -INF;
        int mejorMov = 0;
        int legales = 0;
        int nQuietos = 0;
        final int[] qlist = quietos[ply];

        for (int i = 0; i < n; i++) {
            seleccionar(mv, pt, i, n);
            final int m = mv[i];
            final int from = Mov.desde(m), to = Mov.hasta(m);
            final int pieza = pos.mailbox[from];
            final boolean captura = pos.esCaptura(m);
            final boolean promo = Mov.promo(m) != 0;
            final boolean quieto = !captura && !promo;
            final int puntOrden = pt[i];

            if (!pos.hacer(m)) {
                continue;
            }
            legales++;
            movPila[ply] = m;
            final boolean daJaque = pos.enJaque();

            if (!pv && !enJaque && !daJaque && legales > 1 && mejorPuntos > -MATE_MIN) {
                if (quieto) {
                    if (prof <= 5 && nQuietos >= 3 + prof * prof) {
                        pos.deshacer();
                        continue;
                    }
                    if (prof <= 6 && eval + 90 + 90 * prof <= alfa) {
                        pos.deshacer();
                        continue;
                    }
                } else if (captura && !promo && prof <= 3 && puntOrden < 0) {
                    pos.deshacer();
                    continue;
                }
            }

            final int nuevaProf = prof - 1;
            int puntos;
            if (legales == 1) {
                puntos = -buscar(-beta, -alfa, nuevaProf, ply + 1, true);
            } else {
                int red = 0;
                if (prof >= 3 && legales >= 3 && !enJaque && (quieto || puntOrden < 0)) {
                    red = LMR[Math.min(prof, 63)][Math.min(legales, 63)];
                    if (!pv) {
                        red++;
                    }
                    if (!mejorando) {
                        red++;
                    }
                    if (daJaque) {
                        red--;
                    }
                    if (m == matadores[ply][0] || m == matadores[ply][1]) {
                        red--;
                    }
                    if (quieto) {
                        red -= historial[pieza / 6][from][to] / 5000;
                    }
                    red = Math.max(0, Math.min(red, nuevaProf - 1));
                }
                puntos = -buscar(-alfa - 1, -alfa, nuevaProf - red, ply + 1, true);
                if (puntos > alfa && red > 0) {
                    puntos = -buscar(-alfa - 1, -alfa, nuevaProf, ply + 1, true);
                }
                if (puntos > alfa && puntos < beta) {
                    puntos = -buscar(-beta, -alfa, nuevaProf, ply + 1, true);
                }
            }
            pos.deshacer();
            if (parar) {
                return 0;
            }

            if (puntos > mejorPuntos) {
                mejorPuntos = puntos;
                if (puntos > alfa) {
                    mejorMov = m;
                    alfa = puntos;

                    pvTabla[ply][ply] = m;
                    int len = pvLong[ply + 1];
                    for (int k = ply + 1; k < len; k++) {
                        pvTabla[ply][k] = pvTabla[ply + 1][k];
                    }
                    pvLong[ply] = Math.max(ply + 1, len);
                    if (alfa >= beta) {
                        if (quieto) {
                            if (matadores[ply][0] != m) {
                                matadores[ply][1] = matadores[ply][0];
                                matadores[ply][0] = m;
                            }
                            if (prev != 0) {
                                contra[(prev & 63) * 64 + ((prev >> 6) & 63)] = m;
                            }
                            int bono = Math.min(160 * prof - 100, 2000);
                            actualizarHistorial(us, m, pieza, bono);
                            for (int q = 0; q < nQuietos; q++) {
                                actualizarHistorial(us, qlist[q], -1, -bono);
                            }
                        }
                        break;
                    }
                }
            }
            if (quieto && nQuietos < 63) {
                qlist[nQuietos++] = m;
            }
        }

        if (legales == 0) {
            return enJaque ? -MATE + ply : valorTablas();
        }

        int tipo = mejorPuntos >= beta ? TT_INFERIOR : (mejorPuntos > alfaOriginal ? TT_EXACTO : TT_SUPERIOR);
        guardarTT(clave, mejorMov, mejorPuntos, prof, tipo, ply);
        return mejorPuntos;
    }

    private void actualizarHistorial(int color, int m, int pieza, int bono) {
        int from = Mov.desde(m), to = Mov.hasta(m);
        int h = historial[color][from][to];
        h += bono - h * Math.abs(bono) / 16384;
        historial[color][from][to] = h;
    }

    private int quiesce(int alfa, int beta, int ply) {
        pvLong[ply] = ply;
        nodos++;
        if ((nodos & 2047) == 0) {
            revisarTiempo();
        }
        if (parar) {
            return 0;
        }
        if (ply >= MAXPLY - 2) {
            return ev.evaluar(pos);
        }
        final boolean enJaque = pos.enJaque();
        if (pos.medio >= 100 && enJaque && sinLegales()) {
            return -MATE + ply;
        }
        if (pos.medio >= 100 || pos.materialInsuficiente() || (ply > 0 && pos.repetida())) {
            return valorTablas();
        }

        final long clave = pos.hash;
        final int idx = (int) (clave & ttMascara);
        int movTT = 0;
        if (ttClave[idx] == clave && ttTipo[idx] != TT_NADA) {
            movTT = ttMov[idx];
            int p = desdeTT(ttPunt[idx], ply);
            int t = ttTipo[idx];
            if (beta - alfa == 1 && (t == TT_EXACTO || (t == TT_INFERIOR && p >= beta) || (t == TT_SUPERIOR && p <= alfa))) {
                return p;
            }
        }

        int mejor;
        int estatico = 0;
        if (enJaque) {
            mejor = -MATE + ply;
        } else {
            estatico = ev.evaluar(pos);
            if (estatico >= beta) {
                return estatico;
            }
            if (estatico > alfa) {
                alfa = estatico;
            }
            mejor = estatico;
        }

        final int[] mv = listaMov[ply];
        final int[] pt = puntMov[ply];
        final int n = pos.generar(mv, !enJaque);
        for (int i = 0; i < n; i++) {
            pt[i] = puntuar(mv[i], ply, movTT, 0);
            if (enJaque && !pos.esCaptura(mv[i]) && Mov.promo(mv[i]) == 0) {
                pt[i] = Math.min(pt[i], 100_000);
            }
        }
        final int alfaOriginal = alfa;
        int legales = 0;
        for (int i = 0; i < n; i++) {
            seleccionar(mv, pt, i, n);
            final int m = mv[i];
            if (!enJaque) {

                if (pt[i] < 0) {
                    continue;
                }
                int victima = pos.mailbox[Mov.hasta(m)];
                int valorVictima = victima >= 0 ? VALOR_MVV[victima % 6] : 100;
                if (Mov.promo(m) == 0 && estatico + valorVictima + 200 < alfa) {
                    continue;
                }
            }
            if (!pos.hacer(m)) {
                continue;
            }
            legales++;
            movPila[ply] = m;
            int puntos = -quiesce(-beta, -alfa, ply + 1);
            pos.deshacer();
            if (parar) {
                return 0;
            }
            if (puntos > mejor) {
                mejor = puntos;
                if (puntos > alfa) {
                    alfa = puntos;
                    if (alfa >= beta) {
                        break;
                    }
                }
            }
        }
        if (enJaque && legales == 0) {
            return -MATE + ply;
        }
        int tipo = mejor >= beta ? TT_INFERIOR : (mejor > alfaOriginal ? TT_EXACTO : TT_SUPERIOR);
        guardarTT(clave, 0, mejor, 0, tipo, ply);
        return mejor;
    }
}
