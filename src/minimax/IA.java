package minimax;

import clases.*;
import ventana.*;
import java.io.*;
import java.util.*;

public class IA {

    private int profundidad;
    private TableroLogica tableroLogica;
    private Dialogo dialogo = new Dialogo();

    private int evaluacionFinal = 0;

    private Aperturas aperturas = new Aperturas();
    private Tablero tab;
    private int turno = 0;
    private boolean faseApertura = true;

    private Map<String, Integer> victorias = new HashMap<>();
    private Map<String, Integer> partidas = new HashMap<>();

    public IA(TableroLogica tableroLogica, int profundidad, Tablero tab) {
        this.tableroLogica = tableroLogica;
        this.profundidad = profundidad;
        this.tab = tab;

        cargarPartidas();
    }

    // =========================
    // CARGA DE PARTIDAS
    // =========================
    private void cargarPartidas() {

        File folder = new File("src/partidas/");
        File[] archivos = folder.listFiles();

        System.out.println("IA: cargando partidas");

        if (archivos == null) {
            System.out.println("no hay archivos");
            return;
        }

        System.out.println("archivos encontrados: " + archivos.length);

        for (File f : archivos) {
            if (f.isFile()) {
                System.out.println("leyendo archivo: " + f.getName());
                analizarPartida(f);
            }
        }

        System.out.println("carga de partidas terminada");
    }

