package clases;

/**
 * Dirección de avance de un jugador. Cada dirección tiene una rotación que deja el
 * "adelante" del jugador hacia arriba (fila decreciente), que es lo que entiende el motor.
 */
public enum DireccionMP {

    ADELANTE("Adelante"),
    ATRAS("Atrás"),
    IZQUIERDA("Izquierda"),
    DERECHA("Derecha");

    public final String nombre;

    DireccionMP(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }

    /** Filas de la vista proyectada para un tablero real de filas x cols. */
    public int filasVista(int filas, int cols) {
        return this == IZQUIERDA || this == DERECHA ? cols : filas;
    }

    public int colsVista(int filas, int cols) {
        return this == IZQUIERDA || this == DERECHA ? filas : cols;
    }

    /** Coordenadas reales (f, c) a coordenadas de la vista. */
    public int[] aVista(int f, int c, int filas, int cols) {
        switch (this) {
            case ATRAS:
                return new int[]{filas - 1 - f, cols - 1 - c};
            case DERECHA:
                return new int[]{cols - 1 - c, f};
            case IZQUIERDA:
                return new int[]{c, filas - 1 - f};
            default:
                return new int[]{f, c};
        }
    }

    /** Coordenadas de la vista a coordenadas reales. */
    public int[] aReal(int fv, int cv, int filas, int cols) {
        switch (this) {
            case ATRAS:
                return new int[]{filas - 1 - fv, cols - 1 - cv};
            case DERECHA:
                return new int[]{cv, cols - 1 - fv};
            case IZQUIERDA:
                return new int[]{filas - 1 - cv, fv};
            default:
                return new int[]{fv, cv};
        }
    }

    public static DireccionMP deTexto(String t) {
        String s = t == null ? "" : t.trim().toLowerCase(java.util.Locale.ROOT);
        switch (s) {
            case "atras":
            case "atrás":
                return ATRAS;
            case "izquierda":
                return IZQUIERDA;
            case "derecha":
                return DERECHA;
            default:
                return ADELANTE;
        }
    }

    public String clave() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
