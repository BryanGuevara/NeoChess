package motor;

import static motor.Bitboards.*;

import java.util.Random;

public final class Posicion {

    public static final int PEON = 0, CABALLO = 1, ALFIL = 2, TORRE = 3, DAMA = 4, REY = 5;
    public static final String FEN_INICIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static final int MAX_HIST = 4096;
    private static final long CLARAS = 0x55AA55AA55AA55AAL;

    static final long[][] Z_PIEZA = new long[12][64];
    static final long[] Z_ENROQUE = new long[16];
    static final long[] Z_PASO = new long[8];
    static final long Z_TURNO;
    private static final int[] MASCARA_ENROQUE = new int[64];

    static {
        Random r = new Random(0xC0FFEE1234567L);
        for (int p = 0; p < 12; p++) {
            for (int s = 0; s < 64; s++) {
                Z_PIEZA[p][s] = r.nextLong();
            }
        }
        for (int i = 0; i < 16; i++) {
            Z_ENROQUE[i] = r.nextLong();
        }
        for (int i = 0; i < 8; i++) {
            Z_PASO[i] = r.nextLong();
        }
        Z_TURNO = r.nextLong();
        java.util.Arrays.fill(MASCARA_ENROQUE, 15);
        MASCARA_ENROQUE[0] &= ~2;
        MASCARA_ENROQUE[7] &= ~1;
        MASCARA_ENROQUE[4] &= ~3;
        MASCARA_ENROQUE[56] &= ~8;
        MASCARA_ENROQUE[63] &= ~4;
        MASCARA_ENROQUE[60] &= ~12;
    }

    public final long[] pb = new long[12];
    public final long[] occC = new long[2];
    public long occ;
    public final int[] mailbox = new int[64];
    public int turno;

    public int enroque;

    public int alPaso = -1;
    public int medio;
    public int jugadas = 1;
    public long hash;
    public int mg, eg, fase;

    private int n;
    private final long[] hHash = new long[MAX_HIST];
    private final int[] hMov = new int[MAX_HIST];
    private final int[] hCap = new int[MAX_HIST];
    private final int[] hEnroque = new int[MAX_HIST];
    private final int[] hPaso = new int[MAX_HIST];
    private final int[] hMedio = new int[MAX_HIST];
    private final int[] hMg = new int[MAX_HIST];
    private final int[] hEg = new int[MAX_HIST];
    private final int[] hFase = new int[MAX_HIST];
    private final int[] seeGanancia = new int[40];

    public Posicion() {
        setFen(FEN_INICIAL);
    }

    public Posicion(String fen) {
        setFen(fen);
    }

    public int plyJuego() {
        return n;
    }

    public void setFen(String fen) {
        java.util.Arrays.fill(pb, 0L);
        occC[0] = occC[1] = 0;
        occ = 0;
        java.util.Arrays.fill(mailbox, -1);
        mg = eg = fase = 0;
        hash = 0;
        n = 0;
        String[] t = fen.trim().split("\\s+");
        String filas = t[0];
        int r = 7, f = 0;
        for (int i = 0; i < filas.length(); i++) {
            char ch = filas.charAt(i);
            if (ch == '/') {
                r--;
                f = 0;
            } else if (Character.isDigit(ch)) {
                f += ch - '0';
            } else {
                int color = Character.isUpperCase(ch) ? 0 : 1;
                int tipo = "pnbrqk".indexOf(Character.toLowerCase(ch));
                if (tipo < 0) {
                    throw new IllegalArgumentException("FEN inválido: " + fen);
                }
                poner(r * 8 + f, color * 6 + tipo);
                f++;
            }
        }
        turno = (t.length > 1 && t[1].equals("b")) ? 1 : 0;
        enroque = 0;
        if (t.length > 2) {
            for (char ch : t[2].toCharArray()) {
                switch (ch) {
                    case 'K' -> enroque |= 1;
                    case 'Q' -> enroque |= 2;
                    case 'k' -> enroque |= 4;
                    case 'q' -> enroque |= 8;
                    default -> {
                    }
                }
            }
        }
        alPaso = -1;
        if (t.length > 3 && !t[3].equals("-") && t[3].length() == 2) {
            int sq = (t[3].charAt(1) - '1') * 8 + (t[3].charAt(0) - 'a');

            long peonesAtacantes = pb[turno * 6 + PEON];
            if ((ATQ_PEON[turno ^ 1][sq] & peonesAtacantes) != 0) {
                alPaso = sq;
            }
        }
        medio = (t.length > 4) ? Integer.parseInt(t[4]) : 0;
        jugadas = (t.length > 5) ? Integer.parseInt(t[5]) : 1;
        hash ^= Z_ENROQUE[enroque];
        if (alPaso >= 0) {
            hash ^= Z_PASO[alPaso & 7];
        }
        if (turno == 1) {
            hash ^= Z_TURNO;
        }
    }

