package clases;

public class Movimiento {
    public int fromFila, fromCol, toFila, toCol;
    public int promocion = 0;

    public int[] capturadas;

    public int[] ruta;

    public Movimiento(int f1, int c1, int f2, int c2) {
        this.fromFila = f1;
        this.fromCol = c1;
        this.toFila = f2;
        this.toCol = c2;
    }

    public Movimiento(int f1, int c1, int f2, int c2, int promocion) {
        this(f1, c1, f2, c2);
        this.promocion = promocion;
    }
}