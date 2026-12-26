package motor;

import static motor.Bitboards.*;

public final class Evaluacion {

    static final int[] VALOR_MG = {82, 337, 365, 477, 1025, 0};
    static final int[] VALOR_EG = {94, 281, 297, 512, 936, 0};
    static final int[] PESO_FASE = {0, 1, 1, 2, 4, 0};

    static final int[][] TABLA_MG = new int[12][64];
    static final int[][] TABLA_EG = new int[12][64];

    private static final int[][] PST_MG = {
        {
            0, 0, 0, 0, 0, 0, 0, 0,
            98, 134, 61, 95, 68, 126, 34, -11,
            -6, 7, 26, 31, 65, 56, 25, -20,
            -14, 13, 6, 21, 23, 12, 17, -23,
            -27, -2, -5, 12, 17, 6, 10, -25,
            -26, -4, -4, -14, -3, -10, 6, -25,
            -35, -1, -20, -23, -15, 24, 38, -22,
            0, 0, 0, 0, 0, 0, 0, 0},
        {
            -167, -89, -34, -49, 61, -97, -15, -107,
            -73, -41, 72, 36, 23, 62, 7, -17,
            -47, 60, 37, 65, 84, 129, 73, 44,
            -9, 17, 19, 53, 37, 69, 18, 22,
            -13, 4, 16, 13, 28, 19, 21, -8,
            -23, -9, 12, 10, 19, 17, 25, -16,
            -29, -53, -12, -3, -1, 18, -14, -19,
            -105, -21, -58, -33, -17, -28, -19, -23},
        {
            -29, 4, -82, -37, -25, -42, 7, -8,
            -26, 16, -18, -13, 30, 59, 18, -47,
            -16, 37, 43, 40, 35, 50, 37, -2,
            -4, 5, 19, 50, 37, 37, 7, -2,
            -6, 13, 13, 26, 34, 12, 10, 4,
            0, 15, 15, 15, 14, 27, 18, 10,
            4, 15, 16, 0, 7, 21, 33, 1,
            -33, -3, -14, -21, -13, -12, -39, -21},
        {
            32, 42, 32, 51, 63, 9, 31, 43,
            27, 32, 58, 62, 80, 67, 26, 44,
            -5, 19, 26, 36, 17, 45, 61, 16,
            -24, -11, 7, 26, 24, 35, -8, -20,
            -36, -26, -12, -1, 9, -7, 6, -23,
            -45, -25, -16, -17, 3, 0, -5, -33,
            -44, -16, -20, -9, -1, 11, -6, -71,
            -19, -13, 1, 17, 16, 7, -37, -26},
        {
            -28, 0, 29, 12, 59, 44, 43, 45,
            -24, -39, -5, 1, -16, 57, 28, 54,
            -13, -17, 7, 8, 29, 56, 47, 57,
            -27, -27, -16, -16, -1, 17, -2, 1,
            -9, -26, -9, -10, -2, -4, 3, -3,
            -14, 2, -11, -2, -5, 2, 14, 5,
            -35, -8, 11, 2, 8, 15, -3, 1,
            -1, -18, -9, 10, -15, -25, -31, -50},
        {
            -65, 23, 16, -15, -56, -34, 2, 13,
            29, -1, -20, -7, -8, -4, -38, -29,
            -9, 24, 2, -16, -20, 6, 22, -22,
            -17, -20, -12, -27, -30, -25, -14, -36,
            -49, -1, -27, -39, -46, -44, -33, -51,
            -14, -14, -22, -46, -44, -30, -15, -27,
            1, 7, -8, -64, -43, -16, 9, 8,
            -15, 36, 12, -54, 8, -28, 24, 14}
    };

