package ventana;

import clases.Tema;
import clases.Temas;
import clases.Imagenes;
import clases.Insignias;
import clases.Pieza;
import clases.Piezas;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class PanelCoronacion extends JDialog {

    private static final int COLUMNAS_MAX = 6;
    private static final int TAM_BOTON = 76;
    private static final int TAM_ICONO = 60;
    private static final int FILAS_VISIBLES_MAX = 4;

    private int elegido;

    private PanelCoronacion(Window dueno, int[] ids, boolean negras, int porDefecto) {
        super(dueno, "Coronación", ModalityType.APPLICATION_MODAL);
        this.elegido = porDefecto;

        setUndecorated(true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        Tema tema = Temas.actual();

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBackground(tema.superficie());
        raiz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tema.acento(), 2),
                BorderFactory.createEmptyBorder(10, 12, 12, 12)));

        JLabel titulo = new JLabel("Elige la pieza de coronación", SwingConstants.CENTER);
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        titulo.setForeground(tema.texto());
        raiz.add(titulo, BorderLayout.NORTH);

        int columnas = Math.min(ids.length, COLUMNAS_MAX);
        int filas = (int) Math.ceil(ids.length / (double) columnas);

        JPanel rejilla = new JPanel(new GridLayout(0, columnas, 6, 6));
        rejilla.setBackground(tema.superficie());
        for (int id : ids) {
            rejilla.add(crearBoton(id, negras, tema));
        }

        JScrollPane scroll = new JScrollPane(rejilla,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(tema.superficie());
        scroll.getVerticalScrollBar().setUnitIncrement(TAM_BOTON);
        int ancho = columnas * (TAM_BOTON + 6) + (filas > FILAS_VISIBLES_MAX ? 20 : 0);
        int alto = Math.min(filas, FILAS_VISIBLES_MAX) * (TAM_BOTON + 6);
        scroll.setPreferredSize(new Dimension(ancho, alto));
        raiz.add(scroll, BorderLayout.CENTER);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(dueno);
    }

    private JButton crearBoton(int id, boolean negras, Tema tema) {
        Pieza pieza = Piezas.get(id);
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(TAM_BOTON, TAM_BOTON));
        b.setFocusPainted(false);
        b.setBackground(tema.colorPrimario());
        b.setBorder(BorderFactory.createLineBorder(tema.borde(), 1));
        b.setToolTipText(pieza != null ? pieza.getNombre() : String.valueOf(id));

        try {
            BufferedImage img = Insignias.propia(Imagenes.cargar(pieza.getImg(negras)), negras ? -pieza.getId() : pieza.getId());
            Image escalada = img.getScaledInstance(TAM_ICONO, TAM_ICONO, Image.SCALE_SMOOTH);
            b.setIcon(new ImageIcon(escalada));
        } catch (Exception e) {
            b.setText(pieza != null ? pieza.getNombre() : String.valueOf(id));
            b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        }

        b.addActionListener(e -> {
            elegido = id;
            dispose();
        });
        return b;
    }

    public static int elegir(Component padre, int[] ids, boolean negras) {
        if (ids == null || ids.length == 0) {
            return 5;
        }
        if (ids.length == 1) {
            return ids[0];
        }
        int porDefecto = ids[0];
        for (int id : ids) {
            if (id == 5) {
                porDefecto = 5;
            }
        }
        Window dueno = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        if (dueno == null && padre instanceof Window w) {
            dueno = w;
        }
        PanelCoronacion panel = new PanelCoronacion(dueno, ids, negras, porDefecto);
        panel.setVisible(true);
        return panel.elegido;
    }
}
