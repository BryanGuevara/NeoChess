package clases;

/**
 * Dificultad única para MiniMax y Jazmin cuando juegas contra ellas.
 * Cada nivel ajusta los dos motores: el de ajedrez estándar (MotorNeo, nivel 0-20)
 * y el de las variantes (IA, profundidad de búsqueda).
 */
public enum Dificultad {

    PRINCIPIANTE("Principiante", "Juega sin mucho cuidado y comete errores a propósito. Ideal para aprender.", 0, 300, 1, 300),
    FACIL("Fácil", "Piensa poco y regala piezas con frecuencia.", 5, 500, 2, 600),
    MEDIO("Medio", "Juega decentemente, pero cae en trampas sencillas.", 10, 800, 3, 1200),
    DIFICIL("Difícil", "Calcula bastante y casi no regala material.", 15, 1200, 4, 2000),
    EXPERTO("Experto", "Toda su fuerza. Es el nivel que usaba el juego hasta ahora.", 20, 1500, 5, 2500);

    private static final String CLAVE = "dificultad";

    private final String nombre;
    private final String descripcion;
    private final int nivelMotor;
    private final long msMotor;
    private final int profundidad;
    private final long msIA;

    Dificultad(String nombre, String descripcion, int nivelMotor, long msMotor, int profundidad, long msIA) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.nivelMotor = nivelMotor;
        this.msMotor = msMotor;
        this.profundidad = profundidad;
        this.msIA = msIA;
    }

    public String nombre() {
        return nombre;
    }

    public String descripcion() {
        return descripcion;
    }

    /** Nivel del motor de ajedrez estándar (0 a 20). */
    public int nivelMotor() {
        return nivelMotor;
    }

    /** Tiempo máximo por jugada del motor de ajedrez estándar, en milisegundos. */
    public long msMotor() {
        return msMotor;
    }

    /** Profundidad máxima de búsqueda en las variantes. */
    public int profundidad() {
        return profundidad;
    }

    /** Tiempo máximo por jugada en las variantes, en milisegundos. */
    public long msIA() {
        return msIA;
    }

    public String detalle() {
        return "Ajedrez estándar: nivel " + nivelMotor + "/20, hasta " + msMotor + " ms por jugada.<br>"
                + "Variantes: profundidad " + profundidad + ", hasta " + msIA + " ms por jugada.";
    }

    public static Dificultad actual() {
        String guardada = Configuracion.obtener(CLAVE, EXPERTO.name());
        for (Dificultad d : values()) {
            if (d.name().equalsIgnoreCase(guardada)) {
                return d;
            }
        }
        return EXPERTO;
    }

    public static void establecer(Dificultad d) {
        Configuracion.establecer(CLAVE, (d == null ? EXPERTO : d).name());
    }

    @Override
    public String toString() {
        return nombre;
    }
}
