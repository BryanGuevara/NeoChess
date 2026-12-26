package ventana;

import clases.TableroPersonalizado;
import clases.EstiloNeo;
import clases.Temas;
import clases.Tematizable;
import clases.Casilla;
import clases.IconoPieza;
import clases.Imagenes;
import clases.ModosJuego;
import clases.Movimiento;
import clases.Pieza;
import clases.Piezas;
import clases.TableroLogica;
import inteligencia.Analisis;
import inteligencia.IA;
import inteligencia.MotorNeo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

public class TableroIAs extends JFrame implements Tematizable {

    private static final String JAZMIN = "Jazmin";
    private static final String MINIMAX = "MiniMax";

    private static final int[] MODOS
            = {1, 2, 3, 4, 5, 6, 7,
                8, 9, 10, 11, 12, 13, 14,
                15, 16, 17, 18, 19, 20, 21, 22, 23};
    private static final String[] NOMBRES_MODO
            = {"Standard",
                "Xiangqi",
                "All Pieces",
                "Fairy",
                "Chess 960",
                "Fairy Chess 960",
                "Duck Chess",
                "Amazona Infectada",
                "Mimic",
                "Doblete",
                "Hidra",
                "Damas",
                "Triple",
                "Cementerio",
                "6x6",
                "Muros",
                "Rey de la colina",
                "4x4",
                "Carrera de reyes",
                "Ultimate Chaos",
                "Tamerlán",
                "Courier",
                "Multijugador"};
    private static final String[] VARIANTES_PGN
            = {"standard",
                "ciangqi",
                "allPieces",
                "fairy",
                "960",
                "fairy960",
                "duck",
                "amazonaInfectada",
                "mimic",
                "doblete",
                "hidra",
                "checkers",
                "triṕle",
                "cementerio",
                "6x6",
                "walls",
                "King of the mountain",
                "4x4",
                "race",
                "ultimateChaos",
                "tamerlan",
                "courier",
                "multijugador"};

    private final TableroLogica logica = new TableroLogica();
    private int[][] tablero;
    private int tipoTablero = ModosJuego.TABLERO_OCCIDENTAL;
    private boolean inverso;
    private int[][] tableroInicial;
    private final Random azar = new Random();

    private int paso = 0;
    private int idxModo = 3;
    private int modo = MODOS[0];

    private int[] activos = todosLosModos();
    private final List<TableroPersonalizado> importados = new ArrayList<>();
    private boolean modoDamas = false;
    private boolean modoCementerio = false;
    private boolean jazminBlancas = true;
    private String nombreBlancas = JAZMIN;
    private String nombreNegras = MINIMAX;
    private boolean modoDuck = false;
    private int duckFila = -1, duckCol = -1;

    private final IA iaJazmin = new IA(logica, 5, null);
    private final IA iaMinimax = new IA(logica, 5, null);

    private final MotorNeo motorJazmin = new MotorNeo();
    private final MotorNeo motorMinimax = new MotorNeo();
    private final jazmin.Dialogo dialogoJ = new jazmin.Dialogo();
    private final minimax.Dialogo dialogoM = new minimax.Dialogo();
    private Analisis analisisJ;
    private Analisis analisisM;
    private jazmin.MemoriaJugador.Resumen memoriaJ;
    private minimax.MemoriaJugador.Resumen memoriaM;

    private final List<String> movimientos = new ArrayList<>();
    private final java.util.Set<Integer> piezasUsadas = new java.util.TreeSet<>();
    private final Map<String, Integer> repeticiones = new HashMap<>();
    private int mediosMovimientos = 0;
    private boolean terminada = false;
    private boolean pausada = false;
    private boolean pensando = false;
    private boolean nuevaPendiente = false;
    private boolean cerrada = false;
    private String finJuego = "Checkmate";
    private int ultDesdeF = -1, ultDesdeC = -1, ultHastaF = -1, ultHastaC = -1;
    private String ultimoArchivoPGN;

    private final Integer[] evalAnterior = new Integer[2];
    private final int[] capRecibida = new int[2];
    private final String[] nomCapRecibida = {"", ""};
    private final boolean[] jaqueRecibido = new boolean[2];
    private final String[] movRival = {"", ""};
    private final int[] plyRival = new int[2];

    private jazmin.Revision.Jugada jugadaActual;
    private final List<jazmin.Revision.Jugada> jugadasRevision = new ArrayList<>();
    private SwingWorker<jazmin.Revision.Resultado, Void> revisionWorker;

    private Casilla[][] casillas;
    private final Map<Integer, IconoPieza> iconos = new HashMap<>();
    private JPanel panelInfo, cuadroBotones, filaNivel, filaTiempo;
    private JScrollPane spMovs;
    private JPanel controles;
    private boolean controlesAnchos = true;
    private int anchoEstado = -1;
    private JPanel bloqueJ, bloqueM;
    private JPanel panelTablero;
    private JLabel lblMarcador, lblEstado, lblModo;
    private JTextField txtCaritaJ, txtCaritaM;
    private JTextArea txtFraseJ, txtFraseM;
    private JTextPane panelMovs;
    private JButton btnPausa, btnNueva, btnAnalisis, btnVolver;
    private JCheckBox chkSeguidas;
    private JSpinner spNivelJ, spNivelM, spTiempo, spPausa;
    private Timer timerSiguiente, timerNueva;

