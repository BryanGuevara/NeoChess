package ventana;

import clases.Tema;
import clases.Temas;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.swing.JComponent;
import javax.swing.Timer;

/** Tarjeta de un modo: el icono crece y brilla al pasar el mouse. */
final class TarjetaModo extends JComponent {

    static final int ANCHO = 190;
    static final int ALTO = 204;

    private final Modos.Modo modo;
    private final Function<String, BufferedImage> iconos;
    private final Consumer<Modos.Modo> alPulsar;
    private final Predicate<Modos.Modo> seleccionada;
    private float hover;
    private boolean dentro;
    private final Timer animacion;

    TarjetaModo(Modos.Modo modo, Function<String, BufferedImage> iconos, Consumer<Modos.Modo> alPulsar,
            Predicate<Modos.Modo> seleccionada) {
        this.modo = modo;
        this.iconos = iconos;
        this.alPulsar = alPulsar;
        this.seleccionada = seleccionada;
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        setToolTipText(modo.detalle() == null ? modo.nombre() : modo.nombre() + " - " + modo.detalle());

        animacion = new Timer(16, e -> {
            float objetivo = dentro ? 1f : 0f;
            hover += (objetivo - hover) * 0.28f;
            if (Math.abs(objetivo - hover) < 0.01f) {
                hover = objetivo;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                dentro = true;
                animacion.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                dentro = false;
                animacion.start();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (contains(e.getPoint()) && e.getButton() == MouseEvent.BUTTON1) {
                    alPulsar.accept(modo);
                }
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    alPulsar.accept(modo);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Tema t = Temas.actual();
        Graphics2D g2 = Ui.g2(g);
        int w = getWidth();
        int h = getHeight();
        if (seleccionada.test(modo)) {
            g2.setColor(Ui.alfa(t.acento(), 46));
            g2.fillRoundRect(4, 4, w - 8, h - 8, 30, 30);
            g2.setColor(t.acento());
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(4, 4, w - 9, h - 9, 30, 30);
        }
        if (hover > 0.01f) {
            g2.setColor(Ui.alfa(t.acento(), (int) (70 * hover)));
            g2.fillRoundRect(4, 4, w - 8, h - 8, 30, 30);
        }
        if (isFocusOwner()) {
            g2.setColor(t.acento());
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(4, 4, w - 9, h - 9, 30, 30);
        }
        BufferedImage img = iconos.apply(modo.icono());
        int pad = 14;
        if (img != null) {
            double aspecto = (double) img.getHeight() / img.getWidth();
            double escala = 1 + 0.07 * hover;
            int dw = (int) ((w - 2 * pad) * escala);
            int dh = (int) (dw * aspecto);
            int maxAlto = (int) ((h - 2 * pad) * escala);
            if (dh > maxAlto) {
                dh = maxAlto;
                dw = (int) (dh / aspecto);
            }
            g2.drawImage(img, (w - dw) / 2, (h - dh) / 2 - (int) (3 * hover), dw, dh, null);
        } else {
            g2.setColor(t.superficieAlterna());
            g2.fillRoundRect(pad, pad, w - 2 * pad, h - 2 * pad, 22, 22);
            g2.setColor(t.textoSecundario());
            g2.setFont(Ui.fuente(java.awt.Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(modo.nombre(), (w - fm.stringWidth(modo.nombre())) / 2, h / 2);
        }
        g2.dispose();
    }
}
