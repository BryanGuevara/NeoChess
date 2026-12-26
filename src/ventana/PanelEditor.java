package ventana;

import clases.Casilla;
import clases.EstiloNeo;
import clases.IconoPieza;
import clases.Insignias;
import clases.Imagenes;
import clases.ModosJuego;
import clases.Pieza;
import clases.Piezas;
import clases.TableroLogica;
import clases.TableroPersonalizado;
import clases.Temas;
import inteligencia.Carpetas;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import clases.ColorMP;
import clases.ConfigMP;
import clases.DireccionMP;
import clases.ImagenesMP;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

final class PanelEditor extends JLayeredPane {

    private static final long serialVersionUID = 1L;

    private static final int ANCHO_BARRA = 300;
    private static final int LADO_BOTON = 44;
    private static final int LADO_ICONO = 34;
    private static final int[] PLANTILLAS = {1, 2, 3, 4, 7, 12, 15, 16, 17, 18, 19, 21, 22, 23};

    private static final int[] REYES = idsPorCategoria("Rey");
    private static final int[] PIEZAS = idsPorCategoria("Pieza");
    private static final int[] PEONES = idsPorCategoria("Peón", 201);
    private static final int[] VARIANTES = {26, 27, 29, 40};
    private static final int[] BLOQUES = idsPorCategoria("Muro");

    private static int[] idsPorCategoria(String categoria, int... adicionales) {
        java.util.TreeSet<Integer> ids = new java.util.TreeSet<>();
        for (Pieza pieza : Piezas.getAll()) {
            int id = pieza.getId();
            String tipo = pieza.getTipo() == null ? "" : pieza.getTipo();
            if ((id > 100 && id != 200 && id != 201) || tipo.contains("Boss") || !tipo.contains(categoria)) {
                continue;
            }
            if (categoria.equals("Pieza") && (id == 26 || id == 27 || id == 29 || id == 40)) {
                continue;
            }
            if (categoria.equals("Muro") && pieza.getNombre().equalsIgnoreCase("Duck")) {
                continue;
            }
            ids.add(id);
        }
        for (int id : adicionales) {
            ids.add(id);
        }
        return ids.stream().mapToInt(Integer::intValue).toArray();
    }

    private static final Map<Integer, String> NOMBRES_ESPECIALES = Map.of(
            25, "Curier",
            26, "Caballo (variante Xiangqi)",
            27, "Jirafa (variante Tamerlán)",
            29, "Elefante (variante Xiangqi)",
            40, "Unicornio clasico");

    private enum TipoHerramienta {
        PIEZA, ZONA, CORONACION, BORRAR
    }

    private record Herramienta(TipoHerramienta tipo, int valor) {

    }

    private final TableroPersonalizado m;
    private boolean paletaNegras;
    private Herramienta herramienta;
    private boolean gestoGuardado;
    private boolean sincronizando;
    private TableroLogica logicaVista;
    private Casilla[][] casillas;

    private final Deque<TableroPersonalizado> pilaDeshacer = new ArrayDeque<>();
    private final Map<Integer, BufferedImage> cacheImagenes = new HashMap<>();
    private final Map<Integer, IconoPieza> cacheIconos = new HashMap<>();

    private final JPanel contenido = new JPanel(new BorderLayout());
    private final JPanel tableroPanel = new JPanel();
    private final Fantasma fantasma = new Fantasma();
    private final Timer temporizadorValidacion;

    private JButton btnBando;
    private final JComboBox<String> cmbBando = new JComboBox<>();
    private final JPanel tarjetaBando = new JPanel(new java.awt.CardLayout());
    private int jugadorPaleta;
    private boolean actualizandoBando;
    private final Map<String, BufferedImage> cacheImagenesMP = new HashMap<>();
    private final Map<String, IconoPieza> cacheIconosMP = new HashMap<>();
    private JLabel lblBando;
    private JButton btnBorrar;
    private final Map<Integer, JButton> botonesPieza = new LinkedHashMap<>();
    private final Map<JButton, Herramienta> herramientas = new LinkedHashMap<>();
    private final JPanel panelZonas = new JPanel(new GridLayout(0, 2, 4, 4));
    private final Map<JPanel, String> secciones = new LinkedHashMap<>();

    private final JTextField txtNombre = new JTextField();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Occidental (casillas)", "Oriental (líneas)", "Damas"});
    private final JSpinner spnFilas = new JSpinner(new SpinnerNumberModel(8, TableroPersonalizado.LADO_MIN, TableroPersonalizado.LADO_MAX, 1));
    private final JSpinner spnColumnas = new JSpinner(new SpinnerNumberModel(8, TableroPersonalizado.LADO_MIN, TableroPersonalizado.LADO_MAX, 1));
    private final JCheckBox chkEnroque = new JCheckBox("Enroque");
    private final JCheckBox chkMuros = new JCheckBox("Muros aleatorios");
    private final JCheckBox chkDuck = new JCheckBox("Duck (pato)");
    private final JCheckBox chkVoladoras = new JCheckBox("Piezas voladoras");
    private final JCheckBox chkSinJaques = new JCheckBox("Sin jaques");
    private final JCheckBox chkAhogado = new JCheckBox("Ahogado = jaque mate");
    private final JCheckBox chkPerpetuo = new JCheckBox("Jaque perpetuo pierde");
    private final JCheckBox chkDobleSalto = new JCheckBox("Doble salto de peón");
    private final JCheckBox chkInverso = new JCheckBox("Colores invertidos");
    private final JCheckBox chkMultijugador = new JCheckBox("Multijugador (vs IA)");
    private final JPanel panelMP = new JPanel();
    private final JComboBox<Integer> cmbJugadores = new JComboBox<>(new Integer[]{3, 4, 5, 6, 7, 8, 9, 10});
    private java.awt.Component seccionMP;
    private java.awt.Component separadorMP;
    private final JPanel panelReglas = new JPanel(new GridLayout(0, 2, 6, 2));
    private final JPanel panelDamas = new JPanel(new GridLayout(0, 5, 4, 4));
    private final Map<JPanel, int[]> seccionesPiezas = new LinkedHashMap<>();
    private final JPanel panelCoronaciones = new JPanel(new BorderLayout(0, 6));
    private final JLabel lblCoronaciones = new JLabel();
    private final JPanel botonesCoronacion = new JPanel(new GridLayout(1, 0, 4, 0));
    private JButton btnCoronacion;
    private JButton btnPalacio;
    private JButton btnVoladoras;
    private final JComboBox<String> cmbPlantilla = new JComboBox<>();
    private final JTextArea estado = new JTextArea(6, 20);
    private JButton btnDeshacer;
    private JButton btnJugar;
    private JPanel panelFin;
    private final List<JButton> botonesAccion = new ArrayList<>();

    PanelEditor(TableroPersonalizado modelo) {
        this.m = modelo;
        setOpaque(true);

        temporizadorValidacion = new Timer(250, e -> actualizarEstado());
        temporizadorValidacion.setRepeats(false);

        contenido.add(construirBarra(), BorderLayout.WEST);
        contenido.add(construirCentro(), BorderLayout.CENTER);
        add(contenido, DEFAULT_LAYER);
        add(fantasma, DRAG_LAYER);

        instalarAtajos();
        sincronizarControles();
        reconstruirTablero();
        actualizarPaletaZonas();
        actualizarPaletaPiezas();
        actualizarSeleccion();
        aplicarTema();
        actualizarEstado();
    }

    @Override
    public void doLayout() {
        contenido.setBounds(0, 0, getWidth(), getHeight());
        fantasma.setBounds(0, 0, getWidth(), getHeight());
    }

    @Override
    public Dimension getPreferredSize() {
        return contenido.getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(700, 480);
    }

    private JScrollPane construirBarra() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        btnBando = new JButton("Negras");
        btnBando.setFocusable(false);
        btnBando.setToolTipText("Cambia entre las piezas blancas y las negras");
        btnBando.addActionListener(e -> {
            paletaNegras = !paletaNegras;
            actualizarPaletaPiezas();
        });
        lblBando = new JLabel(" ");
        lblBando.setFont(EstiloNeo.FUENTE_MARCADOR);

        btnBorrar = crearBotonPaleta(new Herramienta(TipoHerramienta.BORRAR, 0), "Borrador: quita la pieza (o la casilla especial) de cada casilla que toques");
        btnBorrar.setText("Borrador");
        btnBorrar.setPreferredSize(new Dimension(100, 34));

        cmbBando.setFocusable(false);
        cmbBando.setToolTipText("Jugador (color) al que pertenecen las piezas que colocas");
        cmbBando.addActionListener(e -> {
            if (actualizandoBando || cmbBando.getSelectedIndex() < 0) {
                return;
            }
            jugadorPaleta = cmbBando.getSelectedIndex();
            actualizarPaletaPiezas();
        });
        tarjetaBando.add(btnBando, "bando");
        tarjetaBando.add(cmbBando, "colores");
        JPanel fila = new JPanel(new GridLayout(1, 2, 6, 0));
        fila.add(tarjetaBando);
        fila.add(btnBorrar);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        limitarAlto(fila, 36);
        barra.add(fila);
        barra.add(Box.createVerticalStrut(4));
        lblBando.setAlignmentX(Component.LEFT_ALIGNMENT);
        barra.add(lblBando);
        barra.add(Box.createVerticalStrut(6));