    public TableroIAs() {
        setTitle("IAs");
        clases.IconoVentana.aplicarModo(this, 102);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        construirInterfaz();
        pack();
        setLocationRelativeTo(null);

        timerSiguiente = new Timer(500, e -> siguienteTurno());
        timerSiguiente.setRepeats(false);
        timerNueva = new Timer(5000, e -> {
            if (!cerrada && terminada && !pausada && chkSeguidas.isSelected()) {
                iniciarPartida();
            }
        });
        timerNueva.setRepeats(false);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                SwingUtilities.invokeLater(() -> elegirModosYEmpezar());
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cerrada = true;
                if (espectadorMP != null) {
                    espectadorMP.dispose();
                }
                timerSiguiente.stop();
                timerNueva.stop();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                cerrada = true;
                if (espectadorMP != null) {
                    espectadorMP.dispose();
                }
                timerSiguiente.stop();
                timerNueva.stop();
            }
        });

        estado("Elige los modos que van a jugar y pulsa Empezar.");
    }

    private static int[] todosLosModos() {
        int[] r = new int[MODOS.length];
        for (int i = 0; i < r.length; i++) {
            r[i] = i;
        }
        return r;
    }

    private void elegirModosYEmpezar() {
        if (cerrada) {
            return;
        }
        int[] elegidos = elegirModos();
        if (elegidos == null) {
            cerrada = true;
            dispose();
            return;
        }
        activos = elegidos;
        paso = 0;
        iniciarPartida();
    }

    private String nombreDe(int i) {
        return i < MODOS.length ? NOMBRES_MODO[i] : importados.get(i - MODOS.length).nombreVariante();
    }

    private String variantePGN(int i) {
        return i < MODOS.length ? VARIANTES_PGN[i] : nombreDe(i);
    }

    private List<Integer> importarTableros(JDialog dialogo) {
        File carpeta = new File(inteligencia.Carpetas.raiz().getParentFile(), "tablero");
        carpeta.mkdirs();
        javax.swing.JFileChooser selector = new javax.swing.JFileChooser(carpeta);
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Tableros (*.txt)", "txt"));
        selector.setMultiSelectionEnabled(true);
        List<Integer> nuevos = new ArrayList<>();
        if (selector.showOpenDialog(dialogo) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return nuevos;
        }
        StringBuilder fallos = new StringBuilder();
        for (File archivo : selector.getSelectedFiles()) {
            try {
                TableroPersonalizado t = TableroPersonalizado.cargar(archivo);
                List<String> errores = t.errores();
                if (!errores.isEmpty()) {
                    fallos.append(archivo.getName()).append(": ").append(String.join(" ", errores)).append('\n');
                    continue;
                }
                int pos = 0;
                while (pos < importados.size() && !importados.get(pos).nombreVariante().equals(t.nombreVariante())) {
                    pos++;
                }
                if (pos == importados.size()) {
                    importados.add(t);
                } else {
                    importados.set(pos, t);
                }
                nuevos.add(MODOS.length + pos);
            } catch (java.io.IOException | TableroPersonalizado.FormatoInvalido e) {
                fallos.append(archivo.getName()).append(": ").append(e.getMessage()).append('\n');
            }
        }
        if (fallos.length() > 0) {
            javax.swing.JOptionPane.showMessageDialog(dialogo, "No se pudo importar:\n" + fallos);
        }
        return nuevos;
    }

    private int[] elegirModos() {
        final int[][] resultado = {null};
        final JDialog dialogo = new JDialog(this, "Modos de juego", true);
        dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialogo.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                dialogo.dispose();
            }
        });

        JPanel raiz = new JPanel(new BorderLayout(8, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel titulo = new JLabel("<html><b>¿Qué modos quieres que jueguen?</b><br>"
                + "Cada modo marcado se juega 2 veces: primero con blancas " + JAZMIN
                + " y luego con blancas " + MINIMAX + ".</html>");
        raiz.add(titulo, BorderLayout.NORTH);

        JPanel lista = new JPanel(new GridLayout(0, 2, 16, 4));
        final List<JCheckBox> checks = new ArrayList<>();
        for (int i = 0; i < MODOS.length + importados.size(); i++) {
            JCheckBox check = new JCheckBox(nombreDe(i));
            for (int a : activos) {
                if (a == i) {
                    check.setSelected(true);
                }
            }
            checks.add(check);
            lista.add(check);
        }
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(lista) {
            @Override
            public java.awt.Dimension getPreferredSize() {
                java.awt.Dimension d = lista.getPreferredSize();
                return new java.awt.Dimension(d.width + 24, Math.min(d.height + 4, 380));
            }
        };
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        raiz.add(scroll, BorderLayout.CENTER);

        final JButton btnEmpezar = new JButton("Empezar");
        JButton btnTodos = new JButton("Marcar todos");
        JButton btnNinguno = new JButton("Quitar todos");

        Runnable actualizar = () -> {
            boolean alguno = false;
            for (JCheckBox c : checks) {
                alguno |= c.isSelected();
            }
            btnEmpezar.setEnabled(alguno);
        };
        for (JCheckBox c : checks) {
            c.addActionListener(e -> actualizar.run());
        }
        JButton btnImportar = new JButton("Importar");
        btnImportar.addActionListener(e -> {
            for (int i : importarTableros(dialogo)) {
                if (i == checks.size()) {
                    JCheckBox check = new JCheckBox(nombreDe(i));
                    check.addActionListener(ev -> actualizar.run());
                    checks.add(check);
                    lista.add(check);
                }
                checks.get(i).setSelected(true);
            }
            actualizar.run();
            EstiloNeo.aplicarTema(raiz);
            dialogo.pack();
        });
        btnTodos.addActionListener(e -> {
            for (JCheckBox c : checks) {
                c.setSelected(true);
            }
            actualizar.run();
        });
        btnNinguno.addActionListener(e -> {
            for (JCheckBox c : checks) {
                c.setSelected(false);
            }
            actualizar.run();
        });
        btnEmpezar.addActionListener(e -> {
            List<Integer> marcados = new ArrayList<>();
            for (int i = 0; i < checks.size(); i++) {
                if (checks.get(i).isSelected()) {
                    marcados.add(i);
                }
            }
            if (marcados.isEmpty()) {
                return;
            }
            int[] r = new int[marcados.size()];
            for (int i = 0; i < r.length; i++) {
                r[i] = marcados.get(i);
            }
            resultado[0] = r;
            dialogo.dispose();
        });
        actualizar.run();

        JPanel filaAtajos = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        filaAtajos.add(btnTodos);
        filaAtajos.add(btnNinguno);
        filaAtajos.add(btnImportar);
        JPanel filaEmpezar = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        filaEmpezar.add(btnEmpezar);

        JPanel abajo = new JPanel();
        abajo.setLayout(new BoxLayout(abajo, BoxLayout.Y_AXIS));
        abajo.add(filaAtajos);
        abajo.add(javax.swing.Box.createVerticalStrut(8));
        abajo.add(filaEmpezar);
        raiz.add(abajo, BorderLayout.SOUTH);

        dialogo.setContentPane(raiz);
        EstiloNeo.aplicarTema(raiz);
        dialogo.getRootPane().setDefaultButton(btnEmpezar);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
        return resultado[0];
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel();
        setContentPane(raiz);

        panelTablero = new JPanel(new CuadriculaCuadrada(8, 8));
        EstiloNeo.estilizarPanelTablero(panelTablero);
        reconstruirCasillas(8, 8);

        panelInfo = new JPanel(new GridBagLayout());

        lblModo = new JLabel(" ", JLabel.CENTER);
        lblModo.setFont(EstiloNeo.FUENTE_MARCADOR);
        lblModo.setPreferredSize(new Dimension(1, 22));
        lblModo.setMinimumSize(new Dimension(1, 22));

        lblMarcador = new JLabel(" ", JLabel.CENTER);
        lblMarcador.setFont(EstiloNeo.FUENTE_MARCADOR);
        lblMarcador.setPreferredSize(new Dimension(1, 30));
        lblMarcador.setMinimumSize(new Dimension(1, 30));

        txtCaritaJ = crearCarita();
        txtFraseJ = crearFrase();
        bloqueJ = crearBloqueIA(JAZMIN, EstiloNeo.colorPrimario(), txtCaritaJ, txtFraseJ);

        txtCaritaM = crearCarita();
        txtFraseM = crearFrase();
        bloqueM = crearBloqueIA(MINIMAX, EstiloNeo.colorSecundario(), txtCaritaM, txtFraseM);

        panelMovs = new JTextPane();
        panelMovs.setContentType("text/html");
        panelMovs.setEditable(false);
        panelMovs.setFocusable(false);
        spMovs = new JScrollPane(panelMovs);
        spMovs.setPreferredSize(new Dimension(200, 160));
        spMovs.setMinimumSize(new Dimension(40, 60));

        controles = crearControles();

        lblEstado = new JLabel(" ", JLabel.CENTER);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        lblEstado.setPreferredSize(new Dimension(1, 38));
        lblEstado.setMinimumSize(new Dimension(1, 38));
        lblEstado.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int ancho = lblEstado.getWidth();
                if (ancho != anchoEstado && estadoActual != null) {
                    estado(estadoActual);
                }
            }
        });

        raiz.setLayout(new DisposicionJuego(panelTablero, panelInfo, 430, 290, 380, 0.38, this::acomodarInfo));
        raiz.add(panelTablero);
        raiz.add(panelInfo);
        acomodarInfo(false);
        EstiloNeo.aplicarTema(raiz);
    }

    private static GridBagConstraints celda(int x, int y, int ancho, int alto, double pesoX, double pesoY, Insets margen) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = ancho;
        c.gridheight = alto;
        c.weightx = pesoX;
        c.weighty = pesoY;
        c.fill = GridBagConstraints.BOTH;
        c.insets = margen;
        return c;
    }

    private void acomodarInfo(boolean inferior) {
        panelInfo.removeAll();
        Insets ninguno = new Insets(0, 0, 0, 0);
        Insets abajo = new Insets(0, 0, 4, 0);
        if (!inferior) {
            panelInfo.add(lblModo, celda(0, 0, 1, 1, 1, 0, ninguno));
            panelInfo.add(lblMarcador, celda(0, 1, 1, 1, 1, 0, abajo));
            panelInfo.add(bloqueJ, celda(0, 2, 1, 1, 1, 0.2, abajo));
            panelInfo.add(bloqueM, celda(0, 3, 1, 1, 1, 0.2, abajo));
            panelInfo.add(spMovs, celda(0, 4, 1, 1, 1, 0.6, abajo));
            panelInfo.add(controles, celda(0, 5, 1, 1, 1, 0, ninguno));
            panelInfo.add(lblEstado, celda(0, 6, 1, 1, 1, 0, ninguno));
        } else {
            Insets derecha = new Insets(0, 0, 4, 6);
            panelInfo.add(lblModo, celda(0, 0, 3, 1, 1, 0, ninguno));
            panelInfo.add(lblMarcador, celda(0, 1, 3, 1, 1, 0, abajo));
            panelInfo.add(bloqueJ, celda(0, 2, 1, 2, 0.3, 1, derecha));
            panelInfo.add(bloqueM, celda(1, 2, 1, 2, 0.3, 1, derecha));
            panelInfo.add(spMovs, celda(2, 2, 1, 1, 0.4, 1, abajo));
            panelInfo.add(controles, celda(2, 3, 1, 1, 0.4, 0, abajo));
            panelInfo.add(lblEstado, celda(0, 4, 3, 1, 1, 0, ninguno));
        }
        panelInfo.revalidate();
        panelInfo.repaint();
    }

    @Override
    public void refrescarTema() {
        EstiloNeo.aplicarTema(getContentPane());
        EstiloNeo.estilizarPanelTablero(panelTablero);
        actualizarTitulosBloques();
        iconos.clear();
        refrescarTablero();
        panelMovs.setText(generarHTMLPartida());
    }

    private void actualizarTitulosBloques() {
        bloqueJ.setBorder(EstiloNeo.bordeBloque(JAZMIN + (jazminBlancas ? " (blancas)" : " (negras)"),
                jazminBlancas ? EstiloNeo.colorPrimario() : EstiloNeo.colorSecundario()));
        bloqueM.setBorder(EstiloNeo.bordeBloque(MINIMAX + (jazminBlancas ? " (negras)" : " (blancas)"),
                jazminBlancas ? EstiloNeo.colorSecundario() : EstiloNeo.colorPrimario()));
    }

    private void reconstruirCasillas(int n, int cols) {
        casillas = new Casilla[n][cols];
        iconos.clear();
        panelTablero.removeAll();
        panelTablero.setLayout(new CuadriculaCuadrada(n, cols));
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                Casilla c = new Casilla(i, j);
                EstiloNeo.configurarTablero(c, tipoTablero, n, cols);
                c.inversa = inverso;
                EstiloNeo.decorar(c, n);
                EstiloNeo.estilizarCasilla(c);
                casillas[i][j] = c;
                panelTablero.add(c);
            }
        }
        panelTablero.revalidate();
        panelTablero.repaint();
    }

    private String describirPaso(int p) {
        boolean jb = p % 2 == 0;
        return nombreDe(activos[(p / 2) % activos.length]) + ": " + (jb ? JAZMIN : MINIMAX) + " (blancas) vs "
                + (jb ? MINIMAX : JAZMIN) + " (negras)";
    }

    private void avanzarRotacion() {
        paso = (paso + 1) % (activos.length * 2);
    }

    private JTextField crearCarita() {
        JTextField t = new JTextField(":)");
        t.setEditable(false);
        t.setFocusable(false);
        t.setHorizontalAlignment(JTextField.CENTER);
        t.setFont(EstiloNeo.FUENTE_CARITA);
        return t;
    }

    private JTextArea crearFrase() {
        JTextArea a = new JTextArea(3, 20);
        a.setEditable(false);
        a.setFocusable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(EstiloNeo.FUENTE_FRASE);
        return a;
    }

    private JPanel crearBloqueIA(String titulo, Color color, JTextField carita, JTextArea frase) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(EstiloNeo.bordeBloque(titulo, color));
        p.add(carita, BorderLayout.NORTH);
        p.add(new JScrollPane(frase), BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(200, 130));
        p.setMinimumSize(new Dimension(40, 90));
        return p;
    }

    private JPanel crearControles() {
        JPanel c = new JPanel() {
            @Override
            public Dimension getMinimumSize() {
                return new Dimension(40, getPreferredSize().height);
            }
        };
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));

        cuadroBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        btnPausa = new JButton("Pausar");
        btnPausa.addActionListener(e -> alternarPausa());
        btnNueva = new JButton("Nueva partida");
        btnNueva.addActionListener(e -> solicitarNuevaPartida());
        btnAnalisis = new JButton("Ver análisis");
        btnAnalisis.setEnabled(false);
        btnAnalisis.addActionListener(e -> mostrarAnalisis());
        btnVolver = new JButton("Volver");
        btnVolver.addActionListener(e -> Navegacion.volver(this));
        cuadroBotones.add(btnPausa);
        cuadroBotones.add(btnNueva);
        cuadroBotones.add(btnAnalisis);
        cuadroBotones.add(btnVolver);
        c.add(cuadroBotones);

        JPanel filaSeguidas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        chkSeguidas = new JCheckBox("Jugar partidas seguidas");
        filaSeguidas.add(chkSeguidas);
        c.add(filaSeguidas);

        filaNivel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        spNivelJ = new JSpinner(new SpinnerNumberModel(20, 0, 20, 1));
        spNivelM = new JSpinner(new SpinnerNumberModel(20, 0, 20, 1));
        spNivelJ.setToolTipText("Solo se aplica en el modo Estándar");
        spNivelM.setToolTipText("Solo se aplica en el modo Estándar");
        filaNivel.add(new JLabel("Nivel Jazmin"));
        filaNivel.add(spNivelJ);
        filaNivel.add(new JLabel("Nivel MiniMax"));
        filaNivel.add(spNivelM);
        c.add(filaNivel);

        filaTiempo = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        spTiempo = new JSpinner(new SpinnerNumberModel(1000, 100, 10000, 100));
        spPausa = new JSpinner(new SpinnerNumberModel(700, 0, 5000, 100));
        filaTiempo.add(new JLabel("Tiempo/jugada (ms)"));
        filaTiempo.add(spTiempo);
        filaTiempo.add(new JLabel("Pausa (ms)"));
        filaTiempo.add(spPausa);
        c.add(filaTiempo);

        c.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean anchos = c.getWidth() >= 400;
                if (anchos != controlesAnchos) {
                    acomodarControles(anchos);
                }
            }
        });
        return c;
    }

    private void acomodarControles(boolean anchos) {
        controlesAnchos = anchos;
        for (JPanel fila : new JPanel[]{cuadroBotones, filaNivel, filaTiempo}) {
            fila.setLayout(anchos ? new FlowLayout(FlowLayout.LEFT, 6, 2) : new GridLayout(2, 2, 6, 2));
        }
        controles.revalidate();
        controles.repaint();
    }

    private void solicitarNuevaPartida() {
        if (pensando) {
            nuevaPendiente = true;
            estado("Termino la jugada en curso y empiezo una partida nueva...");
            return;
        }
        iniciarPartida();
    }

    private JPanel raizIAs;
    private LayoutManager layoutIAs;
    private TableroMP espectadorMP;

    /** Configuración multijugador del modo elegido (el integrado o un tablero importado), o null si es de 2 jugadores. */
    private TableroPersonalizado configMP(int i) {
        if (i < MODOS.length) {
            return ModosJuego.esMultijugador(MODOS[i]) ? TableroPersonalizado.desdeModo(MODOS[i]) : null;
        }
        TableroPersonalizado t = importados.get(i - MODOS.length);
        return t.multijugador ? t : null;
    }

    /** Las partidas multijugador las juegan las IAs en el mismo marco, con el panel propio del modo. */
    private void iniciarMultijugador(TableroPersonalizado cfg) {
        restaurarVista();
        raizIAs = (JPanel) getContentPane();
        layoutIAs = raizIAs.getLayout();
        espectadorMP = TableroMP.espectador(cfg, () -> {
            paso = ((paso / 2 + 1) * 2) % (activos.length * 2);
            iniciarPartida();
        }, () -> {
            restaurarVista();
            cerrada = true;
            ventana.Navegacion.volver(this);
        });
        raizIAs.removeAll();
        raizIAs.setLayout(new BorderLayout());
        raizIAs.add(espectadorMP.getContentPane(), BorderLayout.CENTER);
        setTitle("IAs - " + nombreDe(idxModo));
        raizIAs.revalidate();
        raizIAs.repaint();
    }

    private void restaurarVista() {
        if (espectadorMP == null) {
            return;
        }
        espectadorMP.dispose();
        espectadorMP = null;
        raizIAs.removeAll();
        raizIAs.setLayout(layoutIAs);
        raizIAs.add(panelTablero);
        raizIAs.add(panelInfo);
        raizIAs.revalidate();
        raizIAs.repaint();
    }

    private void iniciarPartida() {
        timerSiguiente.stop();
        timerNueva.stop();

        idxModo = activos[(paso / 2) % activos.length];
        TableroPersonalizado cfgMP = configMP(idxModo);
        if (cfgMP != null) {
            iniciarMultijugador(cfgMP);
            return;
        }
        restaurarVista();
        if (idxModo < MODOS.length) {
            modo = MODOS[idxModo];
        } else {
            modo = ModosJuego.MODO_PERSONALIZADO;
            ModosJuego.personalizado = importados.get(idxModo - MODOS.length);
        }
        jazminBlancas = paso % 2 == 0;
        nombreBlancas = jazminBlancas ? JAZMIN : MINIMAX;
        nombreNegras = jazminBlancas ? MINIMAX : JAZMIN;

        ModosJuego.ConfiguracionJuego config = new ModosJuego().gameMode(modo, false);
        tablero = config.tablero;
        tipoTablero = config.tipoTablero;
        inverso = config.inverso;
        logica.coronaciones = config.coronaciones;
        if (casillas == null || casillas.length != tablero.length || casillas[0].length != tablero[0].length) {
            reconstruirCasillas(tablero.length, tablero[0].length);
        }
        tableroInicial = logica.copiarTablero(tablero);
        logica.tableroInicial = tableroInicial;
        logica.permitirEnroque = config.permitirEnroque;
        logica.reiniciarEstado();
        logica.iniciarEstadoPeones(tablero);
        modoDamas = config.damas;
        logica.modoDamas = config.damas;
        modoCementerio = config.cementerio;
        logica.modoCementerio = config.cementerio;
        logica.sinJaques = config.sinJaques;
        logica.ahogadoJaque = config.ahogadoJaque;
        logica.dobleSalto = config.dobleSalto;
        logica.establecerCasillasGanadoras(config.casillaGanadora, config.casillaGanadoraBlanca, config.casillaGanadoraNegra, tablero.length, tablero[0].length);
        logica.establecerCasillasVacias(config.casillaVacia, tablero.length, tablero[0].length);
        logica.establecerCasillasTablas(config.casillaTablas, config.casillaTablasBlanca, config.casillaTablasNegra, tablero.length, tablero[0].length);
        logica.puedenEntrar = config.puedenEntrar;
        logica.establecerRio(config.casillaRio, tablero.length, tablero[0].length);
        logica.establecerPalacios(config.casillaPalacioBlanca, config.casillaPalacioNegra, config.piezasPalacio, tablero.length, tablero[0].length);
        logica.piezaVoladora = config.piezaVoladora;
        logica.jaquePerpetuo = config.jaquePerpetuo;
        modoDuck = config.Duck;
        duckFila = duckCol = -1;
        actualizarTitulosBloques();
        setTitle("IAs - " + nombreDe(idxModo) + " - " + nombreBlancas + " (blancas) vs " + nombreNegras + " (negras)");
        lblModo.setText("Modo " + (paso / 2 + 1) + "/" + activos.length + ": " + nombreDe(idxModo)
                + " (partida " + (paso % 2 + 1) + " de 2)");

        movimientos.clear();
        piezasUsadas.clear();
        TableroLogica.registrarTipos(tableroInicial, piezasUsadas);
        repeticiones.clear();
        mediosMovimientos = 0;
        terminada = false;
        nuevaPendiente = false;
        finJuego = "Checkmate";
        ultDesdeF = ultDesdeC = ultHastaF = ultHastaC = -1;
        ultimoArchivoPGN = null;
        for (int i = 0; i < 2; i++) {
            evalAnterior[i] = null;
            capRecibida[i] = 0;
            nomCapRecibida[i] = "";
            jaqueRecibido[i] = false;
            movRival[i] = "";
            plyRival[i] = 0;
        }
        jugadaActual = null;
        jugadasRevision.clear();
        revisionWorker = null;
        btnAnalisis.setEnabled(false);
        motorJazmin.nuevaPartida();
        motorMinimax.nuevaPartida();
        iaJazmin.reiniciarHistorial();
        iaMinimax.reiniciarHistorial();

        try {
            analisisJ = jazmin.MemoriaJugador.crearAnalisis();
            analisisM = minimax.MemoriaJugador.crearAnalisis();
        } catch (Exception ex) {
            analisisJ = null;
            analisisM = null;
        }
        memoriaJ = jazmin.MemoriaJugador.cargar(MINIMAX);
        memoriaM = minimax.MemoriaJugador.cargar(JAZMIN, minimax.MemoriaJugador.carpetaPartidasIA(), false);
        actualizarMarcador();

        repeticiones.merge(clavePosicion(true), 1, Integer::sum);
        registrarHistorialIA(true);

        refrescarTablero();
        panelMovs.setText(generarHTMLPartida());

        jazmin.Dialogo.DialogoInterno gJ = dialogoJ.saludo(baseJazmin());
        escribirJazmin(dialogoJ.getCarita(gJ.emocion), gJ.frase);
        minimax.Dialogo.DialogoInterno gM = dialogoM.saludo(baseMinimax());
        escribirMinimax(dialogoM.getCarita(gM.emocion), gM.frase);

        estado("Nueva partida - " + describirPaso(paso) + ". Empieza " + nombreBlancas + ".");
        programarSiguiente(1500);
    }

    private jazmin.Dialogo.Situacion baseJazmin() {
        jazmin.Dialogo.Situacion s = new jazmin.Dialogo.Situacion();
        s.jugador = MINIMAX;
        s.modo = nombreDe(idxModo);
        s.memoria = memoriaJ;
        s.soyBlancas = jazminBlancas;
        return s;
    }

    private minimax.Dialogo.Situacion baseMinimax() {
        minimax.Dialogo.Situacion s = new minimax.Dialogo.Situacion();
        s.jugador = JAZMIN;
        s.modo = nombreDe(idxModo);
        s.memoria = memoriaM;
        s.soyBlancas = !jazminBlancas;
        return s;
    }

    private void actualizarMarcador() {
        int vj = memoriaM == null ? 0 : memoriaM.victoriasJugador;
        int vm = memoriaM == null ? 0 : memoriaM.derrotasJugador;
        int t = memoriaM == null ? 0 : memoriaM.tablas;
        lblMarcador.setText(JAZMIN + "  " + vj + " : " + vm + "  " + MINIMAX + "   |   tablas " + t);
    }

    private void alternarPausa() {
        pausada = !pausada;
        btnPausa.setText(pausada ? "Reanudar" : "Pausar");
        if (pausada) {
            timerSiguiente.stop();
            estado("En pausa.");
        } else if (!terminada && !pensando) {
            programarSiguiente(0);
        } else if (terminada && chkSeguidas.isSelected()) {
            timerNueva.restart();
        }
    }

    private void programarSiguiente(int ms) {
        timerSiguiente.stop();
        timerSiguiente.setInitialDelay(Math.max(0, ms));
        timerSiguiente.restart();
    }

    private void siguienteTurno() {
        if (cerrada || pausada || terminada || pensando) {
            return;
        }
        final boolean blancas = movimientos.size() % 2 == 0;
        final boolean esJazmin = blancas == jazminBlancas;
        final int yo = esJazmin ? 0 : 1;
        pensando = true;

        if (esJazmin) {
            jazmin.Dialogo.Situacion sr = baseJazmin();
            sr.capturaRival = capRecibida[0];
            sr.piezaCapturadaRival = nomCapRecibida[0];
            sr.jaqueAMi = jaqueRecibido[0];
            jazmin.Dialogo.DialogoInterno r = dialogoJ.reaccionJugadaRival(sr);
            escribirJazmin(dialogoJ.getCarita(r.emocion), r.frase);
        } else {
            minimax.Dialogo.Situacion sr = baseMinimax();
            sr.capturaRival = capRecibida[1];
            sr.piezaCapturadaRival = nomCapRecibida[1];
            sr.jaqueAMi = jaqueRecibido[1];
            minimax.Dialogo.DialogoInterno r = dialogoM.reaccionJugadaRival(sr);
            escribirMinimax(dialogoM.getCarita(r.emocion), r.frase);
        }
        estado("Piensa " + (esJazmin ? JAZMIN : MINIMAX) + " (" + (blancas ? "blancas" : "negras") + ")...");

        final int nivel = (Integer) (esJazmin ? spNivelJ.getValue() : spNivelM.getValue());
        final long ms = ((Integer) spTiempo.getValue()).longValue();
        final int modoActual = modo;

        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                Movimiento mv;

                if (modoActual == 1 && logica.reglasEstandar()) {
                    MotorNeo motor = esJazmin ? motorJazmin : motorMinimax;
                    motor.configurar(nivel, ms);
                    mv = motor.mejorMovimiento(tablero, blancas, logica);
                } else {
                    IA ia = esJazmin ? iaJazmin : iaMinimax;
                    ia.tiempoMs = ms;
                    mv = ia.mejorMovimiento(tablero, blancas);
                }
                if (mv == null) {
                    List<Movimiento> legales = logica.generarMovimientosValidos(tablero, blancas);
                    if (!legales.isEmpty()) {
                        mv = legales.get(azar.nextInt(legales.size()));
                    }
                }
                int[] duck = null;
                if (mv != null && modoDuck) {
                    duck = elegirDuckIA(mv, blancas);
                }
                return new Object[]{mv, duck};
            }

            @Override
            protected void done() {
                pensando = false;
                if (cerrada) {
                    return;
                }
                if (nuevaPendiente) {
                    iniciarPartida();
                    return;
                }
                try {
                    Object[] res = get();
                    Movimiento mv = (Movimiento) res[0];
                    if (mv == null) {
                        terminarPartida(null, "Sin jugadas legales.", "No legal moves");
                        return;
                    }
                    aplicarJugada(mv, (int[]) res[1], blancas, esJazmin, yo);
                } catch (Exception e) {
                    e.printStackTrace();
                    pausada = true;
                    btnPausa.setText("Reanudar");
                    estado("Error al calcular la jugada: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void colocarDuck(int fila, int col) {
        if (duckFila >= 0) {
            tablero[duckFila][duckCol] = 0;
        }
        tablero[fila][col] = 13;
        duckFila = fila;
        duckCol = col;
    }

    private String nombreCasilla(int fila, int col) {
        return "" + (char) ('a' + col) + (tablero.length - fila);
    }

    private int[] elegirDuckIA(Movimiento mv, boolean blancas) {
        int[][] copia = logica.copiarTablero(tablero);
        TableroLogica.Estado e = logica.guardarEstado();
        logica.hacerMovimiento(copia, mv);
        logica.restaurarEstado(e);
        if (duckFila >= 0) {
            copia[duckFila][duckCol] = 0;
        }
        int[] mejor = null;
        int mejorPuntos = Integer.MIN_VALUE;
        for (int f = 0; f < copia.length; f++) {
            for (int c = 0; c < copia[f].length; c++) {
                if (copia[f][c] != 0 || logica.esVacia(f, c) || (f == duckFila && c == duckCol)) {
                    continue;
                }
                copia[f][c] = 13;
                List<Movimiento> rivales = logica.generarMovimientosValidos(copia, !blancas);
                int puntos;
                if (rivales.isEmpty()) {
                    puntos = logica.enJaque(copia, !blancas) ? 1_000_000 : -500_000;
                } else {
                    int maxCap = 0;
                    for (Movimiento h : rivales) {
                        int dd = copia[h.toFila][h.toCol];
                        if (dd != 0 && !TableroLogica.esBloqueador(dd)) {
                            maxCap = Math.max(maxCap, TableroLogica.valorPieza(dd));
                        }
                    }
                    int mias = logica.generarMovimientosValidos(copia, blancas).size();
                    puntos = -2 * maxCap - 3 * rivales.size() + 2 * mias + azar.nextInt(5);
                }
                copia[f][c] = 0;
                if (puntos > mejorPuntos) {
                    mejorPuntos = puntos;
                    mejor = new int[]{f, c};
                }
            }
        }
        return mejor;
    }

    private void aplicarJugada(Movimiento mv, int[] duck, boolean blancas, boolean esJazmin, int yo) {
        final int rival = 1 - yo;

        final int signoJ = jazminBlancas ? 1 : -1;

        int evBlancas;
        if (modo == 1) {
            evBlancas = esJazmin ? motorJazmin.ultimoPuntos : motorMinimax.ultimoPuntos;
        } else {
            evBlancas = esJazmin ? iaJazmin.ultimoValor : iaMinimax.ultimoValor;
        }

        if (esJazmin) {
            jugadaActual = new jazmin.Revision.Jugada();
            jugadaActual.numero = movimientos.size() / 2 + 1;
            jugadaActual.antes = logica.copiarTablero(tablero);
            jugadaActual.estadoAntes = logica.guardarEstado();
            jugadaActual.materialAntes = signoJ * IA.material(tablero);
        } else if (jugadaActual != null) {
            jugadaActual.evalDespues = signoJ * evBlancas;
        }

        int pieza = tablero[mv.fromFila][mv.fromCol];
        int destino = tablero[mv.toFila][mv.toCol];
        boolean captura = destino != 0 && !TableroLogica.esBloqueador(destino);
        int capMia = captura ? TableroLogica.valorPieza(destino) : 0;
        String nombreCapMia = captura ? TableroLogica.nombrePieza(destino) : "";
        if (mv.capturadas != null) {
            captura = true;
            capMia = 0;
            for (int i = 0; i + 1 < mv.capturadas.length; i += 2) {
                int cp = tablero[mv.capturadas[i]][mv.capturadas[i + 1]];
                if (cp != 0) {
                    capMia += TableroLogica.valorPieza(cp);
                    if (nombreCapMia.isEmpty()) {
                        nombreCapMia = TableroLogica.nombrePieza(cp);
                    }
                }
            }
        }

        if (TableroLogica.esDragon(pieza)) {
            capMia = 0;
            for (int[] cp : logica.capturasDragon(tablero, mv)) {
                int v = tablero[cp[0]][cp[1]];
                if (v != 0 && !TableroLogica.esBloqueador(v)) {
                    captura = true;
                    capMia += TableroLogica.valorPieza(v);
                    if (nombreCapMia.isEmpty()) {
                        nombreCapMia = TableroLogica.nombrePieza(v);
                    }
                }
            }
        }

        if (logica.esPromocionZombi(tablero, mv)) {
            mv.promocion = logica.promocionZombiAzar(azar);
        }

        String notacion = aNotacion(mv, tablero);
        notacion = conPromocion(notacion, mv.promocion);
        if (jugadaActual != null && esJazmin) {
            jugadaActual.notacion = notacion;
        }
        int ply = movimientos.size();
        movimientos.add(notacion);
        int tipoPieza = TableroLogica.tipo(pieza);
        mediosMovimientos = (tipoPieza == 1 || tipoPieza == 98 || tipoPieza == 11 || (tipoPieza >= 201 && tipoPieza <= 300) || captura) ? 0 : mediosMovimientos + 1;

        int[][] antesMov = logica.copiarTablero(tablero);
        logica.hacerMovimiento(tablero, mv);
        agregarMarcasUltima(TableroLogica.marcasCambios(antesMov, tablero, mv));
        TableroLogica.registrarTipos(antesMov, piezasUsadas);
        TableroLogica.registrarTipos(tablero, piezasUsadas);
        if (duck != null) {
            colocarDuck(duck[0], duck[1]);
            notacion += "θ" + nombreCasilla(duck[0], duck[1]);
            int ult = movimientos.size() - 1;
            movimientos.set(ult, movimientos.get(ult) + "θ" + nombreCasilla(duck[0], duck[1]));
        }
        if (modoCementerio) {
            int[][] antesLapidas = logica.copiarTablero(tablero);
            List<int[]> nuevos = new java.util.ArrayList<>();
            if (movimientos.size() % 100 == 0) {
                nuevos.addAll(logica.generarZombiesLapidas(tablero, 1, true, azar));
                nuevos.addAll(logica.generarZombiesLapidas(tablero, -1, true, azar));
            } else {
                nuevos.addAll(logica.generarZombiesLapidas(tablero, blancas ? 1 : -1, false, azar));
            }
            agregarMarcasUltima(TableroLogica.marcasCambios(antesLapidas, tablero, null));
            TableroLogica.registrarTipos(tablero, piezasUsadas);
            if (!nuevos.isEmpty()) {
                mediosMovimientos = 0;
            }
        }
        ultDesdeF = mv.fromFila;
        ultDesdeC = mv.fromCol;
        ultHastaF = mv.toFila;
        ultHastaC = mv.toCol;

        capRecibida[rival] = capMia;
        nomCapRecibida[rival] = nombreCapMia;
        jaqueRecibido[rival] = notacion.contains("+");
        movRival[rival] = notacion;
        plyRival[rival] = ply;

        if (!esJazmin && jugadaActual != null) {
            jugadaActual.materialDespues = signoJ * IA.material(tablero);
            jugadasRevision.add(jugadaActual);
            jugadaActual = null;
        }

        boolean victoria = logica.reyLlegoACasillaGanadora(tablero, mv, blancas);
        boolean tablasMeta = !victoria && logica.reyLlegoACasillaTablas(tablero, mv, blancas);
        boolean mate = !victoria && !tablasMeta && logica.esJaqueMate(tablero, !blancas);
        boolean ahogado = !victoria && !tablasMeta && !mate && logica.esAhogado(tablero, !blancas);
        boolean insuficiente = !victoria && !tablasMeta && !mate && !ahogado && logica.materialInsuficiente(tablero);
        boolean movedorSinRey = !victoria && !tablasMeta && !mate && logica.perdioSinRey(tablero, blancas);
        boolean triple = false;
        boolean cincuenta = false;
        if (!victoria && !tablasMeta && !mate && !ahogado && !insuficiente && !movedorSinRey) {
            int veces = repeticiones.merge(clavePosicion(!blancas), 1, Integer::sum);
            triple = veces >= 3;
            cincuenta = mediosMovimientos >= 100;
            registrarHistorialIA(!blancas);
        }
        int rep = (victoria || tablasMeta || mate || ahogado || insuficiente || movedorSinRey)
                ? TableroLogica.REP_NADA : logica.resultadoRepeticion();
        boolean ganaMovedorPerpetuo = (blancas && rep == TableroLogica.REP_PIERDEN_NEGRAS)
                || (!blancas && rep == TableroLogica.REP_PIERDEN_BLANCAS);
        boolean pierdeMovedorPerpetuo = (blancas && rep == TableroLogica.REP_PIERDEN_BLANCAS)
                || (!blancas && rep == TableroLogica.REP_PIERDEN_NEGRAS);
        boolean tablasPerpetuo = rep == TableroLogica.REP_TABLAS;
        if (rep != TableroLogica.REP_NADA) {
            triple = false;
        }
        boolean ahogadoGana = ahogado && logica.ahogadoJaque;
        boolean tablas = tablasMeta || (ahogado && !ahogadoGana) || insuficiente || triple || cincuenta || tablasPerpetuo;

        if (mate && !modoDamas) {
            marcarMate();
        }
        refrescarTablero();
        panelMovs.setText(generarHTMLPartida());
        panelMovs.setCaretPosition(panelMovs.getDocument().getLength());

        int evMia = blancas ? evBlancas : -evBlancas;
        reaccionar(esJazmin, evMia, notacion, capMia, nombreCapMia, mate || victoria || ahogadoGana || ganaMovedorPerpetuo, tablas && !movedorSinRey, ply + 1);
        reaccionarRival(!esJazmin, mate || victoria || ahogadoGana || ganaMovedorPerpetuo, tablas && !movedorSinRey);

        if (movedorSinRey) {
            String ganadorSinRey = esJazmin ? MINIMAX : JAZMIN;
            terminarPartida(ganadorSinRey, "Gana " + ganadorSinRey + ": el rival " + logica.motivoSinRey(tablero, blancas) + ".", "No king");
            return;
        }
        if (victoria) {
            String ganadorMeta = esJazmin ? JAZMIN : MINIMAX;
            terminarPartida(ganadorMeta, "Gana " + ganadorMeta + ": su rey llegó a la casilla ganadora.", "King reached goal");
            return;
        }
        if (tablasMeta) {
            terminarPartida(null, "Tablas: un rey llegó a la casilla de tablas.", "King reached draw square");
            return;
        }
        if (mate) {
            String ganador = esJazmin ? JAZMIN : MINIMAX;
            if (modoDamas) {
                terminarPartida(ganador, "Gana " + ganador + ": el rival se quedó sin fichas o sin movimientos.", "No moves");
                return;
            }
            if (logica.sinRey(tablero, !blancas)) {
                terminarPartida(ganador, "Gana " + ganador + ": el rival " + logica.motivoSinRey(tablero, !blancas) + ".", "No king");
                return;
            }
            terminarPartida(ganador, "¡Jaque mate! Gana " + ganador + ".", "Checkmate");
            return;
        }
        if (ahogadoGana) {
            String ganadorAhogado = esJazmin ? JAZMIN : MINIMAX;
            terminarPartida(ganadorAhogado, "Gana " + ganadorAhogado + ": ahogó al rey rival.", "Stalemate win");
            return;
        }
        if (ahogado) {
            terminarPartida(null, "Tablas por ahogado.", "Stalemate");
            return;
        }
        if (insuficiente) {
            terminarPartida(null, "Tablas por material insuficiente.", "Insufficient material");
            return;
        }
        if (ganaMovedorPerpetuo || pierdeMovedorPerpetuo) {
            String nombreMoviente = esJazmin ? JAZMIN : MINIMAX;
            String nombreContrario = esJazmin ? MINIMAX : JAZMIN;
            String ganadorPerpetuo = ganaMovedorPerpetuo ? nombreMoviente : nombreContrario;
            String perdedorPerpetuo = ganaMovedorPerpetuo ? nombreContrario : nombreMoviente;
            terminarPartida(ganadorPerpetuo, "Gana " + ganadorPerpetuo + ": " + perdedorPerpetuo + " hizo jaque perpetuo.", "Perpetual check");
            return;
        }
        if (tablasPerpetuo) {
            terminarPartida(null, "Tablas: ambos bandos dieron jaque perpetuo.", "Perpetual check");
            return;
        }
        if (triple) {
            terminarPartida(null, "Tablas por triple repetición.", "Threefold repetition");
            return;
        }
        if (cincuenta) {
            terminarPartida(null, "Tablas por la regla de las 50 jugadas.", "50-move rule");
            return;
        }
        estado("Jugó " + (esJazmin ? JAZMIN : MINIMAX) + ": " + notacion);
        programarSiguiente((Integer) spPausa.getValue());
    }

    private String estadoActual = "";

    private void estado(String texto) {
        estadoActual = texto;
        lblEstado.setToolTipText(texto);
        anchoEstado = lblEstado.getWidth();
        int ancho = anchoEstado > 40 ? Ui.css(anchoEstado - 12) : 395;
        lblEstado.setText("<html><div style='width:" + ancho + "px; text-align:center'>" + texto + "</div></html>");
    }

    private void reaccionar(boolean esJazmin, int evMia, String notacion, int capMia, String nombreCapMia,
            boolean mate, boolean tablas, int jugadas) {
        int yo = esJazmin ? 0 : 1;
        Integer anterior = evalAnterior[yo];
        evalAnterior[yo] = evMia;
        if (esJazmin) {
            jazmin.Dialogo.Situacion s = baseJazmin();
            s.evalMia = evMia;
            s.evalAnterior = anterior;
            s.jaqueAlRival = notacion.contains("+");
            s.jaqueAMi = jaqueRecibido[0];
            s.mateAlRival = mate;
            s.tablas = tablas;
            s.capturaMia = capMia;
            s.piezaCapturadaMia = nombreCapMia;
            s.capturaRival = capRecibida[0];
            s.piezaCapturadaRival = nomCapRecibida[0];
            s.jugadas = jugadas;
            s.jugador = MINIMAX;
            s.memoria = memoriaJ;
            if (analisisJ != null && !movRival[0].isEmpty()) {
                s.similitud = analisisJ.detectarSimilitud(movRival[0], plyRival[0]);
            }
            jazmin.Dialogo.DialogoInterno d = dialogoJ.generar(s);
            escribirJazmin(dialogoJ.getCarita(d.emocion), d.frase);

        } else {
            minimax.Dialogo.Situacion s = baseMinimax();
            s.evalMia = evMia;
            s.evalAnterior = anterior;
            s.jaqueAlRival = notacion.contains("+");
            s.jaqueAMi = jaqueRecibido[1];
            s.mateAlRival = mate;
            s.tablas = tablas;
            s.capturaMia = capMia;
            s.piezaCapturadaMia = nombreCapMia;
            s.capturaRival = capRecibida[1];
            s.piezaCapturadaRival = nomCapRecibida[1];
            s.jugadas = jugadas;
            s.jugador = JAZMIN;
            s.memoria = memoriaM;
            if (analisisM != null && !movRival[1].isEmpty()) {
                s.similitud = analisisM.detectarSimilitud(movRival[1], plyRival[1]);
            }
            minimax.Dialogo.DialogoInterno d = dialogoM.generar(s);
            escribirMinimax(dialogoM.getCarita(d.emocion), d.frase);
        }
    }

    private void reaccionarRival(boolean rivalEsJazmin, boolean mate, boolean tablas) {
        if (!mate && !tablas) {
            return;
        }
        if (rivalEsJazmin) {
            jazmin.Dialogo.Situacion s = baseJazmin();
            s.jugador = MINIMAX;
            s.mateAMi = mate;
            s.tablas = tablas;
            jazmin.Dialogo.DialogoInterno d = dialogoJ.generar(s);
            escribirJazmin(dialogoJ.getCarita(d.emocion), d.frase);
        } else {
            minimax.Dialogo.Situacion s = baseMinimax();
            s.jugador = JAZMIN;
            s.mateAMi = mate;
            s.tablas = tablas;
            minimax.Dialogo.DialogoInterno d = dialogoM.generar(s);
            escribirMinimax(dialogoM.getCarita(d.emocion), d.frase);
        }
    }

    private void terminarPartida(String ganador, String mensaje, String terminacion) {
        if (terminada) {
            return;
        }
        terminada = true;
        finJuego = terminacion;
        timerSiguiente.stop();

        guardarPartida(ganador);
        memoriaM = minimax.MemoriaJugador.cargar(JAZMIN, minimax.MemoriaJugador.carpetaPartidasIA(), false);
        actualizarMarcador();

        final List<jazmin.Revision.Jugada> copia = new ArrayList<>(jugadasRevision);
        final String archivo = ultimoArchivoPGN;
        final String resultadoTxt = ganador == null ? "Tablas" : ganador.equals(JAZMIN) ? "Gané" : "Perdí";
        final String term = terminacion;
        final boolean enroque = logica.permitirEnroque;
        final int modoPartida = modo;
        final boolean jBlancas = jazminBlancas;
        revisionWorker = new SwingWorker<>() {
            @Override
            protected jazmin.Revision.Resultado doInBackground() {
                return jazmin.Revision.analizar(JAZMIN, modoPartida, enroque, copia, resultadoTxt, term, archivo, jBlancas);
            }
        };
        revisionWorker.execute();
        btnAnalisis.setEnabled(true);

        avanzarRotacion();

        estado(mensaje + " Guardada en partidas_IA" + (archivo == null ? "" : "/" + archivo)
                + "<br>Siguiente: " + describirPaso(paso));
        if (chkSeguidas.isSelected() && !pausada) {
            timerNueva.restart();
            estado(estadoActual + "  (nueva partida en 5 s)");
        }
    }

    private void mostrarAnalisis() {
        if (revisionWorker == null) {
            JOptionPane.showMessageDialog(this, "No hay análisis disponible.");
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            jazmin.Revision.Resultado r = revisionWorker.get();
            JTextArea area = new JTextArea(r.texto);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setCaretPosition(0);
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(580, 430));
            JOptionPane.showMessageDialog(this, sp, "Análisis de Jazmin", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No pude analizar la partida: " + e.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void agregarMarcasUltima(String marcas) {
        if (marcas.isEmpty() || movimientos.isEmpty()) {
            return;
        }
        int i = movimientos.size() - 1;
        movimientos.set(i, TableroLogica.insertarMarcas(movimientos.get(i), marcas));
    }

    private void marcarMate() {
        if (movimientos.isEmpty()) {
            return;
        }
        int i = movimientos.size() - 1;
        String u = movimientos.get(i).replace("+", "");
        int d = u.length();
        for (char c : new char[]{'@', 'θ'}) {
            int k = u.indexOf(c);
            if (k >= 0 && k < d) {
                d = k;
            }
        }
        u = u.substring(0, d) + "#" + u.substring(d);
        movimientos.set(i, u);
    }

    private String resultadoPGN(String ganador) {
        if (ganador == null) {
            return "1/2-1/2";
        }
        return ganador.equals(nombreBlancas) ? "1-0" : "0-1";
    }

    private String cabeceraPGN(String resultado) {
        TableroLogica.registrarTipos(tableroInicial, piezasUsadas);
        TableroLogica.registrarTipos(tablero, piezasUsadas);
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));
        return "[Event \"IA Match\"]\n"
                + "[Site \"Local Engine\"]\n"
                + "[Date \"" + fecha + "\"]\n"
                + "[Round \"-\"]\n"
                + "[White \"" + nombreBlancas + "\"]\n"
                + "[Black \"" + nombreNegras + "\"]\n"
                + "[Result \"" + resultado + "\"]\n"
                + "[Variant \"" + variantePGN(idxModo) + "\"]\n"
                + (modoDamas ? "[GameType \"26,W," + tableroInicial[0].length + "," + tableroInicial.length + ",A0,0\"]\n" : "")
                + "[FEN \"" + generarFEN(tableroInicial) + "\"]\n"
                + "[Termination \"" + finJuego + "\"]\n"
                + Piezas.cabeceraPGN(piezasUsadas) + "\n";
    }

    private String textoMovimientosPGN(String resultado) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < movimientos.size(); i += 2) {
            sb.append(i / 2 + 1).append(". ").append(movimientos.get(i));
            if (i + 1 < movimientos.size()) {
                sb.append(' ').append(movimientos.get(i + 1));
            }
            sb.append('\n');
        }
        sb.append(resultado).append('\n');
        return sb.toString();
    }

    private String generarNombreArchivo(File carpeta) {
        File[] files = carpeta.listFiles((d, n) -> n.endsWith(".txt"));
        int max = 0;
        if (files != null) {
            for (File f : files) {
                if (f.getName().matches("\\d{3,}-.*\\.txt")) {
                    max = Math.max(max, Integer.parseInt(f.getName().substring(0, f.getName().indexOf('-'))));
                }
            }
        }
        return String.format("%03d-%s_vs_%s.txt", max + 1, nombreBlancas, nombreNegras);
    }

    private void guardarPartida(String ganador) {
        try {
            File carpeta = minimax.MemoriaJugador.carpetaPartidasIA();
            String resultado = resultadoPGN(ganador);
            String contenido = cabeceraPGN(resultado) + textoMovimientosPGN(resultado);
            String nombre = generarNombreArchivo(carpeta);
            try (FileWriter w = new FileWriter(new File(carpeta, nombre))) {
                w.write(contenido);
            }
            ultimoArchivoPGN = nombre;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String letraPieza(int tipo) {
        Pieza p = Piezas.get(tipo);
        return p != null ? p.getNotacion() : "?";
    }

    private static String conPromocion(String notacion, int promocion) {
        if (promocion == 0) {
            return notacion;
        }
        boolean jaque = notacion.endsWith("+");
        String base = jaque ? notacion.substring(0, notacion.length() - 1) : notacion;
        return base + "=" + Piezas.notacionPromocion(promocion) + (jaque ? "+" : "");
    }

    private static String notacionDamas(Movimiento m, int size) {
        StringBuilder sb = new StringBuilder("" + (char) ('a' + m.fromCol) + (size - m.fromFila));
        if (m.ruta != null) {
            for (int i = 0; i + 1 < m.ruta.length; i += 2) {
                sb.append('x').append((char) ('a' + m.ruta[i + 1])).append(size - m.ruta[i]);
            }
        } else {
            sb.append('-').append((char) ('a' + m.toCol)).append(size - m.toFila);
        }
        return sb.toString();
    }

    private String aNotacion(Movimiento m, int[][] tab) {
        if (modoDamas) {
            return notacionDamas(m, tab.length);
        }
        int pieza = tab[m.fromFila][m.fromCol];
        int tipo = TableroLogica.tipo(pieza);

        if (tipo == 100 && Math.abs(m.toCol - m.fromCol) == 2) {
            return (m.toCol > m.fromCol) ? "O-O" : "O-O-O";
        }

        if (TableroLogica.esDragon(pieza)) {
            String notacionDragon = logica.notacionDragon(tab, m);
            int[][] copiaDragon = logica.copiarTablero(tab);
            TableroLogica.Estado estadoDragon = logica.guardarEstado();
            logica.hacerMovimiento(copiaDragon, m);
            boolean jaqueDragon = logica.enJaque(copiaDragon, pieza < 0);
            logica.restaurarEstado(estadoDragon);
            return jaqueDragon ? notacionDragon + "+" : notacionDragon;
        }

        char colDestino = (char) ('a' + m.toCol);
        int filaDestino = tab.length - m.toFila;
        boolean captura = tab[m.toFila][m.toCol] != 0;

        String notacion;
        if (tipo == 1) {
            notacion = captura
                    ? "" + (char) ('a' + m.fromCol) + "x" + colDestino + filaDestino
                    : "" + colDestino + filaDestino;
        } else {
            notacion = letraPieza(tipo) + (captura ? "x" : "") + colDestino + filaDestino;
        }

        if (TableroLogica.esPeonEspecial(pieza) && ((pieza > 0 && m.toFila == 0) || (pieza < 0 && m.toFila == tab.length - 1))) {
            notacion = notacion + "=" + Piezas.notacionPromocion(TableroLogica.destinoCoronacionEspecial(tipo));
        }

        int[][] copia = logica.copiarTablero(tab);
        TableroLogica.Estado estado = logica.guardarEstado();
        logica.hacerMovimiento(copia, m);
        if (tipo == 95 && (m.fromFila != m.toFila || m.fromCol != m.toCol)
                && copia[m.fromFila][m.fromCol] != 0) {
            char colOrigen = (char) ('a' + m.fromCol);
            int filaOrigen = tab.length - m.fromFila;
            notacion = letraPieza(tipo) + colDestino + filaDestino + "@" + colOrigen + filaOrigen;
        }
        boolean enemigo = pieza <= 0;
        if (logica.enJaque(copia, enemigo)) {
            notacion += "+";
        }
        logica.restaurarEstado(estado);
        return notacion;
    }

    private static String piezaAFEN(int pieza) {

        boolean blanca = pieza > 0;
        int id = Math.abs(pieza);

        if (TableroLogica.esPiezaDragon(pieza)) {
            return TableroLogica.fenDragon(pieza);
        }

        if (id >= 201 && id <= 300) {

            Pieza p = Piezas.get(id);

            if (p == null) {
                return "?";
            }

            String notacion = p.getNotacion();

            notacion = notacion.replace("(", "").replace(")", "");

            return (blanca ? "P" : "p") + "(" + notacion.toUpperCase() + ")";
        }

        if (id == 1 || id == 101) {
            return blanca ? "P" : "p";
        }

        Pieza p = Piezas.get(id);

        if (p == null) {
            return "?";
        }

        String notacion = p.getNotacion();

        return blanca ? notacion : notacion.toLowerCase();
    }

    private String generarFEN(int[][] tab) {
        StringBuilder fen = new StringBuilder();
        int n = tab.length;
        for (int i = 0; i < n; i++) {
            int vacias = 0;
            for (int j = 0; j < tab[i].length; j++) {
                if (tab[i][j] == 0) {
                    vacias++;
                    continue;
                }
                if (vacias > 0) {
                    fen.append(vacias);
                    vacias = 0;
                }
                fen.append(piezaAFEN(tab[i][j]));
            }
            if (vacias > 0) {
                fen.append(vacias);
            }
            if (i < n - 1) {
                fen.append('/');
            }
        }
        fen.append(" w ").append(logica.permitirEnroque ? "KQkq" : "-").append(" - 0 1");
        return fen.toString();
    }

    private void registrarHistorialIA(boolean turnoBlancas) {
        logica.registrarRepeticion(tablero, turnoBlancas);
        iaJazmin.registrarPosicion(tablero, turnoBlancas, mediosMovimientos);
        iaMinimax.registrarPosicion(tablero, turnoBlancas, mediosMovimientos);
        if (modo == 1 && logica.reglasEstandar()) {
            motorJazmin.registrar(tablero, turnoBlancas, logica, mediosMovimientos);
            motorMinimax.registrar(tablero, turnoBlancas, logica, mediosMovimientos);
        }
    }

    private String clavePosicion(boolean turnoBlancas) {
        StringBuilder sb = new StringBuilder();
        for (int[] fila : tablero) {
            for (int p : fila) {
                sb.append(p).append(',');
            }
        }
        sb.append(turnoBlancas ? 'w' : 'b');
        if (logica.permitirEnroque) {
            sb.append(logica.reyBlancoMovido ? 0 : 1).append(logica.reyNegroMovido ? 0 : 1)
                    .append(logica.torreBlancaIzqMovida ? 0 : 1).append(logica.torreBlancaDerMovida ? 0 : 1)
                    .append(logica.torreNegraIzqMovida ? 0 : 1).append(logica.torreNegraDerMovida ? 0 : 1);
        }
        return sb.toString();
    }

    private void refrescarTablero() {
        int n = tablero.length;
        int cols = tablero[0].length;
        if (casillas == null || casillas.length != n || casillas[0].length != cols) {
            reconstruirCasillas(n, cols);
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < cols; j++) {
                Casilla c = casillas[i][j];
                int pieza = tablero[i][j];
                c.enJaque = false;
                c.marco = logica.marcoMeta(i, j);
                c.etiquetaFila = null;
                c.etiquetaColumna = null;
                EstiloNeo.configurarTablero(c, tipoTablero, n, cols);
                c.inversa = inverso;
                if (tipoTablero == ModosJuego.TABLERO_XIANGQI) {
                    EstiloNeo.configurarXiangqi(c, logica);
                }
                EstiloNeo.decorar(c, n);
                EstiloNeo.configurarVacias(c, logica);
                c.setIcon(pieza == 0 || c.vacia ? null : icono(pieza));
                c.insignias = TableroLogica.esPeonEspecial(pieza) && TableroLogica.insigniaPropia(pieza) == null
                        ? null : logica.insigniasEnCasilla(pieza, i, j, cols);
                c.insigniaNegra = pieza < 0;
                boolean ultima = (i == ultDesdeF && j == ultDesdeC) || (i == ultHastaF && j == ultHastaC);
                if (ultima) {
                    EstiloNeo.resaltar(c, EstiloNeo.ultimaJugada());
                } else {
                    EstiloNeo.fondoNormal(c);
                }
            }
        }
        EstiloNeo.marcarJaques(tablero, logica, (f, c) -> casillas[f][c]);
        panelTablero.repaint();
    }

    private IconoPieza icono(int pieza) {
        IconoPieza cache = iconos.get(pieza);
        if (cache != null) {
            return cache;
        }
        IconoPieza icon = null;
        try {
            Pieza p = Piezas.get(TableroLogica.tipo(pieza));
            if (p != null) {
                BufferedImage img = Imagenes.cargarPieza(p.getImg(pieza < 0), TableroLogica.esZombi(pieza), TableroLogica.tonoPieza(pieza), TableroLogica.escalaPieza(pieza));
                img = Imagenes.cuadranteDragon(img, TableroLogica.cuadranteDragon(pieza));
                icon = new IconoPieza(img);
                iconos.put(pieza, icon);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return icon;
    }

    private void escribirJazmin(String carita, String frase) {
        txtCaritaJ.setText(carita);
        txtFraseJ.setText(frase);
        txtFraseJ.setCaretPosition(0);
    }

    private void escribirMinimax(String carita, String frase) {
        txtCaritaM.setText(carita);
        txtFraseM.setText(frase);
        txtFraseM.setCaretPosition(0);
    }

    private String generarHTMLPartida() {
        return EstiloNeo.htmlJugadas(nombreBlancas + " vs " + nombreNegras, movimientos);
    }

    public static void main(String[] args) {
        Temas.instalar();
        java.awt.EventQueue.invokeLater(() -> new TableroIAs().setVisible(true));
    }
}
