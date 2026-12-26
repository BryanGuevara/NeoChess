package clases;

public class ModosJuego {

    public static final int TABLERO_OCCIDENTAL = 1;
    public static final int TABLERO_XIANGQI = 2;
    public static final int TABLERO_DAMAS = 3;

    public static final int MODO_PERSONALIZADO = 30;

    public static TableroPersonalizado personalizado;
    public static final int[] FAIRY_GRUPO_REY = {100, 200, 20, 34};
    public static final int[] FAIRY_GRUPO_1 = {2, 21, 9, 19, 33};
    public static final int[] FAIRY_GRUPO_2 = {3, 26, 8, 14, 16, 17, 27};
    public static final int[] FAIRY_GRUPO_3 = {4, 6, 29, 23, 7, 12, 22, 24, 30, 32, 39, 40};
    public static final int[] FAIRY_GRUPO_4 = {5, 38, 10, 31, 36, 37, 41};
    public static final int[] FAIRY_PEON = {1, 11, 28, 35, 0};
    public static final int[] FAIRY_PEON_ESPECIAL
            = {2, 3, 4, 5, 6, 7, 8, 9, 10, 14, 15, 16, 17, 19, 21, 22, 23,
                24, 25, 26, 27, 28, 30, 31, 32, 33};

    public static class ConfiguracionJuego {

        public boolean multiJugador;
        public int[] jugador1, jugador2, jugador3, jugador4, jugador5, jugador6, jugador7, jugador8, jugador9, jugador10;

        public int[][] jugadoresMP() {
            return new int[][]{jugador1, jugador2, jugador3, jugador4, jugador5, jugador6, jugador7, jugador8, jugador9, jugador10};
        }
        public int[][][] casillaCorona;

        public int[][] tablero;

        public int tipoTablero = TABLERO_OCCIDENTAL;

        public int[][] casillaRio;
        public int[][] casillaPalacioBlanca;
        public int[][] casillaPalacioNegra;
        public int[] piezasPalacio;
        public int[] piezaVoladora;

        public boolean dobleSalto = true;
        public boolean jaquePerpetuo;
        public boolean permitirEnroque;
        public boolean Duck;

        public boolean damas;

        public boolean inverso;

        public boolean cementerio;

        public boolean muros;

        public boolean sinJaques;

        public boolean ahogadoJaque;

        public int[][] casillaGanadora;

        public int[][] casillaGanadoraBlanca;

        public int[][] casillaGanadoraNegra;

        public int[][] casillaTablas;

        public int[][] casillaTablasBlanca;

        public int[][] casillaTablasNegra;
        public int[][] casillaVacia;

        public int[] puedenEntrar = {100, 200};

        public int[][] disposicion;

        public int[] coronaciones = {5};
    }

    private static final int ID_CORONACION_MIN = 2;
    private static final int ID_CORONACION_MAX = 89;

    public static boolean esCoronacionValida(int id) {
        return id >= ID_CORONACION_MIN && id <= ID_CORONACION_MAX
                && id != TableroLogica.ID_MURO && id != TableroLogica.ID_SOLDADO
                && Piezas.get(id) != null
                && !Piezas.get(id).getTipo().contains("Rey")
                && !Piezas.get(id).getTipo().contains("Muro")
                && !Piezas.get(id).getTipo().contains("Peón");
    }

    public static int[] todasLasCoronaciones() {
        return java.util.stream.IntStream.rangeClosed(ID_CORONACION_MIN, ID_CORONACION_MAX)
                .filter(ModosJuego::esCoronacionValida)
                .toArray();
    }

    public static int[] limpiarCoronaciones(int[] ids) {
        int[] limpio = ids == null ? new int[0] : java.util.Arrays.stream(ids)
                .filter(ModosJuego::esCoronacionValida)
                .distinct()
                .toArray();
        return limpio.length == 0 ? new int[]{2, 3, 4, 5} : limpio;
    }

    public ConfiguracionJuego gameMode(int modo) {
        return gameMode(modo, false);
    }

