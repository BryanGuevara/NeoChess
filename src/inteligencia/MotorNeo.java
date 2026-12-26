package inteligencia;

import clases.Movimiento;
import clases.TableroLogica;
import motor.Motor;
import motor.Mov;
import motor.Posicion;
import java.util.ArrayList;
import java.util.List;

public class MotorNeo {

    private final Motor motor = new Motor(32);
    private final Posicion auxiliar = new Posicion();
    private int nivel = 20;
    private long milisegundos = 1500;
    public int ultimoPuntos = 0;
    private final List<Long> historial = new ArrayList<>();
    private int medioReal = 0;

    public void configurar(int nivel, long milisegundos) {
        this.nivel = nivel;
        this.milisegundos = milisegundos;
        motor.setNivel(nivel);
    }

    public void nuevaPartida() {
        motor.nuevaPartida();
        synchronized (historial) {
            historial.clear();
            medioReal = 0;
        }
    }

    public void registrar(int[][] t, boolean turnoBlancas, TableroLogica l, int medios) {
        long h;
        synchronized (auxiliar) {
            auxiliar.setFen(aFEN(t, turnoBlancas, l));
            h = auxiliar.hash;
        }
        synchronized (historial) {
            historial.add(h);
            medioReal = medios;
        }
    }

    private static char letra(int p) {
        char c = switch (Math.abs(p)) {
            case 1 -> 'p';
            case 2 -> 'r';
            case 3 -> 'n';
            case 4 -> 'b';
            case 5 -> 'q';
            case 100 -> 'k';
            default -> '?';
        };
        return p > 0 ? Character.toUpperCase(c) : c;
    }

    public String aFEN(int[][] t, boolean turnoBlancas, TableroLogica l) {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < 8; f++) {
            int vacias = 0;
            for (int c = 0; c < 8; c++) {
                if (t[f][c] == 0) {
                    vacias++;
                } else {
                    if (vacias > 0) {
                        sb.append(vacias);
                        vacias = 0;
                    }
                    sb.append(letra(t[f][c]));
                }
            }
            if (vacias > 0) {
                sb.append(vacias);
            }
            if (f < 7) {
                sb.append('/');
            }
        }
        sb.append(turnoBlancas ? " w " : " b ");
        StringBuilder e = new StringBuilder();
        if (l.permitirEnroque) {
            if (!l.reyBlancoMovido && t[7][4] == 100) {
                if (!l.torreBlancaDerMovida && t[7][7] == 2) e.append('K');
                if (!l.torreBlancaIzqMovida && t[7][0] == 2) e.append('Q');
            }
            if (!l.reyNegroMovido && t[0][4] == -100) {
                if (!l.torreNegraDerMovida && t[0][7] == -2) e.append('k');
                if (!l.torreNegraIzqMovida && t[0][0] == -2) e.append('q');
            }
        }
        sb.append(e.length() == 0 ? "-" : e.toString()).append(" - 0 1");
        return sb.toString();
    }

    public Movimiento mejorMovimiento(int[][] tablero, boolean turnoBlancas, TableroLogica logica) {
        motor.pos.setFen(aFEN(tablero, turnoBlancas, logica));
        long[] previasHash = null;
        int previas = 0;
        int medios = 0;
        synchronized (historial) {
            int total = historial.size();
            if (total > 0 && historial.get(total - 1) == motor.pos.hash) {
                previas = Math.min(medioReal, total - 1);
                medios = medioReal;
                previasHash = new long[previas];
                for (int i = 0; i < previas; i++) {
                    previasHash[i] = historial.get(total - 1 - previas + i);
                }
            }
        }
        if (previasHash != null) {
            motor.pos.cargarHistorial(previasHash, previas, medios);
        }
        Motor.Resultado r = motor.buscar(Motor.Limites.tiempoFijo(milisegundos));
        if (r.mejor == Mov.NINGUNO) {
            return null;
        }
        int puntos = Math.max(-Motor.MATE, Math.min(Motor.MATE, r.puntos));
        ultimoPuntos = turnoBlancas ? puntos : -puntos;
        int d = Mov.desde(r.mejor), h = Mov.hasta(r.mejor);
        int promo = switch (Mov.promo(r.mejor)) {
            case 1 -> 3;
            case 2 -> 4;
            case 3 -> 2;
            case 4 -> 5;
            default -> 0;
        };
        return new Movimiento(7 - (d >> 3), d & 7, 7 - (h >> 3), h & 7, promo);
    }
}
