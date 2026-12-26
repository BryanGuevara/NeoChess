package ventana;

import clases.Casilla;
import clases.ColorMP;
import clases.EstiloNeo;
import clases.Estilos;
import clases.IconoPieza;
import clases.IconoVentana;
import clases.ImagenesMP;
import clases.Imagenes;
import clases.JugadorMP;
import clases.LogicaMP;
import clases.ModosJuego;
import clases.Movimiento;
import clases.Pieza;
import clases.Piezas;
import clases.TableroLogica;
import clases.TableroPersonalizado;
import clases.Tema;
import clases.Temas;
import clases.Tematizable;
import inteligencia.IAMP;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingWorker;

/**
 * Partida multijugador (3 a 10 jugadores) contra IAs. Se usa tanto para el modo
 * "Multijugador" del lobby como para los tableros del editor que tienen
 * activada la opción multijugador.
 */
public class TableroMP extends JFrame implements Tematizable {

    private static final long serialVersionUID = 1L;
    private static final int ESPERA_MIN_IA_MS = 120;

    private final TableroPersonalizado config;
    private final String nombreJugador;
    private LogicaMP logica;

    private final JPanel jPanel1 = new JPanel();
    private Casilla[][] casillas;
    private final Map<String, IconoPieza> iconos = new HashMap<>();
    private Casilla seleccionada;
    private int ultDesdeF = -1, ultDesdeC = -1, ultHastaF = -1, ultHastaC = -1;
    private int generacion;
    private boolean pensando;
    private boolean espectador;
    private boolean pausada;
    private Runnable alVolver;
    private Runnable alTerminar;
    private javax.swing.Timer timerFin;

    private final JPanel panelInfo = new JPanel(new GridBagLayout());
    private final JLabel lblTurno = new JLabel(" ");
    private final JPanel panelJugadores = new JPanel();
    private final java.util.List<String> eventos = new java.util.ArrayList<>();
    private String fenInicial = "";
    private final JTextArea txtFen = new JTextArea();
    private final JTextPane txtPartida = new JTextPane();
    private final JScrollPane scrollFen = new JScrollPane(txtFen);
    private final JScrollPane scrollPartida = new JScrollPane(txtPartida);
    private final JScrollPane scrollJugadores = new JScrollPane(panelJugadores,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    private final JButton btnRendirse = new JButton("Rendirse");
    private final JButton btnVolver = new JButton("Volver");

    /**
     * Modo espectador (Tablero IAs): todos los jugadores los controlan las IAs.
     * {@code alTerminar} se ejecuta unos segundos después de acabar la partida
     * (o al pulsar "Siguiente partida") y {@code alVolver} al pulsar Volver.
     */
    public static TableroMP espectador(TableroPersonalizado configuracion, Runnable alTerminar, Runnable alVolver) {
        TableroPersonalizado copia = configuracion.copiar();
        int ia = 0;
        for (int i = 0; i < copia.mp.jugadores; i++) {
            if (copia.mp.tipos[i].esIA()) {
                ia++;
            }
        }
        for (int i = 0; i < copia.mp.jugadores; i++) {
            if (copia.mp.tipos[i] == JugadorMP.Tipo.HUMANO) {
                copia.mp.tipos[i] = clases.ConfigMP.iaRotada(ia++);
            }
        }
        TableroMP t = new TableroMP(copia, "IA", true);
        t.alTerminar = alTerminar;
        t.alVolver = alVolver;
        return t;
    }

    public TableroMP(TableroPersonalizado configuracion, String nombre) {
        this(configuracion, nombre, false);
    }

    private TableroMP(TableroPersonalizado configuracion, String nombre, boolean espectador) {
        this.espectador = espectador;
        this.config = configuracion;
        this.nombreJugador = nombre == null || nombre.isBlank() ? "Jugador" : nombre;

        setTitle(config.nombreVariante());
        IconoVentana.aplicarModo(this, 23);
        construirInfo();
        getContentPane().removeAll();
        getContentPane().setLayout(new DisposicionJuego(jPanel1, panelInfo, 360, 230, 330, 0.32, null).permitirInferior(false));
        getContentPane().add(jPanel1);
        getContentPane().add(panelInfo);
        setSize(1100, 760);
        setLocationRelativeTo(null);

        nuevaPartida();
    }

    // ------------------------------------------------------------ interfaz
    private static GridBagConstraints celda(int y, double pesoY, Insets margen) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = y;
        c.weightx = 1;
        c.weighty = pesoY;
        c.fill = GridBagConstraints.BOTH;
        c.insets = margen;
        return c;
    }

