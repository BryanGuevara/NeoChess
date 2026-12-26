package motor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;

public final class UCI {

    public static final String NOMBRE = "NeoChess Engine 1.0";

    private final Motor motor;
    private final PrintStream out = System.out;
    private Thread hilo;
    private boolean usarLibro = false;
    private long overhead = 30;
    private boolean limitarFuerza = false;
    private int elo = 1500;
    private int nivelManual = 20;

    public UCI() {
        motor = new Motor(64);
        motor.setEscucha((prof, puntos, nodos, ms, pv, pvLong) -> {
            StringBuilder sb = new StringBuilder("info depth ").append(prof).append(" score ");
            if (Math.abs(puntos) >= Motor.MATE_MIN) {
                int mate = (Motor.MATE - Math.abs(puntos) + 1) / 2;
                sb.append("mate ").append(puntos > 0 ? mate : -mate);
            } else {
                sb.append("cp ").append(puntos);
            }
            sb.append(" nodes ").append(nodos).append(" nps ").append(ms > 0 ? nodos * 1000 / ms : nodos)
                    .append(" time ").append(ms).append(" pv");
            for (int i = 0; i < pvLong; i++) {
                if (pv[i] != 0) {
                    sb.append(' ').append(Mov.aUCI(pv[i]));
                }
            }
            out.println(sb);
        });
    }

    public static void main(String[] args) throws IOException {
        new UCI().bucle();
    }

    static int eloANivel(int elo) {
        int[] tabla = {800, 900, 1000, 1100, 1200, 1300, 1400, 1500, 1600, 1700, 1800, 1900, 2000, 2100, 2200, 2300, 2400, 2500, 2600, 2700, 2800};
        for (int i = 0; i < tabla.length; i++) {
            if (elo <= tabla[i]) {
                return i;
            }
        }
        return 20;
    }

    private void aplicarFuerza() {
        motor.setNivel(limitarFuerza ? eloANivel(elo) : nivelManual);
    }

