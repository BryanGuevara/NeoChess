package ventana;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;

final class TextoAjustado extends JComponent {

    private static final int SEGURIDAD = 4;
    private static final int SANGRIA_VINETA = 14;

    private final List<String> lineas = new ArrayList<>();
    private final Font fuente;
    private final Color color;
    private final boolean vineta;
    private final int sangria;
    private final int altoLinea;
    private final int ascent;
    private final int arriba;

    TextoAjustado(String texto, Font fuente, Color color, int ancho, boolean vineta, int arriba, int abajo) {
        this.fuente = fuente;
        this.color = color;
        this.vineta = vineta;
        this.sangria = vineta ? SANGRIA_VINETA : 0;
        this.arriba = arriba;
        FontMetrics fm = new JLabel().getFontMetrics(fuente);
        this.altoLinea = Math.round(fm.getHeight() * 1.12f);
        this.ascent = fm.getAscent();
        ajustar(texto == null ? "" : texto, fm, ancho - sangria - SEGURIDAD);
        int alto = arriba + lineas.size() * altoLinea + abajo;
        Dimension d = new Dimension(ancho, alto);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        setAlignmentX(LEFT_ALIGNMENT);
        setOpaque(false);
    }

    private void ajustar(String texto, FontMetrics fm, int ancho) {
        for (String parrafo : texto.split("\n", -1)) {
            if (parrafo.isBlank()) {
                lineas.add("");
                continue;
            }
            StringBuilder actual = new StringBuilder();
            for (String palabra : parrafo.split(" ")) {
                if (palabra.isEmpty()) {
                    continue;
                }
                if (actual.length() == 0) {
                    actual.append(palabra);
                } else if (fm.stringWidth(actual + " " + palabra) <= ancho) {
                    actual.append(' ').append(palabra);
                } else {
                    lineas.add(actual.toString());
                    actual = new StringBuilder(palabra);
                }
            }
            if (actual.length() > 0) {
                lineas.add(actual.toString());
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.g2(g);
        g2.setFont(fuente);
        g2.setColor(color);
        int y = arriba + ascent;
        for (int i = 0; i < lineas.size(); i++) {
            if (vineta && i == 0) {
                g2.drawString("•", 0, y);
            }
            g2.drawString(lineas.get(i), sangria, y);
            y += altoLinea;
        }
        g2.dispose();
    }
}