    public String fen() {
        StringBuilder sb = new StringBuilder();
        for (int r = 7; r >= 0; r--) {
            int vacias = 0;
            for (int f = 0; f < 8; f++) {
                int p = mailbox[r * 8 + f];
                if (p < 0) {
                    vacias++;
                } else {
                    if (vacias > 0) {
                        sb.append(vacias);
                        vacias = 0;
                    }
                    char ch = "pnbrqk".charAt(p % 6);
                    sb.append(p < 6 ? Character.toUpperCase(ch) : ch);
                }
            }
            if (vacias > 0) {
                sb.append(vacias);
            }
            if (r > 0) {
                sb.append('/');
            }
        }
        sb.append(turno == 0 ? " w " : " b ");
        if (enroque == 0) {
            sb.append('-');
        } else {
            if ((enroque & 1) != 0) {
                sb.append('K');
            }
            if ((enroque & 2) != 0) {
                sb.append('Q');
            }
            if ((enroque & 4) != 0) {
                sb.append('k');
            }
            if ((enroque & 8) != 0) {
                sb.append('q');
            }
        }
        sb.append(' ').append(alPaso >= 0 ? Mov.nombreCasilla(alPaso) : "-");
        sb.append(' ').append(medio).append(' ').append(jugadas);
        return sb.toString();
    }

    private void poner(int sq, int pieza) {
        long b = 1L << sq;
        pb[pieza] |= b;
        occC[pieza / 6] |= b;
        occ |= b;
        mailbox[sq] = pieza;
        hash ^= Z_PIEZA[pieza][sq];
        mg += Evaluacion.TABLA_MG[pieza][sq];
        eg += Evaluacion.TABLA_EG[pieza][sq];
        fase += Evaluacion.PESO_FASE[pieza % 6];
    }

    private void quitar(int sq, int pieza) {
        long b = 1L << sq;
        pb[pieza] ^= b;
        occC[pieza / 6] ^= b;
        occ ^= b;
        mailbox[sq] = -1;
        hash ^= Z_PIEZA[pieza][sq];
        mg -= Evaluacion.TABLA_MG[pieza][sq];
        eg -= Evaluacion.TABLA_EG[pieza][sq];
        fase -= Evaluacion.PESO_FASE[pieza % 6];
    }

    private void ponerRaw(int sq, int pieza) {
        long b = 1L << sq;
        pb[pieza] |= b;
        occC[pieza / 6] |= b;
        occ |= b;
        mailbox[sq] = pieza;
    }

    private void quitarRaw(int sq, int pieza) {
        long b = 1L << sq;
        pb[pieza] ^= b;
        occC[pieza / 6] ^= b;
        occ ^= b;
        mailbox[sq] = -1;
    }

    public int casillaRey(int color) {
        return Long.numberOfTrailingZeros(pb[color * 6 + REY]);
    }