    public ConfiguracionJuego gameMode(int modo, boolean iaJuegaConBlancas) {

        ConfiguracionJuego config = new ConfiguracionJuego();

        int[][][] piezasBlancas = null;
        int[][][] piezasNegras = null;
        int tamanioTablero;
        int columnasTablero;
        int[][] tablero;

        int[] peonesBlancas = {1, 1};
        int[] peonesNegras = {1, 1};

        boolean filasecundaria = true;
        boolean piezasPrincipales = true;

        config.permitirEnroque = false;

        java.util.Random rand = new java.util.Random();

        switch (modo) {
            case 1: // Standar
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;
                config.permitirEnroque = true;
                break;

            case 2:  // Xiangqi
                config.disposicion = new int[][]{
                    {-2, -26, -29, -22, -100, -22, -29, -26, -2},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, -9, 0, 0, 0, 0, 0, -9, 0},
                    {-28, 0, -28, 0, -28, 0, -28, 0, -28},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {28, 0, 28, 0, 28, 0, 28, 0, 28},
                    {0, 9, 0, 0, 0, 0, 0, 9, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {2, 26, 29, 22, 100, 22, 29, 26, 2}
                };

                config.tipoTablero = TABLERO_XIANGQI;
                config.permitirEnroque = false;

                config.casillaRio = new int[][]{
                    {5, 1}, {5, 2}, {5, 3}, {5, 4}, {5, 5}, {5, 6}, {5, 7}, {5, 8}, {5, 9},
                    {6, 1}, {6, 2}, {6, 3}, {6, 4}, {6, 5}, {6, 6}, {6, 7}, {6, 8}, {6, 9}};

                config.casillaPalacioNegra = new int[][]{
                    {1, 4}, {1, 5}, {1, 6}, {2, 4}, {2, 5}, {2, 6}, {3, 4}, {3, 5}, {3, 6}};
                config.casillaPalacioBlanca = new int[][]{
                    {8, 4}, {8, 5}, {8, 6}, {9, 4}, {9, 5}, {9, 6}, {10, 4}, {10, 5}, {10, 6}};
                config.piezasPalacio = new int[]{100, 22};

                config.coronaciones = new int[]{5};
                config.piezaVoladora = new int[]{100};
                config.ahogadoJaque = true;
                config.jaquePerpetuo = true;
                break;

            case 3: // All pieces
                piezasBlancas = new int[][][]{
                    // Primera fila
                    {{2, 1}, {9, 1}, {15, 1}, {6, 1}, {4, 1}, {8, 1}, {7, 1}, {10, 1},
                    {100, 1}, {10, 1}, {7, 1}, {8, 1}, {4, 1}, {6, 1}, {15, 1}, {2, 1}},
                    // Segunda fila
                    {{3, 1}, {14, 1}, {16, 1}, {17, 1}, {5, 1}, {12, 1}, {19, 1}, {3, 1},
                    {14, 1}, {16, 1}, {17, 1}, {5, 1}, {12, 1}, {19, 1}, {8, 1}, {9, 1}},
                    // Fila de fichas
                    {{11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1},
                    {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}}};
                piezasNegras = piezasBlancas;

                config.coronaciones = ModosJuego.todasLasCoronaciones();

                break;

            case 4: { // Fairy

                int pieza0 = FAIRY_GRUPO_REY[rand.nextInt(FAIRY_GRUPO_REY.length)];
                int pieza1 = FAIRY_GRUPO_1[rand.nextInt(FAIRY_GRUPO_1.length)];
                int pieza2 = FAIRY_GRUPO_2[rand.nextInt(FAIRY_GRUPO_2.length)];
                int pieza3 = FAIRY_GRUPO_3[rand.nextInt(FAIRY_GRUPO_3.length)];
                int pieza4 = FAIRY_GRUPO_4[rand.nextInt(FAIRY_GRUPO_4.length)];

                int pieza5 = FAIRY_PEON[rand.nextInt(FAIRY_PEON.length)];
                int variante5 = 1;
                boolean peonEspecial = false;

                if (pieza5 == 0) {
                    int num = FAIRY_PEON_ESPECIAL[rand.nextInt(FAIRY_PEON_ESPECIAL.length)];

                    pieza5 = num;
                    variante5 = Piezas.variantePeon(num);
                    peonEspecial = true;
                }

                if (pieza5 == TableroLogica.ID_SOLDADO) {
                    config.casillaRio = new int[][]{
                        {4, 1}, {4, 2}, {4, 3}, {4, 4},
                        {4, 5}, {4, 6}, {4, 7}, {4, 8},
                        {5, 1}, {5, 2}, {5, 3}, {5, 4},
                        {5, 5}, {5, 6}, {5, 7}, {5, 8}
                    };
                }

                piezasBlancas = new int[][][]{
                    {
                        Piezas.par(pieza1),
                        Piezas.par(pieza2),
                        Piezas.par(pieza3),
                        Piezas.par(pieza4),
                        Piezas.par(pieza0),
                        Piezas.par(pieza3),
                        Piezas.par(pieza2),
                        Piezas.par(pieza1)
                    }
                };

                piezasNegras = piezasBlancas;

                config.coronaciones = new int[]{
                    pieza1, pieza2, pieza3, pieza4
                };

                int[] peon5 = peonEspecial
                        ? new int[]{pieza5, variante5}
                        : Piezas.par(pieza5);

                peonesBlancas = peon5;
                peonesNegras = peon5;

                break;
            }

            case 5: // Chess 960
                piezasBlancas = generarFila960(new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}}});

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;
                config.permitirEnroque = true;
                break;

            case 6: { // Fairy Chess 960
                int pieza0 = FAIRY_GRUPO_REY[rand.nextInt(FAIRY_GRUPO_REY.length)];
                int pieza1 = FAIRY_GRUPO_1[rand.nextInt(FAIRY_GRUPO_1.length)];
                int pieza2 = FAIRY_GRUPO_2[rand.nextInt(FAIRY_GRUPO_2.length)];
                int pieza3 = FAIRY_GRUPO_3[rand.nextInt(FAIRY_GRUPO_3.length)];
                int pieza4 = FAIRY_GRUPO_4[rand.nextInt(FAIRY_GRUPO_4.length)];
                int pieza5 = FAIRY_PEON[rand.nextInt(FAIRY_PEON.length)];
                int variante5 = 1;
                boolean peonEspecial = false;

                if (pieza5 == 0) {
                    int[] especialidad = FAIRY_PEON_ESPECIAL;

                    int num = especialidad[rand.nextInt(especialidad.length)];
                    pieza5 = num;
                    variante5 = Piezas.variantePeon(num);
                    peonEspecial = true;
                }

                if (pieza5 == TableroLogica.ID_SOLDADO) {

                    config.casillaRio = new int[][]{
                        {4, 1}, {4, 2}, {4, 3}, {4, 4}, {4, 5}, {4, 6}, {4, 7}, {4, 8},
                        {5, 1}, {5, 2}, {5, 3}, {5, 4}, {5, 5}, {5, 6}, {5, 7}, {5, 8}};
                }

                piezasBlancas = generarFila960(
                        new int[][][]{{Piezas.par(pieza1), Piezas.par(pieza2), Piezas.par(pieza3), Piezas.par(pieza4), Piezas.par(pieza0)}}
                );
                piezasNegras = piezasBlancas;

                config.coronaciones = new int[]{pieza1, pieza2, pieza3, pieza4};
                int[] peon5 = peonEspecial
                        ? new int[]{pieza5, variante5}
                        : Piezas.par(pieza5);
                peonesBlancas = peon5;
                peonesNegras = peon5;

                break;
            }

            case 7: // Duck Chess
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;
                config.Duck = true;
                config.permitirEnroque = true;
                break;

            case 8: // Amazona infectada
                piezasNegras = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {99, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                config.permitirEnroque = true;
                break;

            case 9: // Mimic
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;
                peonesBlancas = new int[]{1, 1};
                peonesNegras = new int[]{98, 1};

                config.permitirEnroque = true;
                break;

            case 10: // Doblete
                piezasNegras = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {99, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                peonesBlancas = new int[]{1, 1};
                peonesNegras = new int[]{98, 1};

                config.coronaciones = new int[]{2, 3, 4, 5};
                config.permitirEnroque = true;
                break;

            case 11: // Hidra
                piezasNegras = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {97, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                config.permitirEnroque = true;
                break;

            case 12: // Checkers
                tablero = new int[8][8];
                for (int f = 0; f < 3; f++) {
                    for (int c = 0; c < 8; c++) {
                        if ((f + c) % 2 == 1) {
                            tablero[f][c] = -11;
                            tablero[7 - f][7 - c] = 11;
                        }
                    }
                }
                config.tablero = tablero;
                config.permitirEnroque = false;
                config.damas = true;
                config.coronaciones = limpiarCoronaciones(config.coronaciones);
                return config;

            case 13: // Triple
                piezasNegras = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {99, 1}, {100, 1}, {97, 1}, {4, 1}, {3, 1}, {2, 1}},
                    {{98, 1}, {98, 1}, {98, 1}, {98, 1}, {98, 1}, {98, 1}, {98, 1}, {98, 1}, {98, 1}}};

                piezasBlancas = new int[][][]{{{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {5, 1}, {4, 1}, {3, 1}, {2, 1}}};

                peonesBlancas = new int[]{1, 1};
                peonesNegras = new int[]{98, 1};

                config.coronaciones = new int[]{2, 3, 4, 5};
                config.permitirEnroque = true;
                break;

            case 14: // Cementerio
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;
                config.permitirEnroque = true;
                config.cementerio = true;
                break;

            case 15: // 6x6
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {5, 1}, {100, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 5};
                piezasNegras = piezasBlancas;
                config.permitirEnroque = true;
                break;

            case 16: // Muros
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;
                config.muros = true;
                config.permitirEnroque = true;

                break;

            case 17: // Rey de la colina
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {4, 1}, {5, 1}, {100, 1}, {4, 1}, {3, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 3, 4, 5};
                piezasNegras = piezasBlancas;

                config.casillaGanadora = new int[][]{{4, 4}, {4, 5}, {5, 4}, {5, 5}};

                config.permitirEnroque = true;
                break;

            case 18: // 4x4
                piezasBlancas = new int[][][]{
                    {{2, 1}, {5, 1}, {28, 1}, {2, 1}}};

                config.coronaciones = new int[]{2, 5};
                piezasNegras = piezasBlancas;
                config.permitirEnroque = true;
                break;

            case 19: // Carrera de reyes

                config.disposicion = new int[][]{
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {-100, -2, -4, -3, 3, 4, 2, 100},
                    {-5, -2, -4, -3, 3, 4, 2, 5}
                };

                piezasNegras = piezasBlancas;

                config.casillaGanadora = new int[][]{
                    {1, 1}, {1, 2}, {1, 3}, {1, 4},
                    {1, 5}, {1, 6}, {1, 7}, {1, 8}};

                config.sinJaques = true;
                break;

            case 20: // Ultimate Chaos
                piezasBlancas = new int[][][]{
                    // Primera fila
                    {{2, 1}, {9, 1}, {15, 1}, {6, 1}, {4, 1}, {8, 1}, {7, 1}, {10, 1},
                    {100, 1}, {10, 1}, {7, 1}, {8, 1}, {4, 1}, {6, 1}, {15, 1}, {2, 1}},
                    // Segunda fila
                    {{3, 1}, {14, 1}, {16, 1}, {17, 1}, {5, 1}, {12, 1}, {19, 1}, {3, 1},
                    {14, 1}, {16, 1}, {17, 1}, {5, 1}, {12, 1}, {19, 1}, {8, 1}, {9, 1}},
                    // Fila de fichas
                    {{11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1},
                    {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}, {11, 1}},
                    // Peones especializados
                    {{1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4},
                    {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}, {1, 4}}};
                piezasNegras = piezasBlancas;

                config.coronaciones = ModosJuego.todasLasCoronaciones();
                config.Duck = true;
                config.muros = true;
                break;

            case 21: // Ajedrez de Tamerlán
                config.disposicion = new int[][]{
                    {0, -29, 0, -14, 0, -23, 0, -23, 0, -14, 0, -29, 0},
                    {0, -2, -3, -24, -27, -22, -100, -21, -27, -24, -3, -2, 0},
                    {0, -201, -224, -214, -229, -222, -300, -221, -217, -223, -203, -202, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 201, 224, 214, 229, 222, 300, 221, 217, 223, 203, 202, 0},
                    {0, 2, 3, 24, 27, 22, 100, 21, 27, 24, 3, 2, 0},
                    {0, 29, 0, 14, 0, 23, 0, 23, 0, 14, 0, 29, 0},};

                config.casillaVacia = new int[][]{
                    {1, 1}, {3, 1}, {4, 1}, {5, 1}, {6, 1}, {7, 1}, {8, 1}, {9, 1}, {10, 1},
                    {1, 13}, {2, 13}, {3, 13}, {4, 13}, {5, 13}, {6, 13}, {7, 13}, {8, 13}, {10, 13}};

                config.casillaTablasBlanca = new int[][]{{2, 1}}; // ciudadela blanca
                config.casillaTablasNegra = new int[][]{{9, 13}}; // ciudadela negra

                config.coronaciones = new int[]{2, 14, 21, 22, 24, 26, 27, 29};
                config.inverso = true;
                config.dobleSalto = false;
                config.ahogadoJaque = true;

                break;

            case 22: // Ajedrez Courier
                config.disposicion = new int[][]{
                    {-2, -3, -29, -25, -31, -100, -30, -22, -25, -29, -3, -2},
                    {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
                    {2, 3, 29, 25, 31, 100, 30, 22, 25, 29, 3, 2}
                };

                config.ahogadoJaque = true;
                config.dobleSalto = false;
                config.coronaciones = new int[]{31};

                break;

            case 23:
                config.multiJugador = true;
                config.disposicion = new int[][]{
                    {0, 0, 0, 3002, 3003, 3004, 3100, 3038, 3004, 3003, 3002, 0, 0, 0},
                    {0, 0, 0, 3001, 3001, 3001, 3001, 3001, 3001, 3001, 3001, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {2002, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4002},
                    {2003, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4003},
                    {2004, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4004},
                    {2038, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4100},
                    {2100, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4038},
                    {2004, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4004},
                    {2003, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4003},
                    {2002, 2001, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4001, 4002},
                    {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 1001, 1001, 1001, 1001, 1001, 1001, 1001, 1001, 0, 0, 0},
                    {0, 0, 0, 1002, 1003, 1004, 1038, 1100, 1004, 1003, 1002, 0, 0, 0}};

                config.casillaVacia = new int[][]{
                    {1, 1}, {1, 2}, {1, 3}, {1, 12}, {1, 13}, {1, 14}, {2, 1}, {2, 2}, {2, 3},
                    {2, 12}, {2, 13}, {2, 14}, {3, 1}, {3, 2}, {3, 3}, {3, 12}, {3, 13}, {3, 14},
                    {12, 1}, {12, 2}, {12, 3}, {12, 12}, {12, 13}, {12, 14}, {13, 1}, {13, 2}, {13, 3},
                    {13, 12}, {13, 13}, {13, 14}, {14, 1}, {14, 2}, {14, 3}, {14, 12}, {14, 13}, {14, 14}};

                config.casillaCorona = new int[][][]{
                    {{4, 1}, {4, 2}, {4, 3}, {4, 4}, {4, 5}, {4, 6}, {4, 7}, {4, 8}, {4, 9}, {4, 10}, {4, 11}, {4, 12}, {4, 13}, {4, 14}},
                    {{1, 11}, {2, 11}, {3, 11}, {4, 11}, {5, 11}, {6, 11}, {7, 11}, {8, 11}, {9, 11}, {10, 11}, {11, 11}, {12, 11}, {13, 11}, {14, 11}},
                    {{11, 1}, {11, 2}, {11, 3}, {11, 4}, {11, 5}, {11, 6}, {11, 7}, {11, 8}, {11, 9}, {11, 10}, {11, 11}, {11, 12}, {11, 13}, {11, 14}},
                    {{1, 4}, {2, 4}, {3, 4}, {4, 4}, {5, 4}, {6, 4}, {7, 4}, {8, 4}, {9, 4}, {10, 4}, {11, 4}, {12, 4}, {13, 4}, {14, 4}}};

                config.jugador1 = new int[]{1, 1, 1};
                config.jugador2 = new int[]{2, 2, 2};
                config.jugador3 = new int[]{3, 3, 3};
                config.jugador4 = new int[]{4, 4, 4};

                config.coronaciones = new int[]{2, 3, 4, 5};
                config.dobleSalto = true;
                config.tablero = new int[config.disposicion.length][config.disposicion[0].length];
                for (int i = 0; i < config.tablero.length; i++) {
                    for (int j = 0; j < config.tablero[i].length; j++) {
                        config.tablero[i][j] = config.disposicion[i][j] % 1000;
                    }
                }
                return config;

            case 24: // Shatranj
                piezasBlancas = new int[][][]{
                    {{2, 1}, {3, 1}, {6, 2}, {21, 1}, {100, 1}, {6, 2}, {3, 1}, {2, 1}}
                };
                piezasNegras = piezasBlancas;

                config.dobleSalto = false;
                config.coronaciones = new int[]{21};
                break;

            case MODO_PERSONALIZADO:
                if (personalizado == null) {
                    throw new IllegalStateException("No hay un tablero personalizado cargado.");
                }
                config = personalizado.aConfiguracion();
                break;

            default:
                throw new IllegalArgumentException("Modo no válido: " + modo);
        }

        if (config.disposicion != null) {
            tablero = copiarDisposicion(config.disposicion);
            tamanioTablero = tablero.length;
            columnasTablero = tablero[0].length;
            filasecundaria = false;
            piezasPrincipales = false;
        } else {
            tamanioTablero = piezasBlancas[0].length;
            columnasTablero = tamanioTablero;
            tablero = new int[tamanioTablero][tamanioTablero];
        }

        int[][] filasBlancas = Piezas.resolver(piezasBlancas);
        int[][] filasNegras = Piezas.resolver(piezasNegras);
        int codigoPeonBlanco = Piezas.codigo(peonesBlancas[0], peonesBlancas[1]);
        int codigoPeonNegro = Piezas.codigo(peonesNegras[0], peonesNegras[1]);

        if (filasecundaria) {

            for (int i = 0; i < tamanioTablero; i++) {

                tablero[filasNegras.length][i] = -codigoPeonNegro;

                tablero[tamanioTablero - (1 + filasBlancas.length)][i] = codigoPeonBlanco;
            }
        }

        if (piezasPrincipales) {

            for (int i = 0; i < filasNegras.length; i++) {
                for (int j = 0; j < tamanioTablero; j++) {
                    tablero[i][j] = -filasNegras[i][j];
                }
            }

            for (int i = 0; i < filasBlancas.length; i++) {
                for (int j = 0; j < tamanioTablero; j++) {
                    tablero[tamanioTablero - (i + 1)][j] = filasBlancas[i][j];
                }
            }
        }

        colocarVacias(tablero, config);
        TableroLogica.expandirDragones(tablero);

        if (config.cementerio && !esCasillaVacia(config, tamanioTablero / 2 - 1, columnasTablero / 2 - 1)) {
            tablero[tamanioTablero / 2 - 1][columnasTablero / 2 - 1] = -TableroLogica.ID_LAPIDA;
        }

        if (config.muros) {
            colocarMuros(tablero, 1 + rand.nextInt(5), rand, config);
        }

        TableroLogica validacion = new TableroLogica();
        validacion.establecerCasillasGanadoras(config.casillaGanadora, config.casillaGanadoraBlanca,
                config.casillaGanadoraNegra, tamanioTablero, columnasTablero);
        validacion.establecerCasillasVacias(config.casillaVacia, tablero.length, tablero[0].length);
        validacion.establecerCasillasTablas(config.casillaTablas, config.casillaTablasBlanca,
                config.casillaTablasNegra, tamanioTablero, columnasTablero);

        TableroLogica.validarCasillasGanadoras(config.casillaRio, tamanioTablero, columnasTablero);
        TableroLogica.validarCasillasGanadoras(config.casillaPalacioBlanca, tamanioTablero, columnasTablero);
        TableroLogica.validarCasillasGanadoras(config.casillaPalacioNegra, tamanioTablero, columnasTablero);

        config.tablero = tablero;
        config.coronaciones = limpiarCoronaciones(config.coronaciones);

        return config;
    }

    private static void colocarVacias(int[][] tablero, ConfiguracionJuego config) {
        if (config.casillaVacia == null) {
            return;
        }
        int filas = tablero.length;
        int cols = tablero[0].length;
        TableroLogica.validarCasillasGanadoras(config.casillaVacia, filas, cols);
        int[][][] especiales = {config.casillaGanadora, config.casillaGanadoraBlanca, config.casillaGanadoraNegra,
            config.casillaTablas, config.casillaTablasBlanca, config.casillaTablasNegra, config.casillaRio,
            config.casillaPalacioBlanca, config.casillaPalacioNegra};
        for (int[] c : config.casillaVacia) {
            for (int[][] lista : especiales) {
                if (lista == null) {
                    continue;
                }
                for (int[] o : lista) {
                    if (o[0] == c[0] && o[1] == c[1]) {
                        throw new IllegalArgumentException("La casilla {" + c[0] + ", " + c[1]
                                + "} no puede ser vacía y especial a la vez");
                    }
                }
            }
            int p = tablero[c[0] - 1][c[1] - 1];
            if (p != 0) {
                throw new IllegalArgumentException("La casilla vacía {" + c[0] + ", " + c[1] + "} tiene una pieza");
            }
        }
    }

    private static boolean esCasillaVacia(ConfiguracionJuego config, int fila, int col) {
        if (config.casillaVacia != null) {
            for (int[] c : config.casillaVacia) {
                if (c[0] - 1 == fila && c[1] - 1 == col) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int[][] copiarDisposicion(int[][] origen) {
        int filas = origen.length;
        if (filas < 2) {
            throw new IllegalArgumentException("disposicion debe tener al menos 2 filas");
        }
        if (origen[0] == null || origen[0].length < 2) {
            throw new IllegalArgumentException("disposicion debe tener al menos 2 columnas");
        }
        int cols = origen[0].length;
        int[][] copia = new int[filas][];
        for (int i = 0; i < filas; i++) {
            if (origen[i] == null || origen[i].length != cols) {
                throw new IllegalArgumentException("Todas las filas de disposicion deben tener el mismo ancho: la fila "
                        + (i + 1) + " tiene " + (origen[i] == null ? 0 : origen[i].length) + " columnas y la fila 1 tiene " + cols);
            }
            copia[i] = origen[i].clone();
        }
        return copia;
    }

    public static void colocarMuros(int[][] tablero, int cantidad, java.util.Random rand, ConfiguracionJuego config) {
        java.util.List<int[]> libres = new java.util.ArrayList<>();
        for (int i = 0; i < tablero.length; i++) {
            for (int j = 0; j < tablero[i].length; j++) {
                if (tablero[i][j] == 0 && !esCasillaVacia(config, i, j)) {
                    libres.add(new int[]{i, j});
                }
            }
        }
        java.util.Collections.shuffle(libres, rand);
        for (int k = 0; k < cantidad && k < libres.size(); k++) {
            int[] c = libres.get(k);
            tablero[c[0]][c[1]] = TableroLogica.ID_MURO;
        }
    }

    private int[][][] generarFila960(int[][][] piezas) {

        int[][] fila = new int[8][];
        java.util.Random rand = new java.util.Random();

        java.util.List<Integer> posicionesLibres
                = new java.util.ArrayList<>(
                        java.util.Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7)
                );

        int posAlfil1 = rand.nextInt(4) * 2;
        int posAlfil2 = rand.nextInt(4) * 2 + 1;

        fila[posAlfil1] = piezas[0][2];
        fila[posAlfil2] = piezas[0][2];

        posicionesLibres.remove(Integer.valueOf(posAlfil1));
        posicionesLibres.remove(Integer.valueOf(posAlfil2));

        int posDama = posicionesLibres.remove(
                rand.nextInt(posicionesLibres.size())
        );

        fila[posDama] = piezas[0][3];

        for (int i = 0; i < 2; i++) {

            int posCaballo = posicionesLibres.remove(
                    rand.nextInt(posicionesLibres.size())
            );

            fila[posCaballo] = piezas[0][1];
        }

        java.util.Collections.sort(posicionesLibres);

        fila[posicionesLibres.get(0)] = piezas[0][0];
        fila[posicionesLibres.get(1)] = piezas[0][4];
        fila[posicionesLibres.get(2)] = piezas[0][0];

        return new int[][][]{fila};
    }

    private static final int[] IDS_MODO = {
        1, 2, 3, 4, 5, 6, 7,
        8, 9, 10, 11, 12, 13, 14,
        15, 16, 17, 18, 19, 20, 21, 22, 23
    };

    private static final String[] NOMBRES_MODO = {
        "Standard",
        "Xiangqi",
        "All Pieces",
        "Fairy",
        "Chess 960",
        "Fairy Chess 960",
        "Duck Chess",
        "Amazona Infectada",
        "Mimic",
        "Doblete",
        "Hidra",
        "Damas",
        "Triple",
        "Cementerio",
        "6x6",
        "Muros",
        "Rey de la colina",
        "4x4",
        "Carrera de reyes",
        "Ultimate Chaos",
        "Tamerlán",
        "Courier",
        "Multijugador",
        "Personalizado"
    };

    public static boolean esMultijugador(int modo) {
        try {
            return new ModosJuego().gameMode(modo).multiJugador;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static String nombreModo(int modo) {
        for (int i = 0; i < IDS_MODO.length; i++) {
            if (IDS_MODO[i] == modo) {
                return NOMBRES_MODO[i];
            }
        }
        return "este modo";
    }

    public static String nombreDeVariante(String variante) {
        if (variante == null || variante.isBlank() || variante.equalsIgnoreCase("Unknown")) {
            return "";
        }
        return switch (variante.toLowerCase()) {

            case "Standard" ->
                "standard";
            case "Xiangqi" ->
                "xiangqi";
            case "All Pieces" ->
                "allpieces";
            case "Fairy" ->
                "fairy";
            case "Chess 960" ->
                "chess960";
            case "Fairy Chess 960" ->
                "fairychess960";
            case "Duck Chess" ->
                "duck";
            case "Amazona Infectada" ->
                "amazoninfection";
            case "Mimic" ->
                "mimic";
            case "Doblete" ->
                "doblete";
            case "Hidra" ->
                "hidra";
            case "Damas" ->
                "damas";
            case "Triple" ->
                "triple";
            case "Cementerio" ->
                "cementerio";
            case "6x6" ->
                "6x6";
            case "Muros" ->
                "muros";
            case "Rey de la colina" ->
                "kingofthehill";
            case "4x4" ->
                "4x4";
            case "Carrera de reyes" ->
                "race";
            case "Ultimate Chaos" ->
                "ultimatechaos";
            case "Tamerlán" ->
                "tamerlan";
            case "Courier" ->
                "courier";

            default ->
                variante;
        };
    }
}
