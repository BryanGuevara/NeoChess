package ventana;

import clases.Configuracion;
import inteligencia.Analisis;
import java.io.File;
import java.util.List;
import minimax.Dialogo;
import minimax.MemoriaJugador;

final class PersonalidadIA {

    final boolean esJazmin;
    final String nombre;

    private final minimax.Dialogo dialogoM = new minimax.Dialogo();
    private final jazmin.Dialogo dialogoJ = new jazmin.Dialogo();

    PersonalidadIA() {
        esJazmin = Configuracion.IA_JAZMIN.equals(Configuracion.ia());
        nombre = esJazmin ? Configuracion.IA_JAZMIN : Configuracion.IA_MINIMAX;
    }

    String getCarita(Dialogo.Emocion e) {
        return esJazmin ? dialogoJ.getCarita(jazmin.Dialogo.Emocion.valueOf(e.name())) : dialogoM.getCarita(e);
    }

    private jazmin.Dialogo.Situacion aJazmin(Dialogo.Situacion s) {
        jazmin.Dialogo.Situacion j = new jazmin.Dialogo.Situacion();
        j.evalMia = s.evalMia;
        j.evalAnterior = s.evalAnterior;
        j.jaqueAlRival = s.jaqueAlRival;
        j.jaqueAMi = s.jaqueAMi;
        j.mateAlRival = s.mateAlRival;
        j.mateAMi = s.mateAMi;
        j.tablas = s.tablas;
        j.capturaMia = s.capturaMia;
        j.piezaCapturadaMia = s.piezaCapturadaMia;
        j.capturaRival = s.capturaRival;
        j.piezaCapturadaRival = s.piezaCapturadaRival;
        j.jugadas = s.jugadas;
        j.jugador = s.jugador;
        j.memoria = aJazmin(s.memoria);
        j.similitud = s.similitud;
        j.modo = s.modo;
        j.soyBlancas = s.soyBlancas;
        return j;
    }

    Dialogo.DialogoInterno generar(Dialogo.Situacion s) {
        return esJazmin ? aComun(dialogoJ.generar(aJazmin(s))) : dialogoM.generar(s);
    }

    Dialogo.DialogoInterno decir(Dialogo.Emocion e, String seccion, Dialogo.Situacion s) {
        return esJazmin
                ? aComun(dialogoJ.decir(jazmin.Dialogo.Emocion.valueOf(e.name()), seccion, aJazmin(s)))
                : dialogoM.decir(e, seccion, s);
    }

    Dialogo.DialogoInterno saludo(Dialogo.Situacion s) {
        return esJazmin ? aComun(dialogoJ.saludo(aJazmin(s))) : dialogoM.saludo(s);
    }

    Dialogo.DialogoInterno reaccionJugadaRival(Dialogo.Situacion s) {
        return esJazmin ? aComun(dialogoJ.reaccionJugadaRival(aJazmin(s))) : dialogoM.reaccionJugadaRival(s);
    }

    MemoriaJugador.Resumen cargarMemoria(String jugador) {
        return esJazmin ? aComun(jazmin.MemoriaJugador.cargarHumano(jugador)) : MemoriaJugador.cargar(jugador);
    }

    Analisis crearAnalisis() {
        return esJazmin ? jazmin.MemoriaJugador.crearAnalisis() : MemoriaJugador.crearAnalisis();
    }

    File carpetaPartidas() {
        return esJazmin ? jazmin.MemoriaJugador.carpetaPartidasJazmin() : MemoriaJugador.carpetaPartidas();
    }

    String analizar(String jugador, int modo, boolean enroque, List<minimax.Revision.Jugada> humano,
            List<jazmin.Revision.Jugada> propias, String resultado, String terminacion, String archivo) {
        if (esJazmin) {

            String suyo = resultado.equals("Ganaste") ? "Perdí" : resultado.equals("Perdiste") ? "Gané" : resultado;
            return jazmin.Revision.analizar(Configuracion.IA_JAZMIN, modo, enroque, propias, suyo, terminacion,
                    archivo, false, jugador, jazmin.MemoriaJugador.carpetaRevisionesJazmin()).texto;
        }
        return minimax.Revision.analizar(jugador, modo, enroque, humano, resultado, terminacion, archivo).texto;
    }

    private static Dialogo.DialogoInterno aComun(jazmin.Dialogo.DialogoInterno d) {
        return new Dialogo.DialogoInterno(Dialogo.Emocion.valueOf(d.emocion.name()), d.frase);
    }

    private static MemoriaJugador.Resumen aComun(jazmin.MemoriaJugador.Resumen j) {
        MemoriaJugador.Resumen r = new MemoriaJugador.Resumen();
        r.total = j.total;
        r.victoriasJugador = j.victoriasJugador;
        r.derrotasJugador = j.derrotasJugador;
        r.tablas = j.tablas;
        r.resultadoUltima = j.resultadoUltima;
        r.leccion = j.leccion;
        r.ultima = j.ultima == null ? null : aComun(j.ultima);
        return r;
    }

    private static MemoriaJugador.Registro aComun(jazmin.MemoriaJugador.Registro j) {
        MemoriaJugador.Registro r = new MemoriaJugador.Registro();
        r.white = j.white;
        r.black = j.black;
        r.resultado = j.resultado;
        r.variante = j.variante;
        r.fecha = j.fecha;
        r.terminacion = j.terminacion;
        r.jugadas = j.jugadas;
        r.archivo = j.archivo;
        return r;
    }

    private static jazmin.MemoriaJugador.Resumen aJazmin(MemoriaJugador.Resumen m) {
        if (m == null) {
            return null;
        }
        jazmin.MemoriaJugador.Resumen r = new jazmin.MemoriaJugador.Resumen();
        r.total = m.total;
        r.victoriasJugador = m.victoriasJugador;
        r.derrotasJugador = m.derrotasJugador;
        r.tablas = m.tablas;
        r.resultadoUltima = m.resultadoUltima;
        r.leccion = m.leccion;
        if (m.ultima != null) {
            jazmin.MemoriaJugador.Registro g = new jazmin.MemoriaJugador.Registro();
            g.white = m.ultima.white;
            g.black = m.ultima.black;
            g.resultado = m.ultima.resultado;
            g.variante = m.ultima.variante;
            g.fecha = m.ultima.fecha;
            g.terminacion = m.ultima.terminacion;
            g.jugadas = m.ultima.jugadas;
            g.archivo = m.ultima.archivo;
            r.ultima = g;
        }
        return r;
    }
}
