package inteligencia;

import clases.Movimiento;
import clases.TableroLogica;
import ventana.Tablero;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class IA {

    private static final int MATE = 100000;
    private static final int TABLAS = MATE + 1000;

    private final TableroLogica logica;
    private volatile int profundidad;
    private final Tablero ui;
    private final Random azar = new Random();

    public int ultimoValor = 0;
    public int ultimaProfundidad = 0;
    public long tiempoMs = 2500;

    private long limite;
    private boolean abortar;
    private boolean ladoRaiz;
    private volatile int mediosReal = 0;
    private final long[] ruta = new long[256];
    private final Map<Long, Integer> historial = new java.util.concurrent.ConcurrentHashMap<>();

    public IA(TableroLogica logica, int profundidad, Tablero ui) {
        this.logica = logica;
        this.profundidad = profundidad;
        this.ui = ui;
    }

    public void setProfundidad(int profundidad) {
        this.profundidad = Math.max(1, profundidad);
    }

    public void reiniciarHistorial() {
        historial.clear();
        mediosReal = 0;
    }

    public void registrarPosicion(int[][] t, boolean turnoBlancas, int medios) {
        historial.merge(clave(t, turnoBlancas), 1, Integer::sum);
        mediosReal = medios;
    }

    private long clave(int[][] t, boolean turnoBlancas) {
        long h = turnoBlancas ? 0x9E3779B97F4A7C15L : 0x7F4A7C159E3779B9L;
        for (int[] fila : t) {
            for (int p : fila) {
                h = (h ^ (p + 131)) * 0x100000001B3L;
                h ^= h >>> 29;
            }
        }
        if (logica.permitirEnroque) {
            int f = (logica.reyBlancoMovido ? 1 : 0) | (logica.reyNegroMovido ? 2 : 0)
                    | (logica.torreBlancaIzqMovida ? 4 : 0) | (logica.torreBlancaDerMovida ? 8 : 0)
                    | (logica.torreNegraIzqMovida ? 16 : 0) | (logica.torreNegraDerMovida ? 32 : 0);
            h = (h ^ f) * 0x100000001B3L;
        }
        return h;
    }

    private int bonoMeta(int[][] t) {
        if (!logica.hayMeta()) {
            return 0;
        }
        int n = Math.max(t.length, t[0].length);
        int dBlanco = Integer.MAX_VALUE;
        int dNegro = Integer.MAX_VALUE;
        for (int i = 0; i < t.length; i++) {
            for (int j = 0; j < t[i].length; j++) {
                int p = t[i][j];
                if (p > 0 && TableroLogica.esReal(p) && logica.metaBlanca != null) {
                    dBlanco = Math.min(dBlanco, distanciaMeta(logica.metaBlanca, i, j));
                } else if (p < 0 && TableroLogica.esReal(p) && logica.metaNegra != null) {
                    dNegro = Math.min(dNegro, distanciaMeta(logica.metaNegra, i, j));
                }
            }
        }
        int sb = dBlanco == Integer.MAX_VALUE ? 0 : (n - dBlanco) * 30;
        int sn = dNegro == Integer.MAX_VALUE ? 0 : (n - dNegro) * 30;
        return sb - sn;
    }

    private static int distanciaMeta(int[][] metas, int fila, int col) {
        int d = Integer.MAX_VALUE;
        for (int[] c : metas) {
            d = Math.min(d, Math.max(Math.abs(fila - c[0]), Math.abs(col - c[1])));
        }
        return d;
    }

    private int siguienteMedios(int[][] t, Movimiento m, int medios) {
        int tp = TableroLogica.tipo(t[m.fromFila][m.fromCol]);
        boolean irreversible = tp == 1 || tp == 98 || tp == 11 || (tp >= 201 && tp <= 300) || t[m.toFila][m.toCol] != 0
                || (tp == TableroLogica.ID_DRAGON && !logica.capturasDragon(t, m).isEmpty());
        return irreversible ? 0 : medios + 1;
    }

    private boolean esTablas(int[][] t, boolean jugador, int ply) {
        long k = clave(t, jugador);
        ruta[ply] = k;
        for (int q = ply - 2; q >= 0; q -= 2) {
            if (ruta[q] == k) {
                return true;
            }
        }
        if (historial.containsKey(k)) {
            return true;
        }
        return logica.materialInsuficiente(t);
    }

    public Movimiento mejorMovimiento(int[][] tablero, boolean jugador) {

        List<Movimiento> movimientos = logica.generarMovimientosConCoronaciones(tablero, jugador);
        if (movimientos.isEmpty()) {
            return null;
        }
        ordenar(tablero, movimientos);

        limite = System.nanoTime() + tiempoMs * 1_000_000L;
        abortar = false;
        ladoRaiz = jugador;
        ruta[0] = clave(tablero, jugador);

        Movimiento mejor = movimientos.get(0);
        int mejorPuntos = 0;
        int[][] t = logica.copiarTablero(tablero);
        TableroLogica.Estado estadoInicial = logica.guardarEstado();

        for (int d = 1; d <= profundidad; d++) {
            Movimiento mejorIter = null;
            int mejorIterPuntos = -MATE * 2;
            int alfa = -MATE * 2;
            for (Movimiento m : movimientos) {
                int medios = siguienteMedios(t, m, mediosReal);
                TableroLogica.UndoMovimiento u = logica.hacerMovimientoConUndo(t, m);
                int p;
                if (logica.reyLlegoACasillaGanadora(t, m, jugador)) {
                    p = MATE - 1;
                } else if (logica.reyLlegoACasillaTablas(t, m, jugador)) {
                    p = -TABLAS;
                } else {
                    p = -negamax(t, d - 1, -MATE * 2, -alfa, !jugador, 1, medios);
                }
                logica.deshacerMovimiento(t, u);
                if (abortar) {
                    break;
                }
                int pr = p * 4 + azar.nextInt(3);
                if (mejorIter == null || pr > mejorIterPuntos) {
                    mejorIterPuntos = pr;
                    mejorIter = m;
                    alfa = Math.max(alfa, p);
                }
            }
            if (abortar) {
                break;
            }
            mejor = mejorIter;
            mejorPuntos = mejorIterPuntos / 4;
            ultimaProfundidad = d;
            movimientos.remove(mejor);
            movimientos.add(0, mejor);
            if (Math.abs(mejorPuntos) >= MATE - 100 && Math.abs(mejorPuntos) <= MATE) {
                break;
            }
        }
        logica.restaurarEstado(estadoInicial);

        int blancas = jugador ? mejorPuntos : -mejorPuntos;
        ultimoValor = Math.max(-5000, Math.min(5000, blancas));
        return mejor;
    }

    private int negamax(int[][] t, int depth, int alfa, int beta, boolean jugador, int ply, int medios) {

        if ((ply & 3) == 0 && System.nanoTime() > limite) {
            abortar = true;
            return 0;
        }
        if (logica.sinRey(t, jugador) && logica.perdioSinRey(t, jugador)) {
            return -MATE + ply;
        }
        if (logica.sinRey(t, !jugador) && logica.perdioSinRey(t, !jugador)) {
            return MATE - ply;
        }
        if (esTablas(t, jugador, ply)) {
            return jugador == ladoRaiz ? -TABLAS : TABLAS;
        }
        if (depth == 0) {
            if (medios >= 100) {
                return jugador == ladoRaiz ? -TABLAS : TABLAS;
            }
            int v = evaluar(t) + bonoMeta(t);
            return jugador ? v : -v;
        }

        List<Movimiento> movs = logica.generarMovimientosConCoronaciones(t, jugador);
        if (movs.isEmpty()) {

            if (logica.modoDamas || logica.ahogadoJaque || logica.sinRey(t, jugador) || logica.enJaque(t, jugador)) {
                return -MATE + ply;
            }
            return jugador == ladoRaiz ? -TABLAS : TABLAS;
        }
        if (medios >= 100) {
            return jugador == ladoRaiz ? -TABLAS : TABLAS;
        }
        ordenar(t, movs);

        int mejor = -MATE * 2;
        for (Movimiento m : movs) {
            int siguiente = siguienteMedios(t, m, medios);
            TableroLogica.UndoMovimiento u = logica.hacerMovimientoConUndo(t, m);
            int p;
            if (logica.reyLlegoACasillaGanadora(t, m, jugador)) {
                p = MATE - ply - 1;
            } else if (logica.reyLlegoACasillaTablas(t, m, jugador)) {
                p = jugador == ladoRaiz ? -TABLAS : TABLAS;
            } else {
                p = -negamax(t, depth - 1, -beta, -alfa, !jugador, ply + 1, siguiente);
            }
            logica.deshacerMovimiento(t, u);
            if (abortar) {
                return 0;
            }
            if (p > mejor) {
                mejor = p;
            }
            if (mejor > alfa) {
                alfa = mejor;
            }
            if (alfa >= beta) {
                break;
            }
        }
        return mejor;
    }

    private void ordenar(int[][] t, List<Movimiento> movs) {
        List<int[]> puntuados = new ArrayList<>();
        for (int i = 0; i < movs.size(); i++) {
            Movimiento m = movs.get(i);
            int destino = t[m.toFila][m.toCol];
            int origen = t[m.fromFila][m.fromCol];
            int s = 0;
            if (destino != 0) {
                s = 10 * TableroLogica.valorPieza(destino) - TableroLogica.valorPieza(origen) / 10 + 10000;
            }
            if (m.promocion != 0) {
                s += 10000 + TableroLogica.valorPieza(m.promocion);
            }
            puntuados.add(new int[]{i, s});
        }
        puntuados.sort((a, b) -> Integer.compare(b[1], a[1]));
        List<Movimiento> copia = new ArrayList<>(movs);
        movs.clear();
        for (int[] p : puntuados) {
            movs.add(copia.get(p[0]));
        }
    }

    public static int evaluar(int[][] t) {
        int n = t.length;
        int cols = t[0].length;
        int mayor = Math.max(n, cols);
        double centroF = (n - 1) / 2.0;
        double centroC = (cols - 1) / 2.0;
        int realesBlancos = TableroLogica.contarReales(t, 1);
        int realesNegros = TableroLogica.contarReales(t, -1);
        int score = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                int p = t[i][j];
                if (p == 0) {
                    continue;
                }
                int tipo = TableroLogica.tipo(p);
                if (TableroLogica.esBloqueador(p)) {
                    continue;
                }
                int signo = p > 0 ? 1 : -1;
                int v = TableroLogica.valorPieza(p);
                if (TableroLogica.esReal(p)) {
                    v = (p > 0 ? realesBlancos : realesNegros) > 1 ? 600 : 0;
                }
                int pos = 0;
                if (tipo == 1 || tipo == 98 || tipo == 11 || tipo == 101 || tipo == TableroLogica.ID_SOLDADO || TableroLogica.esPeonEspecial(p)) {
                    int avance = signo > 0 ? (n - 1 - i) : i;
                    pos = avance * (tipo == 11 ? 3 : 6);
                } else if (!TableroLogica.esReal(p)) {
                    double dist = Math.abs(i - centroF) + Math.abs(j - centroC);
                    pos = (int) ((mayor - dist) * 2);
                }
                score += signo * (v + pos);
            }
        }
        return score;
    }

    public static int material(int[][] t) {
        int s = 0;
        for (int[] fila : t) {
            for (int p : fila) {
                if (p != 0 && !TableroLogica.esReal(p) && !TableroLogica.esBloqueador(p)) {
                    s += (p > 0 ? 1 : -1) * TableroLogica.valorPieza(p);
                }
            }
        }
        return s;
    }
}