    public boolean atacada(int sq, int por) {
        int b = por * 6;
        if ((ATQ_PEON[por ^ 1][sq] & pb[b + PEON]) != 0) {
            return true;
        }
        if ((ATQ_CABALLO[sq] & pb[b + CABALLO]) != 0) {
            return true;
        }
        if ((ATQ_REY[sq] & pb[b + REY]) != 0) {
            return true;
        }
        long diag = pb[b + ALFIL] | pb[b + DAMA];
        if (diag != 0 && (ataqueAlfil(sq, occ) & diag) != 0) {
            return true;
        }
        long rect = pb[b + TORRE] | pb[b + DAMA];
        return rect != 0 && (ataqueTorre(sq, occ) & rect) != 0;
    }

    private long atacantesA(int sq, long o) {
        return (ATQ_PEON[1][sq] & pb[PEON]) | (ATQ_PEON[0][sq] & pb[6 + PEON])
                | (ATQ_CABALLO[sq] & (pb[CABALLO] | pb[6 + CABALLO]))
                | (ATQ_REY[sq] & (pb[REY] | pb[6 + REY]))
                | (ataqueAlfil(sq, o) & (pb[ALFIL] | pb[6 + ALFIL] | pb[DAMA] | pb[6 + DAMA]))
                | (ataqueTorre(sq, o) & (pb[TORRE] | pb[6 + TORRE] | pb[DAMA] | pb[6 + DAMA]));
    }

    public boolean enJaque() {
        return atacada(casillaRey(turno), turno ^ 1);
    }

    private static int cod(int d, int h, int p) {
        return d | (h << 6) | (p << 12);
    }

    public int generar(int[] mv, boolean soloCapturas) {
        int k = 0;
        final int us = turno, them = us ^ 1;
        final long propios = occC[us], enemigos = occC[them];
        final int sube = us == 0 ? 8 : -8;
        final int filaPromo = us == 0 ? 6 : 1;
        final int filaInicio = us == 0 ? 1 : 6;
        final long bitPaso = alPaso >= 0 ? 1L << alPaso : 0L;

        long peones = pb[us * 6 + PEON];
        while (peones != 0) {
            int sq = Long.numberOfTrailingZeros(peones);
            peones &= peones - 1;
            int r = sq >> 3;
            int to = sq + sube;
            if (((occ >>> to) & 1L) == 0) {
                if (r == filaPromo) {
                    mv[k++] = cod(sq, to, 4);
                    if (!soloCapturas) {
                        mv[k++] = cod(sq, to, 1);
                        mv[k++] = cod(sq, to, 2);
                        mv[k++] = cod(sq, to, 3);
                    }
                } else if (!soloCapturas) {
                    mv[k++] = cod(sq, to, 0);
                    if (r == filaInicio && ((occ >>> (to + sube)) & 1L) == 0) {
                        mv[k++] = cod(sq, to + sube, 0);
                    }
                }
            }
            long att = ATQ_PEON[us][sq] & (enemigos | bitPaso);
            while (att != 0) {
                int t = Long.numberOfTrailingZeros(att);
                att &= att - 1;
                if (r == filaPromo) {
                    mv[k++] = cod(sq, t, 4);
                    if (!soloCapturas) {
                        mv[k++] = cod(sq, t, 1);
                        mv[k++] = cod(sq, t, 2);
                        mv[k++] = cod(sq, t, 3);
                    }
                } else {
                    mv[k++] = cod(sq, t, 0);
                }
            }
        }

        final long destinos = soloCapturas ? enemigos : ~propios;
        long bb = pb[us * 6 + CABALLO];
        while (bb != 0) {
            int sq = Long.numberOfTrailingZeros(bb);
            bb &= bb - 1;
            long a = ATQ_CABALLO[sq] & destinos;
            while (a != 0) {
                int t = Long.numberOfTrailingZeros(a);
                a &= a - 1;
                mv[k++] = cod(sq, t, 0);
            }
        }
        bb = pb[us * 6 + ALFIL];
        while (bb != 0) {
            int sq = Long.numberOfTrailingZeros(bb);
            bb &= bb - 1;
            long a = ataqueAlfil(sq, occ) & destinos;
            while (a != 0) {
                int t = Long.numberOfTrailingZeros(a);
                a &= a - 1;
                mv[k++] = cod(sq, t, 0);
            }
        }
        bb = pb[us * 6 + TORRE];
        while (bb != 0) {
            int sq = Long.numberOfTrailingZeros(bb);
            bb &= bb - 1;
            long a = ataqueTorre(sq, occ) & destinos;
            while (a != 0) {
                int t = Long.numberOfTrailingZeros(a);
                a &= a - 1;
                mv[k++] = cod(sq, t, 0);
            }
        }
        bb = pb[us * 6 + DAMA];
        while (bb != 0) {
            int sq = Long.numberOfTrailingZeros(bb);
            bb &= bb - 1;
            long a = ataqueDama(sq, occ) & destinos;
            while (a != 0) {
                int t = Long.numberOfTrailingZeros(a);
                a &= a - 1;
                mv[k++] = cod(sq, t, 0);
            }
        }
        int ksq = Long.numberOfTrailingZeros(pb[us * 6 + REY]);
        long a = ATQ_REY[ksq] & destinos;
        while (a != 0) {
            int t = Long.numberOfTrailingZeros(a);
            a &= a - 1;
            mv[k++] = cod(ksq, t, 0);
        }

        if (!soloCapturas && enroque != 0) {
            if (us == 0) {
                if ((enroque & 1) != 0 && ksq == 4 && mailbox[7] == TORRE && (occ & 0x60L) == 0
                        && !atacada(4, 1) && !atacada(5, 1) && !atacada(6, 1)) {
                    mv[k++] = cod(4, 6, 0);
                }
                if ((enroque & 2) != 0 && ksq == 4 && mailbox[0] == TORRE && (occ & 0xEL) == 0
                        && !atacada(4, 1) && !atacada(3, 1) && !atacada(2, 1)) {
                    mv[k++] = cod(4, 2, 0);
                }
            } else {
                if ((enroque & 4) != 0 && ksq == 60 && mailbox[63] == 6 + TORRE && (occ & 0x6000000000000000L) == 0
                        && !atacada(60, 0) && !atacada(61, 0) && !atacada(62, 0)) {
                    mv[k++] = cod(60, 62, 0);
                }
                if ((enroque & 8) != 0 && ksq == 60 && mailbox[56] == 6 + TORRE && (occ & 0x0E00000000000000L) == 0
                        && !atacada(60, 0) && !atacada(59, 0) && !atacada(58, 0)) {
                    mv[k++] = cod(60, 58, 0);
                }
            }
        }
        return k;
    }

