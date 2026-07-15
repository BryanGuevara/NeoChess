package clases;

public class ModosJuego {

    public static class ConfiguracionJuego {

        public int[][] tablero;
        public boolean permitirEnroque;
        public boolean Duck;
    }

    public ConfiguracionJuego gameMode(int modo) {

        ConfiguracionJuego config = new ConfiguracionJuego();

        int[] piezas = null;
        int tamanioTablero = 8;
        int[][] tablero;
        int piezaSecundaria = 1;

        boolean filasecundaria = true;
        boolean piezasPrincipales = true;

        config.permitirEnroque = false; // por defecto

        switch (modo) {

            case 1: // Tradicional
                piezas = new int[]{2, 3, 4, 5, 100, 4, 3, 2};
                tamanioTablero = piezas.length;
                config.permitirEnroque = true;
                break;

            case 2: // Chino
                piezas = new int[]{9, 3, 6, 5, 100, 6, 3, 9};
                tamanioTablero = piezas.length;
                break;

            case 3: // All pieces (16x16)
                piezas = new int[]{2, 9, 3, 6, 4, 8, 7, 10, 100, 7, 8, 4, 6, 3, 9, 2};
                tamanioTablero = piezas.length;
                break;

            case 4: // Fairy
                piezas = new int[]{9, 8, 6, 10, 100, 6, 8, 9};
                tamanioTablero = piezas.length;
                break;

            case 5: //960
                piezas = generarFila960();
                tamanioTablero = piezas.length;
                config.permitirEnroque = true;
                break;

            case 6: //duck chess
                piezas = new int[]{2, 3, 4, 5, 100, 4, 3, 2};
                tamanioTablero = piezas.length;
                config.Duck = true;
                config.permitirEnroque = true;
                break;

            case 100: // Prueba
                tablero = new int[8][8];
                tablero[7][7] = -100;
                tablero[0][0] = 100;
                tablero[0][3] = 2;
                tablero[1][3] = 2;

                config.tablero = tablero;
                config.permitirEnroque = false;
                filasecundaria = false;
                piezasPrincipales = false;
                return config;

            default:
                throw new IllegalArgumentException("Modo no válido");
        }

        tablero = new int[tamanioTablero][tamanioTablero];

//                tablero[4][4] = 13;
        // =========================
        // PEONES
        // =========================
        if (filasecundaria) {
            for (int i = 0; i < tamanioTablero; i++) {
                tablero[1][i] = -piezaSecundaria;
                tablero[tamanioTablero - 2][i] = piezaSecundaria;
            }
        }

        // =========================
        // PIEZAS PRINCIPALES
        // =========================
        if (piezasPrincipales && piezas != null) {
            for (int i = 0; i < tamanioTablero; i++) {
                tablero[0][i] = -piezas[i];
                tablero[tamanioTablero - 1][i] = piezas[i];
            }
        }

        config.tablero = tablero;
        return config;
    }

    private int[] generarFila960() {
        Integer[] fila = new Integer[8]; // Usamos Integer para manejar nulos inicialmente
        java.util.Random rand = new java.util.Random();
        java.util.List<Integer> posicionesLibres = new java.util.ArrayList<>(java.util.Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7));

        // 1. Colocar Alfiles en colores opuestos
        int posAlfil1 = (rand.nextInt(4) * 2); // Casilla par (0, 2, 4, 6)
        int posAlfil2 = (rand.nextInt(4) * 2) + 1; // Casilla impar (1, 3, 5, 7)
        fila[posAlfil1] = 4; // Alfil
        fila[posAlfil2] = 4;
        posicionesLibres.remove(Integer.valueOf(posAlfil1));
        posicionesLibres.remove(Integer.valueOf(posAlfil2));

        // 2. Colocar la Reina en cualquier sitio libre
        int posReina = posicionesLibres.remove(rand.nextInt(posicionesLibres.size()));
        fila[posReina] = 5;

        // 3. Colocar los Caballos en cualquier sitio libre
        for (int i = 0; i < 2; i++) {
            int posCaballo = posicionesLibres.remove(rand.nextInt(posicionesLibres.size()));
            fila[posCaballo] = 3;
        }

        // 4. Colocar Torres y Rey (El Rey SIEMPRE va entre las Torres)
        // Las posiciones que quedan son 3, se ordenan y se asignan: Torre - Rey - Torre
        java.util.Collections.sort(posicionesLibres);
        fila[posicionesLibres.get(0)] = 2; // Torre
        fila[posicionesLibres.get(1)] = 100; // Rey
        fila[posicionesLibres.get(2)] = 2; // Torre

        // Convertir de Integer[] a int[]
        return java.util.Arrays.stream(fila).mapToInt(Integer::intValue).toArray();
    }
}