    private void construirInfo() {
        lblTurno.setFont(EstiloNeo.FUENTE_MARCADOR);
        lblTurno.setHorizontalAlignment(JLabel.CENTER);
        lblTurno.setOpaque(true);
        lblTurno.setPreferredSize(new Dimension(200, 50));
        lblTurno.setMinimumSize(new Dimension(40, 40));

        panelJugadores.setLayout(new BoxLayout(panelJugadores, BoxLayout.Y_AXIS));
        scrollJugadores.setPreferredSize(new Dimension(200, 190));
        scrollJugadores.setMinimumSize(new Dimension(40, 80));
        scrollJugadores.getVerticalScrollBar().setUnitIncrement(12);

        txtFen.setEditable(false);
        txtFen.setLineWrap(true);
        txtFen.setFocusable(false);
        txtFen.setMargin(new Insets(4, 6, 4, 6));
        txtFen.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        txtPartida.setEditable(false);
        txtPartida.setContentType("text/html");
        scrollFen.setPreferredSize(new Dimension(200, 90));
        scrollPartida.setPreferredSize(new Dimension(200, 220));
        for (JScrollPane sp : new JScrollPane[]{scrollFen, scrollPartida}) {
            sp.setMinimumSize(new Dimension(40, 50));
        }

        btnRendirse.setFocusable(false);
        btnVolver.setFocusable(false);
        btnRendirse.addActionListener(e -> {
            if (espectador) {
                if (logica.terminada) {
                    siguientePartida();
                } else {
                    pausada = !pausada;
                    btnRendirse.setText(pausada ? "Reanudar" : "Pausar");
                    if (!pausada) {
                        siguienteTurno();
                    }
                }
                return;
            }
            if (logica.terminada) {
                nuevaPartida();
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "¿Seguro que quieres rendirte?", "Rendirse",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            generacion++;
            pensando = false;
            logica.rendir();
            refrescar();
            terminar();
        });
        btnVolver.addActionListener(e -> {
            generacion++;
            if (timerFin != null) {
                timerFin.stop();
            }
            if (alVolver != null) {
                alVolver.run();
            } else {
                Navegacion.volver(this);
            }
        });
        JPanel botones = new JPanel(new GridLayout(1, 2, 6, 0));
        botones.add(btnRendirse);
        botones.add(btnVolver);
        botones.setPreferredSize(new Dimension(1, btnRendirse.getPreferredSize().height + 4));

        Insets abajo = new Insets(0, 0, 6, 0);
        panelInfo.add(lblTurno, celda(0, 0, abajo));
        panelInfo.add(scrollJugadores, celda(1, 0.30, abajo));
        panelInfo.add(scrollFen, celda(2, 0.15, abajo));
        panelInfo.add(scrollPartida, celda(3, 0.55, abajo));
        panelInfo.add(botones, celda(4, 0, new Insets(0, 0, 0, 0)));
        aplicarEstilo();
    }

    private void aplicarEstilo() {
        EstiloNeo.estilizarPanelTablero(jPanel1);
        EstiloNeo.aplicarTema(getContentPane());
        lblTurno.setBackground(Temas.actual().superficie());
        lblTurno.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Temas.actual().borde(), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        scrollFen.setBorder(EstiloNeo.bordeBloque("FEN y piezas", EstiloNeo.colorPrimario()));
        scrollJugadores.setBorder(EstiloNeo.bordeBloque("Turnos", EstiloNeo.colorPrimario()));
        scrollPartida.setBorder(BorderFactory.createEmptyBorder());
    }

    /**
     * Cuadrito del color de un jugador.
     */
    private static final class Chip implements Icon {

        private final Color color;
        private final boolean apagado;

        Chip(Color color, boolean apagado) {
            this.color = color;
            this.apagado = apagado;
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(apagado ? Color.GRAY : color);
            g2.fillRoundRect(x, y, 16, 16, 5, 5);
            g2.setColor(new Color(0, 0, 0, 140));
            g2.drawRoundRect(x, y, 16, 16, 5, 5);
            g2.dispose();
        }
    }

    // -------------------------------------------------------------- partida
    private void nuevaPartida() {
        generacion++;
        pensando = false;
        seleccionada = null;
        ultDesdeF = ultDesdeC = ultHastaF = ultHastaC = -1;
        logica = new LogicaMP(config, nombreJugador);
        eventos.clear();
        java.util.Set<Integer> usadas = new java.util.TreeSet<>();
        TableroLogica.registrarTipos(logica.tab, usadas);
        fenInicial = "[FEN \"" + logica.fen() + "\"]\n" + Piezas.cabeceraPGN(usadas).trim();
        refrescar();
        siguienteTurno();
    }

    private void refrescar() {
        generarTableroVisual();
        actualizarInfo();
    }

    private void agregarEvento(String texto) {
        eventos.add(texto);
    }

    private static String nombreLargo(JugadorMP j) {
        return "J" + j.numero + " " + j.nombre + " - " + j.color.nombre;
    }

    private void actualizarInfo() {
        JugadorMP actual = logica.jug[logica.turno];
        if (logica.terminada) {
            lblTurno.setText(logica.tablas ? "Tablas" : "Partida terminada");
            lblTurno.setIcon(null);
        } else {
            lblTurno.setText(nombreLargo(actual) + (pensando ? " - pensando..." : ""));
            lblTurno.setIcon(new Chip(actual.color.color, false));
        }

        panelJugadores.removeAll();
        for (JugadorMP j : logica.jug) {
            String estado;
            switch (j.estado) {
                case GRACIA:
                    estado = "jaque mate - rey con " + j.jugadasGracia + " jugadas";
                    break;
                case ELIMINADO:
                    estado = "eliminado";
                    break;
                default:
                    estado = "activo";
                    break;
            }
            String equipo = config.mp.hayEquipos() ? " - equipo " + j.equipo : "";
            JLabel fila = new JLabel("<html><b>J" + j.numero + "</b> " + j.nombre
                    + " <small>- " + j.color.nombre + "</small><br><small>" + estado + " - "
                    + logica.piezasVivas(j.numero - 1) + " piezas</small></html>");
            fila.setIcon(new Chip(j.color.color, j.estado == JugadorMP.Estado.ELIMINADO));
            fila.setIconTextGap(8);
            fila.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
            fila.setOpaque(!logica.terminada && j == actual);
            if (fila.isOpaque()) {
                Color a = Temas.actual().acento();
                fila.setBackground(new Color(a.getRed(), a.getGreen(), a.getBlue(), 70));
            }
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelJugadores.add(fila);
        }
        EstiloNeo.aplicarTema(panelJugadores);
        for (Component c : panelJugadores.getComponents()) {
            JLabel l = (JLabel) c;
            if (l.isOpaque()) {
                Color a = Temas.actual().acento();
                l.setBackground(new Color(a.getRed(), a.getGreen(), a.getBlue(), 70));
            }
        }
        panelJugadores.revalidate();
        panelJugadores.repaint();

        txtFen.setText(fenInicial);
        txtFen.setCaretPosition(0);
        txtPartida.setText(htmlPartida());
        txtPartida.setCaretPosition(txtPartida.getDocument().getLength());
        if (espectador) {
            btnRendirse.setText(logica.terminada ? "Siguiente partida" : pausada ? "Reanudar" : "Pausar");
        } else {
            btnRendirse.setText(logica.terminada ? "Nueva partida" : "Rendirse");
        }
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String esc(String t) {
        return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Lista de jugadas por rondas, con el mismo aspecto que la del tablero
     * normal.
     */
    private String htmlPartida() {
        Tema t = Temas.actual();
        StringBuilder titulo = new StringBuilder();
        for (JugadorMP j : logica.jug) {
            if (titulo.length() > 0) {
                titulo.append(" vs ");
            }
            titulo.append(esc(j.nombre));
        }
        StringBuilder h = new StringBuilder();
        h.append("<html><body style='font-family:sans-serif; background:").append(hex(t.superficie()))
                .append("; font-size:10px; color:").append(hex(t.texto())).append("; padding:6px;'>");
        h.append("<h3 style='color:").append(hex(t.texto()))
                .append("; text-align:center; margin:2px; font-size:11px;'>").append(titulo).append("</h3>");
        h.append("<table style='width:100%; border-collapse:collapse;'>");
        int fila = 0;
        for (String linea : logica.pgn().split("\n")) {
            linea = linea.trim();
            if (linea.isEmpty()) {
                continue;
            }
            String[] partes = linea.split("\\s+");
            String bg = fila % 2 == 0 ? hex(t.superficie()) : hex(t.superficieAlterna());
            h.append("<tr style='background:").append(bg).append(";'><td style='color:")
                    .append(hex(t.textoSecundario())).append("; padding:3px; width:30px;'>").append(esc(partes[0]))
                    .append("</td>");
            for (int i = 1; i < partes.length; i++) {
                String tok = partes[i];
                int dp = tok.indexOf(':');
                Color col = t.texto();
                String mov = tok;
                if (dp > 1 && tok.charAt(0) == 'J') {
                    try {
                        int n = Integer.parseInt(tok.substring(1, dp));
                        col = logica.jug[n - 1].color.color;
                        mov = tok.substring(dp + 1);
                    } catch (RuntimeException ex) {
                        // se deja el texto tal cual
                    }
                }
                h.append("<td style='padding:3px; font-weight:bold; color:").append(hex(col)).append(";'>")
                        .append(esc(mov.isEmpty() ? " " : mov)).append("</td>");
            }
            h.append("</tr>");
            fila++;
        }
        h.append("</table>");
        for (String e : eventos) {
            h.append("<p style='color:").append(hex(t.textoSecundario())).append("; margin:4px 2px;'>")
                    .append(esc(e)).append("</p>");
        }
        h.append("</body></html>");
        return h.toString();
    }

    // -------------------------------------------------------------- tablero
    public void generarTableroVisual() {
        long t0 = System.nanoTime();
        jPanel1.removeAll();
        int filas = logica.filas;
        int cols = logica.cols;
        jPanel1.setLayout(new CuadriculaCuadrada(filas, cols));
        casillas = new Casilla[filas][cols];
        final TableroLogica vacias = logica.logicaVacias();
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                Casilla boton = new Casilla(i, j);
                EstiloNeo.configurarTablero(boton, ModosJuego.TABLERO_OCCIDENTAL, filas, cols);
                boton.inversa = config.inverso;
                EstiloNeo.decorar(boton, filas);
                EstiloNeo.configurarVacias(boton, vacias);
                if (logica.tab[i][j] != 0 && !boton.vacia) {
                    IconoPieza icono = iconoPieza(i, j);
                    if (icono != null) {
                        boton.setIcon(icono);
                    }
                }
                EstiloNeo.fondoNormal(boton);
                EstiloNeo.estilizarCasilla(boton);
                if (esUltimaJugada(i, j)) {
                    EstiloNeo.resaltar(boton, EstiloNeo.ultimaJugada());
                }
                boton.addActionListener(e -> manejarClic(boton));
                casillas[i][j] = boton;
                jPanel1.add(boton);
            }
        }
        for (int q = 0; q < logica.cantidad(); q++) {
            if (logica.jug[q].enJuego() && logica.enJaque(q)) {
                int[] rey = logica.buscarRey(q);
                if (rey != null) {
                    casillas[rey[0]][rey[1]].enJaque = true;
                }
            }
        }
        jPanel1.revalidate();
        jPanel1.repaint();
        if (System.getProperty("mp.debug") != null) {
            System.out.println("generarTableroVisual " + (System.nanoTime() - t0) / 1000000 + " ms");
        }
    }

    private IconoPieza iconoPieza(int fila, int col) {
        int pieza = logica.tab[fila][col];
        int dueno = logica.dueno[fila][col];
        String clave = pieza + "|" + dueno + "|" + Estilos.actual();
        IconoPieza icono = iconos.get(clave);
        if (icono != null) {
            return icono;
        }
        try {
            int tipo = TableroLogica.tipo(pieza);
            BufferedImage img;
            if (TableroLogica.esBloqueador(pieza)) {
                Pieza p = Piezas.get(tipo);
                img = Imagenes.cargarPieza(p.getImg(false), false);
            } else if (pieza < 0) {
                img = ImagenesMP.muerta(tipo);
            } else {
                ColorMP color = logica.jug[dueno - 1].color;
                img = ImagenesMP.pieza(tipo, color);
            }
            img = Imagenes.cuadranteDragon(img, TableroLogica.cuadranteDragon(pieza));
            icono = new IconoPieza(img);
            iconos.put(clave, icono);
            return icono;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean esUltimaJugada(int fila, int col) {
        return (fila == ultDesdeF && col == ultDesdeC) || (fila == ultHastaF && col == ultHastaC);
    }

    private void quitarColores() {
        for (Casilla[] fila : casillas) {
            for (Casilla c : fila) {
                EstiloNeo.fondoNormal(c);
                EstiloNeo.quitarMarca(c);
                if (esUltimaJugada(c.fila, c.col)) {
                    EstiloNeo.resaltar(c, EstiloNeo.ultimaJugada());
                }
            }
        }
    }

    private boolean esTurnoHumano() {
        return !logica.terminada && !pensando && logica.jug[logica.turno].tipo == JugadorMP.Tipo.HUMANO;
    }

    private void seleccionar(Casilla c) {
        int[] esquina = logica.esquinaDragon(logica.turno, c.fila, c.col);
        c = casillas[esquina[0]][esquina[1]];
        quitarColores();
        seleccionada = c;
        EstiloNeo.resaltar(c, EstiloNeo.seleccion());
        boolean dragon = logica.esDragonDe(logica.turno, c.fila, c.col);
        if (dragon) {
            int[] ancla = TableroLogica.anclaDragon(logica.tab, c.fila, c.col);
            if (ancla != null) {
                for (int[] celda : TableroLogica.celdasDragon(ancla[0], ancla[1])) {
                    EstiloNeo.resaltar(casillas[celda[0]][celda[1]], EstiloNeo.seleccion());
                }
            }
        }
        for (Movimiento m : logica.movimientosDe(logica.turno, c.fila, c.col)) {
            Casilla destino = casillas[m.toFila][m.toCol];
            boolean captura = dragon
                    ? !logica.capturasDragon(logica.turno, m).isEmpty()
                    : logica.tab[m.toFila][m.toCol] != 0;
            EstiloNeo.marcarDestino(destino, captura);
        }
    }

    private void manejarClic(Casilla c) {
        if (!esTurnoHumano()) {
            return;
        }
        if (seleccionada != null) {
            for (Movimiento m : logica.movimientosDe(logica.turno, seleccionada.fila, seleccionada.col)) {
                if (m.toFila == c.fila && m.toCol == c.col) {
                    jugarHumano(m);
                    return;
                }
            }
        }
        int pieza = logica.tab[c.fila][c.col];
        if (pieza > 0 && logica.dueno[c.fila][c.col] == logica.turno + 1) {
            seleccionar(c);
        } else {
            seleccionada = null;
            quitarColores();
        }
    }

    private void jugarHumano(Movimiento m) {
        if (logica.esCoronacion(logica.turno, m)) {
            m.promocion = PanelCoronacion.elegir(this, logica.coronaciones, false);
        }
        seleccionada = null;
        aplicarJugada(m);
    }

    private void aplicarJugada(Movimiento m) {
        JugadorMP.Estado[] antes = new JugadorMP.Estado[logica.cantidad()];
        for (int i = 0; i < antes.length; i++) {
            antes[i] = logica.jug[i].estado;
        }
        ultDesdeF = m.fromFila;
        ultDesdeC = m.fromCol;
        ultHastaF = m.toFila;
        ultHastaC = m.toCol;

        logica.jugar(m);

        for (int i = 0; i < antes.length; i++) {
            JugadorMP j = logica.jug[i];
            if (antes[i] == JugadorMP.Estado.ACTIVO && j.estado == JugadorMP.Estado.GRACIA) {
                agregarEvento(nombreLargo(j) + " recibió jaque mate. Sus piezas son obstáculos y su rey puede moverse "
                        + j.jugadasGracia + " jugadas.");
            } else if (antes[i] != JugadorMP.Estado.ELIMINADO && j.estado == JugadorMP.Estado.ELIMINADO) {
                agregarEvento(nombreLargo(j) + " fue eliminado.");
            }
        }

        refrescar();
        if (logica.terminada) {
            terminar();
        } else {
            siguienteTurno();
        }
    }

    private void terminar() {
        String texto;
        if (logica.rendido) {
            texto = "Te rendiste. Fin de la partida.";
        } else if (logica.ganadores.isEmpty() && !logica.tablas) {
            texto = "Todos pierden. " + logica.motivoFin + ".";
        } else if (logica.tablas || logica.ganadores.isEmpty()) {
            texto = "Tablas: " + logica.motivoFin + ".";
        } else {
            StringBuilder sb = new StringBuilder();
            for (int numero : logica.ganadores) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(nombreLargo(logica.jug[numero - 1]));
            }
            texto = (logica.ganadores.size() > 1 ? "Gana el equipo: " : "Gana ") + sb + ".";
        }
        guardarPartida();
        agregarEvento(texto);
        lblTurno.setText(texto);
        lblTurno.setIcon(null);
        if (espectador) {
            actualizarInfo();
            if (alTerminar != null) {
                final int gen = generacion;
                timerFin = new javax.swing.Timer(5000, e -> {
                    if (gen == generacion && !pausada) {
                        siguientePartida();
                    }
                });
                timerFin.setRepeats(false);
                timerFin.start();
            }
            return;
        }
        JOptionPane.showMessageDialog(this, texto, "Fin de la partida", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Guarda la partida terminada en partidas/partidasMP (la leen el historial
     * del lobby y las IAs).
     */
    private void guardarPartida() {
        try {
            java.io.File carpeta = inteligencia.Carpetas.partidasMP();
            int max = 0;
            java.io.File[] archivos = carpeta.listFiles((d, n) -> n.matches("\\d{3}-.*\\.txt"));
            if (archivos != null) {
                for (java.io.File f : archivos) {
                    max = Math.max(max, Integer.parseInt(f.getName().substring(0, 3)));
                }
            }
            String quien = "IAs";
            for (JugadorMP j : logica.jug) {
                if (!j.tipo.esIA()) {
                    quien = j.nombre;
                    break;
                }
            }
            String nombre = String.format("%03d-%s.txt", max + 1, quien.replaceAll("[\\\\/:*?\"<>|]", "_"));
            String fecha = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy.MM.dd"));
            try (java.io.Writer w = new java.io.OutputStreamWriter(
                    new java.io.FileOutputStream(new java.io.File(carpeta, nombre)), java.nio.charset.StandardCharsets.UTF_8)) {
                w.write(logica.archivoPGN(fecha));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Espectador: pasa a la siguiente partida del Tablero IAs (o reinicia ésta
     * si no hay quien la dirija).
     */
    private void siguientePartida() {
        if (timerFin != null) {
            timerFin.stop();
        }
        if (alTerminar != null) {
            generacion++;
            alTerminar.run();
        } else {
            nuevaPartida();
        }
    }

    /**
     * Si le toca a una IA, calcula su jugada en segundo plano.
     */
    private void siguienteTurno() {
        if (logica.terminada) {
            return;
        }
        JugadorMP actual = logica.jug[logica.turno];
        if (!actual.tipo.esIA() || pausada) {
            return;
        }
        pensando = true;
        actualizarInfo();
        final int gen = generacion;
        final JugadorMP.Tipo tipo = actual.tipo;
        final LogicaMP partida = logica;
        new SwingWorker<Movimiento, Void>() {
            @Override
            protected Movimiento doInBackground() throws Exception {
                long inicio = System.currentTimeMillis();
                Movimiento m = IAMP.elegir(partida, tipo);
                if (System.getProperty("mp.debug") != null) {
                    System.out.println("IA " + tipo + " penso " + (System.currentTimeMillis() - inicio) + " ms");
                }
                long falta = ESPERA_MIN_IA_MS - (System.currentTimeMillis() - inicio);
                if (falta > 0) {
                    Thread.sleep(falta);
                }
                return m;
            }

            @Override
            protected void done() {
                if (gen != generacion) {
                    return;
                }
                pensando = false;
                try {
                    Movimiento m = get();
                    if (m == null) {
                        agregarEvento("La IA no encontró jugada.");
                        actualizarInfo();
                        return;
                    }
                    aplicarJugada(m);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    agregarEvento("Error de la IA: " + ex.getMessage());
                    actualizarInfo();
                }
            }
        }.execute();
    }

    @Override
    public void dispose() {
        generacion++;
        if (timerFin != null) {
            timerFin.stop();
        }
        super.dispose();
    }

    @Override
    public void refrescarTema() {
        iconos.clear();
        aplicarEstilo();
        refrescar();
    }

    /**
     * Para pruebas rápidas desde la consola.
     */
    public List<Movimiento> legalesActuales() {
        return logica.legalesTurno;
    }

    @Override
    public java.awt.Container getContentPane() {
        return super.getContentPane();
    }

    @SuppressWarnings("unused")
    private static JPanel vacio() {
        return new JPanel(new BorderLayout());
    }
}
