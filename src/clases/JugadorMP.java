package clases;

/** Un jugador de una partida multijugador. */
public class JugadorMP {

    public enum Tipo {
        HUMANO("Jugador"),
        MINIMAX("Minimax"),
        JAZMIN("Jazmin"),
        /** Tercera IA (todavía no existe: de momento juega con el motor de Minimax). */
        VICENT("Vicent");

        public final String nombre;

        Tipo(String nombre) {
            this.nombre = nombre;
        }

        public boolean esIA() {
            return this != HUMANO;
        }

        /** IA que realmente calcula la jugada (Vicent usa Minimax hasta que exista). */
        public Tipo motor() {
            return this == VICENT ? MINIMAX : this;
        }

        public static Tipo deTexto(String t) {
            String s = t == null ? "" : t.trim().toLowerCase(java.util.Locale.ROOT);
            for (Tipo x : values()) {
                if (x.name().toLowerCase(java.util.Locale.ROOT).equals(s)) {
                    return x;
                }
            }
            return HUMANO;
        }
    }

    public enum Estado {
        /** En juego. */
        ACTIVO,
        /** Primer jaque mate de la partida: sus piezas ya son obstáculos, pero el rey aún se mueve (10 jugadas). */
        GRACIA,
        /** Fuera de la partida: piezas y rey son obstáculos capturables. */
        ELIMINADO
    }

    /** Jugadas que puede hacer el rey del primer jugador en recibir jaque mate. */
    public static final int JUGADAS_GRACIA = 10;

    /** Número de jugador, empezando en 1. */
    public final int numero;
    public String nombre;
    public Tipo tipo;
    public ColorMP color;
    public DireccionMP direccion;
    /** Número de equipo, empezando en 1. */
    public int equipo;

    public Estado estado = Estado.ACTIVO;
    public int jugadasGracia = JUGADAS_GRACIA;

    public JugadorMP(int numero, Tipo tipo, ColorMP color, DireccionMP direccion, int equipo) {
        this.numero = numero;
        this.tipo = tipo;
        this.color = color;
        this.direccion = direccion;
        this.equipo = equipo;
        this.nombre = tipo.nombre;
    }

    public boolean enJuego() {
        return estado != Estado.ELIMINADO;
    }

    @Override
    public String toString() {
        return "J" + numero + " " + nombre;
    }
}