    // =========================
    // ANALISIS DE PARTIDA
    // =========================
    private void analizarPartida(File file) {

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            List<String> jugadas = new ArrayList<>();
            String ganador = "";

            boolean errorBlanco = false;
            boolean errorNegro = false;
            boolean mateRapido = false;

            System.out.println("iniciando analisis: " + file.getName());

            while ((line = br.readLine()) != null) {

                line = line.trim();
                System.out.println("linea: " + line);

                if (line.startsWith("[Ganador")) {

                    ganador = line.substring(line.indexOf("\"") + 1, line.lastIndexOf("\""));
                    System.out.println("ganador detectado: " + ganador);
                }

                if (line.matches("\\d+\\..*")) {

                    String[] parts = line.split("\\.");

                    if (parts.length > 1) {

                        String[] moves = parts[1].trim().split(" ");

                        for (String m : moves) {
                            if (!m.isEmpty()) {

                                jugadas.add(m);
                                System.out.println("jugada: " + m);

                                if (m.contains("Q") && jugadas.size() < 10) {
                                    errorBlanco = true;
                                }

                                if (m.contains("#")) {
                                    mateRapido = true;
                                }
                            }
                        }
                    }
                }
            }

            System.out.println("resumen partida");
            System.out.println("jugadas totales: " + jugadas.size());
            System.out.println("ganador: " + ganador);

            String contexto = detectarContexto(jugadas, ganador, errorBlanco, mateRapido);

            System.out.println("contexto detectado: " + contexto);

            if (!jugadas.isEmpty() && !ganador.isEmpty()) {
                registrarResultado(jugadas, ganador, contexto);
            }

        } catch (Exception e) {
            System.out.println("error leyendo archivo: " + file.getName());
        }
    }

    // =========================
    // DETECCION DE CONTEXTO
    // =========================
    private String detectarContexto(List<String> jugadas, String ganador, boolean errorBlanco, boolean mateRapido) {

        if (mateRapido) {
            return "mate rapido";
        }

        if (jugadas.size() < 20) {
            return "partida corta posible error temprano";
        }

        if (errorBlanco) {
            return "error de desarrollo o dama temprana";
        }

        if (ganador.equalsIgnoreCase("MiniMax") || ganador.equalsIgnoreCase("IA")) {
            return "victoria por superioridad general";
        }

        return "partida normal";
    }

    // =========================
    // REGISTRO CON CONTEXTO
    // =========================
    private void registrarResultado(List<String> jugadas, String ganador, String contexto) {

        boolean ganoIA =
                ganador.equalsIgnoreCase("MiniMax") ||
                ganador.equalsIgnoreCase("IA") ||
                ganador.equalsIgnoreCase("MimiMax");

        System.out.println("analizando resultado");
        System.out.println("ia gano: " + ganoIA);
        System.out.println("contexto: " + contexto);

        int limite = Math.min(6, jugadas.size());

        for (int i = 0; i < limite; i++) {

            String jugada = jugadas.get(i);

            String clave = jugada + " | " + contexto;

            partidas.put(clave, partidas.getOrDefault(clave, 0) + 1);

            System.out.println("procesando: " + clave);

            if (ganoIA) {
                victorias.put(clave, victorias.getOrDefault(clave, 0) + 1);
                System.out.println("victoria registrada");
            } else {
                System.out.println("no suma victoria");
            }
        }

        System.out.println("registro completado");
    }

    // =========================
    // MEJOR MOVIMIENTO
    // =========================
    public Movimiento mejorMovimiento(int[][] tablero, boolean jugador) {

        turno++;

        if (faseApertura) {

            Movimiento apertura = aperturas.obtenerApertura(
                    tablero,
                    turno,
                    !jugador,
                    evaluacionFinal,
                    tableroLogica
            );

            if (apertura != null) {
                System.out.println("usando apertura");
                return apertura;
            } else {
                System.out.println("salida de apertura");
                faseApertura = false;
            }
        }

        int mejorValor = jugador ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Movimiento mejorMov = null;

        List<Movimiento> movimientos =
                tableroLogica.generarMovimientosValidos(tablero, jugador);

        System.out.println("evaluando movimientos: " + movimientos.size());

        for (Movimiento m : movimientos) {

            int[][] copia = tableroLogica.copiarTablero(tablero);
            TableroLogica.Estado estado = tableroLogica.guardarEstado();

            tableroLogica.hacerMovimiento(copia, m);

            int valor = minimax(
                    copia,
                    profundidad - 1,
                    Integer.MIN_VALUE,
                    Integer.MAX_VALUE,
                    !jugador
            );

            tableroLogica.restaurarEstado(estado);

            System.out.println("movimiento: " + m + " valor: " + valor);

            if (jugador && valor > mejorValor) {
                mejorValor = valor;
                mejorMov = m;
            }

            if (!jugador && valor < mejorValor) {
                mejorValor = valor;
                mejorMov = m;
            }
        }

        evaluacionFinal = mejorValor;

        System.out.println("mejor movimiento: " + mejorMov);
        System.out.println("evaluacion final: " + evaluacionFinal);

        return mejorMov;
    }

    // =========================
    // MINIMAX
    // =========================
    private int minimax(int[][] tablero, int profundidad, int alpha, int beta, boolean jugador) {

        if (tableroLogica.esJaqueMate(tablero, jugador)) {
            return jugador ? -99999 : 99999;
        }

        if (profundidad == 0) {
            return 0;
        }

        List<Movimiento> movimientos =
                tableroLogica.generarMovimientosValidos(tablero, jugador);

        if (movimientos.isEmpty()) {
            return 0;
        }

        if (jugador) {

            int maxEval = Integer.MIN_VALUE;

            for (Movimiento m : movimientos) {

                int[][] copia = tableroLogica.copiarTablero(tablero);
                TableroLogica.Estado estado = tableroLogica.guardarEstado();

                tableroLogica.hacerMovimiento(copia, m);

                int eval = minimax(copia, profundidad - 1, alpha, beta, false);

                tableroLogica.restaurarEstado(estado);

                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);

                if (beta <= alpha) break;
            }

            return maxEval;

        } else {

            int minEval = Integer.MAX_VALUE;

            for (Movimiento m : movimientos) {

                int[][] copia = tableroLogica.copiarTablero(tablero);
                TableroLogica.Estado estado = tableroLogica.guardarEstado();

                tableroLogica.hacerMovimiento(copia, m);

                int eval = minimax(copia, profundidad - 1, alpha, beta, true);

                tableroLogica.restaurarEstado(estado);

                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);

                if (beta <= alpha) break;
            }

            return minEval;
        }
    }
}