    public int legales(int[] out) {
        int[] tmp = new int[256];
        int c = generar(tmp, false);
        int k = 0;
        for (int i = 0; i < c; i++) {
            if (hacer(tmp[i])) {
                deshacer();
                out[k++] = tmp[i];
            }
        }
        return k;
    }

    public boolean esCaptura(int m) {
        int to = Mov.hasta(m);
        if (mailbox[to] >= 0) {
            return true;
        }
        return to == alPaso && mailbox[Mov.desde(m)] % 6 == PEON;
    }

    public boolean hacer(int m) {
        final int from = m & 63, to = (m >> 6) & 63, promo = (m >> 12) & 7;
        final int us = turno, them = us ^ 1;
        final int pieza = mailbox[from];
        final int tipo = pieza - us * 6;
        int cap = mailbox[to];

        hHash[n] = hash;
        hMov[n] = m;
        hEnroque[n] = enroque;
        hPaso[n] = alPaso;
        hMedio[n] = medio;
        hMg[n] = mg;
        hEg[n] = eg;
        hFase[n] = fase;

        final int pasoViejo = alPaso;
        if (alPaso >= 0) {
            hash ^= Z_PASO[alPaso & 7];
            alPaso = -1;
        }
        hash ^= Z_ENROQUE[enroque];
        medio++;

        if (cap >= 0) {
            quitar(to, cap);
            medio = 0;
        } else if (tipo == PEON && to == pasoViejo) {
            cap = them * 6 + PEON;
            quitar(to + (us == 0 ? -8 : 8), cap);
        }
        hCap[n] = cap;
        n++;

        quitar(from, pieza);
        if (promo != 0) {
            poner(to, us * 6 + promo);
        } else {
            poner(to, pieza);
        }
        if (tipo == PEON) {
            medio = 0;
            if (to - from == 16 || from - to == 16) {
                int paso = (from + to) >> 1;
                if ((ATQ_PEON[us][paso] & pb[them * 6 + PEON]) != 0) {
                    alPaso = paso;
                    hash ^= Z_PASO[paso & 7];
                }
            }
        } else if (tipo == REY) {
            if (to - from == 2) {
                int torre = us * 6 + TORRE;
                quitar(from + 3, torre);
                poner(from + 1, torre);
            } else if (from - to == 2) {
                int torre = us * 6 + TORRE;
                quitar(from - 4, torre);
                poner(from - 1, torre);
            }
        }
        enroque &= MASCARA_ENROQUE[from] & MASCARA_ENROQUE[to];
        hash ^= Z_ENROQUE[enroque];
        turno = them;
        hash ^= Z_TURNO;
        if (us == 1) {
            jugadas++;
        }

        if (atacada(casillaRey(us), them)) {
            deshacer();
            return false;
        }
        return true;
    }

