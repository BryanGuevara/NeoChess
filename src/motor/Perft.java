package motor;

public final class Perft {

    private Perft() {
    }

    public static long perft(Posicion p, int prof) {
        if (prof == 0) {
            return 1;
        }
        int[] mv = new int[256];
        int c = p.generar(mv, false);
        long total = 0;
        for (int i = 0; i < c; i++) {
            if (!p.hacer(mv[i])) {
                continue;
            }
            total += (prof == 1) ? 1 : perft(p, prof - 1);
            p.deshacer();
        }
        return total;
    }

    public static void divide(Posicion p, int prof) {
        int[] mv = new int[256];
        int c = p.generar(mv, false);
        long total = 0;
        for (int i = 0; i < c; i++) {
            if (!p.hacer(mv[i])) {
                continue;
            }
            long n = prof <= 1 ? 1 : perft(p, prof - 1);
            p.deshacer();
            System.out.println(Mov.aUCI(mv[i]) + ": " + n);
            total += n;
        }
        System.out.println("\nTotal: " + total);
    }

    private static final Object[][] SUITE = {
        {"Inicial", Posicion.FEN_INICIAL, new long[]{20, 400, 8902, 197281, 4865609}},
        {"Kiwipete", "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1", new long[]{48, 2039, 97862, 4085603}},
        {"Posicion 3", "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1", new long[]{14, 191, 2812, 43238, 674624}},
        {"Posicion 4", "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1", new long[]{6, 264, 9467, 422333}},
        {"Posicion 5", "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8", new long[]{44, 1486, 62379, 2103487}},
        {"Posicion 6", "r4rk1/1pp1qppp/p1np1n2/2b1p1B1/2B1P1b1/P1NP1N2/1PP1QPPP/R4RK1 w - - 0 10", new long[]{46, 2079, 89890, 3894594}},
    };

    public static boolean suite(boolean verboso) {
        boolean ok = true;
        long t0 = System.nanoTime();
        long nodos = 0;
        for (Object[] caso : SUITE) {
            String nombre = (String) caso[0];
            Posicion p = new Posicion((String) caso[1]);
            long[] esperado = (long[]) caso[2];
            for (int d = 0; d < esperado.length; d++) {
                long r = perft(p, d + 1);
                nodos += r;
                boolean bien = r == esperado[d];
                ok &= bien;
                if (verboso || !bien) {
                    System.out.printf("%-12s prof %d: %,d %s%n", nombre, d + 1, r,
                            bien ? "OK" : "ERROR (esperado " + esperado[d] + ")");
                }
            }
        }
        double s = (System.nanoTime() - t0) / 1e9;
        System.out.printf("Perft: %,d nodos en %.2f s (%,.0f nodos/s) -> %s%n", nodos, s, nodos / s,
                ok ? "TODO CORRECTO" : "HAY ERRORES");
        return ok;
    }

    public static void main(String[] args) {
        if (args.length >= 2) {
            divide(new Posicion(args[0]), Integer.parseInt(args[1]));
        } else {
            System.exit(suite(true) ? 0 : 1);
        }
    }
}
