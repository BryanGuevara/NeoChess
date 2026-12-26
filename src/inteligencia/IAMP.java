package inteligencia;

import clases.JugadorMP;
import clases.LogicaMP;
import clases.Movimiento;
import clases.TableroLogica;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * IA del modo multijugador.
 *
 * Los motores de Minimax y Jazmin solo entienden partidas de dos bandos, así que aquí cada IA usa el mismo
 * enfoque (probar cada jugada legal y mirar qué pueden capturar los demás a continuación) con su propio estilo:
 * - Minimax: material y seguridad, sin azar.
 * - Jazmin: más agresiva (jaques y capturas), valora el centro y el avance, y varía un poco sus jugadas.
 * - Vicent (todavía sin implementar) usa el estilo de Minimax.
 */
public final class IAMP {

    private static final Random AZAR = new Random();
    private static final double MATE = 100000;

    private IAMP() {
    }

    private static double valor(int pieza) {
        if (TableroLogica.esReal(pieza)) {
            return 0;
        }
        int base = TableroLogica.esCuerpoDragon(pieza) ? TableroLogica.ID_DRAGON : Math.abs(pieza);
        return Math.max(1, TableroLogica.valorPieza(base)) / 100.0;
    }

    /** Elige la jugada del jugador al que le toca. La lógica recibida no se modifica. */
    public static Movimiento elegir(LogicaMP base, JugadorMP.Tipo tipo) {
        LogicaMP l = base.copiar();
        int p = l.turno;
        List<Movimiento> legales = new ArrayList<>(l.legalesTurno);
        if (legales.isEmpty()) {
            return null;
        }
        boolean jazmin = tipo.motor() == JugadorMP.Tipo.JAZMIN;
        Collections.shuffle(legales, AZAR);

        MemoriaMP memoria = MemoriaMP.consultar();
        java.util.List<String> propias = l.jugadasDe(p);
        LogicaMP.Instantanea inicio = l.guardar();
        double mejor = -Double.MAX_VALUE;
        Movimiento elegida = legales.get(0);
        for (Movimiento m : legales) {
            int destino = l.tab[m.fromFila][m.fromCol] == 0 ? 0 : l.tab[m.toFila][m.toCol];
            double ganado = 0;
            if (destino != 0 && !TableroLogica.esBloqueador(destino)) {
                boolean muerta = destino < 0;
                ganado = valor(destino) * (muerta ? 0.5 : 1.0) * (jazmin ? 1.15 : 1.0);
            }
            if (l.esDragonDe(p, m.fromFila, m.fromCol)) {
                ganado = 0;
                for (int[] cp : l.capturasDragon(p, m)) {
                    int v = l.tab[cp[0]][cp[1]];
                    ganado += valor(v) * (v < 0 ? 0.5 : 1.0) * (jazmin ? 1.15 : 1.0);
                }
            }
            Movimiento prueba = new Movimiento(m.fromFila, m.fromCol, m.toFila, m.toCol);
            if (l.esCoronacion(p, prueba)) {
                prueba.promocion = 5;
                ganado += 8;
            }
            int pieza = l.tab[m.fromFila][m.fromCol];
            double recuerdo = memoria.bono(l, p + 1, propias, l.notacionBase(m));
            l.mover(p, prueba);

            double puntos = ganado * 10 + recuerdo;
            puntos -= 8 * riesgo(l, p);
            puntos += posicion(l, p, m, pieza, jazmin);
            puntos += presion(l, p, jazmin);
            if (jazmin) {
                puntos += AZAR.nextDouble() * 3;
            } else {
                puntos += AZAR.nextDouble() * 0.2;
            }
            l.restaurar(inicio);

            if (puntos > mejor) {
                mejor = puntos;
                elegida = m;
            }
        }
        Movimiento r = new Movimiento(elegida.fromFila, elegida.fromCol, elegida.toFila, elegida.toCol);
        if (l.esCoronacion(p, r)) {
            r.promocion = 5;
        }
        return r;
    }

    /** Valor de la pieza propia (o de un compañero) más valiosa que algún rival podría capturar ahora. */
    private static double riesgo(LogicaMP l, int p) {
        double peor = 0;
        double suma = 0;
        int n = l.cantidad();
        for (int k = 1; k < n; k++) {
            int q = (p + k) % n;
            if (!l.jug[q].enJuego() || l.mismoEquipo(p, q)) {
                continue;
            }
            double mejorQ = 0;
            for (Movimiento m : l.pseudoMovimientos(q)) {
                int objetivo = l.tab[m.toFila][m.toCol];
                if (objetivo > 0 && !TableroLogica.esBloqueador(objetivo)) {
                    int dueno = l.dueno[m.toFila][m.toCol] - 1;
                    if (dueno >= 0 && dueno < n && l.mismoEquipo(dueno, p)) {
                        mejorQ = Math.max(mejorQ, valor(objetivo));
                    }
                }
            }
            double peso = k == 1 ? 1.0 : 0.5;
            suma += mejorQ * peso;
            peor = Math.max(peor, mejorQ * peso);
        }
        return peor + 0.25 * (suma - peor);
    }

    /** Bono por jaque y mate, y castigo si el propio rey queda amenazado. */
    private static double presion(LogicaMP l, int p, boolean jazmin) {
        double puntos = 0;
        int n = l.cantidad();
        for (int k = 1; k < n; k++) {
            int q = (p + k) % n;
            if (l.jug[q].estado != JugadorMP.Estado.ACTIVO || l.mismoEquipo(p, q)) {
                continue;
            }
            if (l.enJaque(q)) {
                puntos += jazmin ? 6 : 3;
                if (l.movimientosLegales(q).isEmpty()) {
                    puntos += MATE / 1000.0;
                }
            }
        }
        return puntos;
    }

    private static double posicion(LogicaMP l, int p, Movimiento m, int pieza, boolean jazmin) {
        double cf = (l.filas - 1) / 2.0;
        double cc = (l.cols - 1) / 2.0;
        double antes = Math.abs(m.fromFila - cf) + Math.abs(m.fromCol - cc);
        double despues = Math.abs(m.toFila - cf) + Math.abs(m.toCol - cc);
        double acercar = antes - despues;
        int tipo = TableroLogica.tipo(pieza);
        double puntos = 0;
        if (tipo == 1) {
            puntos += jazmin ? 0.5 : 0.3;
        } else if (tipo == 3 || tipo == 4) {
            puntos += acercar * (jazmin ? 0.5 : 0.3);
        } else if (TableroLogica.esReal(pieza)) {
            puntos -= acercar * 0.4;
        } else {
            puntos += acercar * 0.1;
        }
        if (l.buscarRey(p) != null && l.enJaque(p)) {
            puntos -= 50;
        }
        return puntos;
    }
}
