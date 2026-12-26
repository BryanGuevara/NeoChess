package ventana;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager2;
import java.awt.LayoutManager;

final class DisposicionJuego implements LayoutManager2 {

    interface Oyente {

        void modoCambiado(boolean inferior);
    }

    private static final int MARGEN = 8;
    private static final double FRACCION_MINIMA_LATERAL = 0.5;
    private static final double VENTAJA_PARA_CAMBIAR = 1.10;

    private final Component tablero;
    private final Component info;
    private final int anchoLateral;
    private final int altoInferiorMinimo;
    private final int altoInferiorMaximo;
    private final double fraccionInferior;
    private final Oyente oyente;
    private boolean inferior;
    private boolean permitirInferior = true;

    DisposicionJuego(Component tablero, Component info, int anchoLateral,
            int altoInferiorMinimo, int altoInferiorMaximo, double fraccionInferior, Oyente oyente) {
        this.tablero = tablero;
        this.info = info;
        this.anchoLateral = anchoLateral;
        this.altoInferiorMinimo = altoInferiorMinimo;
        this.altoInferiorMaximo = altoInferiorMaximo;
        this.fraccionInferior = fraccionInferior;
        this.oyente = oyente;
    }

    boolean esInferior() {
        return inferior;
    }

    DisposicionJuego permitirInferior(boolean permitir) {
        this.permitirInferior = permitir;
        return this;
    }

    @Override
    public void addLayoutComponent(String nombre, Component c) {
    }

    @Override
    public void addLayoutComponent(Component c, Object restriccion) {
    }

    @Override
    public void removeLayoutComponent(Component c) {
    }

    @Override
    public Dimension preferredLayoutSize(Container p) {
        return new Dimension(900, 600);
    }

    @Override
    public Dimension minimumLayoutSize(Container p) {
        return new Dimension(400, 300);
    }

    @Override
    public Dimension maximumLayoutSize(Container p) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public float getLayoutAlignmentX(Container p) {
        return 0.5f;
    }

    @Override
    public float getLayoutAlignmentY(Container p) {
        return 0.5f;
    }

    @Override
    public void invalidateLayout(Container p) {
    }

    private static int acotar(int valor, int minimo, int maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private static int lado(int ancho, int alto, int filas, int columnas, int extraAncho, int extraAlto) {
        int porAncho = (ancho - extraAncho) / columnas;
        int porAlto = (alto - extraAlto) / filas;
        return Math.max(1, Math.min(porAncho, porAlto));
    }

    @Override
    public void layoutContainer(Container p) {
        Insets in = p.getInsets();
        int ancho = p.getWidth() - in.left - in.right - 2 * MARGEN;
        int alto = p.getHeight() - in.top - in.bottom - 2 * MARGEN;
        if (ancho <= 0 || alto <= 0) {
            return;
        }

        int filas = 8;
        int columnas = 8;
        LayoutManager lm = tablero instanceof Container ? ((Container) tablero).getLayout() : null;
        if (lm instanceof CuadriculaCuadrada) {
            filas = ((CuadriculaCuadrada) lm).filas();
            columnas = ((CuadriculaCuadrada) lm).columnas();
        }
        Insets bi = tablero instanceof Container ? ((Container) tablero).getInsets() : new Insets(0, 0, 0, 0);
        int extraAncho = bi.left + bi.right;
        int extraAlto = bi.top + bi.bottom;

        int minimoLateral = (int) Math.round(anchoLateral * FRACCION_MINIMA_LATERAL);
        int necesario = ((alto - extraAlto) / filas) * columnas + extraAncho;
        int anchoInfo = acotar(ancho - MARGEN - necesario, minimoLateral, anchoLateral);
        int ladoLateral = lado(ancho - MARGEN - anchoInfo, alto, filas, columnas, extraAncho, extraAlto);

        int altoInfo = acotar((int) Math.round(alto * fraccionInferior), altoInferiorMinimo, altoInferiorMaximo);
        altoInfo = Math.min(altoInfo, alto / 2);
        int ladoInferior = lado(ancho, alto - MARGEN - altoInfo, filas, columnas, extraAncho, extraAlto);

        boolean nuevo;
        if (!permitirInferior) {
            nuevo = false;
        } else if (inferior) {
            nuevo = !(ladoLateral > ladoInferior * VENTAJA_PARA_CAMBIAR);
        } else {
            nuevo = ladoInferior > ladoLateral * VENTAJA_PARA_CAMBIAR;
        }
        if (nuevo != inferior) {
            inferior = nuevo;
            if (oyente != null) {
                oyente.modoCambiado(inferior);
            }
        }

        if (inferior) {
            int bw = ladoInferior * columnas + extraAncho;
            int bh = ladoInferior * filas + extraAlto;
            int zonaTablero = alto - MARGEN - altoInfo;
            tablero.setBounds(in.left + MARGEN + (ancho - bw) / 2, in.top + MARGEN + (zonaTablero - bh) / 2, bw, bh);
            info.setBounds(in.left + MARGEN, in.top + MARGEN + alto - altoInfo, ancho, altoInfo);
        } else {
            int bw = ladoLateral * columnas + extraAncho;
            int bh = ladoLateral * filas + extraAlto;
            int total = bw + MARGEN + anchoInfo;
            int x = in.left + MARGEN + Math.max(0, (ancho - total) / 2);
            tablero.setBounds(x, in.top + MARGEN + (alto - bh) / 2, bw, bh);
            info.setBounds(x + bw + MARGEN, in.top + MARGEN, anchoInfo, alto);
        }
    }
}
