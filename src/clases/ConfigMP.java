package clases;

import java.util.Arrays;

/** Configuración de jugadores de una partida multijugador (cantidad, colores, direcciones, equipos e IAs). */
public final class ConfigMP {

    public static final int MIN_JUGADORES = 3;
    public static final int MAX_JUGADORES = 10;

    private static final String[] NOMBRES_IA = {"Minimax", "Jazmin"};

    private static final JugadorMP.Tipo[] ROTACION_IA = Arrays.stream(NOMBRES_IA)
            .map(JugadorMP.Tipo::deTexto)
            .filter(JugadorMP.Tipo::esIA)
            .toArray(JugadorMP.Tipo[]::new);

    private static final DireccionMP[] DIRECCIONES_POR_ASIENTO = {
        DireccionMP.ADELANTE, DireccionMP.DERECHA, DireccionMP.ATRAS, DireccionMP.IZQUIERDA};

    public int jugadores;
    public ColorMP[] colores;
    public DireccionMP[] direcciones;
    public int[] equipos;
    public JugadorMP.Tipo[] tipos;

    public ConfigMP(int jugadores) {
        this.jugadores = Math.max(MIN_JUGADORES, Math.min(MAX_JUGADORES, jugadores));
        colores = new ColorMP[MAX_JUGADORES];
        direcciones = new DireccionMP[MAX_JUGADORES];
        equipos = new int[MAX_JUGADORES];
        tipos = new JugadorMP.Tipo[MAX_JUGADORES];
        for (int i = 0; i < MAX_JUGADORES; i++) {
            colores[i] = ColorMP.values()[i];
            direcciones[i] = DIRECCIONES_POR_ASIENTO[i % DIRECCIONES_POR_ASIENTO.length];
            equipos[i] = i + 1;
            tipos[i] = i == 0 ? JugadorMP.Tipo.HUMANO : iaRotada(i - 1);
        }
    }

    /** IA que le toca al k-ésimo jugador controlado por el ordenador (k desde 0). */
    public static JugadorMP.Tipo iaRotada(int k) {
        return ROTACION_IA[Math.floorMod(k, ROTACION_IA.length)];
    }

    /** Configuración del modo clásico: Jugador (rojo), Minimax (azul), Jazmin (amarillo), Minimax (verde). */
    public static ConfigMP clasico() {
        ConfigMP c = new ConfigMP(4);
        c.colores[0] = ColorMP.ROJO;
        c.colores[1] = ColorMP.AZUL;
        c.colores[2] = ColorMP.AMARILLO;
        c.colores[3] = ColorMP.VERDE;
        return c;
    }

    public ConfigMP copiar() {
        ConfigMP c = new ConfigMP(jugadores);
        c.colores = colores.clone();
        c.direcciones = direcciones.clone();
        c.equipos = equipos.clone();
        c.tipos = tipos.clone();
        return c;
    }

    public void copiarDe(ConfigMP o) {
        jugadores = o.jugadores;
        colores = o.colores.clone();
        direcciones = o.direcciones.clone();
        equipos = o.equipos.clone();
        tipos = o.tipos.clone();
    }

    /** Cambia la cantidad de jugadores y corrige colores repetidos y equipos fuera de rango. */
    public void establecerJugadores(int n) {
        jugadores = Math.max(MIN_JUGADORES, Math.min(MAX_JUGADORES, n));
        corregir();
    }

    /** Garantiza colores únicos entre los jugadores activos y equipos dentro de 1..jugadores. */
    public void corregir() {
        boolean[] usado = new boolean[ColorMP.values().length];
        for (int i = 0; i < jugadores; i++) {
            if (colores[i] == null || usado[colores[i].ordinal()]) {
                for (ColorMP c : ColorMP.values()) {
                    if (!usado[c.ordinal()]) {
                        colores[i] = c;
                        break;
                    }
                }
            }
            usado[colores[i].ordinal()] = true;
            if (equipos[i] < 1 || equipos[i] > jugadores) {
                equipos[i] = i + 1;
            }
            if (direcciones[i] == null) {
                direcciones[i] = DIRECCIONES_POR_ASIENTO[i % DIRECCIONES_POR_ASIENTO.length];
            }
            if (tipos[i] == null) {
                tipos[i] = i == 0 ? JugadorMP.Tipo.HUMANO : iaRotada(i - 1);
            }
        }
    }

    public boolean colorLibre(ColorMP color, int paraJugador) {
        for (int i = 0; i < jugadores; i++) {
            if (i != paraJugador && colores[i] == color) {
                return false;
            }
        }
        return true;
    }

    /** Crea los jugadores de una partida nueva. */
    public JugadorMP[] crearJugadores(String nombreHumano) {
        JugadorMP[] r = new JugadorMP[jugadores];
        int[] repetidos = new int[JugadorMP.Tipo.values().length];
        for (int i = 0; i < jugadores; i++) {
            r[i] = new JugadorMP(i + 1, tipos[i], colores[i], direcciones[i], equipos[i]);
            if (tipos[i] == JugadorMP.Tipo.HUMANO && nombreHumano != null && !nombreHumano.isBlank()) {
                r[i].nombre = nombreHumano;
            }
            repetidos[tipos[i].ordinal()]++;
        }
        return r;
    }

    public boolean hayEquipos() {
        boolean[] visto = new boolean[MAX_JUGADORES + 1];
        for (int i = 0; i < jugadores; i++) {
            if (visto[equipos[i]]) {
                return true;
            }
            visto[equipos[i]] = true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "ConfigMP{" + jugadores + ", " + Arrays.toString(Arrays.copyOf(colores, jugadores)) + "}";
    }
}
