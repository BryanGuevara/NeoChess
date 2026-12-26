package ventana;

import clases.Tema;
import clases.Temas;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Pantalla con barra de carga que se muestra mientras se prepara un tablero. */
final class PantallaCarga extends JPanel {

    private static final long MINIMO_MS = 450;

    private final BufferedImage logo = Ui.cargar("/img/piezas/Madera/peon_blanco.webp");
    private final Timer reloj;
    private String titulo = "";
    private double progreso;
    private boolean terminado;
    private long inicio;
    private Runnable alTerminar;

    PantallaCarga() {
        setOpaque(true);
        reloj = new Timer(16, e -> avanzar());
    }

    void iniciar(String titulo) {
        this.titulo = titulo;
        this.progreso = 0;
        this.terminado = false;
        this.alTerminar = null;
        this.inicio = System.currentTimeMillis();
        reloj.start();
        repaint();
    }

    void completar(Runnable alTerminar) {
        this.alTerminar = alTerminar;
        this.terminado = true;
    }

    private void avanzar() {
        boolean puedeCerrar = terminado && System.currentTimeMillis() - inicio >= MINIMO_MS;
        if (puedeCerrar) {
            progreso += (1.0 - progreso) * 0.25 + 0.004;
            if (progreso >= 0.995) {
                progreso = 1.0;
                reloj.stop();
                repaint();
                Runnable r = alTerminar;
                alTerminar = null;
                if (r != null) {
                    r.run();
                }
                return;
            }
        } else {
            progreso += (0.92 - progreso) * 0.035;
        }
        repaint();
    }

    private String fase() {
        if (progreso < 0.30) {
            return "Preparando el tablero…";
        }
        if (progreso < 0.75) {
            return "Cargando piezas y texturas…";
        }
        return "Casi listo…";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Tema t = Temas.actual();
        Graphics2D g2 = Ui.g2(g);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(t.fondo());
        g2.fillRect(0, 0, w, h);

        int anchoBarra = Math.min(380, w - 80);
        int x = (w - anchoBarra) / 2;
        int y = h / 2 + 30;

        if (logo != null) {
            int lado = 84;
            g2.drawImage(logo, (w - lado) / 2, y - 150, lado, lado, null);
        }
        g2.setFont(Ui.fuente(java.awt.Font.BOLD, 22));
        g2.setColor(t.texto());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(titulo, (w - fm.stringWidth(titulo)) / 2, y - 30);

        g2.setColor(t.borde());
        g2.fillRoundRect(x, y, anchoBarra, 10, 10, 10);
        g2.setColor(t.acento());
        g2.fillRoundRect(x, y, (int) Math.max(10, anchoBarra * progreso), 10, 10, 10);

        g2.setFont(Ui.fuente(java.awt.Font.PLAIN, 13));
        g2.setColor(t.textoSecundario());
        g2.drawString(fase(), x, y + 32);
        String pct = (int) Math.round(progreso * 100) + "%";
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(pct, x + anchoBarra - fm2.stringWidth(pct), y + 32);
        g2.dispose();
    }
}