        panelDamas.setAlignmentX(Component.LEFT_ALIGNMENT);
        secciones.put(panelDamas, "Damas");
        panelDamas.setVisible(false);
        barra.add(panelDamas);
        barra.add(seccionPiezas("Reyes", REYES));
        barra.add(Box.createVerticalStrut(6));
        barra.add(seccionPiezas("Piezas", PIEZAS));
        barra.add(Box.createVerticalStrut(6));
        barra.add(seccionPiezas("Peones", PEONES));
        barra.add(Box.createVerticalStrut(6));
        barra.add(seccionPiezas("Variantes de movimiento", VARIANTES));
        barra.add(Box.createVerticalStrut(6));
        List<Integer> especiales = new ArrayList<>();
        for (int id = 202; id <= 300; id++) {
            if (TableroPersonalizado.idPermitido(id) && !(id > 289 && id < 300)) {
                especiales.add(id);
            }
        }
        barra.add(seccionPiezas("Peones especiales", especiales.stream().mapToInt(Integer::intValue).toArray()));
        barra.add(Box.createVerticalStrut(6));
        barra.add(seccionPiezas("Muro", BLOQUES));
        barra.add(Box.createVerticalStrut(6));
        barra.add(Box.createVerticalStrut(6));

        panelZonas.setAlignmentX(Component.LEFT_ALIGNMENT);
        secciones.put(panelZonas, "Casillas especiales");
        barra.add(panelZonas);
        barra.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(barra, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(ANCHO_BARRA, 100));
        scroll.setMinimumSize(new Dimension(ANCHO_BARRA, 100));
        return scroll;
    }

    private static void limitarAlto(JComponent c, int alto) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
    }

    private JPanel seccionPiezas(String titulo, int[] ids) {
        JPanel p = new JPanel(new GridLayout(0, 5, 4, 4));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int id : ids) {
            Pieza info = Piezas.get(id);
            if (info == null) {
                continue;
            }
            String nombre = NOMBRES_ESPECIALES.getOrDefault(id, info.getNombre());
            String notacion = info.getNotacion();
            String tip = nombre + (notacion == null || notacion.isEmpty() ? "" : " (" + notacion + ")");
            JButton b = crearBotonPaleta(new Herramienta(TipoHerramienta.PIEZA, id), tip);
            b.setPreferredSize(new Dimension(LADO_BOTON, LADO_BOTON));
            botonesPieza.put(id, b);
            p.add(b);
        }

        int filas = (int) Math.ceil(ids.length / 5.0);
        limitarAlto(p, filas * LADO_BOTON + (filas - 1) * 4 + 28);
        secciones.put(p, titulo);
        seccionesPiezas.put(p, ids);
        return p;
    }

    private JButton crearBotonPaleta(Herramienta h, String tooltip) {
        JButton b = new JButton();
        b.setFocusable(false);
        b.setMargin(new Insets(2, 2, 2, 2));
        b.setToolTipText(tooltip);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        herramientas.put(b, h);
        MouseAdapter ma = ratonPaleta(h);
        b.addMouseListener(ma);
        b.addMouseMotionListener(ma);
        return b;
    }

    private JComponent construirCentro() {
        JPanel centro = new JPanel();
        JScrollPane cfg = new JScrollPane(construirConfiguracion(), JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cfg.setBorder(BorderFactory.createEmptyBorder());
        cfg.getVerticalScrollBar().setUnitIncrement(16);
        JPanel columna = new JPanel(new BorderLayout());
        columna.setOpaque(false);
        columna.add(cfg, BorderLayout.CENTER);
        columna.add(panelFin, BorderLayout.SOUTH);
        centro.setLayout(new DisposicionEditor(tableroPanel, columna));
        centro.add(tableroPanel);
        centro.add(columna);
        return centro;
    }

    private static final class DisposicionEditor implements LayoutManager {

        private static final int MARGEN = 8;
        private static final int ANCHO_CFG = 350;
        private final Component tablero;
        private final Component cfg;

        DisposicionEditor(Component tablero, Component cfg) {
            this.tablero = tablero;
            this.cfg = cfg;
        }

        @Override
        public void addLayoutComponent(String n, Component c) {
        }

        @Override
        public void removeLayoutComponent(Component c) {
        }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            return new Dimension(ANCHO_CFG + 400, 500);
        }

        @Override
        public Dimension minimumLayoutSize(Container p) {
            return new Dimension(ANCHO_CFG + 150, 300);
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
            LayoutManager lm = ((Container) tablero).getLayout();
            if (lm instanceof CuadriculaCuadrada) {
                filas = ((CuadriculaCuadrada) lm).filas();
                columnas = ((CuadriculaCuadrada) lm).columnas();
            }
            Insets bi = ((Container) tablero).getInsets();
            int anchoCfg = Math.min(ANCHO_CFG, ancho / 2);
            int zona = ancho - anchoCfg - MARGEN;
            int lado = Math.max(1, Math.min((zona - bi.left - bi.right) / columnas, (alto - bi.top - bi.bottom) / filas));
            int bw = lado * columnas + bi.left + bi.right;
            int bh = lado * filas + bi.top + bi.bottom;
            int x = in.left + MARGEN + Math.max(0, (zona - bw) / 2);
            tablero.setBounds(x, in.top + MARGEN + (alto - bh) / 2, bw, bh);
            cfg.setBounds(in.left + MARGEN + zona + MARGEN, in.top + MARGEN, anchoCfg, alto);
        }
    }

    private static final class PanelCfg extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return Math.max(16, r.height - 32);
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

    private JPanel construirConfiguracion() {
        JPanel p = new PanelCfg();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        JPanel tab = new JPanel(new GridLayout(0, 2, 6, 6));
        tab.add(new JLabel("Nombre"));
        tab.add(txtNombre);
        tab.add(new JLabel("Tablero"));
        tab.add(cmbTipo);
        tab.add(new JLabel("Filas"));
        tab.add(spnFilas);
        tab.add(new JLabel("Columnas"));
        tab.add(spnColumnas);
        agregarSeccion(p, "Tablero", tab);

        txtNombre.getDocument().addDocumentListener(new DocumentListener() {
            private void cambio() {
                if (!sincronizando) {
                    m.nombre = txtNombre.getText();
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                cambio();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cambio();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cambio();
            }
        });
        cmbTipo.addActionListener(e -> {
            if (sincronizando) {
                return;
            }
            int nuevo = switch (cmbTipo.getSelectedIndex()) {
                case 1 ->
                    ModosJuego.TABLERO_XIANGQI;
                case 2 ->
                    ModosJuego.TABLERO_DAMAS;
                default ->
                    ModosJuego.TABLERO_OCCIDENTAL;
            };
            if (nuevo == m.tipo) {
                return;
            }
            guardarDeshacer();
            if (m.multijugador && nuevo != ModosJuego.TABLERO_OCCIDENTAL) {
                m.desactivarMultijugador();
                chkMultijugador.setSelected(false);
            }
            m.tipo = nuevo;
            int quitadas = m.quitarZonasIncompatibles();
            int piezasQuitadas = m.ajustarDamas();
            reconstruirTablero();
            actualizarPaletaZonas();
            programarValidacion();
            if (quitadas > 0) {
                estado.setText("Se quitaron " + quitadas + " casillas especiales que no existen en este tipo de tablero (Ctrl+Z para deshacer).");
            }
            avisarQuitadas(piezasQuitadas);
        });
        javax.swing.event.ChangeListener alCambiarTamano = e -> {
            if (sincronizando) {
                return;
            }
            int f = (Integer) spnFilas.getValue();
            int c = (Integer) spnColumnas.getValue();
            if (f == m.filas && c == m.columnas) {
                return;
            }
            guardarDeshacer();
            m.redimensionar(f, c);
            int quitadas = m.ajustarDamas();
            reconstruirTablero();
            programarValidacion();
            avisarQuitadas(quitadas);
        };
        spnFilas.addChangeListener(alCambiarTamano);
        spnColumnas.addChangeListener(alCambiarTamano);

        // --- reglas ---
        JPanel reglas = panelReglas;
        agregarRegla(reglas, chkEnroque, "Permite enrocar: el rey en la 5ª columna de su fila base y las torres en las esquinas.",
                v -> m.enroque = v);
        agregarRegla(reglas, chkMuros, "Al empezar cada partida caen de 1 a 5 muros en casillas libres al azar.",
                v -> m.muros = v);
        agregarRegla(reglas, chkDuck, "Tras cada jugada se mueve un pato que bloquea una casilla (Duck Chess).",
                v -> m.duck = v);
        agregarRegla(reglas, chkVoladoras, "Los reyes no pueden quedar de frente en una columna sin nada en medio (como en Xiangqi).",
                v -> {
                    m.voladoras = v;
                    actualizarBotonesPiezas();
                });
        agregarRegla(reglas, chkSinJaques, "Los jaques no están permitidos.",
                v -> m.sinJaques = v);
        agregarRegla(reglas, chkAhogado, "Quedarse sin jugadas legales cuenta como jaque mate (pierde).",
                v -> m.ahogadoJaque = v);
        agregarRegla(reglas, chkPerpetuo, "Quien da jaque perpetuo (repetición) pierde la partida.",
                v -> m.jaquePerpetuo = v);
        agregarRegla(reglas, chkDobleSalto, "Los peones pueden avanzar dos casillas en su primera jugada.",
                v -> m.dobleSalto = v);
        agregarRegla(reglas, chkInverso, "Intercambia las casillas claras y oscuras.",
                v -> {
                    m.invertir(v);
                    int quitadas = m.ajustarDamas();
                    reconstruirTablero();
                    avisarQuitadas(quitadas);
                });
        agregarRegla(reglas, chkMultijugador, "Partida de 3 a 10 jugadores contra IAs: cada uno con su color, dirección y equipo.",
                v -> {
                    if (v) {
                        m.activarMultijugador();
                    } else {
                        m.desactivarMultijugador();
                    }
                    jugadorPaleta = 0;
                    reconstruirTablero();
                });
        agregarSeccion(p, "Reglas", reglas);

        cmbJugadores.setFocusable(false);
        cmbJugadores.addActionListener(e -> {
            if (sincronizando || !m.multijugador || cmbJugadores.getSelectedItem() == null) {
                return;
            }
            int n = (Integer) cmbJugadores.getSelectedItem();
            if (n == m.mp.jugadores) {
                return;
            }
            guardarDeshacer();
            m.mp.establecerJugadores(n);
            int quitadas = m.quitarPiezasDeJugadoresSobrantes();
            jugadorPaleta = Math.min(jugadorPaleta, n - 1);
            SwingUtilities.invokeLater(() -> {
                actualizarMP();
                refrescarVista();
                programarValidacion();
                if (quitadas > 0) {
                    estado.setText("Se quitaron " + quitadas + " piezas de los jugadores eliminados (Ctrl+Z para deshacer).");
                }
            });
        });
        panelMP.setLayout(new BoxLayout(panelMP, BoxLayout.Y_AXIS));
        int antesMP = p.getComponentCount();
        agregarSeccion(p, "Multijugador", panelMP);
        seccionMP = p.getComponent(antesMP);
        separadorMP = p.getComponent(antesMP + 1);
        seccionMP.setVisible(false);
        separadorMP.setVisible(false);

        panelCoronaciones.add(lblCoronaciones, BorderLayout.CENTER);
        btnCoronacion = accion("<html><center>Coronación</center></html>", "Marca las piezas a las que se puede coronar", this::elegirCoronaciones);
        btnPalacio = accion("<html><center>Piezas en<br>palacio</center></html>", "Marca las piezas que no pueden salir del palacio", this::elegirPalacio);
        btnVoladoras = accion("<html><center>Piezas<br>voladoras</center></html>", "Marca las piezas que no pueden quedar enfrentadas", this::elegirVoladoras);
        for (JButton b : new JButton[]{btnPalacio, btnCoronacion, btnVoladoras}) {
            b.setMargin(new java.awt.Insets(2, 2, 2, 2));
            b.setFont(b.getFont().deriveFont(11f));
        }
        panelCoronaciones.add(botonesCoronacion, BorderLayout.SOUTH);
        actualizarBotonesPiezas();
        agregarSeccion(p, "Coronación", panelCoronaciones);

        // --- plantillas ---
        JPanel pl = new JPanel(new BorderLayout(6, 0));
        for (int id : PLANTILLAS) {
            Modos.Modo modo = Modos.porId(id);
            cmbPlantilla.addItem(modo == null ? ModosJuego.nombreModo(id) : modo.nombre());
        }
        JButton btnPlantilla = new JButton("Cargar");
        btnPlantilla.setToolTipText("Reemplaza el tablero por la posición inicial de un modo existente (Ctrl+Z para deshacer)");
        botonesAccion.add(btnPlantilla);
        btnPlantilla.addActionListener(e -> cargarPlantilla());
        pl.add(cmbPlantilla, BorderLayout.CENTER);
        pl.add(btnPlantilla, BorderLayout.EAST);
        agregarSeccion(p, "Empezar desde un modo existente", pl);

        // --- edición ---
        JPanel ed = new JPanel(new GridLayout(0, 3, 6, 6));
        btnDeshacer = accion("Deshacer", "Deshace el último cambio (Ctrl+Z)", this::deshacer);
        ed.add(btnDeshacer);
        ed.add(accion("Sin piezas", "Deja el tablero sin piezas", () -> {
            guardarDeshacer();
            m.limpiarPiezas();
            refrescarVista();
            programarValidacion();
        }));
        ed.add(accion("Sin casillas", "Quita las casillas especiales", () -> {
            guardarDeshacer();
            m.limpiarZonas();
            refrescarVista();
            programarValidacion();
        }));
        agregarSeccion(p, "Edición", ed);

        // --- archivo ---
        JPanel ar = new JPanel(new GridLayout(1, 3, 6, 0));
        ar.add(accion("Exportar", "Guarda el tablero en un archivo de texto", this::exportar));
        ar.add(accion("Cargar", "Muestra los tableros guardados en la carpeta de tableros", this::cargar));
        ar.add(accion("Importar", "Busca un tablero en otra ubicación y lo copia a la carpeta de tableros", this::importar));
        agregarSeccion(p, "Archivo", ar);

        // --- estado ---
        estado.setEditable(false);
        estado.setLineWrap(true);
        estado.setWrapStyleWord(true);
        estado.setFocusable(false);
        estado.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JScrollPane se = new JScrollPane(estado);
        se.setPreferredSize(new Dimension(200, 110));
        agregarSeccion(p, "Estado", se);

        JPanel fin = new JPanel(new GridLayout(1, 2, 8, 0));
        btnJugar = accion("Jugar", "Prueba este tablero contra la IA", this::jugar);
        fin.add(btnJugar);
        fin.add(accion("Volver", "Vuelve al Lobby", () -> Navegacion.volver(SwingUtilities.getWindowAncestor(this))));
        for (Component c : fin.getComponents()) {
            c.setPreferredSize(new Dimension(100, 38));
        }
        fin.setAlignmentX(Component.LEFT_ALIGNMENT);
        limitarAlto(fin, 40);
        fin.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 6));
        panelFin = fin;
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JButton accion(String texto, String tooltip, Runnable r) {
        JButton b = new JButton(texto);
        b.setFocusable(false);
        b.setToolTipText(tooltip);
        b.addActionListener(e -> r.run());
        botonesAccion.add(b);
        return b;
    }

    private void agregarRegla(JPanel destino, JCheckBox chk, String tooltip, java.util.function.Consumer<Boolean> alCambiar) {
        chk.setToolTipText(tooltip);
        chk.setFocusable(false);
        chk.addActionListener(e -> {
            if (sincronizando) {
                return;
            }
            guardarDeshacer();
            alCambiar.accept(chk.isSelected());
            programarValidacion();
        });
        destino.add(chk);
    }

    private void agregarSeccion(JPanel padre, String titulo, JComponent contenidoSeccion) {
        JPanel s = new JPanel(new BorderLayout());
        s.add(contenidoSeccion, BorderLayout.CENTER);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        secciones.put(s, titulo);
        padre.add(s);
        padre.add(Box.createVerticalStrut(8));
    }

    private void instalarAtajos() {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "deshacer");
        getActionMap().put("deshacer", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                deshacer();
            }
        });
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "soltar");
        getActionMap().put("soltar", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                herramienta = null;
                actualizarSeleccion();
            }
        });
    }

    private void avisarQuitadas(int quitadas) {
        if (quitadas > 0) {
            estado.setText("Se quitaron " + quitadas + " piezas que no se permiten en damas (Ctrl+Z para deshacer).");
        }
    }

    private void elegirCoronaciones() {
        int[] nuevas = SelectorCoronaciones.elegir(this, m.coronaciones);
        if (nuevas == null || java.util.Arrays.equals(nuevas, m.coronaciones)) {
            return;
        }
        guardarDeshacer();
        m.coronaciones = nuevas;
        actualizarCoronaciones();
        programarValidacion();
    }

    private void actualizarBotonesPiezas() {
        botonesCoronacion.removeAll();
        if (m.tipo == ModosJuego.TABLERO_XIANGQI) {
            botonesCoronacion.add(btnPalacio);
        }
        botonesCoronacion.add(btnCoronacion);
        if (m.voladoras) {
            botonesCoronacion.add(btnVoladoras);
        }
        botonesCoronacion.revalidate();
        botonesCoronacion.repaint();
    }

    private static int[] piezasSeleccionables() {
        return java.util.stream.IntStream.rangeClosed(1, 300)
                .filter(TableroPersonalizado::idPermitido)
                .filter(id -> id <= 100 || id >= 200)
                .filter(id -> !Piezas.get(id).getTipo().contains("Muro"))
                .toArray();
    }

    private void elegirPalacio() {
        int[] nuevas = SelectorCoronaciones.elegir(this, "Piezas en palacio", piezasSeleccionables(), m.piezasPalacio);
        if (nuevas == null || java.util.Arrays.equals(nuevas, m.piezasPalacio)) {
            return;
        }
        guardarDeshacer();
        m.piezasPalacio = nuevas;
        programarValidacion();
    }

    private void elegirVoladoras() {
        int[] nuevas = SelectorCoronaciones.elegir(this, "Piezas voladoras", piezasSeleccionables(), m.piezasVoladoras);
        if (nuevas == null || java.util.Arrays.equals(nuevas, m.piezasVoladoras)) {
            return;
        }
        guardarDeshacer();
        m.piezasVoladoras = nuevas;
        programarValidacion();
    }

    private void actualizarCoronaciones() {
        String nombres = java.util.Arrays.stream(m.coronaciones)
                .mapToObj(id -> NOMBRES_ESPECIALES.getOrDefault(id, Piezas.get(id).getNombre()))
                .collect(java.util.stream.Collectors.joining(", "));
        lblCoronaciones.setText("<html><body style='width:230px'>"
                + (m.coronaciones.length > 6 ? m.coronaciones.length + " piezas marcadas" : nombres) + "</body></html>");
        lblCoronaciones.setToolTipText(nombres);
    }

    private void filtrarPorTipo() {
        actualizarCoronaciones();
        actualizarBotonesPiezas();
        panelCoronaciones.getParent().setVisible(!m.esDamas());
        boolean damas = m.esDamas();
        for (Map.Entry<JPanel, int[]> e : seccionesPiezas.entrySet()) {
            e.getKey().setVisible(!damas);
        }
        panelDamas.setVisible(damas);
        if (damas) {
            panelDamas.add(botonesPieza.get(11));
            panelDamas.add(botonesPieza.get(12));
            limitarAlto(panelDamas, 80);
        } else {
            for (Map.Entry<JPanel, int[]> e : seccionesPiezas.entrySet()) {
                for (int id : e.getValue()) {
                    JButton b = botonesPieza.get(id);
                    if (b != null) {
                        e.getKey().add(b);
                    }
                }
            }
        }
        panelZonas.setVisible(!damas);
        panelReglas.removeAll();
        if (!damas) {
            for (JCheckBox chk : new JCheckBox[]{chkEnroque, chkMuros, chkDuck, chkVoladoras,
                chkSinJaques, chkAhogado, chkPerpetuo, chkDobleSalto}) {
                panelReglas.add(chk);
            }
        }
        panelReglas.add(chkInverso);
        if (m.tipo == ModosJuego.TABLERO_OCCIDENTAL) {
            panelReglas.add(chkMultijugador);
        }
        actualizarMP();
        if (damas && herramienta != null && herramienta.tipo() == TipoHerramienta.PIEZA
                && !TableroPersonalizado.esPiezaDamas(herramienta.valor())) {
            herramienta = null;
            actualizarSeleccion();
        }
        revalidate();
        repaint();
    }

    private void reconstruirTablero() {
        filtrarPorTipo();
        tableroPanel.removeAll();
        tableroPanel.setLayout(new CuadriculaCuadrada(m.filas, m.columnas));
        casillas = new Casilla[m.filas][m.columnas];
        for (int i = 0; i < m.filas; i++) {
            for (int j = 0; j < m.columnas; j++) {
                Casilla c = new Casilla(i, j);
                EstiloNeo.configurarTablero(c, m.tipo, m.filas, m.columnas);
                c.inversa = m.inverso;
                EstiloNeo.decorar(c, m.filas);
                EstiloNeo.estilizarCasilla(c);
                c.addMouseListener(ratonCasilla);
                c.addMouseMotionListener(ratonCasilla);
                casillas[i][j] = c;
                tableroPanel.add(c);
            }
        }
        refrescarVista();
        actualizarPaletaPiezas();
        tableroPanel.revalidate();
        tableroPanel.repaint();
    }

    private void refrescarVista() {
        try {
            logicaVista = m.crearLogica();
        } catch (RuntimeException e) {
            logicaVista = new TableroLogica();
            logicaVista.establecerCasillasVacias(m.aConfiguracion().casillaVacia, m.filas, m.columnas);
        }
        for (int i = 0; i < m.filas; i++) {
            for (int j = 0; j < m.columnas; j++) {
                pintarCasilla(i, j);
            }
        }
    }

    private static Color mezcla(Color a, Color b, double t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private Color tinteZona(int zona) {
        Color tinte;
        switch (zona) {
            case TableroPersonalizado.Z_RIO:
                tinte = new Color(70, 140, 225);
                break;
            case TableroPersonalizado.Z_PALACIO_BLANCO:
                tinte = new Color(255, 255, 255);
                break;
            case TableroPersonalizado.Z_PALACIO_NEGRO:
                tinte = new Color(25, 25, 25);
                break;
            default:
                return null;
        }
        return mezcla(EstiloNeo.casillaClara(), tinte, 0.5);
    }

    /**
     * Muestra u oculta el menú de jugadores y lo reconstruye con la
     * configuración actual.
     */
    private void actualizarMP() {
        boolean mp = m.multijugador;
        if (seccionMP != null) {
            seccionMP.setVisible(mp);
            separadorMP.setVisible(mp);
        }
        actualizarPaletaZonas();
        if (!mp) {
            panelMP.removeAll();
            return;
        }
        cacheImagenesMP.clear();
        cacheIconosMP.clear();
        boolean previo = sincronizando;
        sincronizando = true;
        panelMP.removeAll();
        ConfigMP cfg = m.mp;
        cfg.corregir();

        JPanel cantidad = new JPanel(new GridLayout(1, 2, 6, 0));
        cantidad.add(new JLabel("Cantidad de jugadores"));
        cmbJugadores.setSelectedItem(cfg.jugadores);
        cantidad.add(cmbJugadores);
        cantidad.setAlignmentX(Component.LEFT_ALIGNMENT);
        limitarAlto(cantidad, 30);
        panelMP.add(cantidad);
        panelMP.add(Box.createVerticalStrut(6));

        String[] equipos = new String[cfg.jugadores];
        for (int e = 0; e < equipos.length; e++) {
            equipos[e] = "Equipo " + (e + 1);
        }
        for (int k = 0; k < cfg.jugadores; k++) {
            final int jugador = k;
            JPanel fila = new JPanel(new GridLayout(0, 2, 6, 4));
            fila.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(cfg.colores[k].color, 2),
                    "Jugador " + (k + 1) + " - " + (cfg.tipos[k].esIA() ? cfg.tipos[k].nombre : "Jugador")));

            JComboBox<ColorMP> cmbColor = new JComboBox<>();
            for (ColorMP c : ColorMP.values()) {
                if (cfg.colorLibre(c, k)) {
                    cmbColor.addItem(c);
                }
            }
            cmbColor.setSelectedItem(cfg.colores[k]);
            cmbColor.addActionListener(e -> {
                if (sincronizando || cmbColor.getSelectedItem() == null || cmbColor.getSelectedItem() == cfg.colores[jugador]) {
                    return;
                }
                guardarDeshacer();
                m.mp.colores[jugador] = (ColorMP) cmbColor.getSelectedItem();
                SwingUtilities.invokeLater(() -> {
                    actualizarMP();
                    actualizarPaletaPiezas();
                    refrescarVista();
                    programarValidacion();
                });
            });

            JComboBox<DireccionMP> cmbDir = new JComboBox<>(DireccionMP.values());
            cmbDir.setSelectedItem(cfg.direcciones[k]);
            cmbDir.addActionListener(e -> {
                if (sincronizando || cmbDir.getSelectedItem() == cfg.direcciones[jugador]) {
                    return;
                }
                guardarDeshacer();
                m.mp.direcciones[jugador] = (DireccionMP) cmbDir.getSelectedItem();
                programarValidacion();
            });

            JComboBox<String> cmbEquipo = new JComboBox<>(equipos);
            cmbEquipo.setSelectedIndex(Math.max(0, Math.min(cfg.equipos[k] - 1, equipos.length - 1)));
            cmbEquipo.addActionListener(e -> {
                if (sincronizando || cmbEquipo.getSelectedIndex() + 1 == cfg.equipos[jugador]) {
                    return;
                }
                guardarDeshacer();
                m.mp.equipos[jugador] = cmbEquipo.getSelectedIndex() + 1;
                programarValidacion();
            });
            for (JComboBox<?> cb : new JComboBox<?>[]{cmbColor, cmbDir, cmbEquipo}) {
                cb.setFocusable(false);
            }
            fila.add(new JLabel("Color"));
            fila.add(cmbColor);
            fila.add(new JLabel("Dirección"));
            fila.add(cmbDir);
            fila.add(new JLabel("Equipo"));
            fila.add(cmbEquipo);
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelMP.add(fila);
            panelMP.add(Box.createVerticalStrut(4));
        }
        EstiloNeo.aplicarTema(panelMP);
        sincronizando = previo;
        panelMP.revalidate();
        panelMP.repaint();
    }

    private void pintarCasilla(int i, int j) {
        Casilla c = casillas[i][j];
        EstiloNeo.fondoNormal(c);
        if (m.tipo == ModosJuego.TABLERO_XIANGQI) {
            EstiloNeo.configurarXiangqi(c, logicaVista);
            Color tinte = tinteZona(m.zonas[i][j]);
            if (tinte != null) {
                c.resalte = tinte;
            }
        }
        c.marco = logicaVista.marcoMeta(i, j);
        c.contornoVacia = true;
        java.util.List<Color> marcas = new java.util.ArrayList<>();
        for (int k = 0; m.multijugador && k < m.mp.jugadores; k++) {
            if ((m.coronacionMP[i][j] & (1 << k)) != 0) {
                marcas.add(m.mp.colores[k].color);
            }
        }
        c.coronaciones = marcas.isEmpty() ? null : marcas;
        EstiloNeo.configurarVacias(c, logicaVista);
        int p = m.piezas[i][j];
        if (m.multijugador && p != 0 && m.duenos[i][j] > 0 && m.duenos[i][j] <= m.mp.jugadores) {
            c.setIcon(iconoMP(p, m.duenos[i][j] - 1));
            c.insignias = TableroLogica.insignias(p);
            c.insigniaNegra = false;
            c.repaint();
            return;
        }
        c.setIcon(p == 0 ? null : iconoTablero(p));
        c.insignias = TableroLogica.insignias(p);
        c.insigniaNegra = p < 0;
        c.repaint();
    }

    private IconoPieza iconoTablero(int pieza) {
        IconoPieza icono = cacheIconos.get(pieza);
        if (icono == null) {
            BufferedImage img = imagenPieza(Math.abs(pieza), pieza < 0);
            if (img == null) {
                return null;
            }
            icono = new IconoPieza(img);
            cacheIconos.put(pieza, icono);
        }
        return icono;
    }

    private BufferedImage imagenPieza(int id, boolean negra) {
        int clave = id * 2 + (negra ? 1 : 0);
        if (cacheImagenes.containsKey(clave)) {
            return cacheImagenes.get(clave);
        }
        BufferedImage img = null;
        try {
            Pieza p = Piezas.get(id);
            if (p != null) {
                img = Imagenes.cargarPieza(p.getImg(negra), false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        cacheImagenes.put(clave, img);
        return img;
    }

    private IconoPieza iconoMP(int id, int jugador) {
        String clave = id + "|" + jugador + "|" + m.mp.colores[jugador].name();
        IconoPieza icono = cacheIconosMP.get(clave);
        if (icono == null) {
            BufferedImage img = imagenPiezaMP(id, m.mp.colores[jugador]);
            if (img == null) {
                return null;
            }
            icono = new IconoPieza(img);
            cacheIconosMP.put(clave, icono);
        }
        return icono;
    }

    private BufferedImage imagenPiezaMP(int id, ColorMP color) {
        if (id == TableroLogica.ID_MURO) {
            return imagenPieza(id, false);
        }
        String clave = id + "|" + color.name();
        if (cacheImagenesMP.containsKey(clave)) {
            return cacheImagenesMP.get(clave);
        }
        BufferedImage img = null;
        try {
            img = ImagenesMP.pieza(id, color);
        } catch (Exception e) {
            img = imagenPieza(id, false);
        }
        cacheImagenesMP.put(clave, img);
        return img;
    }

    private BufferedImage conInsignia(BufferedImage img, int id, boolean negra) {
        return Insignias.sobre(img, TableroLogica.insignias(id), negra);
    }

    private void actualizarPaletaPiezas() {
        boolean mp = m.multijugador;
        ((java.awt.CardLayout) tarjetaBando.getLayout()).show(tarjetaBando, mp ? "colores" : "bando");
        if (mp) {
            jugadorPaleta = Math.max(0, Math.min(jugadorPaleta, m.mp.jugadores - 1));
            actualizandoBando = true;
            cmbBando.removeAllItems();
            for (int k = 0; k < m.mp.jugadores; k++) {
                cmbBando.addItem(m.mp.colores[k].nombre + " (J" + (k + 1) + ")");
            }
            cmbBando.setSelectedIndex(jugadorPaleta);
            actualizandoBando = false;
            lblBando.setText("Colocando piezas del jugador " + (jugadorPaleta + 1) + " (" + m.mp.colores[jugadorPaleta].nombre + ")");
        } else {
            btnBando.setText(paletaNegras ? "Blancas" : "Negras");
            lblBando.setText(paletaNegras ? "Mostrando piezas negras" : "Mostrando piezas blancas");
        }
        for (Map.Entry<Integer, JButton> e : botonesPieza.entrySet()) {
            int id = e.getKey();
            JButton b = e.getValue();
            BufferedImage img = mp ? imagenPiezaMP(id, m.mp.colores[jugadorPaleta])
                    : imagenPieza(id, paletaNegras && id != TableroLogica.ID_MURO);
            if (img != null) {
                b.setIcon(new ImageIcon(Ui.escalar(conInsignia(img, id, !mp && paletaNegras), LADO_ICONO)));
                b.setText(null);
            } else {
                Pieza p = Piezas.get(id);
                b.setIcon(null);
                b.setText(p == null ? String.valueOf(id) : p.getNotacion());
            }
        }
    }

    private void actualizarPaletaZonas() {
        panelZonas.removeAll();
        herramientas.keySet().removeIf(b -> b.getClientProperty("zona") != null);
        int[] zonas = m.multijugador ? new int[]{TableroPersonalizado.Z_VACIA}
                : m.tipo == ModosJuego.TABLERO_XIANGQI
                        ? new int[]{TableroPersonalizado.Z_RIO, TableroPersonalizado.Z_PALACIO_BLANCO, TableroPersonalizado.Z_PALACIO_NEGRO,
                    TableroPersonalizado.Z_VACIA}
                : new int[]{TableroPersonalizado.Z_VICTORIA_BLANCAS, TableroPersonalizado.Z_VICTORIA_NEGRAS, TableroPersonalizado.Z_VICTORIA_AMBOS,
                    TableroPersonalizado.Z_TABLAS_BLANCAS, TableroPersonalizado.Z_TABLAS_NEGRAS, TableroPersonalizado.Z_TABLAS_AMBOS,
                    TableroPersonalizado.Z_VACIA};
        for (int z : zonas) {
            JButton b = crearBotonPaleta(new Herramienta(TipoHerramienta.ZONA, z), descripcionZona(z));
            b.putClientProperty("zona", z);
            b.setIcon(new IconoZona(z));
            b.setText("<html><center>" + etiquetaZona(z) + "</center></html>");
            b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            b.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
            b.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
            b.setPreferredSize(new Dimension(110, 70));
            panelZonas.add(b);
        }
        int jugadores = m.multijugador ? m.mp.jugadores : 0;
        for (int k = 0; k < jugadores; k++) {
            String color = m.mp.colores[k].nombre;
            JButton b = crearBotonPaleta(new Herramienta(TipoHerramienta.CORONACION, k),
                    "Los peones del jugador " + (k + 1) + " (" + color + ") coronan al llegar a esta casilla");
            b.putClientProperty("zona", TableroPersonalizado.Z_NINGUNA);
            BufferedImage muestra = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = muestra.createGraphics();
            g.setColor(m.mp.colores[k].color);
            g.fillRect(2, 2, 20, 20);
            g.dispose();
            b.setIcon(new ImageIcon(muestra));
            b.setText("<html><center>Corona<br>J" + (k + 1) + " " + color + "</center></html>");
            b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            b.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
            b.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
            b.setPreferredSize(new Dimension(110, 70));
            panelZonas.add(b);
        }
        int filas = (zonas.length + jugadores + 1) / 2;
        limitarAlto(panelZonas, filas * 70 + (filas - 1) * 4 + 28);
        secciones.put(panelZonas, m.tipo == ModosJuego.TABLERO_XIANGQI ? "Casillas del tablero chino" : "Casillas especiales");
        if (herramienta != null && herramienta.tipo() == TipoHerramienta.ZONA
                && !TableroPersonalizado.zonaCompatible(herramienta.valor(), m.tipo)) {
            herramienta = null;
        }
        if (herramienta != null && herramienta.tipo() == TipoHerramienta.CORONACION && herramienta.valor() >= jugadores) {
            herramienta = null;
        }
        if (herramienta != null && herramienta.tipo() == TipoHerramienta.ZONA && m.multijugador
                && herramienta.valor() != TableroPersonalizado.Z_VACIA) {
            herramienta = null;
        }
        estilizarSecciones();
        actualizarSeleccion();
        panelZonas.revalidate();
        panelZonas.repaint();
    }

    private static String etiquetaZona(int z) {
        switch (z) {
            case TableroPersonalizado.Z_VICTORIA_BLANCAS:
                return "Victoria<br>blancas";
            case TableroPersonalizado.Z_VICTORIA_NEGRAS:
                return "Victoria<br>negras";
            case TableroPersonalizado.Z_VICTORIA_AMBOS:
                return "Victoria<br>ambos";
            case TableroPersonalizado.Z_TABLAS_BLANCAS:
                return "Tablas<br>blancas";
            case TableroPersonalizado.Z_TABLAS_NEGRAS:
                return "Tablas<br>negras";
            case TableroPersonalizado.Z_TABLAS_AMBOS:
                return "Tablas<br>ambos";
            case TableroPersonalizado.Z_RIO:
                return "Río";
            case TableroPersonalizado.Z_VACIA:
                return "Vacía";
            case TableroPersonalizado.Z_PALACIO_BLANCO:
                return "Palacio<br>blanco";
            default:
                return "Palacio<br>negro";
        }
    }

    private static String descripcionZona(int z) {
        switch (z) {
            case TableroPersonalizado.Z_VICTORIA_BLANCAS:
                return "Si un rey blanco llega a esta casilla, ganan las blancas";
            case TableroPersonalizado.Z_VICTORIA_NEGRAS:
                return "Si un rey negro llega a esta casilla, ganan las negras";
            case TableroPersonalizado.Z_VICTORIA_AMBOS:
                return "Gana el bando cuyo rey llegue a esta casilla";
            case TableroPersonalizado.Z_TABLAS_BLANCAS:
                return "Si un rey blanco llega a esta casilla, es tablas";
            case TableroPersonalizado.Z_TABLAS_NEGRAS:
                return "Si un rey negro llega a esta casilla, es tablas";
            case TableroPersonalizado.Z_TABLAS_AMBOS:
                return "Si cualquier rey llega a esta casilla, es tablas";
            case TableroPersonalizado.Z_VACIA:
                return "Hueco: la casilla no existe, no se puede ocupar ni atravesar";
            case TableroPersonalizado.Z_RIO:
                return "Casilla del río (las líneas verticales se interrumpen)";
            case TableroPersonalizado.Z_PALACIO_BLANCO:
                return "Palacio de las blancas (un 3x3 dibuja las diagonales)";
            default:
                return "Palacio de las negras (un 3x3 dibuja las diagonales)";
        }
    }

    private void actualizarSeleccion() {
        Color acento = Temas.actual().acento();
        Color base = Temas.actual().superficie();
        for (Map.Entry<JButton, Herramienta> e : herramientas.entrySet()) {
            JButton b = e.getKey();
            boolean sel = e.getValue().equals(herramienta);
            b.setBackground(sel ? mezcla(base, acento, 0.45) : base);
            b.setBorder(sel ? BorderFactory.createLineBorder(acento, 3) : BorderFactory.createLineBorder(Temas.actual().borde(), 1));
        }
        Cursor cursor = herramienta != null ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR) : Cursor.getDefaultCursor();
        tableroPanel.setCursor(cursor);
        if (casillas != null) {
            for (Casilla[] fila : casillas) {
                for (Casilla c : fila) {
                    c.setCursor(cursor);
                }
            }
        }
    }

    // --------------------------------------------------------- herramientas
    private void aplicarHerramienta(Herramienta h, int i, int j) {
        switch (h.tipo()) {
            case PIEZA: {
                int id = h.valor();
                if (m.esDamas() && (!TableroPersonalizado.esPiezaDamas(id) || !m.esOscura(i, j))) {
                    break;
                }
                if (m.zonas[i][j] == TableroPersonalizado.Z_VACIA) {
                    break;
                }
                if (m.multijugador) {
                    int dueno = id == TableroLogica.ID_MURO ? 0 : jugadorPaleta + 1;
                    if (m.piezas[i][j] != id || m.duenos[i][j] != dueno) {
                        guardarDeshacerGesto();
                        m.piezas[i][j] = id;
                        m.duenos[i][j] = dueno;
                        pintarCasilla(i, j);
                    }
                    break;
                }
                int valor = (paletaNegras && id != TableroLogica.ID_MURO) ? -id : id;
                if (m.piezas[i][j] != valor) {
                    guardarDeshacerGesto();
                    m.piezas[i][j] = valor;
                    pintarCasilla(i, j);
                }
                break;
            }
            case ZONA: {
                if (TableroPersonalizado.zonaCompatible(h.valor(), m.tipo) && m.zonas[i][j] != h.valor()) {
                    guardarDeshacerGesto();
                    m.zonas[i][j] = h.valor();
                    if (h.valor() == TableroPersonalizado.Z_VACIA) {
                        m.piezas[i][j] = 0;
                        m.duenos[i][j] = 0;
                        m.coronacionMP[i][j] = 0;
                    }
                    refrescarVista();
                }
                break;
            }
            case CORONACION: {
                int bit = 1 << h.valor();
                if (m.multijugador && m.zonas[i][j] != TableroPersonalizado.Z_VACIA && (m.coronacionMP[i][j] & bit) == 0) {
                    guardarDeshacerGesto();
                    m.coronacionMP[i][j] |= bit;
                    pintarCasilla(i, j);
                }
                break;
            }
            default:
                borrarCelda(i, j);
                break;
        }
    }

    private void borrarCelda(int i, int j) {
        if (m.piezas[i][j] != 0) {
            guardarDeshacerGesto();
            m.piezas[i][j] = 0;
            m.duenos[i][j] = 0;
            pintarCasilla(i, j);
        } else if (m.coronacionMP[i][j] != 0) {
            guardarDeshacerGesto();
            m.coronacionMP[i][j] = 0;
            pintarCasilla(i, j);
        } else if (m.zonas[i][j] != TableroPersonalizado.Z_NINGUNA) {
            guardarDeshacerGesto();
            m.zonas[i][j] = TableroPersonalizado.Z_NINGUNA;
            refrescarVista();
        }
    }

    // ---------------------------------------------------------- arrastre
    private int[] celdaBajo(MouseEvent e) {
        Point p = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), tableroPanel);
        Component c = tableroPanel.getComponentAt(p);
        if (c instanceof Casilla && p.x >= 0 && p.y >= 0 && p.x < tableroPanel.getWidth() && p.y < tableroPanel.getHeight()) {
            Casilla casilla = (Casilla) c;
            return new int[]{casilla.fila, casilla.col};
        }
        return null;
    }

    private int ladoFantasma() {
        if (casillas != null && casillas.length > 0 && casillas[0][0].getWidth() > 0) {
            return Math.max(24, Math.min(72, casillas[0][0].getWidth()));
        }
        return 48;
    }

    private void moverFantasma(MouseEvent e) {
        fantasma.mover(SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), this));
    }

    private BufferedImage imagenDeHerramienta(Herramienta h) {
        if (h.tipo() == TipoHerramienta.PIEZA) {
            if (m.multijugador) {
                return conInsignia(imagenPiezaMP(h.valor(), m.mp.colores[jugadorPaleta]), h.valor(), false);
            }
            return conInsignia(imagenPieza(h.valor(), paletaNegras && h.valor() != TableroLogica.ID_MURO), h.valor(), paletaNegras);
        }
        if (h.tipo() == TipoHerramienta.ZONA) {
            BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = Ui.g2(img.getGraphics());
            new IconoZona(h.valor(), 64).paintIcon(this, g, 0, 0);
            g.dispose();
            return img;
        }
        return null;
    }

    private MouseAdapter ratonPaleta(Herramienta h) {
        return new MouseAdapter() {
            private Point inicio;
            private boolean arrastre;
            private Herramienta previa;

            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                inicio = e.getPoint();
                arrastre = false;
                previa = herramienta;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (inicio == null || h.tipo() == TipoHerramienta.BORRAR) {
                    return;
                }
                if (!arrastre && inicio.distance(e.getPoint()) > 5) {
                    BufferedImage img = imagenDeHerramienta(h);
                    if (img != null) {
                        arrastre = true;
                        fantasma.mostrar(img, ladoFantasma());
                    }
                }
                if (arrastre) {
                    moverFantasma(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (inicio == null) {
                    return;
                }
                if (arrastre) {
                    fantasma.ocultar();
                    int[] celda = celdaBajo(e);
                    if (celda != null) {
                        gestoGuardado = false;
                        aplicarHerramienta(h, celda[0], celda[1]);
                        programarValidacion();
                    }
                } else {
                    herramienta = h.equals(previa) ? null : h;
                    actualizarSeleccion();
                }
                inicio = null;
                arrastre = false;
            }
        };
    }

    private final MouseAdapter ratonCasilla = new MouseAdapter() {
        private boolean borrando;
        private boolean moviendo;
        private boolean arrastrando;
        private int[] origen;
        private int[] ultima;
        private Point inicio;

        private boolean igual(int[] a, int[] b) {
            return a != null && b != null && a[0] == b[0] && a[1] == b[1];
        }

        @Override
        public void mousePressed(MouseEvent e) {
            Casilla c = (Casilla) e.getSource();
            gestoGuardado = false;
            ultima = new int[]{c.fila, c.col};
            borrando = false;
            moviendo = false;
            arrastrando = false;
            if (SwingUtilities.isRightMouseButton(e)) {
                borrando = true;
                borrarCelda(c.fila, c.col);
                programarValidacion();
                return;
            }
            if (!SwingUtilities.isLeftMouseButton(e)) {
                return;
            }
            if (herramienta != null) {
                aplicarHerramienta(herramienta, c.fila, c.col);
                programarValidacion();
            } else if (m.piezas[c.fila][c.col] != 0) {
                moviendo = true;
                origen = new int[]{c.fila, c.col};
                inicio = e.getPoint();
            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (moviendo) {
                if (!arrastrando && inicio.distance(e.getPoint()) > 5) {
                    int p = m.piezas[origen[0]][origen[1]];
                    BufferedImage img = imagenPieza(Math.abs(p), p < 0);
                    if (img != null) {
                        arrastrando = true;
                        fantasma.mostrar(conInsignia(img, Math.abs(p), p < 0), ladoFantasma());
                    }
                }
                if (arrastrando) {
                    moverFantasma(e);
                }
                return;
            }
            int[] celda = celdaBajo(e);
            if (celda == null || igual(celda, ultima)) {
                return;
            }
            ultima = celda;
            if (borrando) {
                borrarCelda(celda[0], celda[1]);
                programarValidacion();
            } else if (herramienta != null) {
                aplicarHerramienta(herramienta, celda[0], celda[1]);
                programarValidacion();
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (moviendo && arrastrando) {
                fantasma.ocultar();
                int pieza = m.piezas[origen[0]][origen[1]];
                int[] destino = celdaBajo(e);
                if (destino == null || (!igual(destino, origen) && m.zonas[destino[0]][destino[1]] != TableroPersonalizado.Z_VACIA
                        && (!m.esDamas() || m.esOscura(destino[0], destino[1])))) {
                    gestoGuardado = false;
                    guardarDeshacerGesto();
                    m.piezas[origen[0]][origen[1]] = 0;
                    pintarCasilla(origen[0], origen[1]);
                    if (destino != null) {
                        m.piezas[destino[0]][destino[1]] = pieza;
                        pintarCasilla(destino[0], destino[1]);
                    }
                    programarValidacion();
                }
            }
            moviendo = false;
            arrastrando = false;
            borrando = false;
        }
    };

    // ------------------------------------------------------------ deshacer
    private void guardarDeshacer() {
        pilaDeshacer.push(m.copiar());
        while (pilaDeshacer.size() > 60) {
            pilaDeshacer.removeLast();
        }
        btnDeshacer.setEnabled(true);
    }

    private void guardarDeshacerGesto() {
        if (!gestoGuardado) {
            guardarDeshacer();
            gestoGuardado = true;
        }
    }

    private void deshacer() {
        if (pilaDeshacer.isEmpty()) {
            return;
        }
        m.copiarDe(pilaDeshacer.pop());
        btnDeshacer.setEnabled(!pilaDeshacer.isEmpty());
        sincronizarControles();
        reconstruirTablero();
        actualizarPaletaZonas();
        programarValidacion();
    }

    private void sincronizarControles() {
        sincronizando = true;
        txtNombre.setText(m.nombre);
        cmbTipo.setSelectedIndex(m.esDamas() ? 2 : m.tipo == ModosJuego.TABLERO_XIANGQI ? 1 : 0);
        spnFilas.setValue(m.filas);
        spnColumnas.setValue(m.columnas);
        chkEnroque.setSelected(m.enroque);
        chkMuros.setSelected(m.muros);
        chkDuck.setSelected(m.duck);
        chkVoladoras.setSelected(m.voladoras);
        chkSinJaques.setSelected(m.sinJaques);
        chkAhogado.setSelected(m.ahogadoJaque);
        chkPerpetuo.setSelected(m.jaquePerpetuo);
        chkDobleSalto.setSelected(m.dobleSalto);
        chkInverso.setSelected(m.inverso);
        chkMultijugador.setSelected(m.multijugador);
        if (btnDeshacer != null) {
            btnDeshacer.setEnabled(!pilaDeshacer.isEmpty());
        }
        sincronizando = false;
    }

    private void programarValidacion() {
        temporizadorValidacion.restart();
    }

    private void actualizarEstado() {
        List<String> errores = m.errores();
        List<String> avisos = m.avisos();
        StringBuilder sb = new StringBuilder();
        boolean vacio = true;
        for (int[] fila : m.piezas) {
            for (int p : fila) {
                vacio &= p == 0;
            }
        }
        if (vacio) {
            sb.append("Arrastra piezas desde la barra de la izquierda al tablero, o elige una plantilla.\n");
            sb.append("Clic derecho borra. Ctrl+Z deshace.\n\n");
        }
        if (errores.isEmpty()) {
            sb.append("Listo para jugar.\n");
        } else {
            for (String e : errores) {
                sb.append("Error: ").append(e).append('\n');
            }
        }
        for (String a : avisos) {
            sb.append("Aviso: ").append(a).append('\n');
        }
        estado.setText(sb.toString());
        estado.setCaretPosition(0);
        btnJugar.setEnabled(errores.isEmpty());
    }

    // ------------------------------------------------------------ acciones
    private void cargarPlantilla() {
        int idx = cmbPlantilla.getSelectedIndex();
        if (idx < 0) {
            return;
        }
        int id = PLANTILLAS[idx];
        try {
            TableroPersonalizado t;
            if (ModosJuego.esMultijugador(id)) {
                t = TableroPersonalizado.desdeModo(id);
            } else {
                ModosJuego.ConfiguracionJuego c = new ModosJuego().gameMode(id);
                t = TableroPersonalizado.desdeConfiguracion(c, String.valueOf(cmbPlantilla.getSelectedItem()));
            }
            guardarDeshacer();
            m.copiarDe(t);
            sincronizarControles();
            reconstruirTablero();
            actualizarPaletaZonas();
            programarValidacion();
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo cargar la plantilla: " + ex.getMessage());
        }
    }

    private static File carpetaTableros() {
        File f = new File(Carpetas.raiz().getParentFile(), "tablero");
        f.mkdirs();
        return f;
    }

    private JFileChooser selector() {
        JFileChooser fc = new JFileChooser(carpetaTableros());
        fc.setFileFilter(new FileNameExtensionFilter("Tablero NeoChess (*.txt)", "txt"));
        return fc;
    }

    private void exportar() {
        JFileChooser fc = selector();
        String base = m.nombre == null || m.nombre.isBlank() ? "tablero" : m.nombre.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        fc.setSelectedFile(new File(fc.getCurrentDirectory(), base + ".txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".txt")) {
            f = new File(f.getParentFile(), f.getName() + ".txt");
        }
        if (f.exists() && JOptionPane.showConfirmDialog(this, "El archivo " + f.getName() + " ya existe. ¿Reemplazarlo?",
                "Exportar tablero", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            m.guardar(f);
            estado.setText("Tablero guardado en:\n" + f.getAbsolutePath());
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo: " + ex.getMessage());
        }
    }

    private void importar() {
        JFileChooser fc = selector();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File origen = fc.getSelectedFile();
        File destino = new File(carpetaTableros(), origen.getName());
        try {
            if (origen.getCanonicalFile().equals(destino.getCanonicalFile())) {
                JOptionPane.showMessageDialog(this, "Ese tablero ya está en la carpeta tablero.");
                return;
            }
            if (destino.exists() && JOptionPane.showConfirmDialog(this,
                    "Ya existe un tablero con ese nombre. ¿Reemplazarlo?", "Importar tablero",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            java.nio.file.Files.copy(origen.toPath(), destino.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            estado.setText("Tablero copiado a la carpeta de tableros:\n" + destino.getAbsolutePath());
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo copiar el tablero: " + ex.getMessage(),
                    "Importar tablero", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargar() {
        File[] archivos = carpetaTableros().listFiles((dir, nombre) -> nombre.toLowerCase().endsWith(".txt"));
        JPanel tarjetas = new JPanel(new GridLayout(0, 3, 10, 10));
        tarjetas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        if (archivos != null) {
            java.util.Arrays.sort(archivos, java.util.Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
            for (File archivo : archivos) {
                try {
                    TableroPersonalizado tableroGuardado = TableroPersonalizado.cargar(archivo);
                    JPanel tarjeta = new JPanel(new BorderLayout(5, 5));
                    tarjeta.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Color.GRAY),
                            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
                    JLabel nombre = new JLabel(archivo.getName(), JLabel.CENTER);
                    nombre.setFont(nombre.getFont().deriveFont(Font.BOLD));
                    Runnable abrirTablero = () -> {
                        guardarDeshacer();
                        m.copiarDe(tableroGuardado);
                        sincronizarControles();
                        reconstruirTablero();
                        actualizarPaletaZonas();
                        programarValidacion();
                        SwingUtilities.getWindowAncestor(tarjetas).dispose();
                    };
                    JButton abrir = new JButton("Abrir tablero");
                    abrir.addActionListener(e -> abrirTablero.run());
                    JPanel cabecera = new JPanel(new GridLayout(0, 1));
                    cabecera.add(nombre);
                    cabecera.add(new JLabel(tableroGuardado.filas + " × " + tableroGuardado.columnas, JLabel.CENTER));
                    JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
                    cuerpo.add(new MiniTablero(tableroGuardado, p -> imagenPieza(Math.abs(p), p < 0),
                            (pieza, jugador) -> imagenPiezaMP(Math.abs(pieza), tableroGuardado.mp.colores[jugador]),
                            this::tinteZona, abrirTablero), BorderLayout.NORTH);
                    cuerpo.add(listaReglas(tableroGuardado), BorderLayout.CENTER);
                    tarjeta.add(cabecera, BorderLayout.NORTH);
                    tarjeta.add(cuerpo, BorderLayout.CENTER);
                    tarjeta.add(abrir, BorderLayout.SOUTH);
                    tarjetas.add(tarjeta);
                } catch (Exception ex) {
                    // Los archivos que no sean tableros válidos no se muestran.
                }
            }
        }
        if (tarjetas.getComponentCount() == 0) {
            tarjetas.add(new JLabel("No hay tableros guardados en la carpeta de tableros.", JLabel.CENTER));
        }
        JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this), "Tableros guardados", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(tarjetas, BorderLayout.NORTH);
        JScrollPane desplazable = new JScrollPane(contenedor);
        desplazable.getVerticalScrollBar().setUnitIncrement(16);
        dialogo.add(desplazable);
        dialogo.setSize(820, 620);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private JPanel listaReglas(TableroPersonalizado t) {
        JPanel lista = new JPanel(new GridLayout(0, 1, 0, 2));
        Map<JCheckBox, Boolean> reglas = new LinkedHashMap<>();
        if (!t.esDamas()) {
            reglas.put(chkEnroque, t.enroque);
            reglas.put(chkMuros, t.muros);
            reglas.put(chkDuck, t.duck);
            reglas.put(chkVoladoras, t.voladoras);
            reglas.put(chkSinJaques, t.sinJaques);
            reglas.put(chkAhogado, t.ahogadoJaque);
            reglas.put(chkPerpetuo, t.jaquePerpetuo);
            reglas.put(chkDobleSalto, t.dobleSalto);
        }
        reglas.put(chkInverso, t.inverso);
        reglas.forEach((chk, activa) -> {
            if (activa) {
                lista.add(new JLabel("• " + chk.getText()));
            }
        });
        if (lista.getComponentCount() == 0) {
            lista.add(new JLabel("Sin reglas activas"));
        }
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(lista, BorderLayout.NORTH);
        return arriba;
    }

    private void jugar() {
        List<String> errores = m.errores();
        if (!errores.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todavía no se puede jugar:\n- " + String.join("\n- ", errores));
            return;
        }
        ModosJuego.personalizado = m.copiar();
        Ventana.instancia().jugarPersonalizado(() -> Ventana.instancia().abrirEditor(m));
    }

    // ----------------------------------------------------------------- tema
    void refrescarTema() {
        cacheImagenes.clear();
        cacheIconos.clear();
        cacheImagenesMP.clear();
        cacheIconosMP.clear();
        aplicarTema();
        actualizarPaletaPiezas();
        actualizarPaletaZonas();
        reconstruirTablero();
    }

    private void aplicarTema() {
        EstiloNeo.aplicarTema(contenido);
        EstiloNeo.estilizarPanelTablero(tableroPanel);
        setBackground(Temas.actual().fondo());
        estado.setBackground(Temas.actual().superficie());
        estado.setForeground(Temas.actual().texto());
        estilizarSecciones();
        actualizarSeleccion();
    }

    private void estilizarSecciones() {
        Color borde = Temas.actual().texto();
        for (Map.Entry<JPanel, String> e : secciones.entrySet()) {
            e.getKey().setBorder(EstiloNeo.bordeBloque(e.getValue(), borde));
        }
    }

    // ------------------------------------------------------------ auxiliares
    /**
     * Imagen que sigue al ratón mientras se arrastra una pieza o una casilla.
     */
    private static final class Fantasma extends JComponent {

        private static final long serialVersionUID = 1L;
        private transient BufferedImage img;
        private Point pos;
        private int lado = 48;

        Fantasma() {
            setOpaque(false);
        }

        @Override
        public boolean contains(int x, int y) {
            return false;
        }

        void mostrar(BufferedImage i, int l) {
            img = i;
            lado = l;
            repaint();
        }

        void mover(Point p) {
            pos = p;
            repaint();
        }

        void ocultar() {
            img = null;
            pos = null;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (img == null || pos == null) {
                return;
            }
            Graphics2D g2 = Ui.g2(g);
            g2.setComposite(AlphaComposite.SrcOver.derive(0.8f));
            g2.drawImage(img, pos.x - lado / 2, pos.y - lado / 2, lado, lado, null);
            g2.dispose();
        }
    }

    /**
     * Icono pequeño que imita cómo se ve cada casilla especial en el tablero.
     */
    private static final class IconoZona implements Icon {

        private final int zona;
        private final int lado;

        IconoZona(int zona) {
            this(zona, 36);
        }

        IconoZona(int zona, int lado) {
            this.zona = zona;
            this.lado = lado;
        }

        @Override
        public int getIconWidth() {
            return lado;
        }

        @Override
        public int getIconHeight() {
            return lado;
        }

        private static Color marco(int codigo) {
            switch (codigo) {
                case 1:
                    return Color.WHITE;
                case 3:
                    return new Color(205, 205, 205);
                case 4:
                    return new Color(85, 85, 85);
                default:
                    return Color.BLACK;
            }
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Ui.g2(g);
            g2.translate(x, y);
            g2.setColor(EstiloNeo.casillaClara());
            g2.fillRect(0, 0, lado, lado);
            int t = Math.max(3, lado / 8);
            switch (zona) {
                case TableroPersonalizado.Z_VICTORIA_BLANCAS:
                    bordes(g2, t, marco(1), marco(1));
                    break;
                case TableroPersonalizado.Z_VICTORIA_NEGRAS:
                    bordes(g2, t, marco(2), marco(2));
                    break;
                case TableroPersonalizado.Z_VICTORIA_AMBOS:
                    bordes(g2, t, marco(1), marco(2));
                    break;
                case TableroPersonalizado.Z_TABLAS_BLANCAS:
                    bordes(g2, t, marco(3), marco(3));
                    break;
                case TableroPersonalizado.Z_TABLAS_NEGRAS:
                    bordes(g2, t, marco(4), marco(4));
                    break;
                case TableroPersonalizado.Z_TABLAS_AMBOS:
                    bordes(g2, t, marco(3), marco(4));
                    break;
                case TableroPersonalizado.Z_VACIA:
                    g2.setColor(Temas.actual().superficie());
                    g2.fillRect(0, 0, lado, lado);
                    g2.setColor(Temas.actual().texto());
                    g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{3f, 3f}, 0f));
                    g2.drawRect(1, 1, lado - 3, lado - 3);
                    break;
                case TableroPersonalizado.Z_RIO:
                    g2.setColor(new Color(70, 140, 225));
                    g2.fillRect(0, lado / 4, lado, lado / 2);
                    g2.setColor(new Color(255, 255, 255, 170));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(2, lado / 2, lado - 2, lado / 2);
                    break;
                default:
                    g2.setColor(zona == TableroPersonalizado.Z_PALACIO_BLANCO ? new Color(250, 250, 250) : new Color(30, 30, 30));
                    g2.fillRect(lado / 8, lado / 8, lado * 3 / 4, lado * 3 / 4);
                    g2.setColor(zona == TableroPersonalizado.Z_PALACIO_BLANCO ? new Color(60, 60, 60) : new Color(220, 220, 220));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawLine(lado / 8, lado / 8, lado * 7 / 8, lado * 7 / 8);
                    g2.drawLine(lado * 7 / 8, lado / 8, lado / 8, lado * 7 / 8);
                    break;
            }
            g2.dispose();
        }

        /**
         * Marco: arriba e izquierda de un color, abajo y derecha de otro.
         */
        private void bordes(Graphics2D g2, int t, Color arribaIzq, Color abajoDer) {
            g2.setColor(arribaIzq);
            g2.fillRect(0, 0, lado, t);
            g2.fillRect(0, 0, t, lado);
            g2.setColor(abajoDer);
            g2.fillRect(0, lado - t, lado, t);
            g2.fillRect(lado - t, 0, t, lado);
        }
    }
}
