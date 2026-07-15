package minimax;

import clases.*;
import ventana.*;
import java.util.*;

public class IA {

    private TableroLogica logica;
    private int profundidad;
    private Tablero ui;
    private Dialogo dialogo;

    public IA(TableroLogica logica, int profundidad, Tablero ui) {
        this.logica = logica;
        this.profundidad = profundidad;
        this.ui = ui;
        this.dialogo = new Dialogo();
    }

 public Movimiento mejorMovimiento(int[][] tablero, boolean jugador) {

    List<Movimiento> movimientos =
            logica.generarMovimientosValidos(tablero, jugador);

    ordenar(tablero, movimientos);

    Movimiento mejor = null;
    int mejorValor = jugador ? Integer.MIN_VALUE : Integer.MAX_VALUE;

    for (Movimiento m : movimientos) {

        // =========================
        // detectar captura ANTES del movimiento
        // =========================
        boolean captura = tablero[m.toFila][m.toCol] != 0;

        TableroLogica.UndoMovimiento u =
                logica.hacerMovimientoConUndo(tablero, m);

        int valor = minimax(tablero, profundidad - 1, !jugador);

        logica.deshacerMovimiento(tablero, u);

        // =========================
        // IA elige mejor movimiento
        // =========================
        boolean esMejor =
                (jugador && valor > mejorValor) ||
                (!jugador && valor < mejorValor);

        if (esMejor) {

            mejorValor = valor;
            mejor = m;

            // =========================
            // generar diálogo SOLO cuando mejora
            // =========================
            Dialogo.DialogoInterno d = dialogo.generarComentario(
                    0,
                    valor,
                    captura,
                    false,
                    false,
                    "medio",
                    null
            );

            ui.MiniMaxEscribiendo(
                    dialogo.getCarita(d.emocion),
                    d.frase
            );
        }
    }

    return mejor;
}
 
    private int minimax(int[][] tablero, int depth, boolean jugador) {

        if (depth == 0) {
            return evaluar(tablero);
        }

        List<Movimiento> movs
                = logica.generarMovimientosValidos(tablero, jugador);

        if (movs.isEmpty()) {
            return evaluar(tablero);
        }

        int best = jugador ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Movimiento m : movs) {

            TableroLogica.UndoMovimiento u
                    = logica.hacerMovimientoConUndo(tablero, m);

            int val = minimax(tablero, depth - 1, !jugador);

            logica.deshacerMovimiento(tablero, u);

            if (jugador) {
                best = Math.max(best, val);
            } else {
                best = Math.min(best, val);
            }
        }
        
        return best;
    }
    
    private void ordenar(int[][] tablero, List<Movimiento> movs) {
        movs.sort((a, b) -> Integer.compare(
                tablero[b.toFila][b.toCol],
                tablero[a.toFila][a.toCol]
        ));
    }

    // =========================
    // EVALUACION
    // =========================
    private int evaluar(int[][] tablero) {

        int score = 0;

        for (int i = 0; i < tablero.length; i++) {
            for (int j = 0; j < tablero[i].length; j++) {

                int p = tablero[i][j];
                if (p == 0) {
                    continue;
                }

                score += valor(p);
            }
        }

        return score;
    }

    private int valor(int pieza) {

        return switch (Math.abs(pieza)) {
            case 1 ->
                100;
            case 2 ->
                500;
            case 3 ->
                300;
            case 4 ->
                300;
            case 5 ->
                900;
            case 6 ->
                250;
            case 7 ->
                300;
            case 8 ->
                350;
            case 9 ->
                500;
            case 10 ->
                1200;
            case 11 ->
                150;
            case 12 ->
                400;
            case 100 ->
                20000;
            default ->
                0;
        } * (pieza > 0 ? 1 : -1);
    }
}
