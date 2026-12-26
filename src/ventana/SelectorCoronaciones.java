package ventana;

import clases.Imagenes;
import clases.Insignias;
import clases.ModosJuego;
import clases.Pieza;
import clases.Piezas;
import clases.Tema;
import clases.Temas;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

public final class SelectorCoronaciones extends JDialog {

    private static final int COLUMNAS = 7;
    private static final int TAM_BOTON = 70;
    private static final int TAM_ICONO = 52;
    private static final int FILAS_VISIBLES = 5;

    private final Map<Integer, JToggleButton> botones = new LinkedHashMap<>();
    private int[] resultado;

    private SelectorCoronaciones(Window dueno, String titulo, int[] disponibles, int[] actuales) {
        super(dueno, titulo, ModalityType.APPLICATION_MODAL);
        Tema tema = Temas.actual();

        JPanel rejilla = new JPanel(new GridLayout(0, COLUMNAS, 6, 6));
        rejilla.setBackground(tema.superficie());
        for (int id : disponibles) {
            JToggleButton b = crearBoton(id, tema);
            botones.put(id, b);
            rejilla.add(b);
        }
        for (int id : actuales) {
            JToggleButton b = botones.get(id);
            if (b != null) {
                b.setSelected(true);
            }
        }
        botones.values().forEach(b -> pintar(b, tema));

        JScrollPane scroll = new JScrollPane(rejilla,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(tema.superficie());
        scroll.getVerticalScrollBar().setUnitIncrement(TAM_BOTON);
        scroll.setPreferredSize(new Dimension(COLUMNAS * (TAM_BOTON + 6) + 20, FILAS_VISIBLES * (TAM_BOTON + 6)));

        JPanel acciones = new JPanel(new GridLayout(2, 2, 8, 8));
        acciones.setBackground(tema.superficie());
        acciones.add(accion("Marcar todas", () -> marcar(true, tema)));
        acciones.add(accion("Desmarcar todas", () -> marcar(false, tema)));
        acciones.add(accion("Aceptar", this::aceptar));
        acciones.add(accion("Cancelar", this::dispose));

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(tema.superficie());
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        raiz.add(scroll, BorderLayout.CENTER);
        raiz.add(acciones, BorderLayout.SOUTH);

        setContentPane(raiz);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(dueno);
    }

    private JToggleButton crearBoton(int id, Tema tema) {
        Pieza pieza = Piezas.get(id);
        JToggleButton b = new JToggleButton();
        b.setPreferredSize(new Dimension(TAM_BOTON, TAM_BOTON));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setToolTipText(pieza.getNombre() + "  -  id " + id);
        try {
            Image img = Insignias.propia(Imagenes.cargar(pieza.getImg(false)), id).getScaledInstance(TAM_ICONO, TAM_ICONO, Image.SCALE_SMOOTH);
            b.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            b.setText(pieza.getNombre());
            b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        }
        b.addActionListener(e -> pintar(b, tema));
        return b;
    }

    private static void pintar(JToggleButton b, Tema tema) {
        b.setBackground(b.isSelected() ? tema.acento() : tema.colorPrimario());
        b.setBorder(BorderFactory.createLineBorder(b.isSelected() ? tema.texto() : tema.borde(), b.isSelected() ? 3 : 1));
    }

    private JButton accion(String texto, Runnable r) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        b.addActionListener(e -> r.run());
        return b;
    }

    private void marcar(boolean valor, Tema tema) {
        for (JToggleButton b : botones.values()) {
            b.setSelected(valor);
            pintar(b, tema);
        }
    }

    private void aceptar() {
        resultado = botones.entrySet().stream()
                .filter(e -> e.getValue().isSelected())
                .mapToInt(Map.Entry::getKey)
                .toArray();
        if (resultado.length == 0) {
            resultado = new int[]{5};
        }
        dispose();
    }

    public static int[] elegir(Component padre, int[] actuales) {
        return elegir(padre, "Piezas de coronación", ModosJuego.todasLasCoronaciones(), actuales);
    }

    public static int[] elegir(Component padre, String titulo, int[] disponibles, int[] actuales) {
        SelectorCoronaciones selector = new SelectorCoronaciones(SwingUtilities.getWindowAncestor(padre), titulo,
                disponibles, actuales);
        selector.setVisible(true);
        return selector.resultado;
    }
}
