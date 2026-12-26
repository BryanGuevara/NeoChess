package jazmin;

import clases.Frases;
import clases.ModosJuego;
import inteligencia.InfoMovimiento;
import java.util.Map;
import java.util.Random;

public class Dialogo {

    private static final String NOMBRE = "Jazmin";

    private static final Emocion EMO_SALUDO_PERDI = Emocion.ENFADADO;
    private static final Emocion EMO_SALUDO_GANE = Emocion.EMOCIONADO;

    private final Random r = new Random();
    private final Frases frases = new Frases("/jazmin/dialogo/");

    public enum Emocion {
        INICIANDO, CONFIADO, PRESUMIDO, EMOCIONADO, NEUTRO, PENSATIVO,
        CONFUNDIDO, SORPRENDIDO, FRUSTRADO, TRISTE, ENFADADO
    }

    public static class DialogoInterno {

        public Emocion emocion;
        public String frase;

        public DialogoInterno(Emocion emocion, String frase) {
            this.emocion = emocion;
            this.frase = frase;
        }
    }

    public static class Situacion {

        public int evalMia;
        public Integer evalAnterior;
        public boolean jaqueAlRival;
        public boolean jaqueAMi;
        public boolean mateAlRival;
        public boolean mateAMi;
        public boolean tablas;
        public int capturaMia;
        public String piezaCapturadaMia;
        public int capturaRival;
        public String piezaCapturadaRival;
        public int jugadas;
        public String jugador = "";
        public MemoriaJugador.Resumen memoria;
        public InfoMovimiento similitud;

        public String modo = "";

        public boolean soyBlancas;
    }

    public String getCarita(Emocion e) {
        return switch (e) {
            case INICIANDO -> "(^o^)";
            case CONFIADO -> "(^_~)";
            case PRESUMIDO -> ":P";
            case EMOCIONADO -> "\\(^o^)/";
            case PENSATIVO -> "(-.-)";
            case CONFUNDIDO -> "(o_O)";
            case SORPRENDIDO -> "(O.O)";
            case FRUSTRADO -> ">_<";
            case TRISTE -> "(T_T)";
            case ENFADADO -> "(>:C)";
            default -> "(._.)";
        };
    }

    public Emocion animoBase(int ev) {
        if (ev >= 600) {
            return Emocion.CONFIADO;
        }
        if (ev >= 150) {
            return Emocion.EMOCIONADO;
        }
        if (ev > -150) {
            return Emocion.NEUTRO;
        }
        if (ev > -600) {
            return Emocion.TRISTE;
        }
        return Emocion.ENFADADO;
    }

    public DialogoInterno decir(Emocion e, String seccion, Situacion s) {
        return linea(e, seccion, datos(s));
    }

    public DialogoInterno saludo(Situacion s) {
        MemoriaJugador.Resumen m = s.memoria;
        Frases.Datos d = datos(s);
        if (m == null || m.total == 0 || m.ultima == null) {
            return linea(Emocion.INICIANDO, "saludo_nuevo", d);
        }
        Emocion e;
        String seccion;
        if (m.derrotasJugador >= 3 && m.derrotasJugador >= 2 * Math.max(1, m.victoriasJugador)) {
            e = Emocion.PRESUMIDO;
            seccion = "saludo_gana_mucho";
        } else if (m.resultadoUltima > 0) {
            if (m.victoriasJugador >= 3) {
                e = Emocion.FRUSTRADO;
                seccion = "saludo_me_gana_mucho";
            } else {
                e = EMO_SALUDO_PERDI;
                seccion = "saludo_perdi_ultima";
            }
        } else if (m.resultadoUltima < 0) {
            e = EMO_SALUDO_GANE;
            seccion = "saludo_gane_ultima";
        } else {
            e = Emocion.NEUTRO;
            seccion = "saludo_tablas";
        }
        Map<String, String> vars = d.aMapa();
        StringBuilder sb = new StringBuilder(frases.elegir(archivo(e), seccion, vars));
        String marcador = frases.elegirOpcional(Frases.GENERAL, "saludo_marcador", vars);
        if (marcador != null) {
            sb.append(' ').append(marcador);
        }
        if (m.leccion != null && !m.leccion.isEmpty()) {
            String cola = frases.elegirOpcional(Frases.GENERAL, "saludo_leccion", vars);
            if (cola != null) {
                sb.append(' ').append(cola);
            }
        }
        return new DialogoInterno(e, sb.toString());
    }

