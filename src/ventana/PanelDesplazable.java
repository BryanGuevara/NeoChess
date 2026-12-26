package ventana;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Panel que se ajusta al ancho del visor de un JScrollPane (solo hay scroll vertical). */
final class PanelDesplazable extends JPanel implements Scrollable {

    PanelDesplazable(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                revalidarHijos();
            }
        });
    }

    private void revalidarHijos() {
        for (java.awt.Component c : getComponents()) {
            c.invalidate();
        }
        revalidate();
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return 28;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return Math.max(60, visible.height - 40);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
