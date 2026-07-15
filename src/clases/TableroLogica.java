package clases;

import java.util.ArrayList;
import java.util.List;

public class TableroLogica {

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

    public boolean permitirEnroque = false;

    // =========================
    // ESTADO (MINIMAX)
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

    public boolean esDuck(int pieza) {
        return Math.abs(pieza) == 13;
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
        int destino = tab[m.toFila][m.toCol];

        int size = tab.length;
        int signo = pieza > 0 ? 1 : -1;

        // =========================
        // 🧱 CAPTURA TIPO DAMAS (Ficha 11 y Corona 12)
        // =========================
        if (Math.abs(pieza) == 11 || Math.abs(pieza) == 12) {

            int df = m.toFila - m.fromFila;
            int dc = m.toCol - m.fromCol;

            // si se movió 2 casillas → es captura
            if (Math.abs(df) == 2 && Math.abs(dc) == 2) {

                int midFila = m.fromFila + df / 2;
                int midCol = m.fromCol + dc / 2;

                tab[midFila][midCol] = 0; // eliminar pieza saltada
            }
        }

        // =========================
        // 👑 ENROQUE
        // =========================
        if (Math.abs(pieza) == 100) {

            int filaBase = (pieza > 0) ? size - 1 : 0;

            // corto
            if (m.toCol - m.fromCol == 2) {

                tab[filaBase][m.toCol] = pieza;
                tab[filaBase][m.toCol - 1] = (pieza > 0) ? 2 : -2;

                tab[filaBase][m.fromCol] = 0;
                tab[filaBase][size - 1] = 0;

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

                tab[filaBase][m.toCol] = pieza;
                tab[filaBase][m.toCol + 1] = (pieza > 0) ? 2 : -2;

                tab[filaBase][m.fromCol] = 0;
                tab[filaBase][0] = 0;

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
        // ♜ TORRES (bloquean enroque)
        // =========================
        if (Math.abs(pieza) == 2) {

            if (pieza > 0) {
                if (m.fromFila == size - 1 && m.fromCol == 0) {
                    torreBlancaIzqMovida = true;
                }
                if (m.fromFila == size - 1 && m.fromCol == size - 1) {
                    torreBlancaDerMovida = true;
                }
            } else {
                if (m.fromFila == 0 && m.fromCol == 0) {
                    torreNegraIzqMovida = true;
                }
                if (m.fromFila == 0 && m.fromCol == size - 1) {
                    torreNegraDerMovida = true;
                }
            }
        }

        // =========================
        // 🧠 (OPCIONAL FUTURO) CAÑÓN captura especial
        // =========================
        // Aquí podrías meter lógica extra si quieres animaciones o efectos
        // =========================
        // 🚶 MOVIMIENTO NORMAL
        // =========================
        tab[m.toFila][m.toCol] = pieza;
        tab[m.fromFila][m.fromCol] = 0;

        // =========================
        // 👑 CORONACIÓN (básica)
        // =========================
        if (Math.abs(pieza) == 1) {

            if ((pieza > 0 && m.toFila == 0) || (pieza < 0 && m.toFila == size - 1)) {

                tab[m.toFila][m.toCol] = 5 * signo; // por defecto: dama
            }
        }

        // =========================
        // ◇ FICHA DAMA → CORONA
        // =========================
        if (Math.abs(pieza) == 11) {

            if ((pieza > 0 && m.toFila == 0) || (pieza < 0 && m.toFila == size - 1)) {

                tab[m.toFila][m.toCol] = 12 * signo;
            }
        }
    }

    // =========================
    // GENERACIÓN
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
    // VALIDAR ENROQUE (PRO)
    // =========================
    private boolean casillaSegura(int[][] tab, boolean jugador, int fila, int col) {
        int[][] copia = copiarTablero(tab);

        // mover rey temporalmente
        int rey = jugador ? 100 : -100;

        // limpiar rey original
        for (int i = 0; i < copia.length; i++) {
            for (int j = 0; j < copia.length; j++) {
                if (copia[i][j] == rey) {
                    copia[i][j] = 0;
                }
            }
        }

        copia[fila][col] = rey;

        return !enJaque(copia, jugador);
    }

    // =========================
    // MOVIMIENTOS LEGALES
    // =========================
    public List<int[]> movimientosLegales(int[][] tab, int fila, int col) {
        return movimientosLegales(tab, fila, col, false);
    }

    public List<int[]> movimientosLegales(int[][] tab, int fila, int col, boolean ignorarEnroque) {

        List<int[]> movimientos = new ArrayList<>();
        int pieza = tab[fila][col];

        if (pieza == 0) {
            return movimientos;
        }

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

                if (!esDuck(tab[fila + dir][col - 1])
                        && tab[fila + dir][col - 1] * signo < 0) {
                    movimientos.add(new int[]{fila + dir, col - 1});
                }

                if (!esDuck(tab[fila + dir][col + 1])
                        && tab[fila + dir][col + 1] * signo < 0) {
                    movimientos.add(new int[]{fila + dir, col - 1});
                }
            }
        }

        // =========================
        // CABALLO 🐎
        // =========================
        if (Math.abs(pieza) == 3) {

            int[][] saltos = {
                {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
                {1, -2}, {1, 2}, {2, -1}, {2, 1}
            };

            for (int[] s : saltos) {

                int x = fila + s[0];
                int y = col + s[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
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

                case 2 ->
                    new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                case 4 ->
                    new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
                case 5 ->
                    new int[][]{
                        {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                        {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
                    };
                default ->
                    new int[0][0];
            };

            movimientos.addAll(movimientosLineales(tab, fila, col, dirs, signo));
        }

        // =========================
        // ELEFANTE
        // =========================
        if (Math.abs(pieza) == 6) {

            int[][] saltos = {
                {2, 2}, {2, -2}, {-2, 2}, {-2, -2}
            };

            for (int[] s : saltos) {
                int x = fila + s[0];
                int y = col + s[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }
        }

        // =========================
        // CAMPEÓN
        // =========================
        if (Math.abs(pieza) == 7) {

            int[][] saltos = {
                {2, 0}, {-2, 0}, {0, 2}, {0, -2},
                {2, 2}, {2, -2}, {-2, 2}, {-2, -2}
            };

            for (int[] s : saltos) {
                int x = fila + s[0];
                int y = col + s[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }
        }

        // =========================
        // CENTAURO
        // =========================
        if (Math.abs(pieza) == 8) {

            // Rey
            int[][] rey = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            };

            for (int[] d : rey) {
                int x = fila + d[0];
                int y = col + d[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }

            // Caballo
            int[][] caballo = {
                {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
                {1, -2}, {1, 2}, {2, -1}, {2, 1}
            };

            for (int[] s : caballo) {
                int x = fila + s[0];
                int y = col + s[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }
        }

        // =========================
        // CAÑON
        // =========================
        if (Math.abs(pieza) == 9) {

            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

            for (int[] d : dirs) {

                int x = fila + d[0];
                int y = col + d[1];

                boolean salto = false;

                while (x >= 0 && x < size && y >= 0 && y < size) {

                    if (!salto) {
                        if (tab[x][y] == 0) {
                            // movimiento normal
                            movimientos.add(new int[]{x, y});
                        } else {
                            // encontramos la pieza para saltar
                            salto = true;
                        }
                    } else {
                        // después del salto: SOLO la primera pieza cuenta
                        if (tab[x][y] != 0) {

                            if (tab[x][y] * signo < 0) {
                                movimientos.add(new int[]{x, y});
                            }

                            break; // 🔥 CLAVE: detenerse SIEMPRE
                        }
                    }

                    x += d[0];
                    y += d[1];
                }
            }
        }

        // =========================
        // AMAZONA
        // =========================
        if (Math.abs(pieza) == 10) {

            // Dama
            int[][] dirs = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            };

            movimientos.addAll(movimientosLineales(tab, fila, col, dirs, signo));

            // Caballo
            int[][] caballo = {
                {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
                {1, -2}, {1, 2}, {2, -1}, {2, 1}
            };

            for (int[] s : caballo) {
                int x = fila + s[0];
                int y = col + s[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }
        }

        // =========================
        // FICHA
        // =========================
        if (Math.abs(pieza) == 11) {

            int dir = (pieza > 0) ? -1 : 1;

            int[][] dirs = new int[][]{
                {dir, 1},
                {dir, -1}
            };

            for (int[] d : dirs) {

                int x = fila + d[0];
                int y = col + d[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {

                    if (tab[x][y] == 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }

            int[][] caps = new int[][]{
                {dir, 1},
                {dir, -1}
            };

            for (int[] d : caps) {

                int x = fila + d[0];
                int y = col + d[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {

                    // captura solo si hay enemigo
                    if (tab[x][y] != 0
                            && Integer.signum(tab[x][y]) != Integer.signum(pieza)) {

                        movimientos.add(new int[]{x, y});
                    }
                }
            }
        }
        // =========================
        // CORONA
        // =========================
        if (Math.abs(pieza) == 12) {

            int[][] dirs = {
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            };

            for (int[] d : dirs) {

                int x = fila + d[0];
                int y = col + d[1];

                while (x >= 0 && x < size && y >= 0 && y < size) {

                    if (tab[x][y] == 0) {
                        movimientos.add(new int[]{x, y});
                    } else {
                        break;
                    }

                    x += d[0];
                    y += d[1];
                }

                // captura saltando
                int x1 = fila + d[0];
                int y1 = col + d[1];
                int x2 = fila + 2 * d[0];
                int y2 = col + 2 * d[1];

                if (x2 >= 0 && x2 < size && y2 >= 0 && y2 < size) {

                    if (tab[x1][y1] * signo < 0 && tab[x2][y2] == 0) {
                        movimientos.add(new int[]{x2, y2});
                    }
                }
            }
        }

        // =========================
        // REY + ENROQUE 👑
        // =========================
        if (Math.abs(pieza) == 100) {

            int[][] dirs = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
            };

            for (int[] d : dirs) {
                int x = fila + d[0];
                int y = col + d[1];

                if (x >= 0 && x < size && y >= 0 && y < size) {
                    if (!esDuck(tab[x][y]) && tab[x][y] * signo <= 0) {
                        movimientos.add(new int[]{x, y});
                    }
                }
            }

            if (!ignorarEnroque && permitirEnroque) {

                int filaBase = jugador ? size - 1 : 0;
                boolean reyMovido = jugador ? reyBlancoMovido : reyNegroMovido;

                if (!reyMovido && !enJaque(tab, jugador)) {

                    // corto
                    if ((jugador ? !torreBlancaDerMovida : !torreNegraDerMovida)
                            && tab[filaBase][size - 1] == (jugador ? 2 : -2)
                            && tab[filaBase][col + 1] == 0
                            && tab[filaBase][col + 2] == 0
                            && casillaSegura(tab, jugador, filaBase, col + 1)
                            && casillaSegura(tab, jugador, filaBase, col + 2)) {

                        movimientos.add(new int[]{filaBase, col + 2});
                    }

                    // largo
                    if ((jugador ? !torreBlancaIzqMovida : !torreNegraIzqMovida)
                            && tab[filaBase][0] == (jugador ? 2 : -2)
                            && tab[filaBase][col - 1] == 0
                            && tab[filaBase][col - 2] == 0
                            && tab[filaBase][col - 3] == 0
                            && casillaSegura(tab, jugador, filaBase, col - 1)
                            && casillaSegura(tab, jugador, filaBase, col - 2)) {

                        movimientos.add(new int[]{filaBase, col - 2});
                    }
                }
            }
        }

        return movimientos;
    }

    public boolean esJaqueMate(int[][] tab, boolean jugador) {
        return enJaque(tab, jugador)
                && generarMovimientosValidos(tab, jugador).isEmpty();
    }

    private List<int[]> movimientosLineales(int[][] tab, int fila, int col, int[][] dirs, int signo) {

        List<int[]> movimientos = new ArrayList<>();

        for (int[] d : dirs) {

            int x = fila + d[0];
            int y = col + d[1];

            while (x >= 0 && x < tab.length && y >= 0 && y < tab.length) {

                // 🦆 DUCK BLOQUEA SIEMPRE
                if (esDuck(tab[x][y])) {
                    break;
                }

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

    public static class UndoMovimiento {

        int fromFila, fromCol;
        int toFila, toCol;

        int piezaMovida;
        int piezaCapturada;

        boolean reyBlancoMovido;
        boolean reyNegroMovido;
        boolean torreBlancaIzqMovida;
        boolean torreBlancaDerMovida;
        boolean torreNegraIzqMovida;
        boolean torreNegraDerMovida;
    }

    public UndoMovimiento hacerMovimientoConUndo(int[][] tab, Movimiento m) {

        UndoMovimiento u = new UndoMovimiento();

        u.fromFila = m.fromFila;
        u.fromCol = m.fromCol;
        u.toFila = m.toFila;
        u.toCol = m.toCol;

        u.piezaMovida = tab[m.fromFila][m.fromCol];
        u.piezaCapturada = tab[m.toFila][m.toCol];

        // guardar estado ANTES del cambio
        u.reyBlancoMovido = reyBlancoMovido;
        u.reyNegroMovido = reyNegroMovido;
        u.torreBlancaIzqMovida = torreBlancaIzqMovida;
        u.torreBlancaDerMovida = torreBlancaDerMovida;
        u.torreNegraIzqMovida = torreNegraIzqMovida;
        u.torreNegraDerMovida = torreNegraDerMovida;

        // 👇 aquí reutilizas TU lógica actual
        hacerMovimiento(tab, m);

        return u;
    }

    public void deshacerMovimiento(int[][] tab, UndoMovimiento u) {

        // restaurar tablero
        tab[u.fromFila][u.fromCol] = u.piezaMovida;
        tab[u.toFila][u.toCol] = u.piezaCapturada;

        // restaurar estado
        reyBlancoMovido = u.reyBlancoMovido;
        reyNegroMovido = u.reyNegroMovido;
        torreBlancaIzqMovida = u.torreBlancaIzqMovida;
        torreBlancaDerMovida = u.torreBlancaDerMovida;
        torreNegraIzqMovida = u.torreNegraIzqMovida;
        torreNegraDerMovida = u.torreNegraDerMovida;
    }

}
