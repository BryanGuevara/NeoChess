package inteligencia;

import clases.Movimiento;
import clases.TableroLogica;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Cazador {

    private static final int PROFUNDIDAD = 3;
    private static final long LIMITE_MS = 1500;
    private static final int PESO_DISTANCIA = 20;
    private static final int PENALIZA_RETROCESO = 40;

    private final TableroLogica logica = new TableroLogica();
    private final Random azar = new Random();

    private boolean blancas;
    private long limite;

    private int ultDeFila = -1, ultDeCol = -1, ultAFila = -1, ultACol = -1;

    public synchronized Movimiento elegir(int[][] tab, boolean blancas) {
        this.blancas = blancas;
        int[][] base = copiar(tab);

        List<Movimiento> movs = logica.generarMovimientosValidos(base, blancas);
        if (movs.isEmpty()) {
            return null;
        }

        Movimiento elegido = hayPresas(base) ? cazar(base, movs) : vagar(movs);
        if (elegido != null) {
            ultDeFila = elegido.fromFila;
            ultDeCol = elegido.fromCol;
            ultAFila = elegido.toFila;
            ultACol = elegido.toCol;
        }
        return elegido;
    }

    public synchronized void reiniciar() {
        ultDeFila = ultDeCol = ultAFila = ultACol = -1;
    }

    private Movimiento vagar(List<Movimiento> movs) {
        List<Movimiento> libres = new ArrayList<>();
        for (Movimiento m : movs) {
            if (!esRetroceso(m)) {
                libres.add(m);
            }
        }
        List<Movimiento> fuente = libres.isEmpty() ? movs : libres;
        return fuente.get(azar.nextInt(fuente.size()));
    }

    private Movimiento cazar(int[][] base, List<Movimiento> movs) {
        limite = System.nanoTime() + LIMITE_MS * 1_000_000L;
        int mat0 = material(base);

        List<Movimiento> mejores = new ArrayList<>();
        int mejorPuntos = Integer.MIN_VALUE;

        for (Movimiento m : movs) {
            int[][] sig = aplicar(base, m);
            int puntos = (material(sig) - mat0) * 100 + buscar(sig, PROFUNDIDAD - 1) * 9 / 10;
            if (esRetroceso(m)) {
                puntos -= PENALIZA_RETROCESO;
            }
            if (puntos > mejorPuntos) {
                mejorPuntos = puntos;
                mejores.clear();
            }
            if (puntos == mejorPuntos) {
                mejores.add(m);
            }
        }
        return mejores.get(azar.nextInt(mejores.size()));
    }

    private int buscar(int[][] t, int profundidad) {
        if (profundidad <= 0 || System.nanoTime() > limite) {
            return heuristica(t);
        }
        List<Movimiento> movs = logica.generarMovimientos(t, blancas);
        if (movs.isEmpty()) {
            return heuristica(t);
        }
        int mat0 = material(t);
        int mejor = Integer.MIN_VALUE;
        for (Movimiento m : movs) {
            int[][] sig = aplicar(t, m);
            int p = (material(sig) - mat0) * 100 + buscar(sig, profundidad - 1) * 9 / 10;
            if (p > mejor) {
                mejor = p;
            }
        }
        return mejor;
    }

    private boolean esRetroceso(Movimiento m) {
        return m.fromFila == ultAFila && m.fromCol == ultACol
                && m.toFila == ultDeFila && m.toCol == ultDeCol;
    }

    private boolean esPresa(int p) {
        return p != 0 && !TableroLogica.esBloqueador(p) && (p > 0) != blancas;
    }

    private boolean hayPresas(int[][] t) {
        for (int[] fila : t) {
            for (int p : fila) {
                if (esPresa(p)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int valor(int p) {
        int t = TableroLogica.tipo(p);
        if (t == 99) {
            return 1200;
        }
        return TableroLogica.valorPieza(p);
    }

    private int material(int[][] t) {
        int s = 0;
        for (int[] fila : t) {
            for (int p : fila) {
                int tp = TableroLogica.tipo(p);
                if (p == 0 || TableroLogica.esBloqueador(p) || TableroLogica.esRealTipo(tp)) {
                    continue;
                }
                s += ((p > 0) == blancas ? 1 : -1) * valor(p);
            }
        }
        return s;
    }

    private int heuristica(int[][] t) {
        int total = 0;
        int n = t.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < t[i].length; j++) {
                int p = t[i][j];
                if (p == 0 || TableroLogica.esBloqueador(p) || (p > 0) != blancas) {
                    continue;
                }
                int mejor = Integer.MAX_VALUE;
                for (int x = 0; x < n; x++) {
                    for (int y = 0; y < t[x].length; y++) {
                        if (esPresa(t[x][y])) {
                            mejor = Math.min(mejor, Math.max(Math.abs(x - i), Math.abs(y - j)));
                        }
                    }
                }
                if (mejor != Integer.MAX_VALUE) {
                    total += mejor;
                }
            }
        }
        return -PESO_DISTANCIA * total;
    }

    private int[][] aplicar(int[][] t, Movimiento m) {
        int[][] copia = copiar(t);
        TableroLogica.Estado e = logica.guardarEstado();
        logica.hacerMovimiento(copia, m);
        logica.restaurarEstado(e);
        return copia;
    }

    private static int[][] copiar(int[][] t) {
        int[][] c = new int[t.length][];
        for (int i = 0; i < t.length; i++) {
            c[i] = t[i].clone();
        }
        return c;
    }
}