    public DialogoInterno generar(Situacion s) {

        Frases.Datos d = datos(s);
        String yo = s.jugador == null || s.jugador.isBlank() ? "" : s.jugador;
        int cambio = s.evalAnterior == null ? 0 : s.evalMia - s.evalAnterior;

        if (s.mateAlRival) {
            return linea(Emocion.CONFIADO, "mate_rival", d);
        }
        if (s.mateAMi) {
            return linea(Emocion.ENFADADO, "mate_mio", d);
        }
        if (s.tablas) {
            return linea(Emocion.NEUTRO, "tablas", d);
        }

        if (s.similitud != null && s.jugadas >= 6 && r.nextInt(100) < 45) {
            return linea(Emocion.PENSATIVO, seccionSimilitud(s.similitud, yo), d);
        }

        if (s.capturaRival >= 800) {
            return linea(Emocion.ENFADADO, "perdi_pieza", d);
        }
        if (s.capturaMia >= 800) {
            return linea(s.evalMia >= 150 ? Emocion.CONFIADO : Emocion.EMOCIONADO, "captura_mia", d);
        }
        if (s.jaqueAlRival) {
            return linea(s.evalMia >= 150 ? Emocion.CONFIADO : Emocion.PRESUMIDO, "jaque_rival", d);
        }
        if (s.jaqueAMi) {
            return linea(s.evalMia <= -150 ? Emocion.FRUSTRADO : Emocion.SORPRENDIDO, "jaque_mio", d);
        }
        if (cambio <= -250 && s.capturaRival == 0) {
            return linea(Emocion.SORPRENDIDO, "jugada_fuerte_rival", d);
        }
        if (cambio >= 250) {
            return linea(Emocion.PRESUMIDO, "error_rival", d);
        }

        if (s.evalAnterior != null && s.evalAnterior <= -150 && s.evalMia > -150 && s.jugadas > 10) {
            return linea(Emocion.EMOCIONADO, "recuperacion", d);
        }
        if (s.evalAnterior != null && s.evalAnterior >= 150 && s.evalMia < 150 && s.jugadas > 10) {
            return linea(Emocion.CONFUNDIDO, "ventaja_perdida", d);
        }

        if (s.memoria != null && s.memoria.total > 0 && s.jugadas > 8 && r.nextInt(100) < 18) {
            DialogoInterno m = memoriaEnPartida(s, d);
            if (m != null) {
                return m;
            }
        }

        Emocion animo = animoBase(s.evalMia);
        String seccion = animo == Emocion.NEUTRO && s.jugadas < 12 ? "inicio" : "general";
        return linea(animo, seccion, d);
    }

    public DialogoInterno reaccionJugadaRival(Situacion s) {
        Frases.Datos d = datos(s);
        if (s.capturaRival >= 800) {
            return linea(Emocion.SORPRENDIDO, "reaccion_captura_grande", d);
        }
        if (s.capturaRival >= 250) {
            return linea(Emocion.FRUSTRADO, "reaccion_captura", d);
        }
        if (s.jaqueAMi) {
            return linea(Emocion.SORPRENDIDO, "reaccion_jaque", d);
        }
        return linea(Emocion.PENSATIVO, "reaccion_normal", d);
    }

    private String seccionSimilitud(InfoMovimiento sim, String yo) {
        if ("IA".equals(sim.origen)) {
            if (sim.white != null && sim.white.equalsIgnoreCase(NOMBRE) && frases.tiene("Pensativo", "similitud_ia_mia")) {
                return "similitud_ia_mia";
            }
            return "similitud_ia";
        }
        if ("PROPIA".equals(sim.origen)) {
            if (sim.white != null && sim.white.equalsIgnoreCase(yo)) {
                return "similitud_propia";
            }
            return "similitud_propia_otro";
        }
        return "similitud_partida";
    }

    private DialogoInterno memoriaEnPartida(Situacion s, Frases.Datos d) {
        MemoriaJugador.Resumen m = s.memoria;
        Emocion e = animoBase(s.evalMia);
        if (s.evalMia <= -150 && m.victoriasJugador > 0) {
            return linea(e, "memoria_derrota", d);
        }
        if (s.evalMia >= 150 && m.derrotasJugador > 0) {
            return linea(e, "memoria_victoria", d);
        }
        if (m.leccion != null && !m.leccion.isEmpty() && r.nextBoolean()) {
            String t = frases.elegirOpcional(Frases.GENERAL, "memoria_leccion", d.aMapa());
            if (t != null) {
                return new DialogoInterno(e, t);
            }
        }
        return null;
    }

    private DialogoInterno linea(Emocion e, String seccion, Frases.Datos d) {
        return new DialogoInterno(e, frases.elegir(archivo(e), seccion, d.aMapa()));
    }

    private static String archivo(Emocion e) {
        String n = e.name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }

    private Frases.Datos datos(Situacion s) {
        Frases.Datos d = new Frases.Datos();
        d.jugador = s.jugador;
        d.modo = s.modo;
        d.soyBlancas = s.soyBlancas;
        d.jugadas = s.jugadas;
        d.piezaMia = minus(s.piezaCapturadaRival);
        d.piezaRival = minus(s.piezaCapturadaMia);
        if (s.similitud != null) {
            d.blancasRef = s.similitud.white;
            d.negrasRef = s.similitud.black;
        }
        MemoriaJugador.Resumen m = s.memoria;
        if (m != null) {
            d.victoriasJugador = m.victoriasJugador;
            d.victoriasMias = m.derrotasJugador;
            d.tablas = m.tablas;
            d.partidas = m.total;
            d.leccion = m.leccion;
            if (m.ultima != null) {
                d.modoPas = ModosJuego.nombreDeVariante(m.ultima.variante);
                d.ultimaJugadas = m.ultima.jugadas;
                d.ultimaComo = m.ultima.terminacion.toLowerCase().contains("resign")
                        ? "te rendiste en la jugada " + m.ultima.jugadas
                        : "te gané en " + m.ultima.jugadas + " jugadas";
            }
        }
        return d;
    }

    private static String minus(String s) {
        return s == null ? "pieza" : s.toLowerCase();
    }
}
