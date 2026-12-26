package motor;

import java.util.Arrays;
import java.util.Random;

final class Bitboards {

    private Bitboards() {
    }

    static final long FILA_1 = 0xFFL;
    static final long FILA_2 = 0xFF00L;
    static final long FILA_3 = 0xFF0000L;
    static final long FILA_6 = 0xFF0000000000L;
    static final long FILA_7 = 0xFF000000000000L;
    static final long FILA_8 = 0xFF00000000000000L;
    static final long COL_A = 0x0101010101010101L;
    static final long COL_H = 0x8080808080808080L;

    static final long[] COLUMNAS = new long[8];
    static final long[] FILAS = new long[8];

    static final long[] ATQ_CABALLO = new long[64];
    static final long[] ATQ_REY = new long[64];

    static final long[][] ATQ_PEON = new long[2][64];

    static final long[][] MASCARA_PASADO = new long[2][64];
    static final long[] COLUMNAS_ADYACENTES = new long[8];

    private static final long[] MASCARA_TORRE = new long[64];
    private static final long[] MASCARA_ALFIL = new long[64];
    private static final long[] MAGICO_TORRE = new long[64];
    private static final long[] MAGICO_ALFIL = new long[64];
    private static final int[] DESP_TORRE = new int[64];
    private static final int[] DESP_ALFIL = new int[64];
    private static final long[][] TABLA_TORRE = new long[64][];
    private static final long[][] TABLA_ALFIL = new long[64][];

    private static final int[] DR_TORRE = {1, -1, 0, 0};
    private static final int[] DC_TORRE = {0, 0, 1, -1};
    private static final int[] DR_ALFIL = {1, 1, -1, -1};
    private static final int[] DC_ALFIL = {1, -1, 1, -1};

    static {
        for (int i = 0; i < 8; i++) {
            COLUMNAS[i] = COL_A << i;
            FILAS[i] = FILA_1 << (8 * i);
        }
        for (int c = 0; c < 8; c++) {
            long v = 0;
            if (c > 0) {
                v |= COLUMNAS[c - 1];
            }
            if (c < 7) {
                v |= COLUMNAS[c + 1];
            }
            COLUMNAS_ADYACENTES[c] = v;
        }

        int[][] saltosCaballo = {{-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}};
        for (int sq = 0; sq < 64; sq++) {
            int r = sq >> 3, f = sq & 7;
            for (int[] s : saltosCaballo) {
                int rr = r + s[0], ff = f + s[1];
                if (rr >= 0 && rr < 8 && ff >= 0 && ff < 8) {
                    ATQ_CABALLO[sq] |= 1L << (rr * 8 + ff);
                }
            }
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) {
                        continue;
                    }
                    int rr = r + dr, ff = f + dc;
                    if (rr >= 0 && rr < 8 && ff >= 0 && ff < 8) {
                        ATQ_REY[sq] |= 1L << (rr * 8 + ff);
                    }
                }
            }

            if (r < 7) {
                if (f > 0) {
                    ATQ_PEON[0][sq] |= 1L << (sq + 7);
                }
                if (f < 7) {
                    ATQ_PEON[0][sq] |= 1L << (sq + 9);
                }
            }
            if (r > 0) {
                if (f > 0) {
                    ATQ_PEON[1][sq] |= 1L << (sq - 9);
                }
                if (f < 7) {
                    ATQ_PEON[1][sq] |= 1L << (sq - 7);
                }
            }

            long cols = COLUMNAS[f] | COLUMNAS_ADYACENTES[f];
            long delanteBlanco = 0, delanteNegro = 0;
            for (int rr = r + 1; rr < 8; rr++) {
                delanteBlanco |= FILAS[rr];
            }
            for (int rr = r - 1; rr >= 0; rr--) {
                delanteNegro |= FILAS[rr];
            }
            MASCARA_PASADO[0][sq] = cols & delanteBlanco;
            MASCARA_PASADO[1][sq] = cols & delanteNegro;
        }

        Random rnd = new Random(0x9E3779B97F4A7C15L);
        for (int sq = 0; sq < 64; sq++) {
            int r = sq >> 3, f = sq & 7;
            long bordes = ((FILA_1 | FILA_8) & ~FILAS[r]) | ((COL_A | COL_H) & ~COLUMNAS[f]);
            MASCARA_TORRE[sq] = deslizar(sq, 0L, DR_TORRE, DC_TORRE) & ~bordes;
            MASCARA_ALFIL[sq] = deslizar(sq, 0L, DR_ALFIL, DC_ALFIL) & ~(FILA_1 | FILA_8 | COL_A | COL_H);
            buscarMagico(sq, true, rnd);
            buscarMagico(sq, false, rnd);
        }
    }

    private static long deslizar(int sq, long occ, int[] dr, int[] dc) {
        long a = 0;
        int r0 = sq >> 3, f0 = sq & 7;
        for (int i = 0; i < dr.length; i++) {
            int r = r0 + dr[i], f = f0 + dc[i];
            while (r >= 0 && r < 8 && f >= 0 && f < 8) {
                long b = 1L << (r * 8 + f);
                a |= b;
                if ((occ & b) != 0) {
                    break;
                }
                r += dr[i];
                f += dc[i];
            }
        }
        return a;
    }

    private static void buscarMagico(int sq, boolean torre, Random rnd) {
        long mascara = torre ? MASCARA_TORRE[sq] : MASCARA_ALFIL[sq];
        int[] dr = torre ? DR_TORRE : DR_ALFIL;
        int[] dc = torre ? DC_TORRE : DC_ALFIL;
        int bits = Long.bitCount(mascara);
        int n = 1 << bits;
        long[] occs = new long[n];
        long[] refs = new long[n];
        long occ = 0;
        int idx = 0;
        do {
            occs[idx] = occ;
            refs[idx] = deslizar(sq, occ, dr, dc);
            idx++;
            occ = (occ - mascara) & mascara;
        } while (occ != 0);

        long[] usado = new long[n];
        int desp = 64 - bits;
        while (true) {
            long magico = rnd.nextLong() & rnd.nextLong() & rnd.nextLong();
            if (Long.bitCount((mascara * magico) & 0xFF00000000000000L) < 6) {
                continue;
            }
            Arrays.fill(usado, 0L);
            boolean ok = true;
            for (int i = 0; i < n; i++) {
                int j = (int) ((occs[i] * magico) >>> desp);
                if (usado[j] == 0) {
                    usado[j] = refs[i];
                } else if (usado[j] != refs[i]) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                if (torre) {
                    MAGICO_TORRE[sq] = magico;
                    DESP_TORRE[sq] = desp;
                    TABLA_TORRE[sq] = usado.clone();
                } else {
                    MAGICO_ALFIL[sq] = magico;
                    DESP_ALFIL[sq] = desp;
                    TABLA_ALFIL[sq] = usado.clone();
                }
                return;
            }
        }
    }

    static long ataqueTorre(int sq, long occ) {
        return TABLA_TORRE[sq][(int) (((occ & MASCARA_TORRE[sq]) * MAGICO_TORRE[sq]) >>> DESP_TORRE[sq])];
    }

    static long ataqueAlfil(int sq, long occ) {
        return TABLA_ALFIL[sq][(int) (((occ & MASCARA_ALFIL[sq]) * MAGICO_ALFIL[sq]) >>> DESP_ALFIL[sq])];
    }

    static long ataqueDama(int sq, long occ) {
        return ataqueTorre(sq, occ) | ataqueAlfil(sq, occ);
    }
}
