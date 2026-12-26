package minimax;

import clases.Movimiento;
import clases.TableroLogica;
import inteligencia.IA;
import inteligencia.MotorNeo;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Revision {

    public static class Jugada {

        public int numero;
        public String notacion;
        public int[][] antes;
        public TableroLogica.Estado estadoAntes;
        public int evalDespues;
        public int materialAntes;
        public int materialDespues;
    }

    public static class Resultado {

        public String texto = "";
        public String leccion = "";
        public int errores;
    }

    private static class Fallo {

        Jugada j;
        int perdida;
        int indice;
        String mejor = "";
    }

    private static String casilla(int fila, int col, int size) {
        return "" + (char) ('a' + col) + (size - fila);
    }

    private static String describir(Movimiento m, int[][] tab) {
        int size = tab.length;
        return TableroLogica.nombrePieza(tab[m.fromFila][m.fromCol]) + " "
                + casilla(m.fromFila, m.fromCol, size) + " → " + casilla(m.toFila, m.toCol, size);
    }

    private static String peones(int cp) {
        return String.format(Locale.US, "%.1f", Math.abs(cp) / 100.0);
    }

    public static Resultado analizar(String nombre, int modo, boolean permitirEnroque, List<Jugada> jugadas,
            String resultadoTexto, String terminacion, String archivoPGN) {

        Resultado res = new Resultado();
        StringBuilder sb = new StringBuilder();
        int imprecisiones = 0, errores = 0, graves = 0;

        List<Fallo> fallos = new ArrayList<>();
        Jugada mejorJugada = null;
        int mejorGanancia = 0;
        int previa = 0;
        for (int i = 0; i < jugadas.size(); i++) {
            Jugada j = jugadas.get(i);
            int evalAct = Math.max(-1500, Math.min(1500, j.evalDespues));
            int perdida = previa - evalAct;
            if (perdida >= 300) {
                graves++;
            } else if (perdida >= 150) {
                errores++;
            } else if (perdida >= 80) {
                imprecisiones++;
            }
            if (perdida >= 80) {
                Fallo f = new Fallo();
                f.j = j;
                f.perdida = perdida;
                f.indice = i;
                fallos.add(f);
            }
            int ganancia = -perdida;
            if (ganancia > mejorGanancia && ganancia >= 120) {
                mejorGanancia = ganancia;
                mejorJugada = j;
            }
            previa = evalAct;
        }
        res.errores = errores + graves;

        fallos.sort((a, b) -> Integer.compare(b.perdida, a.perdida));
        List<Fallo> top = new ArrayList<>(fallos.subList(0, Math.min(3, fallos.size())));

        for (Fallo f : top) {
            try {
                TableroLogica l = new TableroLogica();
                l.permitirEnroque = permitirEnroque;
                l.modoDamas = (modo == 12);
                l.modoCementerio = (modo == 14);
                if (modo == 14) {
                    l.tableroInicial = new clases.ModosJuego().gameMode(14).tablero;
                }
                if (f.j.estadoAntes != null) {
                    l.restaurarEstado(f.j.estadoAntes);
                }
                int[][] tab = l.copiarTablero(f.j.antes);
                Movimiento mejor;
                if (modo == 1) {
                    MotorNeo motor = new MotorNeo();
                    motor.configurar(20, 1000);
                    mejor = motor.mejorMovimiento(tab, true, l);
                } else {
                    IA ia = new IA(l, 5, null);
                    ia.tiempoMs = 1500;
                    mejor = ia.mejorMovimiento(tab, true);
                }
                if (mejor != null) {
                    f.mejor = describir(mejor, f.j.antes);
                }
            } catch (Exception e) {
                f.mejor = "";
            }
        }
        top.sort((a, b) -> Integer.compare(a.j.numero, b.j.numero));

        sb.append("ANÁLISIS DE LA PARTIDA — ").append(nombre).append(" vs MiniMax\n");
        sb.append("Resultado: ").append(resultadoTexto);
        if (terminacion != null && !terminacion.isEmpty()) {
            sb.append(" (").append(terminacion).append(")");
        }
        sb.append("\nJugadas tuyas: ").append(jugadas.size())
                .append("  |  Imprecisiones: ").append(imprecisiones)
                .append("  |  Errores: ").append(errores)
                .append("  |  Errores graves: ").append(graves).append("\n\n");

        if (top.isEmpty()) {
            sb.append("MOMENTOS CLAVE\nNo encontré errores importantes en tus jugadas. ¡Buen juego!\n\n");
        } else {
            sb.append("MOMENTOS CLAVE (tus peores jugadas)\n");
            int n = 1;
            for (Fallo f : top) {
                String grave = f.perdida >= 300 ? "Error grave" : f.perdida >= 150 ? "Error" : "Imprecisión";
                boolean decisivo = f.j.evalDespues <= -1000;
                sb.append(n++).append(") Jugada ").append(f.j.numero).append(": ").append(f.j.notacion)
                        .append("  — ").append(grave);
                if (decisivo) {
                    sb.append(" (MiniMax pasó a tener una ventaja decisiva)\n");
                } else {
                    sb.append(" (perdiste ≈ ").append(peones(f.perdida)).append(" peones de ventaja)\n");
                }
                int dm = f.j.materialAntes - f.j.materialDespues;
                if (dm >= 250) {
                    sb.append("   Tras la respuesta de MiniMax perdiste ≈ ").append(peones(dm)).append(" peones de material.\n");
                }
                if (!f.mejor.isEmpty()) {
                    sb.append("   MiniMax habría jugado: ").append(f.mejor).append("\n");
                }
            }
            sb.append("\n");
        }

        if (mejorJugada != null) {
            sb.append("TU MEJOR JUGADA\nJugada ").append(mejorJugada.numero).append(": ").append(mejorJugada.notacion)
                    .append(" (mejoró tu posición ≈ ").append(peones(mejorGanancia)).append(" peones).\n\n");
        }

        String leccion;
        if (!top.isEmpty()) {
            Fallo peor = fallos.get(0);
            int dm = peor.j.materialAntes - peor.j.materialDespues;
            if (dm >= 250) {
                leccion = "En la jugada " + peor.j.numero + " dejaste material sin protección; antes de mover, revisa qué pieza tuya queda atacada.";
            } else if (peor.j.numero <= 8) {
                leccion = "Tu error más fuerte fue en la apertura (jugada " + peor.j.numero + "): desarrolla tus piezas, enroca pronto y no debilites a tu rey.";
            } else {
                leccion = "En la jugada " + peor.j.numero + " perdiste ventaja táctica: antes de mover, busca jaques y capturas de MiniMax.";
            }
        } else if (resultadoTexto.toLowerCase().contains("perd")) {
            leccion = "No hubo un error claro: MiniMax te ganó por acumulación de pequeñas ventajas; busca más actividad con tus piezas.";
        } else {
            leccion = "Buena partida: sigue buscando jugadas activas y cuida tu rey.";
        }
        res.leccion = leccion;
        sb.append("QUÉ MEJORAR\n- ").append(leccion).append("\n");
        if (modo != 1) {
            sb.append("\n(En variantes la evaluación se basa en material y movilidad; es una guía aproximada.)\n");
        }

        res.texto = sb.toString();

        try {
            File dir = MemoriaJugador.carpetaRevisiones();
            File f = new File(dir, archivoPGN != null ? archivoPGN : (nombre + ".txt"));
            try (FileWriter w = new FileWriter(f)) {
                w.write(res.texto);
                w.write("\nLECCION: " + leccion + "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return res;
    }
}
