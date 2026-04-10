package clases;

import java.util.ArrayList;
import java.util.List;

public class TableroLogica {

    public int tamanioTablero = 8;
    public int[][] tablero;

    // =========================
    // ESTADO DE PARTIDA
    // =========================
    public boolean reyBlancoMovido = false;
    public boolean reyNegroMovido = false;
    public boolean torreBlancaIzqMovida = false;
    public boolean torreBlancaDerMovida = false;
    public boolean torreNegraIzqMovida = false;
    public boolean torreNegraDerMovida = false;

    // =========================
    // CLASE ESTADO (para minimax)
    // =========================
    public static class Estado {

        boolean reyBlancoMovido;
        boolean reyNegroMovido;
        boolean torreBlancaIzqMovida;
        boolean torreBlancaDerMovida;
        boolean torreNegraIzqMovida;
        boolean torreNegraDerMovida;
    }

    public Estado guardarEstado() {
        Estado e = new Estado();
        e.reyBlancoMovido = reyBlancoMovido;
        e.reyNegroMovido = reyNegroMovido;
        e.torreBlancaIzqMovida = torreBlancaIzqMovida;
        e.torreBlancaDerMovida = torreBlancaDerMovida;
        e.torreNegraIzqMovida = torreNegraIzqMovida;
        e.torreNegraDerMovida = torreNegraDerMovida;
        return e;
    }

    public void restaurarEstado(Estado e) {
        reyBlancoMovido = e.reyBlancoMovido;
        reyNegroMovido = e.reyNegroMovido;
        torreBlancaIzqMovida = e.torreBlancaIzqMovida;
        torreBlancaDerMovida = e.torreBlancaDerMovida;
        torreNegraIzqMovida = e.torreNegraIzqMovida;
        torreNegraDerMovida = e.torreNegraDerMovida;
    }

    // =========================
    // UTILIDADES
    // =========================
    public int[][] copiarTablero(int[][] original) {
        int[][] copia = new int[original.length][original[0].length];
        for (int i = 0; i < original.length; i++) {
            System.arraycopy(original[i], 0, copia[i], 0, original[i].length);
        }
        return copia;
    }

    // =========================
    // MOVIMIENTO
    // =========================
    public void hacerMovimiento(int[][] tab, Movimiento m) {

        int pieza = tab[m.fromFila][m.fromCol];

        // =========================
        // ENROQUE
        // =========================
        if (Math.abs(pieza) == 100) {

            // corto
            if (m.toCol - m.fromCol == 2) {
                tab[m.fromFila][6] = pieza;
                tab[m.fromFila][5] = pieza > 0 ? 2 : -2;
                tab[m.fromFila][4] = 0;
                tab[m.fromFila][7] = 0;

                if (pieza > 0) {
                    reyBlancoMovido = true;
                    torreBlancaDerMovida = true;
                } else {
                    reyNegroMovido = true;
                    torreNegraDerMovida = true;
                }
                return;
            }

            // largo
            if (m.toCol - m.fromCol == -2) {
                tab[m.fromFila][2] = pieza;
                tab[m.fromFila][3] = pieza > 0 ? 2 : -2;
                tab[m.fromFila][4] = 0;
                tab[m.fromFila][0] = 0;

                if (pieza > 0) {
                    reyBlancoMovido = true;
                    torreBlancaIzqMovida = true;
                } else {
                    reyNegroMovido = true;
                    torreNegraIzqMovida = true;
                }
                return;
            }

            // movimiento normal del rey
            if (pieza > 0) {
                reyBlancoMovido = true;
            } else {
                reyNegroMovido = true;
            }
        }

        // =========================
        // TORRES (bloqueo de enroque)
        // =========================
        if (Math.abs(pieza) == 2) {
            if (pieza > 0) {
                if (m.fromCol == 0) {
                    torreBlancaIzqMovida = true;
                }
                if (m.fromCol == 7) {
                    torreBlancaDerMovida = true;
                }
            } else {
                if (m.fromCol == 0) {
                    torreNegraIzqMovida = true;
                }
                if (m.fromCol == 7) {
                    torreNegraDerMovida = true;
                }
            }
        }

        // =========================
        // MOVIMIENTO NORMAL
        // =========================
        tab[m.toFila][m.toCol] = pieza;
        tab[m.fromFila][m.fromCol] = 0;
    }

    // =========================
    // GENERACIÓN DE MOVIMIENTOS
    // =========================
    public List<Movimiento> generarMovimientosValidos(int[][] tab, boolean jugador) {
        List<Movimiento> validos = new ArrayList<>();

        for (Movimiento m : generarMovimientos(tab, jugador)) {

            int[][] copia = copiarTablero(tab);

            Estado estado = guardarEstado();

            hacerMovimiento(copia, m);

            if (!enJaque(copia, jugador)) {
                validos.add(m);
            }

            restaurarEstado(estado);
        }

        return validos;
    }