    public void deshacer() {
        n--;
        final int m = hMov[n];
        final int from = m & 63, to = (m >> 6) & 63, promo = (m >> 12) & 7;
        final int us = turno ^ 1;
        final int pieza = mailbox[to];
        final int piezaOriginal = promo != 0 ? us * 6 + PEON : pieza;
        final int tipo = piezaOriginal - us * 6;

        quitarRaw(to, pieza);
        ponerRaw(from, piezaOriginal);
        final int cap = hCap[n];
        if (cap >= 0) {
            if (tipo == PEON && to == hPaso[n] && hPaso[n] >= 0) {
                ponerRaw(to + (us == 0 ? -8 : 8), cap);
            } else {
                ponerRaw(to, cap);
            }
        }
        if (tipo == REY) {
            if (to - from == 2) {
                quitarRaw(from + 1, us * 6 + TORRE);
                ponerRaw(from + 3, us * 6 + TORRE);
            } else if (from - to == 2) {
                quitarRaw(from - 1, us * 6 + TORRE);
                ponerRaw(from - 4, us * 6 + TORRE);
            }
        }
        turno = us;
        hash = hHash[n];
        enroque = hEnroque[n];
        alPaso = hPaso[n];
        medio = hMedio[n];
        mg = hMg[n];
        eg = hEg[n];
        fase = hFase[n];
        if (us == 1) {
            jugadas--;
        }
    }

    public void hacerNulo() {
        hHash[n] = hash;
        hMov[n] = 0;
        hEnroque[n] = enroque;
        hPaso[n] = alPaso;
        hMedio[n] = medio;
        n++;
        if (alPaso >= 0) {
            hash ^= Z_PASO[alPaso & 7];
            alPaso = -1;
        }
        medio++;
        turno ^= 1;
        hash ^= Z_TURNO;
    }

    public void deshacerNulo() {
        n--;
        turno ^= 1;
        hash = hHash[n];
        enroque = hEnroque[n];
        alPaso = hPaso[n];
        medio = hMedio[n];
    }

    public void cargarHistorial(long[] hashes, int cantidad, int medioReal) {
        int k = Math.max(0, Math.min(cantidad, Math.min(hashes.length, MAX_HIST - 512)));
        for (int i = 0; i < k; i++) {
            hHash[i] = hashes[i];
        }
        n = k;
        medio = medioReal;
    }

    public boolean repetida() {
        int limite = Math.max(0, n - medio);
        for (int i = n - 2; i >= limite; i -= 2) {
            if (hHash[i] == hash) {
                return true;
            }
        }
        return false;
    }

