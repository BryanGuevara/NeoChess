package ventana;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

/** FlowLayout que reparte los componentes en varias filas según el ancho disponible. */
final class WrapLayout extends FlowLayout {

    WrapLayout(int alineacion, int hgap, int vgap) {
        super(alineacion, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container destino) {
        return medir(destino);
    }

    @Override
    public Dimension minimumLayoutSize(Container destino) {
        Dimension d = medir(destino);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension medir(Container destino) {
        synchronized (destino.getTreeLock()) {
            Container c = destino;
            while (c.getSize().width == 0 && c.getParent() != null) {
                c = c.getParent();
            }
            int anchoDestino = c.getSize().width;
            if (anchoDestino == 0) {
                anchoDestino = Integer.MAX_VALUE;
            }
            int hgap = getHgap();
            int vgap = getVgap();
            Insets in = destino.getInsets();
            int extra = in.left + in.right + hgap * 2;
            int maxAncho = anchoDestino - extra;
            Dimension dim = new Dimension(0, 0);
            int anchoFila = 0;
            int altoFila = 0;
            for (int i = 0; i < destino.getComponentCount(); i++) {
                Component m = destino.getComponent(i);
                if (!m.isVisible()) {
                    continue;
                }
                Dimension d = m.getPreferredSize();
                if (anchoFila + d.width > maxAncho && anchoFila > 0) {
                    sumarFila(dim, anchoFila, altoFila);
                    anchoFila = 0;
                    altoFila = 0;
                }
                if (anchoFila != 0) {
                    anchoFila += hgap;
                }
                anchoFila += d.width;
                altoFila = Math.max(altoFila, d.height);
            }
            sumarFila(dim, anchoFila, altoFila);
            dim.width += extra;
            dim.height += in.top + in.bottom + vgap * 2;
            return dim;
        }
    }

    private void sumarFila(Dimension dim, int anchoFila, int altoFila) {
        dim.width = Math.max(dim.width, anchoFila);
        if (dim.height > 0) {
            dim.height += getVgap();
        }
        dim.height += altoFila;
    }
}
