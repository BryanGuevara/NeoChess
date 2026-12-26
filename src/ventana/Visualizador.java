package ventana;

import javax.swing.*;
import java.awt.*;
import clases.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class Visualizador extends javax.swing.JFrame implements Tematizable {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Visualizador.class.getName());

    private int tamanioTablero = 9;
    private int[][] tablero = new int[tamanioTablero][tamanioTablero];
    private Casilla casillaSeleccionada = null;
    int idPieza = 0;
    private int familiaActual = 0;
    private int varianteActual = 1;

    private TableroLogica logica;

    private static final int INTERVALO_ANIMACION_MS = 600;
    private static final int PAUSA_ANIMACION_MS = 2000;
    private static final int PROBABILIDAD_PAUSA = 20;
    private javax.swing.JButton btnAnimar;
    private javax.swing.JButton btnVolver;
    private javax.swing.Timer reloj;
    private boolean animando = false;
    private boolean pensando = false;

    private boolean colocandoDuck = false;
    private int duckFila = -1, duckCol = -1;
    private int piezaColocar = 0;
    private JButton botonPaletaSeleccionado;

    private static final int INTERVALO_LAPIDA_MS = 10000;
    private javax.swing.Timer relojLapida;
    private final inteligencia.Cazador cazador = new inteligencia.Cazador();
    private final java.util.Random azar = new java.util.Random();

    public Visualizador() {
        initComponents();
        crearBotonAnimar();
        construirDisposicion();
        aplicarEstiloNeo();

        setTitle("Visualizador");
        clases.IconoVentana.aplicarModo(this, 101);
        setLocationRelativeTo(null);
        CheckJugable.setEnabled(false);
        CheckCapturable.setEnabled(false);
        CheckCoronable.setEnabled(false);
        colorearChecks(CheckJugable, CheckCapturable, CheckCoronable);
        TxtInfo.setFocusable(false);
        btnAnterior.setFocusable(false);
        btnSiguiente.setFocusable(false);
        btnPiezaBlanca.setFocusable(false);
        btnPiezaNegra.setFocusable(false);
        logica = new TableroLogica();

        logica.coronaciones = ModosJuego.todasLasCoronaciones();

        cargarCmb();
        inicializarTablero();
        configurarPanel();
        generarTableroVisual();
    }

    public void inicializarTablero() {

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {
                tablero[i][j] = 0;
            }
        }

        detenerLapida();

            if (idPieza == TableroLogica.ID_DRAGON) {
                TableroLogica.colocarDragon(tablero, 4, 4, 1, 0);
            } else {
                tablero[4][4] = idPieza == 97 ? TableroLogica.hidraConPasoDeRey(1) : idPieza;
            }
            cazador.reiniciar();
            colocandoDuck = false;

        logica.tablero = tablero;
        logica.iniciarEstadoPeones(tablero);

        if (idPieza == TableroLogica.ID_LAPIDA) {
            iniciarLapida();
        }
    }

    private void iniciarLapida() {
        detenerLapida();
        relojLapida = new javax.swing.Timer(INTERVALO_LAPIDA_MS, e -> {
            if (animando || idPieza != TableroLogica.ID_LAPIDA) {
                return;
            }
            List<int[]> nuevos = logica.generarZombiesLapidas(tablero, 1, false, azar);
            if (!nuevos.isEmpty()) {
                casillaSeleccionada = null;
                quitarColores();
                generarTableroVisual();
            }
        });
        relojLapida.setRepeats(true);
        relojLapida.start();
    }

    private void detenerLapida() {
        if (relojLapida != null) {
            relojLapida.stop();
            relojLapida = null;
        }
    }

    private static class CuadroEstado implements Icon {

        private static final Color VERDE = new Color(46, 204, 113);
        private static final Color ROJO = new Color(231, 76, 60);
        private static final int TAM = 14;
        private final boolean si;

        CuadroEstado(boolean si) {
            this.si = si;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = si ? VERDE : ROJO;
            g2.setColor(base);
            g2.fillRoundRect(x, y, TAM, TAM, 4, 4);
            g2.setColor(base.darker());
            g2.drawRoundRect(x, y, TAM - 1, TAM - 1, 4, 4);
            if (si) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 3, y + 7, x + 6, y + 10);
                g2.drawLine(x + 6, y + 10, x + 11, y + 4);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return TAM;
        }

        @Override
        public int getIconHeight() {
            return TAM;
        }
    }

    private void colorearChecks(JCheckBox... checks) {
        Icon no = new CuadroEstado(false);
        Icon si = new CuadroEstado(true);
        for (JCheckBox c : checks) {
            c.setIcon(no);
            c.setDisabledIcon(no);
            c.setSelectedIcon(si);
            c.setDisabledSelectedIcon(si);
        }
    }

    private String[] insigniasVista(int pieza) {
        if (TableroLogica.esPeonEspecial(pieza) && TableroLogica.insigniaPropia(pieza) == null) {
            return null;
        }
        if (TableroLogica.tipo(pieza) == 97) {
            int pasoDeRey = TableroLogica.hidraMascara(TableroLogica.hidraConPasoDeRey(1));
            int heredado = TableroLogica.extra(pieza) & ~pasoDeRey;
            return TableroLogica.insignias(TableroLogica.hidraConMascara(heredado, pieza > 0 ? 1 : -1));
        }
        return TableroLogica.insignias(pieza);
    }

    private void aplicarEstiloNeo() {
        EstiloNeo.estilizarPanelTablero(jPanel1);
        btnPiezaBlanca.setBackground(EstiloNeo.casillaClara());
        btnPiezaNegra.setBackground(EstiloNeo.casillaOscura());
        EstiloNeo.aplicarTema(getContentPane());
    }

    @Override
    public void refrescarTema() {
        aplicarEstiloNeo();
        Pieza elegida = familiaActual == 0 ? null : Piezas.get(familiaActual, varianteActual);
        if (elegida != null) {
            cargarSpritesPieza(elegida);
            mostrarInfo(elegida);
        }
        generarTableroVisual();
    }

    public void configurarPanel() {
        jPanel1.setLayout(new CuadriculaCuadrada(tamanioTablero, tamanioTablero));
    }

    private JPanel panelInfo;

    private void construirDisposicion() {
        panelInfo = new JPanel(new GridBagLayout());

        CmbPiezas.setPreferredSize(new Dimension(390, 37));
        CmbPiezas.setMinimumSize(new Dimension(40, 37));
        jButton1.setPreferredSize(new Dimension(90, 37));
        btnAnterior.setPreferredSize(new Dimension(50, 28));
        btnSiguiente.setPreferredSize(new Dimension(50, 28));
        LblVariante.setMinimumSize(new Dimension(20, 28));

        JPanel filaChecks = new JPanel(new GridLayout(1, 3, 6, 0));
        filaChecks.add(CheckJugable);
        filaChecks.add(CheckCapturable);
        filaChecks.add(CheckCoronable);

        jScrollPane1.setPreferredSize(new Dimension(390, 185));
        jScrollPane1.setMinimumSize(new Dimension(40, 80));

        JPanel previas = new JPanel(new CuadriculaCuadrada(1, 2));
        previas.add(btnPiezaBlanca);
        previas.add(btnPiezaNegra);
        JPanel sprites = new JPanel(new BorderLayout(6, 0));
        sprites.setPreferredSize(new Dimension(320, 150));
        sprites.setMinimumSize(new Dimension(40, 70));
        sprites.add(crearColumnaCuadros(0), BorderLayout.WEST);
        sprites.add(previas, BorderLayout.CENTER);
        sprites.add(crearColumnaCuadros(5), BorderLayout.EAST);

        JPanel acciones = new JPanel(new GridLayout(1, 2, 10, 0));
        btnAnimar.setPreferredSize(new Dimension(160, 37));
        btnVolver.setPreferredSize(new Dimension(160, 37));
        acciones.add(btnAnimar);
        acciones.add(btnVolver);

        Insets ninguno = new Insets(0, 0, 0, 0);
        Insets abajo = new Insets(0, 0, 6, 0);
        CmbPiezas.setVisible(true);
        jButton1.setVisible(false);
        panelInfo.add(CmbPiezas, celda(0, 0, 3, 1, 1, 0, abajo));
        JPanel navegacion = new JPanel(new GridLayout(1, 3, 6, 0));
        navegacion.add(btnAnterior);
        navegacion.add(LblVariante);
        navegacion.add(btnSiguiente);
        panelInfo.add(navegacion, celda(0, 1, 3, 1, 1, 0, abajo));
        panelInfo.add(filaChecks, celda(0, 2, 3, 1, 1, 0, abajo));
        panelInfo.add(jScrollPane1, celda(0, 3, 3, 1, 1, 1, abajo));
        panelInfo.add(sprites, celda(0, 4, 3, 1, 1, 0, abajo));
        panelInfo.add(acciones, celda(0, 5, 3, 1, 1, 0, ninguno));

        JScrollPane paleta = crearPaletaPiezas();
        paleta.setPreferredSize(new Dimension(190, 650));
        paleta.setMinimumSize(new Dimension(145, 200));

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout(8, 0));
        getContentPane().add(paleta, BorderLayout.WEST);
        getContentPane().add(jPanel1, BorderLayout.CENTER);
        getContentPane().add(panelInfo, BorderLayout.EAST);
        jPanel1.setPreferredSize(new Dimension(600, 600));
        panelInfo.setPreferredSize(new Dimension(400, 600));
        setMinimumSize(new Dimension(1050, 650));
        setSize(1250, 760);
    }

    private JScrollPane crearPaletaPiezas() {
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        List<JPanel> gruposResponsivos = new java.util.ArrayList<>();
        List<Integer> reyes = new java.util.ArrayList<>();
        List<Integer> piezas = new java.util.ArrayList<>();
        List<Integer> peones = new java.util.ArrayList<>();
        List<Integer> muros = new java.util.ArrayList<>();
        for (Pieza p : Piezas.getAll()) {
            int id = p.getId();
            String tipo = p.getTipo() == null ? "" : p.getTipo();
            if (tipo.contains("Boss") || (id > 100 && id != 200 && id != 201)) continue;
            if (tipo.contains("Rey")) reyes.add(id);
            else if (tipo.contains("Peón")) peones.add(id);
            else if (tipo.contains("Muro")) {
                if (!p.getNombre().equalsIgnoreCase("Duck")) muros.add(id);
            } else if (tipo.contains("Pieza")) piezas.add(id);
        }
        agregarSeccionPaleta(barra, "Reyes negros", reyes, gruposResponsivos);
        agregarSeccionPaleta(barra, "Piezas negras", piezas, gruposResponsivos);
        agregarSeccionPaleta(barra, "Peones negros", peones, gruposResponsivos);
        agregarSeccionPaleta(barra, "Variantes de movimiento", java.util.Arrays.asList(25, 26, 27, 29), gruposResponsivos);
        List<Integer> especiales = new java.util.ArrayList<>();
        for (int id = 202; id <= 300; id++) {
            if (id > 289 && id < 300) continue;
            if (Piezas.get(id) != null) especiales.add(id);
        }
        agregarSeccionPaleta(barra, "Peones especiales negros", especiales, gruposResponsivos);
        agregarSeccionPaleta(barra, "Muros", muros, gruposResponsivos);
        JScrollPane scroll = new JScrollPane(barra, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        // Ajusta las columnas al ancho real disponible para evitar que la paleta
        // quede cortada cuando el visualizador se muestra en ventanas estrechas.
        Runnable ajustarColumnas = () -> {
            int ancho = scroll.getViewport().getExtentSize().width;
            if (ancho <= 0) ancho = scroll.getWidth();
            int columnas = Math.max(1, (ancho + 4) / 62);
            for (JPanel grupo : gruposResponsivos) {
                if (grupo.getLayout() instanceof GridLayout) {
                    ((GridLayout) grupo.getLayout()).setColumns(columnas);
                    grupo.revalidate();
                }
            }
            barra.revalidate();
        };
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarColumnas.run();
            }
        });
        barra.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                ajustarColumnas.run();
            }
        });
        SwingUtilities.invokeLater(ajustarColumnas);
        return scroll;
    }

    private void agregarSeccionPaleta(JPanel barra, String titulo, List<Integer> ids, List<JPanel> gruposResponsivos) {
        if (ids.isEmpty()) return;
        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(encabezado.getFont().deriveFont(Font.BOLD));
        encabezado.setAlignmentX(Component.LEFT_ALIGNMENT);
        barra.add(encabezado);
        JPanel grupo = new JPanel(new GridLayout(0, 2, 4, 4));
        // La cantidad de columnas se recalcula según el ancho del JScrollPane.
        // Se registra el grupo en la lista compartida por la paleta.
        for (int id : ids) {
            Pieza pieza = Piezas.get(id);
            if (pieza == null) continue;
            JButton b = new JButton();
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(58, 42));
            b.setMinimumSize(new Dimension(48, 38));
            b.setMargin(new Insets(2, 2, 2, 2));
            b.setToolTipText(pieza.getNombre());
            try {
                BufferedImage imagen = Imagenes.cargarPieza(pieza.getImg(true), false,
                        TableroLogica.tonoPieza(-id), TableroLogica.escalaPieza(id));
                if (imagen != null) b.setIcon(new ImageIcon(Insignias.propia(imagen, -id).getScaledInstance(32, 32, Image.SCALE_SMOOTH)));
                else b.setText(pieza.getNotacion());
            } catch (Exception ex) {
                b.setText(pieza.getNotacion());
            }
            b.addActionListener(e -> seleccionarPiezaParaColocar(-id, b));
            grupo.add(b);
        }
        grupo.setAlignmentX(Component.LEFT_ALIGNMENT);
        gruposResponsivos.add(grupo);
        barra.add(grupo);
        barra.add(Box.createVerticalStrut(6));
    }

    private void seleccionarPiezaParaColocar(int idNegativo, JButton boton) {
        if (piezaColocar == idNegativo) {
            piezaColocar = 0;
            if (botonPaletaSeleccionado != null) {
                botonPaletaSeleccionado.setBorder(UIManager.getBorder("Button.border"));
            }
            botonPaletaSeleccionado = null;
            return;
        }
        if (botonPaletaSeleccionado != null) {
            botonPaletaSeleccionado.setBorder(UIManager.getBorder("Button.border"));
        }
        piezaColocar = idNegativo;
        botonPaletaSeleccionado = boton;
        boton.setBorder(BorderFactory.createLineBorder(EstiloNeo.seleccion(), 3));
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

    public void generarTableroVisual() {

        jPanel1.removeAll();
        java.util.Map<Integer, IconoPieza> iconos = new java.util.HashMap<>();

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {

                Casilla c = new Casilla(i, j);
                EstiloNeo.decorar(c, tamanioTablero);

                EstiloNeo.fondoNormal(c);
                EstiloNeo.estilizarCasilla(c);

                int pieza = tablero[i][j];

                if (pieza != 0) {

                    try {
                        Pieza p = Piezas.get(TableroLogica.tipo(pieza));

                        if (p != null) {
                            IconoPieza icono = iconos.get(pieza);
                            if (icono == null) {
                                BufferedImage img = Imagenes.cargarPieza(p.getImg(pieza < 0), TableroLogica.esZombi(pieza), TableroLogica.tonoPieza(pieza), TableroLogica.escalaPieza(pieza));
                                img = Imagenes.cuadranteDragon(img, TableroLogica.cuadranteDragon(pieza));
                                icono = new IconoPieza(img);
                                iconos.put(pieza, icono);
                            }
                            c.setIcon(icono);
                            c.setText("");
                            c.insignias = logica.insigniasEnCasilla(pieza, i, j, tamanioTablero);
                            c.insigniaNegra = pieza < 0;

                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        c.setText(String.valueOf(pieza));
                    }

                } else {
                    c.setIcon(null);
                    c.setText("");
                }

                c.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mousePressed(java.awt.event.MouseEvent evt) {
                        manejarClic(c);
                    }
                });

                jPanel1.add(c);
            }
        }

        jPanel1.revalidate();
        jPanel1.repaint();
    }

    public void manejarClic(Casilla c) {

        if (logica == null || animando) {
            return;
        }

        int pieza = tablero[c.fila][c.col];

        if (colocandoDuck) {
            colocarDuckEn(c);
            return;
        }
        if (piezaColocar != 0) {
            tablero[c.fila][c.col] = piezaColocar;
            casillaSeleccionada = null;
            quitarColores();
            generarTableroVisual();
            return;
        }
        if (pieza > 0 && TableroLogica.tipo(pieza) == 13) {
            iniciarColocacionDuck(c);
            return;
        }

        if (casillaSeleccionada == null) {

            if (pieza > 0) {

                quitarColores();

                seleccionarPieza(c);

            }

            return;
        }

        int fromFila = casillaSeleccionada.fila;
        int fromCol = casillaSeleccionada.col;

        List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);

        Movimiento elegido = null;

        for (Movimiento m : movimientos) {
            if (m.fromFila == fromFila && m.fromCol == fromCol
                    && m.toFila == c.fila && m.toCol == c.col) {

                elegido = m;
                break;
            }
        }

        if (elegido != null) {

            if (logica.esCoronacion(tablero, elegido)) {
                elegido.promocion = mostrarPromocion();
            }
            logica.hacerMovimiento(tablero, elegido);

            casillaSeleccionada = null;
            quitarColores();
            generarTableroVisual();

            return;
        }

        if (pieza > 0) {
            quitarColores();
            seleccionarPieza(c);
        } else {
            casillaSeleccionada = null;
            quitarColores();
        }
    }

    private void seleccionarPieza(Casilla c) {
        int[] ancla = TableroLogica.anclaDragon(tablero, c.fila, c.col);
        if (ancla != null && tablero[c.fila][c.col] > 0) {
            Casilla a = obtenerCasilla(ancla[0], ancla[1]);
            if (a != null) {
                c = a;
            }
        }
        casillaSeleccionada = c;
        EstiloNeo.resaltar(c, EstiloNeo.seleccion());
        if (TableroLogica.esDragon(tablero[c.fila][c.col])) {
            for (int[] celda : TableroLogica.celdasDragon(c.fila, c.col)) {
                Casilla parte = obtenerCasilla(celda[0], celda[1]);
                if (parte != null) {
                    EstiloNeo.resaltar(parte, EstiloNeo.seleccion());
                }
            }
        }
        mostrarMovimientos(c);
    }

    private void mostrarMovimientos(Casilla origen) {

        List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);

        for (Movimiento m : movimientos) {

            if (m.fromFila == origen.fila && m.fromCol == origen.col) {

                Casilla destino = obtenerCasilla(m.toFila, m.toCol);

                if (destino != null) {

                    boolean captura = TableroLogica.esDragon(tablero[origen.fila][origen.col])
                            ? !logica.capturasDragon(tablero, m).isEmpty()
                            : tablero[m.toFila][m.toCol] != 0;
                    EstiloNeo.marcarDestino(destino, captura);
                }
            }
        }
    }

    public int mostrarPromocion() {

        return PanelCoronacion.elegir(this, logica.coronaciones, false);
    }

    public Casilla obtenerCasilla(int fila, int col) {
        for (Component comp : jPanel1.getComponents()) {
            if (comp instanceof Casilla) {
                Casilla c = (Casilla) comp;
                if (c.fila == fila && c.col == col) {
                    return c;
                }
            }
        }
        return null;
    }

    public void quitarColores() {
        for (Component comp : jPanel1.getComponents()) {
            if (comp instanceof Casilla) {
                Casilla c = (Casilla) comp;
                c.seleccionada = false;
                c.marca = Casilla.Marca.NINGUNA;
                EstiloNeo.fondoNormal(c);
                c.setBorderPainted(false);
                c.repaint();
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextField1 = new javax.swing.JTextField();
        CmbPiezas = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        btnAnterior = new javax.swing.JButton();
        LblVariante = new javax.swing.JLabel();
        btnSiguiente = new javax.swing.JButton();
        CheckJugable = new javax.swing.JCheckBox();
        CheckCapturable = new javax.swing.JCheckBox();
        btnPiezaBlanca = new javax.swing.JButton();
        btnPiezaNegra = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        TxtInfo = new javax.swing.JEditorPane();
        CheckCoronable = new javax.swing.JCheckBox();
        jButton1 = new javax.swing.JButton();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        CmbPiezas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Piezas" }));
        CmbPiezas.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CmbPiezasItemStateChanged(evt);
            }
        });
        getContentPane().add(CmbPiezas, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 10, 230, 37));

        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 556, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 556, Short.MAX_VALUE)
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 10, 560, 560));

        btnAnterior.setText("<");
        btnAnterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnteriorActionPerformed(evt);
            }
        });
        getContentPane().add(btnAnterior, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 50, 50, 28));

        LblVariante.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LblVariante.setText("1/1");
        getContentPane().add(LblVariante, new org.netbeans.lib.awtextra.AbsoluteConstraints(695, 50, 220, 28));

        btnSiguiente.setText(">");
        btnSiguiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSiguienteActionPerformed(evt);
            }
        });
        getContentPane().add(btnSiguiente, new org.netbeans.lib.awtextra.AbsoluteConstraints(920, 50, 50, 28));

        CheckJugable.setText("Jugable");
        getContentPane().add(CheckJugable, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 10, 100, -1));

        CheckCapturable.setText("Capturable");
        getContentPane().add(CheckCapturable, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 30, 90, -1));

        btnPiezaBlanca.setBackground(new java.awt.Color(255, 255, 255));
        btnPiezaBlanca.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        getContentPane().add(btnPiezaBlanca, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 430, 115, 115));

        btnPiezaNegra.setBackground(new java.awt.Color(0, 0, 0));
        btnPiezaNegra.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        getContentPane().add(btnPiezaNegra, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 430, 115, 115));

        TxtInfo.setEditable(false);
        TxtInfo.setContentType("text/html"); // NOI18N
        jScrollPane1.setViewportView(TxtInfo);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 85, 430, 340));

        CheckCoronable.setText("Coronación");
        getContentPane().add(CheckCoronable, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 50, 110, -1));

        jButton1.setText("Añadir");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 10, 90, 37));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void CmbPiezasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CmbPiezasItemStateChanged
        String item = (String) CmbPiezas.getSelectedItem();

        if (item != null) {
            familiaActual = Integer.parseInt(item.split(" - ")[0].trim());
            varianteActual = 1;
            mostrarVariante();
        }
    }//GEN-LAST:event_CmbPiezasItemStateChanged

    private void btnAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnteriorActionPerformed
        int total = Piezas.totalVariantes(familiaActual);
        if (total > 1) {
            varianteActual = varianteActual > 1 ? varianteActual - 1 : total;
            mostrarVariante();
        }
    }//GEN-LAST:event_btnAnteriorActionPerformed

    private void btnSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSiguienteActionPerformed
        int total = Piezas.totalVariantes(familiaActual);
        if (total > 1) {
            varianteActual = varianteActual < total ? varianteActual + 1 : 1;
            mostrarVariante();
        }
    }//GEN-LAST:event_btnSiguienteActionPerformed

    private void mostrarVariante() {
        Pieza p = Piezas.get(familiaActual, varianteActual);
        if (p == null) {
            return;
        }

        int total = Piezas.totalVariantes(familiaActual);
        LblVariante.setText(varianteActual + "/" + total);
        btnAnterior.setEnabled(total > 1);
        btnSiguiente.setEnabled(total > 1);

        String tipoPieza = p.getTipo() == null ? "" : p.getTipo();
        btnPiezaNegra.setVisible(!(tipoPieza.contains("Muro") && p.getId() != 96));

        idPieza = p.getId();
        piezaColocar = 0;
        if (botonPaletaSeleccionado != null) {
            botonPaletaSeleccionado.setBorder(UIManager.getBorder("Button.border"));
            botonPaletaSeleccionado = null;
        }
        casillaSeleccionada = null;

        CheckJugable.setSelected(p.isJugable());
        CheckCapturable.setSelected(p.isCapturable());
        CheckCoronable.setSelected(p.isCoronable());

        mostrarInfo(p);
        cargarSpritesPieza(p);

        inicializarTablero();
        generarTableroVisual();
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String aHtml(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>");
    }

    private void aplicarEstiloInfo() {
        String color = hex(Temas.actual().texto());
        javax.swing.text.html.HTMLEditorKit kit = new javax.swing.text.html.HTMLEditorKit();
        javax.swing.text.html.StyleSheet css = new javax.swing.text.html.StyleSheet();
        css.addStyleSheet(kit.getStyleSheet());
        css.addRule("body { font-family: SansSerif; font-size: 10pt; color: " + color + "; }");
        css.addRule("h1 { font-size: 15pt; color: " + color + "; }");
        css.addRule("h3 { font-size: 12pt; color: " + color + "; }");
        css.addRule("p { color: " + color + "; }");
        kit.setStyleSheet(css);
        TxtInfo.setEditorKit(kit);
    }

    private void mostrarInfo(Pieza p) {
        aplicarEstiloInfo();
        String html = "<html><body>"
                + "<h1>" + aHtml(p.getNombre()) + "</h1>"
                + "<p>Notación: " + aHtml(p.getNotacion()) + "</p>"
                + "<p>Tipo: " + aHtml(p.getTipo()) + "</p>"
                + "<p>Valor: " + aHtml(p.getValor()) + "</p>"
                + "<br/>"
                + "<h3>" + aHtml(p.getDescripcion()) + "</h3>"
                + "<p>" + aHtml(p.getMovimientos()) + "</p>"
                + "</body></html>";
        TxtInfo.setText(html);
        TxtInfo.setCaretPosition(0);
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed

        java.util.Random random = new java.util.Random();

        Pieza p = null;

        while (p == null) {
            int id = random.nextInt(89) + 1;

            p = Piezas.get(id);

        }

        java.util.List<Casilla> vacias = new java.util.ArrayList<>();

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {

                if (tablero[i][j] == 0) {
                    vacias.add(new Casilla(i, j));
                }
            }
        }

        if (vacias.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El tablero está lleno.");
            return;
        }

        Casilla destino = vacias.get(random.nextInt(vacias.size()));

        tablero[destino.fila][destino.col] = -p.getId();

        colocandoDuck = false;
        generarTableroVisual();

        if (animando) {
            programarSiguiente(INTERVALO_ANIMACION_MS);
        }

    }//GEN-LAST:event_jButton1ActionPerformed

    private void iniciarColocacionDuck(Casilla duck) {
        quitarColores();
        casillaSeleccionada = null;
        colocandoDuck = true;
        duckFila = duck.fila;
        duckCol = duck.col;
        EstiloNeo.resaltar(duck, EstiloNeo.seleccion());

        for (Component comp : jPanel1.getComponents()) {
            if (comp instanceof Casilla) {
                Casilla cs = (Casilla) comp;
                if (tablero[cs.fila][cs.col] == 0) {
                    EstiloNeo.fondoDuck(cs);
                }
            }
        }
    }

    private void colocarDuckEn(Casilla destino) {
        if (tablero[destino.fila][destino.col] == 0) {
            int duck = tablero[duckFila][duckCol];
            tablero[duckFila][duckCol] = 0;
            tablero[destino.fila][destino.col] = duck;
        }
        colocandoDuck = false;
        duckFila = duckCol = -1;
        quitarColores();
        generarTableroVisual();
    }

    private void crearBotonAnimar() {
        btnAnimar = new javax.swing.JButton("Animar");
        btnAnimar.setFocusable(false);
        btnAnimar.addActionListener(e -> alternarAnimacion());
        getContentPane().add(btnAnimar, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 565, 160, 37));
        btnVolver = new javax.swing.JButton("Volver");
        btnVolver.setFocusable(false);
        btnVolver.addActionListener(e -> Navegacion.volver(this));
        getContentPane().add(btnVolver, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 565, 160, 37));
        pack();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                detenerAnimacion();
                detenerLapida();
            }
        });
    }

    private void alternarAnimacion() {
        if (animando) {
            detenerAnimacion();
        } else {
            iniciarAnimacion();
        }
    }

    private void iniciarAnimacion() {
        animando = true;
        colocandoDuck = false;
        btnAnimar.setText("Detener");
        casillaSeleccionada = null;
        quitarColores();
        cazador.reiniciar();
        programarSiguiente(400);
    }

    private void detenerAnimacion() {
        animando = false;
        if (reloj != null) {
            reloj.stop();
        }
        if (btnAnimar != null) {
            btnAnimar.setText("Animar");
        }
    }

    private void programarSiguiente(int ms) {
        if (reloj != null) {
            reloj.stop();
        }
        reloj = new javax.swing.Timer(ms, e -> moverSolo());
        reloj.setRepeats(false);
        reloj.start();
    }

    private void moverSolo() {
        if (!animando) {
            return;
        }
        if (pensando) {
            programarSiguiente(300);
            return;
        }
        pensando = true;
        final int[][] foto = logica.copiarTablero(tablero);

        new javax.swing.SwingWorker<Movimiento, Void>() {
            @Override
            protected Movimiento doInBackground() {
                return cazador.elegir(foto, true);
            }

            @Override
            protected void done() {
                pensando = false;
                if (!animando) {
                    return;
                }
                int siguiente = azar.nextInt(100) < PROBABILIDAD_PAUSA ? PAUSA_ANIMACION_MS : INTERVALO_ANIMACION_MS;
                try {
                    Movimiento m = get();
                    if (!java.util.Arrays.deepEquals(foto, tablero)) {
                        siguiente = 500;
                    } else if (m != null) {
                        logica.hacerMovimiento(tablero, m);
                        casillaSeleccionada = null;
                        quitarColores();
                        generarTableroVisual();
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.WARNING, "Animación", ex);
                }
                programarSiguiente(siguiente);
            }
        }.execute();
    }

    public static void main(String args[]) {
        Temas.instalar();

        java.awt.EventQueue.invokeLater(() -> new Visualizador().setVisible(true));
    }

    // Cuadritos de color (piezas del modo multijugador): 5 a la izquierda de la vista previa blanca y 5 a la derecha de la negra,
    // en orden alfabético del color. Si la pieza no tiene versión en ese color, el cuadrito desaparece.
    private static final clases.ColorMP[] COLORES_ALFABETICOS = clases.ColorMP.alfabetico();
    private final javax.swing.JButton[] cuadrosColor = new javax.swing.JButton[COLORES_ALFABETICOS.length];
    private clases.ColorMP colorBlanca;
    private clases.ColorMP colorNegra;
    private Pieza piezaMostrada;
    private javax.swing.JButton cuadroBlanco;
    private javax.swing.JButton cuadroNegro;

    private JPanel crearColumnaCuadros(int desde) {
        JPanel col = new JPanel(new GridLayout(6, 1, 0, 4));
        for (int k = desde; k < desde + 5; k++) {
            final clases.ColorMP color = COLORES_ALFABETICOS[k];
            final boolean izquierda = k < 5;
            javax.swing.JButton b = new javax.swing.JButton();
            b.setPreferredSize(new Dimension(24, 24));
            b.setBackground(color.color);
            b.setOpaque(true);
            b.setFocusable(false);
            b.setToolTipText(color.nombre);
            b.addActionListener(e -> {
                if (izquierda) {
                    colorBlanca = colorBlanca == color ? null : color;
                } else {
                    colorNegra = colorNegra == color ? null : color;
                }
                if (piezaMostrada != null) {
                    cargarSpritesPieza(piezaMostrada);
                }
            });
            cuadrosColor[k] = b;
            col.add(b);
        }
        // Último cuadro: volver a la pieza normal (blanca a la izquierda, negra a la derecha).
        final boolean izq = desde == 0;
        javax.swing.JButton normal = new javax.swing.JButton();
        normal.setPreferredSize(new Dimension(24, 24));
        normal.setBackground(izq ? new Color(245, 240, 228) : new Color(35, 35, 38));
        normal.setOpaque(true);
        normal.setFocusable(false);
        normal.setToolTipText(izq ? "Blanco" : "Negro");
        normal.addActionListener(e -> {
            if (izq) {
                colorBlanca = null;
            } else {
                colorNegra = null;
            }
            if (piezaMostrada != null) {
                cargarSpritesPieza(piezaMostrada);
            }
        });
        if (izq) {
            cuadroBlanco = normal;
        } else {
            cuadroNegro = normal;
        }
        col.add(normal);
        return col;
    }

    private static void marcarNormal(javax.swing.JButton b, boolean elegido) {
        if (b != null) {
            b.setBorder(javax.swing.BorderFactory.createLineBorder(
                    elegido ? Temas.actual().acento() : new Color(0, 0, 0, 120), elegido ? 3 : 1));
        }
    }

    private void actualizarCuadrosColor(Pieza p) {
        for (int k = 0; k < cuadrosColor.length; k++) {
            clases.ColorMP c = COLORES_ALFABETICOS[k];
            boolean existe = clases.ImagenesMP.existe(p, c);
            cuadrosColor[k].setVisible(existe);
            boolean elegido = c == (k < 5 ? colorBlanca : colorNegra);
            cuadrosColor[k].setBorder(javax.swing.BorderFactory.createLineBorder(
                    elegido ? Temas.actual().acento() : new Color(0, 0, 0, 120), elegido ? 3 : 1));
        }
        marcarNormal(cuadroBlanco, colorBlanca == null);
        marcarNormal(cuadroNegro, colorNegra == null);
    }

    private void cargarSpritesPieza(Pieza p) {
        piezaMostrada = p;

        try {
            boolean esZombiVista = p.getId() > 100 && p.getId() < 200;
            BufferedImage imgBlanca = Imagenes.cargarPieza(p.getImg(false), esZombiVista, TableroLogica.tonoPieza(p.getId()), TableroLogica.escalaPieza(p.getId()));

            btnPiezaBlanca.setIcon(new IconoPieza(Insignias.propia(imgBlanca, p.getId()), 5));

            BufferedImage imgNegra = Imagenes.cargarPieza(p.getImg(true), esZombiVista, TableroLogica.tonoPieza(-p.getId()), TableroLogica.escalaPieza(p.getId()));

            btnPiezaNegra.setIcon(new IconoPieza(Insignias.propia(imgNegra, -p.getId()), 5));

            if (colorBlanca != null && clases.ImagenesMP.existe(p, colorBlanca)) {
                btnPiezaBlanca.setIcon(new IconoPieza(Insignias.propia(clases.ImagenesMP.pieza(p.getId(), colorBlanca), p.getId()), 5));
            }
            if (colorNegra != null && clases.ImagenesMP.existe(p, colorNegra)) {
                btnPiezaNegra.setIcon(new IconoPieza(Insignias.propia(clases.ImagenesMP.pieza(p.getId(), colorNegra), p.getId()), 5));
            }
            actualizarCuadrosColor(p);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reiniciarJuego() {
        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {
                tablero[i][j] = 0;
            }
        }

        tablero[4][4] = 5;
    }

    public void cargarTablero() {

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {
                tablero[i][j] = 0;
            }
        }
    }

    public void cargarCmb() {

        CmbPiezas.removeAllItems();
        for (int familia : Piezas.familias()) {
            CmbPiezas.addItem(familia + " - " + Piezas.get(familia, 1).getNombre());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox CheckCapturable;
    private javax.swing.JCheckBox CheckCoronable;
    private javax.swing.JCheckBox CheckJugable;
    private javax.swing.JComboBox<String> CmbPiezas;
    private javax.swing.JLabel LblVariante;
    private javax.swing.JEditorPane TxtInfo;
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnPiezaBlanca;
    private javax.swing.JButton btnPiezaNegra;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JButton jButton1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