    public int vecesRepetida() {
        int limite = Math.max(0, n - medio);
        int c = 0;
        for (int i = n - 2; i >= limite; i -= 2) {
            if (hHash[i] == hash) {
                c++;
            }
        }
        return c;
    }

    public boolean materialInsuficiente() {
        if ((pb[PEON] | pb[6 + PEON] | pb[TORRE] | pb[6 + TORRE] | pb[DAMA] | pb[6 + DAMA]) != 0) {
            return false;
        }
        int menores = Long.bitCount(pb[CABALLO] | pb[6 + CABALLO] | pb[ALFIL] | pb[6 + ALFIL]);
        if (menores <= 1) {
            return true;
        }
        if ((pb[CABALLO] | pb[6 + CABALLO]) == 0) {
            long alfiles = pb[ALFIL] | pb[6 + ALFIL];
            return (alfiles & CLARAS) == 0 || (alfiles & ~CLARAS) == 0;
        }
        return false;
    }

    public boolean tieneMaterialNoPeon(int color) {
        int b = color * 6;
        return (pb[b + CABALLO] | pb[b + ALFIL] | pb[b + TORRE] | pb[b + DAMA]) != 0;
    }

    static final int[] VALOR_SEE = {100, 320, 330, 500, 900, 20000};

    public int see(int m) {
        final int from = m & 63, to = (m >> 6) & 63;
        final int pieza = mailbox[from];
        final int us = pieza / 6;
        final int tipo = pieza % 6;
        int victima = mailbox[to];
        long o = occ ^ (1L << from);
        int valorVictima;
        if (victima >= 0) {
            valorVictima = VALOR_SEE[victima % 6];
        } else if (tipo == PEON && to == alPaso) {
            valorVictima = VALOR_SEE[PEON];
            o ^= 1L << (to + (us == 0 ? -8 : 8));
        } else {
            valorVictima = 0;
        }
        final int[] g = seeGanancia;
        int d = 0;
        g[0] = valorVictima;
        int valorSobre = VALOR_SEE[tipo];
        if (Mov.promo(m) != 0) {
            valorSobre = VALOR_SEE[Mov.promo(m)];
            g[0] += valorSobre - VALOR_SEE[PEON];
        }
        long att = atacantesA(to, o) & o;
        int lado = us ^ 1;
        final long diagonales = pb[ALFIL] | pb[6 + ALFIL] | pb[DAMA] | pb[6 + DAMA];
        final long rectas = pb[TORRE] | pb[6 + TORRE] | pb[DAMA] | pb[6 + DAMA];
        while (true) {
            long mios = att & occC[lado];
            if (mios == 0) {
                break;
            }
            int t;
            long bb = 0;
            for (t = 0; t < 6; t++) {
                bb = mios & pb[lado * 6 + t];
                if (bb != 0) {
                    break;
                }
            }
            if (bb == 0) {
                break;
            }
            if (t == REY && (att & occC[lado ^ 1] & ~bb) != 0) {
                break;
            }
            bb &= -bb;
            d++;
            g[d] = valorSobre - g[d - 1];
            if (Math.max(-g[d - 1], g[d]) < 0) {
                break;
            }
            valorSobre = VALOR_SEE[t];
            o ^= bb;
            att ^= bb;
            att |= (ataqueAlfil(to, o) & diagonales) | (ataqueTorre(to, o) & rectas);
            att &= o;
            lado ^= 1;
        }
        while (d > 0) {
            g[d - 1] = -Math.max(-g[d - 1], g[d]);
            d--;
        }
        return g[0];
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 7; r >= 0; r--) {
            sb.append(r + 1).append(" ");
            for (int f = 0; f < 8; f++) {
                int p = mailbox[r * 8 + f];
                if (p < 0) {
                    sb.append(". ");
                } else {
                    char ch = "pnbrqk".charAt(p % 6);
                    sb.append(p < 6 ? Character.toUpperCase(ch) : ch).append(' ');
                }
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h\n").append(fen());
        return sb.toString();
    }
}
