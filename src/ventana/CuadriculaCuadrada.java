package ventana;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

final class CuadriculaCuadrada implements LayoutManager {

    private static final int LADO_PREFERIDO = 48;
    private static final int LADO_MINIMO = 12;

    private final int filas;
    private final int columnas;

    CuadriculaCuadrada(int filas, int columnas) {
        this.filas = Math.max(1, filas);
        this.columnas = Math.max(1, columnas);
    }

    int filas() {
        return filas;
    }

    int columnas() {
        return columnas;
    }

    @Override
    public void addLayoutComponent(String nombre, Component c) {
    }

    @Override
    public void removeLayoutComponent(Component c) {
    }

    @Override
    public Dimension preferredLayoutSize(Container p) {
        return tamano(p, LADO_PREFERIDO);
    }

    @Override
    public Dimension minimumLayoutSize(Container p) {
        return tamano(p, LADO_MINIMO);
    }

    private Dimension tamano(Container p, int lado) {
        Insets in = p.getInsets();
        return new Dimension(in.left + in.right + lado * columnas, in.top + in.bottom + lado * filas);
    }

    @Override
    public void layoutContainer(Container p) {
        Insets in = p.getInsets();
        int ancho = p.getWidth() - in.left - in.right;
        int alto = p.getHeight() - in.top - in.bottom;
        int lado = Math.max(1, Math.min(ancho / columnas, alto / filas));
        int x0 = in.left + (ancho - lado * columnas) / 2;
        int y0 = in.top + (alto - lado * filas) / 2;
        Component[] hijos = p.getComponents();
        for (int k = 0; k < hijos.length; k++) {
            int f = k / columnas;
            int c = k % columnas;
            hijos[k].setBounds(x0 + c * lado, y0 + f * lado, lado, lado);
        }
    }
}
