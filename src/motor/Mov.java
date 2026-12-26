package motor;

public final class Mov {

    private Mov() {
    }

    public static final int NINGUNO = 0;

    public static int crear(int desde, int hasta, int promo) {
        return desde | (hasta << 6) | (promo << 12);
    }

    public static int desde(int m) {
        return m & 63;
    }

    public static int hasta(int m) {
        return (m >> 6) & 63;
    }

    public static int promo(int m) {
        return (m >> 12) & 7;
    }

    public static String nombreCasilla(int sq) {
        return "" + (char) ('a' + (sq & 7)) + (char) ('1' + (sq >> 3));
    }

    public static String aUCI(int m) {
        if (m == NINGUNO) {
            return "0000";
        }
        String s = nombreCasilla(desde(m)) + nombreCasilla(hasta(m));
        int p = promo(m);
        if (p != 0) {
            s += "?nbrq".charAt(p);
        }
        return s;
    }
}