    public void bucle() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String linea;
        while ((linea = in.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty()) {
                continue;
            }
            String[] t = linea.split("\\s+");
            switch (t[0]) {
                case "uci" -> {
                    out.println("id name " + NOMBRE);
                    out.println("id author NeoChess");
                    out.println("option name Hash type spin default 64 min 1 max 2048");
                    out.println("option name OwnBook type check default false");
                    out.println("option name Skill Level type spin default 20 min 0 max 20");
                    out.println("option name UCI_LimitStrength type check default false");
                    out.println("option name UCI_Elo type spin default 1500 min 800 max 2800");
                    out.println("option name Move Overhead type spin default 30 min 0 max 5000");
                    out.println("option name Clear Hash type button");
                    out.println("uciok");
                }
                case "isready" -> out.println("readyok");
                case "ucinewgame" -> {
                    esperar();
                    motor.nuevaPartida();
                }
                case "setoption" -> opcion(t);
                case "position" -> posicion(t);
                case "go" -> ir(t);
                case "stop" -> {
                    motor.detener();
                    esperar();
                }
                case "perft" -> Perft.divide(motor.pos, Integer.parseInt(t[1]));
                case "d" -> out.println(motor.pos);
                case "eval" -> out.println("eval (lado que mueve): " + motor.evaluarEstatico());
                case "quit" -> {
                    motor.detener();
                    return;
                }
                default -> {
                }
            }
        }
    }

    private void esperar() {
        if (hilo != null) {
            try {
                hilo.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void opcion(String[] t) {

        StringBuilder nombre = new StringBuilder();
        StringBuilder valor = new StringBuilder();
        boolean enValor = false;
        for (int i = 1; i < t.length; i++) {
            if (t[i].equals("name")) {
                continue;
            }
            if (t[i].equals("value")) {
                enValor = true;
                continue;
            }
            (enValor ? valor : nombre).append(valor.length() + nombre.length() > 0 && (enValor ? valor.length() > 0 : nombre.length() > 0) ? " " : "").append(t[i]);
        }
        String n = nombre.toString().toLowerCase();
        String v = valor.toString().trim();
        try {
            switch (n) {
                case "hash" -> {
                    esperar();
                    motor.setHash(Integer.parseInt(v));
                }
                case "ownbook" -> usarLibro = v.equalsIgnoreCase("true");
                case "skill level" -> {
                    nivelManual = Integer.parseInt(v);
                    aplicarFuerza();
                }
                case "uci_limitstrength" -> {
                    limitarFuerza = v.equalsIgnoreCase("true");
                    aplicarFuerza();
                }
                case "uci_elo" -> {
                    elo = Integer.parseInt(v);
                    aplicarFuerza();
                }
                case "move overhead" -> overhead = Long.parseLong(v);
                case "clear hash" -> motor.nuevaPartida();
                default -> {
                }
            }
        } catch (NumberFormatException e) {

        }
    }

    static int parsearMovimiento(Posicion p, String s) {
        int[] legales = new int[256];
        int n = p.legales(legales);
        for (int i = 0; i < n; i++) {
            if (Mov.aUCI(legales[i]).equals(s)) {
                return legales[i];
            }
        }
        return Mov.NINGUNO;
    }

    private void posicion(String[] t) {
        esperar();
        int i = 1;
        Posicion p = motor.pos;
        if (t[i].equals("startpos")) {
            p.setFen(Posicion.FEN_INICIAL);
            i++;
        } else if (t[i].equals("fen")) {
            StringBuilder fen = new StringBuilder();
            i++;
            while (i < t.length && !t[i].equals("moves")) {
                fen.append(t[i++]).append(' ');
            }
            p.setFen(fen.toString().trim());
        }
        if (i < t.length && t[i].equals("moves")) {
            for (i++; i < t.length; i++) {
                int m = parsearMovimiento(p, t[i]);
                if (m == Mov.NINGUNO) {
                    break;
                }
                p.hacer(m);
            }
        }
    }

    private void ir(String[] t) {
        esperar();
        Motor.Limites lim = new Motor.Limites();
        long wtime = -1, btime = -1, winc = 0, binc = 0, movetime = -1;
        int mtg = 0;
        for (int i = 1; i < t.length; i++) {
            try {
                switch (t[i]) {
                    case "wtime" -> wtime = Long.parseLong(t[++i]);
                    case "btime" -> btime = Long.parseLong(t[++i]);
                    case "winc" -> winc = Long.parseLong(t[++i]);
                    case "binc" -> binc = Long.parseLong(t[++i]);
                    case "movestogo" -> mtg = Integer.parseInt(t[++i]);
                    case "movetime" -> movetime = Long.parseLong(t[++i]);
                    case "depth" -> lim.profMax = Integer.parseInt(t[++i]);
                    case "nodes" -> lim.nodosMax = Long.parseLong(t[++i]);
                    case "infinite" -> lim.infinito = true;
                    default -> {
                    }
                }
            } catch (RuntimeException e) {

            }
        }
        if (movetime > 0) {
            lim.tiempoSuave = lim.tiempoDuro = Math.max(1, movetime - overhead);
        } else if (!lim.infinito && (wtime >= 0 || btime >= 0)) {
            boolean blancas = motor.pos.turno == 0;
            long mio = blancas ? wtime : btime;
            long inc = blancas ? winc : binc;
            if (mio >= 0) {
                Motor.Limites r = Motor.Limites.reloj(Math.max(1, mio - overhead), inc, mtg);
                lim.tiempoSuave = r.tiempoSuave;
                lim.tiempoDuro = r.tiempoDuro;
            }
        }
        final Motor.Limites limites = lim;
        hilo = new Thread(() -> {
            int libro = (usarLibro && !limites.infinito) ? Libro.elegir(motor.pos) : Mov.NINGUNO;
            if (libro != Mov.NINGUNO) {
                out.println("bestmove " + Mov.aUCI(libro));
                return;
            }
            Motor.Resultado r = motor.buscar(limites);
            String s = "bestmove " + Mov.aUCI(r.mejor);
            if (r.ponder != Mov.NINGUNO) {
                s += " ponder " + Mov.aUCI(r.ponder);
            }
            out.println(s);
        }, "busqueda");
        hilo.start();
    }
}
