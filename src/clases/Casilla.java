package clases;

import javax.swing.JButton;

public class Casilla extends JButton {
    public int fila;
    public int col;
    public boolean seleccionada = false;

    public Casilla(int fila, int col) {
        this.fila = fila;
        this.col = col;
        this.setOpaque(true);
        this.setBorderPainted(false);
    }
}