    private static final int[][] PST_EG = {
        {
            0, 0, 0, 0, 0, 0, 0, 0,
            178, 173, 158, 134, 147, 132, 165, 187,
            94, 100, 85, 67, 56, 53, 82, 84,
            32, 24, 13, 5, -2, 4, 17, 17,
            13, 9, -3, -7, -7, -8, 3, -1,
            4, 7, -6, 1, 0, -5, -1, -8,
            13, 8, 8, 10, 13, 0, 2, -7,
            0, 0, 0, 0, 0, 0, 0, 0},
        {
            -58, -38, -13, -28, -31, -27, -63, -99,
            -25, -8, -25, -2, -9, -25, -24, -52,
            -24, -20, 10, 9, -1, -9, -19, -41,
            -17, 3, 22, 22, 22, 11, 8, -18,
            -18, -6, 16, 25, 16, 17, 4, -18,
            -23, -3, -1, 15, 10, -3, -20, -22,
            -42, -20, -10, -5, -2, -20, -23, -44,
            -29, -51, -23, -15, -22, -18, -50, -64},
        {
            -14, -21, -11, -8, -7, -9, -17, -24,
            -8, -4, 7, -12, -3, -13, -4, -14,
            2, -8, 0, -1, -2, 6, 0, 4,
            -3, 9, 12, 9, 14, 10, 3, 2,
            -6, 3, 13, 19, 7, 10, -3, -9,
            -12, -3, 8, 10, 13, 3, -7, -15,
            -14, -18, -7, -1, 4, -9, -15, -27,
            -23, -9, -23, -5, -9, -16, -5, -17},
        {
            13, 10, 18, 15, 12, 12, 8, 5,
            11, 13, 13, 11, -3, 3, 8, 3,
            7, 7, 7, 5, 4, -3, -5, -3,
            4, 3, 13, 1, 2, 1, -1, 2,
            3, 5, 8, 4, -5, -6, -8, -11,
            -4, 0, -5, -1, -7, -12, -8, -16,
            -6, -6, 0, 2, -9, -9, -11, -3,
            -9, 2, 3, -1, -5, -13, 4, -20},
        {
            -9, 22, 22, 27, 27, 19, 10, 20,
            -17, 20, 32, 41, 58, 25, 30, 0,
            -20, 6, 9, 49, 47, 35, 19, 9,
            3, 22, 24, 45, 57, 40, 57, 36,
            -18, 28, 19, 47, 31, 34, 39, 23,
            -16, -27, 15, 6, 9, 17, 10, 5,
            -22, -23, -30, -16, -16, -23, -36, -32,
            -33, -28, -22, -43, -5, -32, -20, -41},
        {
            -74, -35, -18, -18, -11, 15, 4, -17,
            -12, 17, 14, 17, 17, 38, 23, 11,
            10, 17, 23, 15, 20, 45, 44, 13,
            -8, 22, 24, 27, 26, 33, 26, 3,
            -18, -4, 21, 24, 27, 23, 9, -11,
            -19, -3, 11, 21, 23, 16, 7, -9,
            -27, -11, 4, 13, 14, 4, -5, -17,
            -53, -34, -21, -11, -28, -14, -24, -43}
    };

    static {
        for (int t = 0; t < 6; t++) {
            for (int sq = 0; sq < 64; sq++) {

                TABLA_MG[t][sq] = VALOR_MG[t] + PST_MG[t][sq ^ 56];
                TABLA_EG[t][sq] = VALOR_EG[t] + PST_EG[t][sq ^ 56];
                TABLA_MG[6 + t][sq] = -(VALOR_MG[t] + PST_MG[t][sq]);
                TABLA_EG[6 + t][sq] = -(VALOR_EG[t] + PST_EG[t][sq]);
            }
        }
    }

    private static final int[] PASADO_MG = {0, 2, 5, 10, 20, 35, 60, 0};
    private static final int[] PASADO_EG = {0, 5, 10, 20, 40, 70, 120, 0};

    private final int[] unidades = new int[2];
    private final int[] atacantes = new int[2];

