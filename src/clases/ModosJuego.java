package clases;

public class ModosJuego {

    /*
     1= Peón
     2= Torre
     3= Caballo
     4= Alfil
     5= Dama
     6= Elefante
     7= Campeón
     8= Centauro
     9= Cañón
     10= Amazona
     100= Rey
     */
    public int[][] gameMode(int modo) {

        int[] piezas = null;
        int tamanioTablero = 8; // default
        int[][] tablero;

        boolean filaPeon = true;
        boolean piezasPrincipales = true;

        switch (modo) {

            case 1: // Tradicional
                piezas = new int[]{2, 3, 4, 5, 100, 4, 3, 2};
                //piezas = new int[]{2, 0, 0, 0, 100, 0, 0, 2}; // Prueba de enroques
                tamanioTablero = piezas.length;
                break;

            case 2: // Chino
                piezas = new int[]{2, 3, 6, 5, 100, 6, 3, 2};
                tamanioTablero = piezas.length;
                break;

            case 3: // All pieces
                piezas = new int[]{2, 9, 3, 6, 4, 8, 7, 10, 100, 7, 8, 4, 6, 3, 9, 2};
                tamanioTablero = piezas.length;
                break;

            case 4: // Fairy
                piezas = new int[]{9, 8, 6, 7, 100, 6, 8, 9};
                tamanioTablero = piezas.length;
                break;

            case 100: // Modo prueba, seleccionar donde queda cada pieza
                tablero = new int[8][8];

                tablero[3][3] = -10;
                tablero[3][4] = -99;
                tablero[4][3] = 10;
                tablero[4][4] = 99;
                tablero[0][7] = -100;
                tablero[7][0] = 100;

                filaPeon = false;
                piezasPrincipales = false;
                return tablero;

            default:
                throw new IllegalArgumentException("Modo no válido");
        }

        tablero = new int[tamanioTablero][tamanioTablero];

        if (filaPeon) {
            for (int i = 0; i < tamanioTablero; i++) {
                tablero[1][i] = -1;
                tablero[tamanioTablero - 2][i] = 1;
            }
        }

        if (piezasPrincipales && piezas != null) {
            for (int i = 0; i < tamanioTablero; i++) {
                tablero[0][i] = -piezas[i];
                tablero[tamanioTablero - 1][i] = piezas[i];
            }
        }

        return tablero;
    }
}