    public List<Movimiento> generarMovimientos(int[][] tab, boolean jugador) {
        List<Movimiento> lista = new ArrayList<>();

        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab.length; j++) {

                int pieza = tab[i][j];

                if (pieza == 0) {
                    continue;
                }
                if ((jugador && pieza < 0) || (!jugador && pieza > 0)) {
                    continue;
                }

                for (int[] m : movimientosLegales(tab, i, j)) {
                    lista.add(new Movimiento(i, j, m[0], m[1]));
                }
            }
        }

        return lista;
    }

    // =========================
    // JAQUE
    // =========================
    public boolean enJaque(int[][] tab, boolean jugador) {

        int rey = jugador ? 100 : -100;
        int rf = -1, rc = -1;

        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab.length; j++) {
                if (tab[i][j] == rey) {
                    rf = i;
                    rc = j;
                }
            }
        }

        for (int i = 0; i < tab.length; i++) {
            for (int j = 0; j < tab.length; j++) {

                int pieza = tab[i][j];

                if (pieza == 0) {
                    continue;
                }
                if ((jugador && pieza > 0) || (!jugador && pieza < 0)) {
                    continue;
                }

                for (int[] m : movimientosLegales(tab, i, j, true)) {
                    if (m[0] == rf && m[1] == rc) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    // =========================
    // MOVIMIENTOS LEGALES (resumido)
    // =========================
    public List<int[]> movimientosLegales(int[][] tab, int fila, int col) {
        return movimientosLegales(tab, fila, col, false);
    }

public List<int[]> movimientosLegales(int[][] tab, int fila, int col, boolean ignorarEnroque) {

    List<int[]> movimientos = new ArrayList<>();
    int pieza = tab[fila][col];

    if (pieza == 0) return movimientos;

    boolean jugador = pieza > 0;
    int signo = jugador ? 1 : -1;
    int size = tab.length;

    // =========================
    // PEÓN
    // =========================
    if (Math.abs(pieza) == 1) {

        int dir = -signo;

        if (fila + dir >= 0 && fila + dir < size && tab[fila + dir][col] == 0) {
            movimientos.add(new int[]{fila + dir, col});

            if ((jugador && fila == size - 2) || (!jugador && fila == 1)) {
                if (tab[fila + 2 * dir][col] == 0) {
                    movimientos.add(new int[]{fila + 2 * dir, col});
                }
            }
        }

        if (fila + dir >= 0 && fila + dir < size) {

            if (col > 0 && tab[fila + dir][col - 1] * signo < 0)
                movimientos.add(new int[]{fila + dir, col - 1});

            if (col < size - 1 && tab[fila + dir][col + 1] * signo < 0)
                movimientos.add(new int[]{fila + dir, col + 1});
        }
    }

    // =========================
    // CABALLO 🐎
    // =========================
    if (Math.abs(pieza) == 3) {

        int[][] saltos = {
            {-2,-1},{-2,1},{-1,-2},{-1,2},
            {1,-2},{1,2},{2,-1},{2,1}
        };

        for (int[] s : saltos) {

            int x = fila + s[0];
            int y = col + s[1];

            if (x >= 0 && x < size && y >= 0 && y < size) {
                if (tab[x][y] * signo <= 0) {
                    movimientos.add(new int[]{x, y});
                }
            }
        }
    }

    // =========================
    // TORRE / ALFIL / DAMA
    // =========================
    if (Math.abs(pieza) == 2 || Math.abs(pieza) == 4 || Math.abs(pieza) == 5) {

        int[][] dirs = switch (Math.abs(pieza)) {

            case 2 -> new int[][]{{1,0},{-1,0},{0,1},{0,-1}}; // torre

            case 4 -> new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}}; // alfil

            case 5 -> new int[][]{
                {1,0},{-1,0},{0,1},{0,-1},
                {1,1},{1,-1},{-1,1},{-1,-1}
            }; // dama

            default -> new int[0][0];
        };

        movimientos.addAll(movimientosLineales(tab, fila, col, dirs, signo));
    }

    // =========================
    // REY + ENROQUE 👑
    // =========================
    if (Math.abs(pieza) == 100) {

        int[][] dirs = {
            {1,0},{-1,0},{0,1},{0,-1},
            {1,1},{1,-1},{-1,1},{-1,-1}
        };

        for (int[] d : dirs) {

            int x = fila + d[0];
            int y = col + d[1];

            if (x >= 0 && x < size && y >= 0 && y < size) {
                if (tab[x][y] * signo <= 0) {
                    movimientos.add(new int[]{x, y});
                }
            }
        }

        if (!ignorarEnroque) {

            if (jugador && !reyBlancoMovido) {

                if (!torreBlancaIzqMovida &&
                    tab[7][1] == 0 && tab[7][2] == 0 && tab[7][3] == 0) {
                    movimientos.add(new int[]{7, 2});
                }

                if (!torreBlancaDerMovida &&
                    tab[7][5] == 0 && tab[7][6] == 0) {
                    movimientos.add(new int[]{7, 6});
                }
            }

            if (!jugador && !reyNegroMovido) {

                if (!torreNegraIzqMovida &&
                    tab[0][1] == 0 && tab[0][2] == 0 && tab[0][3] == 0) {
                    movimientos.add(new int[]{0, 2});
                }

                if (!torreNegraDerMovida &&
                    tab[0][5] == 0 && tab[0][6] == 0) {
                    movimientos.add(new int[]{0, 6});
                }
            }
        }
    }

    return movimientos;
}
    // =========================
    // LINEALES
    // =========================
    private List<int[]> movimientosLineales(int[][] tab, int fila, int col, int[][] dirs, int signo) {
        List<int[]> movimientos = new ArrayList<>();

        for (int[] d : dirs) {
            int x = fila + d[0];
            int y = col + d[1];

            while (x >= 0 && x < tab.length && y >= 0 && y < tab.length) {

                if (tab[x][y] == 0) {
                    movimientos.add(new int[]{x, y});
                } else {
                    if (tab[x][y] * signo < 0) {
                        movimientos.add(new int[]{x, y});
                    }
                    break;
                }

                x += d[0];
                y += d[1];
            }
        }

        return movimientos;
    }

    public boolean esJaqueMate(int[][] tab, boolean jugador) {

        if (!enJaque(tab, jugador)) {
            return false;
        }

        return generarMovimientosValidos(tab, jugador).isEmpty();
    }
}
