package ventana;

import clases.Configuracion;
import clases.Dificultad;
import clases.EstiloNeo;
import clases.Tema;
import clases.Temas;
import clases.Tematizable;
import clases.Estilos;
import clases.Imagenes;
import clases.Insignias;
import clases.Pieza;
import clases.Piezas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;

public class Ajustes extends JFrame implements Tematizable {

    private static final int[] PIEZAS_VISTA = {1, 2, 3, 4, 5, 100};
    private static final int LADO_VISTA = 64;

    private final JComboBox<Tema> comboTema = new JComboBox<>();
    private final JComboBox<String> comboEstilo = new JComboBox<>();
    private final JComboBox<String> comboIA = new JComboBox<>(Configuracion.IAS);
    private final JTextField campoNombre = new JTextField(18);
    private final JPanel seccionJugador = new JPanel(new BorderLayout(8, 8));
    private final JPanel seccionIA = new JPanel(new BorderLayout(8, 8));
    private final JComboBox<Dificultad> comboDificultad = new JComboBox<>(Dificultad.values());
    private final JLabel etiquetaDificultad = new JLabel();
    private final JPanel seccionDificultad = new JPanel(new BorderLayout(8, 8));
    private final JTabbedPane pestanas = new JTabbedPane(JTabbedPane.LEFT);
    private final PanelVista vista = new PanelVista();
    private final JPanel seccionTema = new JPanel(new BorderLayout(8, 8));
    private final JPanel seccionPiezas = new JPanel(new BorderLayout(8, 8));
    private boolean sincronizando;

