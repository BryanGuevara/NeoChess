package minimax;

import clases.*;
import java.util.*;

public class Aperturas {

    private Random r = new Random();

    // 🎯 Estructura simple tipo "libro de aperturas"
    private Map<String, List<Movimiento>> libro = new HashMap<>();

    public Aperturas() {
        cargarAperturas();
    }

    // 📚 Cargar aperturas iniciales
    private void cargarAperturas() {

        // =========================
        // RESPUESTAS A e4
        // =========================
        libro.put("e4", Arrays.asList(
                new Movimiento(1, 4, 3, 4), // e5
                new Movimiento(1, 2, 3, 2), // c5
                new Movimiento(1, 4, 2, 4), // e6
                new Movimiento(1, 5, 2, 5)  // c6 (caro-kann simplificado)
        ));

        // =========================
        // RESPUESTAS A d4
        // =========================
        libro.put("d4", Arrays.asList(
                new Movimiento(1, 3, 3, 3), // d5
                new Movimiento(1, 6, 2, 6), // g6
                new Movimiento(1, 2, 2, 2)  // c5 estilo indio/simétrico
        ));

        // =========================
        // RESPUESTAS A c4
        // =========================
        libro.put("c4", Arrays.asList(
                new Movimiento(1, 4, 3, 4), // e5
                new Movimiento(1, 2, 3, 2)  // c5
        ));
    }

    public Movimiento obtenerApertura(int[][] tablero, int turno, boolean esNegro,
            int evaluacion, TableroLogica logica) {

        if (!esNegro) return null;
        if (turno > 3) return null;

        String clave = detectarApertura(tablero);

        if (clave == null) return null;

        List<Movimiento> opciones = libro.get(clave);

        if (opciones == null || opciones.isEmpty()) return null;

        Movimiento mov = elegirMovimiento(opciones, evaluacion);

        if (mov != null && esMovimientoValido(mov, tablero, logica, esNegro)) {
            return mov;
        }

        return null;
    }

    // 🧠 Detecta la jugada blanca inicial
    private String detectarApertura(int[][] tablero) {

        if (tablero[4][4] == 1) return "e4";
        if (tablero[4][3] == 1) return "d4";
        if (tablero[4][2] == 1) return "c4";

        return null;
    }

    // 🎲 Selección inteligente (no puro random)
    private Movimiento elegirMovimiento(List<Movimiento> opciones, int evaluacion) {

        // 🔥 Si estamos mejor, jugamos más agresivo (primeras opciones)
        if (evaluacion > 30) {
            return opciones.get(0);
        }

        // 🎲 Si no, mezcla controlada
        int index = r.nextInt(opciones.size());
        return opciones.get(index);
    }

    // ✅ Validación
    private boolean esMovimientoValido(Movimiento mov, int[][] tablero,
                                       TableroLogica logica, boolean jugador) {

        return logica.generarMovimientosValidos(tablero, jugador)
                .stream()
                .anyMatch(m -> m.equals(mov));
    }
}