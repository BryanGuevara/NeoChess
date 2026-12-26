package ventana;

import clases.IconoVentana;
import clases.TableroPersonalizado;
import clases.Tematizable;
import javax.swing.JFrame;

public class EditorTablero extends JFrame implements Tematizable {

    private static final long serialVersionUID = 1L;

    private static TableroPersonalizado ultimo;

    private final transient PanelEditor panel;

    public EditorTablero() {
        this(null);
    }

    public EditorTablero(TableroPersonalizado tablero) {
        TableroPersonalizado t = tablero != null ? tablero : (ultimo != null ? ultimo : new TableroPersonalizado());
        ultimo = t;
        panel = new PanelEditor(t);
        setTitle("Tablero personalizado");
        IconoVentana.aplicarModo(this, Modos.EDITOR);
        setContentPane(panel);
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }

    @Override
    public void refrescarTema() {
        panel.refrescarTema();
    }
}