    private static long ataquesPeones(int color, long peones) {
        if (color == 0) {
            return ((peones & ~COL_A) << 7) | ((peones & ~COL_H) << 9);
        }
        return ((peones & ~COL_A) >>> 9) | ((peones & ~COL_H) >>> 7);
    }

    private static int distanciaCentro(int sq) {
        int f = sq & 7, r = sq >> 3;
        return Math.max(3 - f, f - 4) + Math.max(3 - r, r - 4);
    }

    private static int distancia(int a, int b) {
        return Math.max(Math.abs((a & 7) - (b & 7)), Math.abs((a >> 3) - (b >> 3)));
    }

    public int evaluar(Posicion p) {
        final long[] pb = p.pb;
        final long occ = p.occ;
        int mg = p.mg, eg = p.eg;
        final int fase = Math.min(p.fase, 24);

        final long peonesB = pb[0], peonesN = pb[6];
        final long todosPeones = peonesB | peonesN;
        final long atqPeon0 = ataquesPeones(0, peonesB);
        final long atqPeon1 = ataquesPeones(1, peonesN);
        final int rey0 = Long.numberOfTrailingZeros(pb[5]);
        final int rey1 = Long.numberOfTrailingZeros(pb[11]);
        long zona0 = ATQ_REY[rey0] | (1L << rey0);
        zona0 |= zona0 << 8;
        long zona1 = ATQ_REY[rey1] | (1L << rey1);
        zona1 |= zona1 >>> 8;

        unidades[0] = unidades[1] = 0;
        atacantes[0] = atacantes[1] = 0;

        for (int c = 0; c < 2; c++) {
            final int e = c ^ 1;
            final int b = c * 6;
            final long propios = p.occC[c];
            final long atqPeonEnemigo = (c == 0) ? atqPeon1 : atqPeon0;
            final long zonaEnemiga = (c == 0) ? zona1 : zona0;
            final long peonesPropios = pb[b];
            final long peonesEnemigos = pb[e * 6];
            final long libres = ~propios & ~atqPeonEnemigo;
            int mgc = 0, egc = 0, uni = 0, atq = 0;

            long bb = pb[b + 1];
            while (bb != 0) {
                int sq = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;
                long a = ATQ_CABALLO[sq];
                int m = Long.bitCount(a & libres);
                mgc += (m - 4) * 4;
                egc += (m - 4) * 4;
                long z = a & zonaEnemiga;
                if (z != 0) {
                    atq++;
                    uni += 2 * Long.bitCount(z);
                }
            }
            bb = pb[b + 2];
            while (bb != 0) {
                int sq = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;
                long a = ataqueAlfil(sq, occ & ~pb[b + 4]);
                int m = Long.bitCount(a & libres);
                mgc += (m - 6) * 3;
                egc += (m - 6) * 3;
                long z = a & zonaEnemiga;
                if (z != 0) {
                    atq++;
                    uni += 2 * Long.bitCount(z);
                }
            }
            bb = pb[b + 3];
            while (bb != 0) {
                int sq = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;
                long a = ataqueTorre(sq, occ & ~(pb[b + 3] | pb[b + 4]));
                int m = Long.bitCount(a & libres);
                mgc += (m - 7) * 2;
                egc += (m - 7) * 4;
                long col = COLUMNAS[sq & 7];
                if ((todosPeones & col) == 0) {
                    mgc += 20;
                    egc += 10;
                } else if ((peonesPropios & col) == 0) {
                    mgc += 10;
                    egc += 5;
                }
                long z = a & zonaEnemiga;
                if (z != 0) {
                    atq++;
                    uni += 3 * Long.bitCount(z);
                }
            }
            bb = pb[b + 4];
            while (bb != 0) {
                int sq = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;
                long a = ataqueDama(sq, occ);
                int m = Long.bitCount(a & libres);
                mgc += (m - 14);
                egc += (m - 14) * 2;
                long z = a & zonaEnemiga;
                if (z != 0) {
                    atq++;
                    uni += 5 * Long.bitCount(z);
                }
            }
            if (Long.bitCount(pb[b + 2]) >= 2) {
                mgc += 30;
                egc += 50;
            }

            bb = peonesPropios;
            while (bb != 0) {
                int sq = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;
                int f = sq & 7;
                int r = (c == 0) ? (sq >> 3) : 7 - (sq >> 3);
                if ((peonesPropios & COLUMNAS[f] & ~(1L << sq)) != 0) {
                    mgc -= 5;
                    egc -= 10;
                }
                if ((peonesPropios & COLUMNAS_ADYACENTES[f]) == 0) {
                    mgc -= 10;
                    egc -= 12;
                }
                if ((peonesEnemigos & MASCARA_PASADO[c][sq]) == 0
                        && (peonesPropios & MASCARA_PASADO[c][sq] & COLUMNAS[f]) == 0) {
                    mgc += PASADO_MG[r];
                    egc += PASADO_EG[r];
                }
            }

            unidades[c] = uni;
            atacantes[c] = atq;

            if (c == 0) {
                mg += mgc;
                eg += egc;
            } else {
                mg -= mgc;
                eg -= egc;
            }
        }

        for (int c = 0; c < 2; c++) {
            final int e = c ^ 1;
            final int ksq = (c == 0) ? rey0 : rey1;
            final long peonesPropios = pb[c * 6];
            final int kf = ksq & 7, kr = ksq >> 3;
            long delante;
            if (c == 0) {
                delante = (kr < 6 ? FILAS[kr + 1] | FILAS[kr + 2] : (kr < 7 ? FILAS[kr + 1] : 0));
            } else {
                delante = (kr > 1 ? FILAS[kr - 1] | FILAS[kr - 2] : (kr > 0 ? FILAS[kr - 1] : 0));
            }
            int escudo = Long.bitCount(peonesPropios & delante & (COLUMNAS[kf] | COLUMNAS_ADYACENTES[kf]));
            int seg = Math.min(escudo, 3) * 10;
            if ((peonesPropios & COLUMNAS[kf]) == 0) {
                seg -= 15;
            }
            int pen = 0;
            if (atacantes[e] >= 2 || (atacantes[e] >= 1 && pb[e * 6 + 4] != 0)) {
                pen = Math.min(unidades[e] * unidades[e] / 4, 350);
                if (pb[e * 6 + 4] == 0) {
                    pen /= 3;
                }
            }
            int total = seg - pen;
            if (c == 0) {
                mg += total;
            } else {
                mg -= total;
            }
        }

        if (p.occC[1] == pb[11] && ((pb[3] | pb[4]) != 0 || Long.bitCount(pb[1] | pb[2]) >= 2)) {
            eg += 10 * distanciaCentro(rey1) + 4 * (14 - distancia(rey0, rey1));
        } else if (p.occC[0] == pb[5] && ((pb[9] | pb[10]) != 0 || Long.bitCount(pb[7] | pb[8]) >= 2)) {
            eg -= 10 * distanciaCentro(rey0) + 4 * (14 - distancia(rey0, rey1));
        }

        int puntos = (mg * fase + eg * (24 - fase)) / 24;

        if (puntos != 0) {
            int ganador = puntos > 0 ? 0 : 1;
            if (pb[ganador * 6] == 0) {
                int npmG = materialPiezas(pb, ganador);
                int npmP = materialPiezas(pb, ganador ^ 1);
                if (npmG - npmP <= 3) {
                    puntos = npmG - npmP <= 1 ? puntos / 8 : puntos / 2;
                }
            }
        }

        return (p.turno == 0 ? puntos : -puntos) + 12;
    }

    private static int materialPiezas(long[] pb, int c) {
        int b = c * 6;
        return 3 * Long.bitCount(pb[b + 1] | pb[b + 2]) + 5 * Long.bitCount(pb[b + 3]) + 9 * Long.bitCount(pb[b + 4]);
    }
}