    public Ajustes() {
        setTitle("Ajustes");
        clases.IconoVentana.aplicarModo(this, 103);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        construirInterfaz();
        JPanel contenido = (JPanel) getContentPane();
        JPanel envoltura = new JPanel(new java.awt.GridBagLayout());
        envoltura.add(contenido, new java.awt.GridBagConstraints());
        setContentPane(envoltura);
        refrescarTema();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setContentPane(raiz);

        JPanel paginaPerfil = nuevaPagina();
        JPanel paginaIA = nuevaPagina();
        JPanel paginaTemas = nuevaPagina();

        campoNombre.setText(Configuracion.nombreJugador());
        JButton guardarNombre = new JButton("Guardar");
        Runnable guardar = () -> {
            String n = campoNombre.getText().trim();
            if (n.isEmpty()) {
                campoNombre.setText(Configuracion.nombreJugador());
            } else {
                Configuracion.establecerNombreJugador(n);
            }
        };
        guardarNombre.addActionListener(e -> guardar.run());
        campoNombre.addActionListener(e -> guardar.run());
        campoNombre.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                guardar.run();
            }
        });
        JPanel filaNombre = new JPanel(new BorderLayout(8, 0));
        filaNombre.add(campoNombre, BorderLayout.CENTER);
        filaNombre.add(guardarNombre, BorderLayout.EAST);
        seccionJugador.add(new JLabel("Tu nombre (se guarda al terminar de escribir)"), BorderLayout.NORTH);
        seccionJugador.add(filaNombre, BorderLayout.CENTER);
        paginaPerfil.add(seccionJugador);

        comboIA.setSelectedItem(Configuracion.ia());
        comboIA.addActionListener(e -> {
            if (comboIA.getSelectedItem() != null) {
                Configuracion.establecerIA((String) comboIA.getSelectedItem());
            }
        });
        seccionIA.add(new JLabel("IA rival (se aplica en la siguiente partida)"), BorderLayout.NORTH);
        seccionIA.add(comboIA, BorderLayout.CENTER);
        paginaIA.add(seccionIA);
        paginaIA.add(javax.swing.Box.createVerticalStrut(12));

        comboDificultad.setSelectedItem(Dificultad.actual());
        describirDificultad(Dificultad.actual());
        comboDificultad.addActionListener(e -> {
            if (comboDificultad.getSelectedItem() instanceof Dificultad) {
                Dificultad elegida = (Dificultad) comboDificultad.getSelectedItem();
                Dificultad.establecer(elegida);
                describirDificultad(elegida);
            }
        });
        JPanel cuerpoDificultad = new JPanel(new BorderLayout(0, 8));
        cuerpoDificultad.add(comboDificultad, BorderLayout.NORTH);
        cuerpoDificultad.add(etiquetaDificultad, BorderLayout.CENTER);
        seccionDificultad.add(new JLabel("Vale para MiniMax y Jazmin (se aplica en la siguiente jugada)"), BorderLayout.NORTH);
        seccionDificultad.add(cuerpoDificultad, BorderLayout.CENTER);
        paginaIA.add(seccionDificultad);

        for (Tema t : Temas.disponibles()) {
            comboTema.addItem(t);
        }
        comboTema.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean seleccionado, boolean foco) {
                String texto = valor instanceof Tema ? ((Tema) valor).nombre() : String.valueOf(valor);
                return super.getListCellRendererComponent(lista, texto, indice, seleccionado, foco);
            }
        });
        comboTema.addActionListener(e -> {
            if (!sincronizando && comboTema.getSelectedItem() instanceof Tema) {
                Tema elegido = (Tema) comboTema.getSelectedItem();
                SwingUtilities.invokeLater(() -> Temas.establecer(elegido));
            }
        });
        seccionTema.add(new JLabel("Aspecto de las ventanas y del tablero"), BorderLayout.NORTH);
        seccionTema.add(comboTema, BorderLayout.CENTER);
        paginaTemas.add(seccionTema);
        paginaTemas.add(javax.swing.Box.createVerticalStrut(12));

        for (String id : Estilos.disponibles()) {
            comboEstilo.addItem(id);
        }
        comboEstilo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean seleccionado, boolean foco) {
                return super.getListCellRendererComponent(lista, Estilos.nombreVisible(String.valueOf(valor)), indice, seleccionado, foco);
            }
        });
        comboEstilo.addActionListener(e -> {
            if (!sincronizando && comboEstilo.getSelectedItem() != null) {
                String elegido = (String) comboEstilo.getSelectedItem();
                SwingUtilities.invokeLater(() -> Temas.establecerEstiloPiezas(elegido));
            }
        });
        JPanel centroPiezas = new JPanel(new BorderLayout(0, 8));
        centroPiezas.add(comboEstilo, BorderLayout.NORTH);
        JPanel contenedorVista = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        contenedorVista.add(vista);
        centroPiezas.add(contenedorVista, BorderLayout.CENTER);
        seccionPiezas.add(new JLabel("Estilo de las piezas"), BorderLayout.NORTH);
        seccionPiezas.add(centroPiezas, BorderLayout.CENTER);
        paginaTemas.add(seccionPiezas);

        pestanas.setFont(pestanas.getFont().deriveFont(Font.BOLD, 14f));
        agregarPestana("Perfil", paginaPerfil);
        agregarPestana("Inteligencias", paginaIA);
        agregarPestana("Temas", paginaTemas);
        raiz.add(pestanas, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton volver = new JButton("Volver");
        volver.addActionListener(e -> Navegacion.volver(this));
        pie.add(volver);
        raiz.add(pie, BorderLayout.SOUTH);
    }

    private JPanel nuevaPagina() {
        JPanel pagina = new JPanel();
        pagina.setLayout(new BoxLayout(pagina, BoxLayout.Y_AXIS));
        return pagina;
    }

    private void agregarPestana(String titulo, JPanel pagina) {
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 4));
        envoltura.add(pagina, BorderLayout.NORTH);
        pestanas.addTab(titulo, envoltura);
    }

    private void describirDificultad(Dificultad d) {
        etiquetaDificultad.setText("<html><body style='width:340px'>" + d.descripcion() + "<br><br>" + d.detalle() + "</body></html>");
    }

    private TitledBorder borde(String titulo) {
        Tema t = Temas.actual();
        TitledBorder b = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(t.borde(), 1), titulo);
        b.setTitleColor(t.texto());
        return b;
    }

    @Override
    public void refrescarTema() {
        sincronizando = true;
        comboTema.setSelectedItem(Temas.actual());
        comboEstilo.setSelectedItem(Estilos.actual());
        sincronizando = false;
        EstiloNeo.aplicarTema(getContentPane());
        pestanas.setBackground(Temas.actual().fondo());
        pestanas.setForeground(Temas.actual().texto());
        seccionJugador.setBorder(BorderFactory.createCompoundBorder(borde("Nombre de jugador"), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        seccionIA.setBorder(BorderFactory.createCompoundBorder(borde("IA rival"), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        seccionDificultad.setBorder(BorderFactory.createCompoundBorder(borde("Dificultad"), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        seccionTema.setBorder(BorderFactory.createCompoundBorder(borde("Tema"), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        seccionPiezas.setBorder(BorderFactory.createCompoundBorder(borde("Piezas"), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        vista.limpiar();
        vista.repaint();
    }

    private static final class PanelVista extends JPanel {

        private final Map<String, Image> cache = new HashMap<>();

        PanelVista() {
            setPreferredSize(new Dimension(PIEZAS_VISTA.length * LADO_VISTA, 2 * LADO_VISTA));
            setOpaque(true);
        }

        void limpiar() {
            cache.clear();
        }

        private Image imagen(Pieza pieza, boolean negra) {
            String clave = Estilos.actual() + ":" + pieza.getId() + ":" + negra;
            Image img = cache.get(clave);
            if (img == null) {
                try {
                    img = Insignias.propia(Imagenes.cargar(pieza.getImg(negra)), negra ? -pieza.getId() : pieza.getId()).getScaledInstance(LADO_VISTA - 8, LADO_VISTA - 8, Image.SCALE_SMOOTH);
                    cache.put(clave, img);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return img;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int fila = 0; fila < 2; fila++) {
                for (int i = 0; i < PIEZAS_VISTA.length; i++) {
                    Color fondo = EstiloNeo.colorCasilla(fila, i);
                    g.setColor(fondo);
                    g.fillRect(i * LADO_VISTA, fila * LADO_VISTA, LADO_VISTA, LADO_VISTA);
                    Pieza pieza = Piezas.get(PIEZAS_VISTA[i]);
                    if (pieza != null) {
                        Image img = imagen(pieza, fila == 1);
                        if (img != null) {
                            g.drawImage(img, i * LADO_VISTA + 4, fila * LADO_VISTA + 4, null);
                        }
                    }
                }
            }
        }
    }
}
