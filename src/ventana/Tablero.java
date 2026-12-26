package ventana;

import inteligencia.*;
import minimax.*;
import javax.swing.*;
import java.awt.*;
import clases.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Tablero extends javax.swing.JFrame implements Tematizable {

    private int tamanioTablero = 1;
    private int columnasTablero = 1;
    private int tipoTablero = ModosJuego.TABLERO_OCCIDENTAL;
    private boolean inverso;
    private int[][] tablero;
    private int[][] tableroInicial;
    private Casilla casillaSeleccionada = null;
    private boolean turnoJugador = true;
    private int mediosMov = 0;
    private Movimiento ultimoMovHumano;

    private TableroLogica logica;
    private IA ia;
    private MotorNeo motorNeo = new MotorNeo();
    private PersonalidadIA dialogo = new PersonalidadIA();
    private Analisis analisis;
    private MemoriaJugador.Resumen memoria;

    private boolean partidaTerminada = false;
    private boolean pensando = false;
    private int ultDesdeF = -1, ultDesdeC = -1, ultHastaF = -1, ultHastaC = -1;
    private int generacionPartida = 0;
    private final Map<String, IconoPieza> iconosCache = new HashMap<>();
    private boolean modoDuck = false;
    private boolean modoDamas = false;
    private boolean modoCementerio = false;
    private boolean colocandoDuck = false;
    private int duckFila = -1, duckCol = -1;
    private Integer evalAnteriorMia = null;
    private int ultimaEvalMia = 0;
    private int ultimaCapturaHumano = 0;
    private String nombreCapturaHumano = "";
    private boolean jaqueDelHumano = false;
    private String movHumanoUltimo = "";
    private int plyHumano = 0;
    private Revision.Jugada jugadaActual;
    private final List<Revision.Jugada> jugadasRevision = new ArrayList<>();
    private SwingWorker<String, Void> revisionWorker;

    private jazmin.Revision.Jugada jugadaJazmin;
    private final List<jazmin.Revision.Jugada> jugadasJazmin = new ArrayList<>();
    private String ultimoArchivoPGN;
    private final Random azar = new Random();

    private String nombreJugador;
    private String partidaJugada;
    List<String> movimientosFEN = new ArrayList<>();
    private final java.util.Set<Integer> piezasUsadas = new java.util.TreeSet<>();

    String movIA;
    String mov;

    private String partidaJugadaStyle;
    private int partidaRonda = 0;
    private int puntoJugador = 0;
    private int puntoIA = 0;
    private int modo = 5;

    private String finJuego = "Checkmate";

    public Tablero() {
    }

    public Tablero(int modoGame, String nameGame, String Player) {
        initComponents();
        construirDisposicion();
        aplicarEstiloNeo();

        setTitle(nameGame);
        clases.IconoVentana.aplicarModo(this, modoGame);
        setLocationRelativeTo(null);
        nombreJugador = Player;
        modo = modoGame;

        if (nombreJugador == null) {
            pedirNombre();
        }

        partidaJugada = nombreJugador + " vs " + dialogo.nombre + "\n";

        TxtJugadores.setFocusable(false);
        TxtEmocion.setFocusable(false);
        jTextPane1.setFocusable(false);

        TxtJugadores.setText(nombreJugador + " - " + puntoJugador + " : " + puntoIA + " - " + dialogo.nombre);
        jTextPane1.setText("Encantado de conocerte " + nombreJugador + " tengamos una buena partida.");
        TxtPanelFen.setContentType("text/html");
        TxtPanelFen.setText(partidaJugadaStyle);
        partidaJugada = generarHTMLPartida();

        logica = new TableroLogica();

        ia = new IA(logica, 5, this);
        try {
            analisis = dialogo.crearAnalisis();
        } catch (Exception ex) {
            analisis = null;
        }

        tablero = logica.tablero;

        reiniciarJuego();
        jPanel1.setLayout(new CuadriculaCuadrada(tamanioTablero, columnasTablero));
        generarTableroVisual();

    }

    private JPanel panelInfo;
    private JPanel filaBotones;
    private JTextArea txtDatos;
    private JScrollPane scrollDatos;

    /** Cuadro con el FEN inicial y las piezas, listo para copiar y pegar. */
    private void crearCuadroDatos() {
        txtDatos = new JTextArea();
        txtDatos.setEditable(false);
        txtDatos.setLineWrap(true);
        txtDatos.setWrapStyleWord(false);
        txtDatos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        txtDatos.setMargin(new Insets(4, 6, 4, 6));
        scrollDatos = new JScrollPane(txtDatos);
        scrollDatos.setPreferredSize(new Dimension(200, 90));
        scrollDatos.setMinimumSize(new Dimension(40, 50));
        scrollDatos.setBorder(BorderFactory.createTitledBorder("FEN y piezas"));
    }

    private void actualizarDatos() {
        if (txtDatos == null || tableroInicial == null) {
            return;
        }
        String fen = generarFEN(tableroInicial, true);
        java.util.Set<Integer> usadas = new java.util.TreeSet<>();
        TableroLogica.registrarTipos(tableroInicial, usadas);
        txtDatos.setText("[FEN \"" + fen + "\"]\n" + Piezas.cabeceraPGN(usadas).trim());
        txtDatos.setCaretPosition(0);
    }

    private void construirDisposicion() {
        panelInfo = new JPanel(new GridBagLayout());
        filaBotones = new JPanel(new GridLayout(1, 2, 6, 0));
        filaBotones.setPreferredSize(new Dimension(1, jButton1.getPreferredSize().height));
        filaBotones.setMinimumSize(new Dimension(1, jButton1.getPreferredSize().height));
        filaBotones.add(jButton1);
        filaBotones.add(btnVolver);

        TxtJugadores.setPreferredSize(new Dimension(200, 50));
        TxtJugadores.setMinimumSize(new Dimension(40, 50));
        TxtEmocion.setPreferredSize(new Dimension(200, 48));
        TxtEmocion.setMinimumSize(new Dimension(40, 48));
        jScrollPane2.setPreferredSize(new Dimension(200, 120));
        jScrollPane2.setMinimumSize(new Dimension(40, 60));
        jScrollPane1.setPreferredSize(new Dimension(200, 200));
        jScrollPane1.setMinimumSize(new Dimension(40, 80));

        crearCuadroDatos();

        getContentPane().removeAll();
        getContentPane().setLayout(new DisposicionJuego(jPanel1, panelInfo, 360, 230, 330, 0.32, this::acomodarInfo));
        getContentPane().add(jPanel1);
        getContentPane().add(panelInfo);
        acomodarInfo(false);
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
        Insets abajo = new Insets(0, 0, 6, 0);
        Insets ninguno = new Insets(0, 0, 0, 0);
        if (!inferior) {
            panelInfo.add(TxtJugadores, celda(0, 0, 1, 1, 1, 0, abajo));
            panelInfo.add(TxtEmocion, celda(0, 1, 1, 1, 1, 0, abajo));
            panelInfo.add(jScrollPane2, celda(0, 2, 1, 1, 1, 0.30, abajo));
            panelInfo.add(scrollDatos, celda(0, 3, 1, 1, 1, 0.20, abajo));
            panelInfo.add(jScrollPane1, celda(0, 4, 1, 1, 1, 0.50, abajo));
            panelInfo.add(filaBotones, celda(0, 5, 1, 1, 1, 0, ninguno));
        } else {
            Insets abajoDerecha = new Insets(0, 0, 6, 8);
            panelInfo.add(TxtJugadores, celda(0, 0, 1, 1, 0.45, 0, abajoDerecha));
            panelInfo.add(TxtEmocion, celda(0, 1, 1, 1, 0.45, 0, abajoDerecha));
            panelInfo.add(jScrollPane2, celda(0, 2, 1, 1, 0.45, 0.6, abajoDerecha));
            panelInfo.add(scrollDatos, celda(0, 3, 1, 1, 0.45, 0.4, abajoDerecha));
            panelInfo.add(jScrollPane1, celda(1, 0, 1, 4, 0.55, 1, abajo));
            panelInfo.add(filaBotones, celda(0, 4, 2, 1, 1, 0, ninguno));
        }
        panelInfo.revalidate();
        panelInfo.repaint();
    }

    public int[][] copiarTablero(int[][] original) {
        int[][] copia = new int[original.length][original[0].length];

        for (int i = 0; i < original.length; i++) {
            System.arraycopy(original[i], 0, copia[i], 0, original[i].length);
        }

        return copia;
    }

    public void generarTableroVisual() {
        jPanel1.removeAll();

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < columnasTablero; j++) {
                Casilla boton = new Casilla(i, j);
                EstiloNeo.configurarTablero(boton, tipoTablero, tamanioTablero, columnasTablero);
                boton.inversa = inverso;
                EstiloNeo.decorar(boton, tamanioTablero);

                int pieza = tablero[i][j];
                EstiloNeo.configurarVacias(boton, logica);
                if (pieza != 0 && !boton.vacia) {
                    IconoPieza icon = iconoPieza(pieza);
                    if (icon != null) {
                        boton.setIcon(icon);
                    }
                    if (!TableroLogica.esPeonEspecial(pieza)) {
                        boton.insignias = logica.insigniasEnCasilla(pieza, i, j, columnasTablero);
                        boton.insigniaNegra = pieza < 0;
                    }
                }

                boton.marco = logica.marcoMeta(i, j);
                if (tipoTablero == ModosJuego.TABLERO_XIANGQI) {
                    EstiloNeo.configurarXiangqi(boton, logica);
                }
                EstiloNeo.fondoNormal(boton);
                EstiloNeo.estilizarCasilla(boton);
                if (esUltimaJugada(i, j)) {
                    EstiloNeo.resaltar(boton, EstiloNeo.ultimaJugada());
                }

                jPanel1.add(boton);

                boton.addActionListener(e -> manejarClic(boton));
            }
        }

        EstiloNeo.marcarJaques(tablero, logica, this::obtenerCasilla);
        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private IconoPieza iconoPieza(int pieza) {
        try {
            Pieza p = Piezas.get(TableroLogica.tipo(pieza));
            String ruta = p.getImg(pieza < 0);
            String clave = ruta + "|" + pieza;
            IconoPieza icon = iconosCache.get(clave);
            if (icon == null) {
                BufferedImage img = Imagenes.cargarPieza(ruta, TableroLogica.esZombi(pieza), TableroLogica.tonoPieza(pieza), TableroLogica.escalaPieza(pieza));
                img = Imagenes.cuadranteDragon(img, TableroLogica.cuadranteDragon(pieza));
                icon = new IconoPieza(img);
                iconosCache.put(clave, icon);
            }
            return icon;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean esUltimaJugada(int fila, int col) {
        return (fila == ultDesdeF && col == ultDesdeC) || (fila == ultHastaF && col == ultHastaC);
    }

    private void recordarUltimaJugada(Movimiento m) {
        ultDesdeF = m.fromFila;
        ultDesdeC = m.fromCol;
        ultHastaF = m.toFila;
        ultHastaC = m.toCol;
    }

    private boolean esPiezaDelJugador(int p) {
        return p > 0 && !TableroLogica.esBloqueador(p);
    }

    private Casilla anclaDeSeleccion(Casilla c) {
        int[] ancla = TableroLogica.anclaDragon(tablero, c.fila, c.col);
        if (ancla != null && tablero[c.fila][c.col] > 0) {
            Casilla a = obtenerCasilla(ancla[0], ancla[1]);
            if (a != null) {
                return a;
            }
        }
        return c;
    }

    private void seleccionar(Casilla c) {
        c = anclaDeSeleccion(c);
        quitarColores();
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

        List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);
        for (Movimiento m : movimientos) {
            if (m.fromFila == c.fila && m.fromCol == c.col) {
                Casilla destino = obtenerCasilla(m.toFila, m.toCol);
                if (destino != null) {
                    boolean captura = TableroLogica.esDragon(tablero[c.fila][c.col])
                            ? !logica.capturasDragon(tablero, m).isEmpty()
                            : tablero[m.toFila][m.toCol] != 0;
                    EstiloNeo.marcarDestino(destino, captura);
                }
            }
        }
    }

    public void manejarClic(Casilla c) {

        if (!turnoJugador || tablero == null || partidaTerminada || pensando) {
            return;
        }

        if (colocandoDuck) {
            if (tablero[c.fila][c.col] == 0 && !logica.esVacia(c.fila, c.col)) {
                colocarDuck(c.fila, c.col);
                int ultimo = movimientosFEN.size() - 1;
                movimientosFEN.set(ultimo, movimientosFEN.get(ultimo) + "θ" + nombreCasilla(c.fila, c.col));
                colocandoDuck = false;
                quitarColores();
                TxtPanelFen.setText(generarHTMLPartida());
                despuesDeJugadaJugador();
            }
            return;
        }

        if (casillaSeleccionada == null) {
            if (esPiezaDelJugador(tablero[c.fila][c.col])) {
                seleccionar(c);
            }
            return;
        }

        List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);
        Movimiento movSeleccionado = null;
        for (Movimiento m : movimientos) {
            if (m.fromFila == casillaSeleccionada.fila && m.fromCol == casillaSeleccionada.col
                    && m.toFila == c.fila && m.toCol == c.col) {
                movSeleccionado = m;
                break;
            }
        }

        if (movSeleccionado != null) {
            jugarJugador(movSeleccionado);
            return;
        }

        if (esPiezaDelJugador(tablero[c.fila][c.col])) {
            seleccionar(c);
        } else {
            casillaSeleccionada = null;
            quitarColores();
        }
    }

    private String nombreCasilla(int fila, int col) {
        return "" + (char) ('a' + col) + (tablero.length - fila);
    }

    private void colocarDuck(int fila, int col) {
        if (duckFila >= 0) {
            tablero[duckFila][duckCol] = 0;
        }
        tablero[fila][col] = 13;
        duckFila = fila;
        duckCol = col;
        generarTableroVisual();
    }

    private void jugarJugador(Movimiento m) {

        if (logica.esCoronacion(tablero, m)) {
            m.promocion = mostrarPromocion();
            while (logica.sinJaques && logica.daJaque(tablero, m, true)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Esa coronación daría jaque y los jaques están desactivados. Elige otra pieza.");
                m.promocion = mostrarPromocion();
            }
        }
        ultimoMovHumano = m;

        jugadaActual = new Revision.Jugada();
        jugadaActual.numero = movimientosFEN.size() / 2 + 1;
        jugadaActual.antes = copiarTablero(tablero);
        jugadaActual.estadoAntes = logica.guardarEstado();
        jugadaActual.materialAntes = IA.material(tablero);

        int destino = tablero[m.toFila][m.toCol];
        boolean capturaValida = destino != 0 && !TableroLogica.esBloqueador(destino);
        ultimaCapturaHumano = capturaValida ? TableroLogica.valorPieza(destino) : 0;
        nombreCapturaHumano = capturaValida ? TableroLogica.nombrePieza(destino) : "";
        if (TableroLogica.esDragon(tablero[m.fromFila][m.fromCol])) {
            ultimaCapturaHumano = 0;
            nombreCapturaHumano = "";
            for (int[] cp : logica.capturasDragon(tablero, m)) {
                int v = tablero[cp[0]][cp[1]];
                if (v != 0 && !TableroLogica.esBloqueador(v)) {
                    ultimaCapturaHumano += TableroLogica.valorPieza(v);
                    nombreCapturaHumano = TableroLogica.nombrePieza(v);
                }
            }
        }
        if (m.capturadas != null) {
            ultimaCapturaHumano = valorCapturadas(m);
            nombreCapturaHumano = nombreCapturada(m);
        }

        if (logica.esPromocionZombi(tablero, m)) {
            m.promocion = logica.promocionZombiAzar(azar);
        }

        String notacion = aNotacionSimple(m, tablero);
        notacion = conPromocion(notacion, m.promocion);
        jugadaActual.notacion = notacion;
        mov = notacion;
        movHumanoUltimo = notacion;
        plyHumano = movimientosFEN.size();
        movimientosFEN.add(notacion);
        jaqueDelHumano = notacion.endsWith("+");

        int[][] antesMov = copiarTablero(tablero);
        actualizarMedios(m);
        logica.hacerMovimiento(tablero, m);
        recordarUltimaJugada(m);
        agregarMarcasUltima(TableroLogica.marcasCambios(antesMov, tablero, m));
        TableroLogica.registrarTipos(antesMov, piezasUsadas);
        TableroLogica.registrarTipos(tablero, piezasUsadas);

        casillaSeleccionada = null;
        quitarColores();
        TxtPanelFen.setText(generarHTMLPartida());
        generarTableroVisual();

        if (modoDuck) {
            colocandoDuck = true;
            Dialogo.DialogoInterno dd = dialogo.decir(Dialogo.Emocion.PENSATIVO, "duck_colocar", situacionBase());
            MiniMaxEscribiendo(dialogo.getCarita(dd.emocion), dd.frase);
            for (Component comp : jPanel1.getComponents()) {
                if (comp instanceof Casilla) {
                    Casilla cs = (Casilla) comp;
                    if (tablero[cs.fila][cs.col] == 0 && !logica.esVacia(cs.fila, cs.col)) {
                        EstiloNeo.fondoDuck(cs);
                    }
                }
            }
            return;
        }
        despuesDeJugadaJugador();
    }

    private void actualizarMedios(Movimiento m) {
        int tp = TableroLogica.tipo(tablero[m.fromFila][m.fromCol]);
        boolean irreversible = tp == 1 || tp == 98 || tp == 11 || (tp >= 201 && tp <= 300) || tablero[m.toFila][m.toCol] != 0
                || (tp == TableroLogica.ID_DRAGON && !logica.capturasDragon(tablero, m).isEmpty());
        mediosMov = irreversible ? 0 : mediosMov + 1;
    }

    private void registrarHistorialIA(boolean turnoBlancas) {
        logica.registrarRepeticion(tablero, turnoBlancas);
        ia.registrarPosicion(tablero, turnoBlancas, mediosMov);
        if (modo == 1 && logica.reglasEstandar()) {
            motorNeo.registrar(tablero, turnoBlancas, logica, mediosMov);
        }
    }

    private void generarZombisLapidas(boolean turnoBlancas) {
        if (!modoCementerio) {
            return;
        }
        int[][] antesLapidas = copiarTablero(tablero);
        if (movimientosFEN.size() % 100 == 0) {
            logica.generarZombiesLapidas(tablero, 1, true, azar);
            logica.generarZombiesLapidas(tablero, -1, true, azar);
        } else {
            logica.generarZombiesLapidas(tablero, turnoBlancas ? 1 : -1, false, azar);
        }
        if (!java.util.Arrays.deepEquals(antesLapidas, tablero)) {
            mediosMov = 0;
        }
        agregarMarcasUltima(TableroLogica.marcasCambios(antesLapidas, tablero, null));
        TableroLogica.registrarTipos(tablero, piezasUsadas);
    }

    private void agregarMarcasUltima(String marcas) {
        if (marcas.isEmpty() || movimientosFEN.isEmpty()) {
            return;
        }
        int i = movimientosFEN.size() - 1;
        movimientosFEN.set(i, TableroLogica.insertarMarcas(movimientosFEN.get(i), marcas));
    }

    private static final int FIN_NADA = 0, FIN_META = 1, FIN_META_TABLAS = 2, FIN_MATE = 3, FIN_AHOGADO = 4,
            FIN_PERPETUO_PIERDE = 5, FIN_PERPETUO_GANA = 6, FIN_PERPETUO_TABLAS = 7, FIN_INSUFICIENTE = 8, FIN_SIN_REY = 9;

    private void despuesDeJugadaJugador() {

        turnoJugador = false;
        pensando = true;
        final int generacion = generacionPartida;
        final Movimiento movHumano = ultimoMovHumano;

        SwingWorker<Integer, Void> worker = new SwingWorker<>() {

            @Override
            protected Integer doInBackground() {
                generarZombisLapidas(true);
                registrarHistorialIA(false);
                return evaluarFinTrasJugador(movHumano);
            }

            @Override
            protected void done() {
                if (generacion != generacionPartida) {
                    return;
                }
                int fin;
                try {
                    fin = get();
                } catch (Exception e) {
                    e.printStackTrace();
                    pensando = false;
                    turnoJugador = true;
                    return;
                }
                pensando = false;
                if (modoCementerio) {
                    generarTableroVisual();
                }
                concluirJugadaJugador(fin);
            }
        };
        worker.execute();
    }

    private int evaluarFinTrasJugador(Movimiento m) {
        if (logica.reyLlegoACasillaGanadora(tablero, m, true)) {
            return FIN_META;
        }
        if (logica.reyLlegoACasillaTablas(tablero, m, true)) {
            return FIN_META_TABLAS;
        }
        if (logica.esJaqueMate(tablero, false)) {
            return FIN_MATE;
        }
        if (logica.perdioSinRey(tablero, true)) {
            return FIN_SIN_REY;
        }
        if (logica.esAhogado(tablero, false)) {
            return FIN_AHOGADO;
        }
        int rep = logica.resultadoRepeticion();
        if (rep == TableroLogica.REP_PIERDEN_BLANCAS) {
            return FIN_PERPETUO_PIERDE;
        }
        if (rep == TableroLogica.REP_PIERDEN_NEGRAS) {
            return FIN_PERPETUO_GANA;
        }
        if (rep == TableroLogica.REP_TABLAS) {
            return FIN_PERPETUO_TABLAS;
        }
        if (logica.materialInsuficiente(tablero)) {
            return FIN_INSUFICIENTE;
        }
        return FIN_NADA;
    }

    private void concluirJugadaJugador(int fin) {
        switch (fin) {
            case FIN_META:
                reaccionFinal(true);
                terminarPartida(nombreJugador, "¡Ganaste! Tu rey llegó a la casilla ganadora.", "King reached goal");
                return;
            case FIN_META_TABLAS:
                reaccionTablas();
                terminarPartida(null, "Tablas: tu rey llegó a la casilla de tablas.", "King reached draw square");
                return;
            case FIN_MATE:
                if (modoDamas) {
                    reaccionFinal(true);
                    terminarPartida(nombreJugador, "¡Ganaste! " + dialogo.nombre + " se quedó sin fichas o sin movimientos.", "No moves");
                    return;
                }
                marcarMate();
                reaccionFinal(true);
                if (logica.sinRey(tablero, false)) {
                    terminarPartida(nombreJugador, "¡Ganaste! " + dialogo.nombre + " " + logica.motivoSinRey(tablero, false) + ".", "No king");
                    return;
                }
                terminarPartida(nombreJugador, "¡Ganaste! Jaque mate.", "Checkmate");
                return;
            case FIN_SIN_REY:
                reaccionFinal(false);
                terminarPartida(dialogo.nombre, "Perdiste: tu bando " + logica.motivoSinRey(tablero, true) + ".", "No king");
                return;
            case FIN_AHOGADO:
                if (logica.ahogadoJaque) {
                    reaccionFinal(true);
                    terminarPartida(nombreJugador, "¡Ganaste! Ahogaste al rey rival.", "Stalemate win");
                    return;
                }
                reaccionTablas();
                terminarPartida(null, "Tablas por ahogado.", "Stalemate");
                return;
            case FIN_PERPETUO_PIERDE:
                reaccionPerpetuo(false);
                terminarPartida(dialogo.nombre, "Perdiste: jaque perpetuo.", "Perpetual check");
                return;
            case FIN_PERPETUO_GANA:
                reaccionPerpetuo(true);
                terminarPartida(nombreJugador, "¡Ganaste! " + dialogo.nombre + " hizo jaque perpetuo.", "Perpetual check");
                return;
            case FIN_PERPETUO_TABLAS:
                reaccionTablas();
                terminarPartida(null, "Tablas: ambos bandos dieron jaque perpetuo.", "Perpetual check");
                return;
            case FIN_INSUFICIENTE:
                reaccionTablas();
                terminarPartida(null, "Tablas por material insuficiente.", "Insufficient material");
                return;
            default:
                iniciarTurnoIA();
        }
    }

    private void iniciarTurnoIA() {

        turnoJugador = false;
        pensando = true;

        Dialogo.Situacion sr = situacionBase();
        sr.capturaRival = ultimaCapturaHumano;
        sr.piezaCapturadaRival = nombreCapturaHumano;
        sr.jaqueAMi = jaqueDelHumano;
        Dialogo.DialogoInterno r = dialogo.reaccionJugadaRival(sr);
        MiniMaxEscribiendo(dialogo.getCarita(r.emocion), r.frase);

        final int generacion = generacionPartida;
        final Dificultad dificultad = Dificultad.actual();
        SwingWorker<Object[], Void> worker = new SwingWorker<>() {

            @Override
            protected Object[] doInBackground() {
                Movimiento mv;

                if (modo == 1 && logica.reglasEstandar()) {
                    motorNeo.configurar(dificultad.nivelMotor(), dificultad.msMotor());
                    mv = motorNeo.mejorMovimiento(tablero, false, logica);
                } else {
                    ia.setProfundidad(dificultad.profundidad());
                    ia.tiempoMs = dificultad.msIA();
                    mv = ia.mejorMovimiento(tablero, false);
                }
                int[] duck = null;
                if (mv != null && modoDuck) {
                    duck = elegirDuckIA(mv);
                }
                return new Object[]{mv, duck};
            }

            @Override
            protected void done() {
                if (generacion != generacionPartida) {
                    return;
                }
                try {
                    Object[] res = get();
                    pensando = false;
                    terminarTurnoIA((Movimiento) res[0], (int[]) res[1]);
                } catch (Exception e) {
                    e.printStackTrace();
                    pensando = false;
                    turnoJugador = true;
                }
            }
        };
        worker.execute();
    }

    private void terminarTurnoIA(Movimiento mv, int[] duck) {

        if (mv == null) {
            turnoJugador = true;
            return;
        }

        int evBlancas = (modo == 1) ? motorNeo.ultimoPuntos : ia.ultimoValor;
        if (dialogo.esJazmin) {

            if (jugadaJazmin != null) {
                jugadaJazmin.evalDespues = -evBlancas;
                jugadaJazmin.materialDespues = -IA.material(tablero);
                jugadasJazmin.add(jugadaJazmin);
            }
            jugadaJazmin = new jazmin.Revision.Jugada();
            jugadaJazmin.numero = movimientosFEN.size() / 2 + 1;
            jugadaJazmin.antes = copiarTablero(tablero);
            jugadaJazmin.estadoAntes = logica.guardarEstado();
            jugadaJazmin.materialAntes = -IA.material(tablero);
        }
        if (jugadaActual != null) {
            jugadaActual.evalDespues = evBlancas;
        }

        int destino = tablero[mv.toFila][mv.toCol];
        boolean capturaValida = destino != 0 && !TableroLogica.esBloqueador(destino);
        int capMia = capturaValida ? TableroLogica.valorPieza(destino) : 0;
        String nombreCapMia = capturaValida ? TableroLogica.nombrePieza(destino) : "";
        if (mv.capturadas != null) {
            capMia = valorCapturadas(mv);
            nombreCapMia = nombreCapturada(mv);
        }

        if (logica.esPromocionZombi(tablero, mv)) {
            mv.promocion = logica.promocionZombiAzar(azar);
        }

        movIA = conPromocion(aNotacionSimple(mv, tablero), mv.promocion);
        movimientosFEN.add(movIA);
        if (jugadaJazmin != null) {
            jugadaJazmin.notacion = movIA;
        }
        int[][] antesMovIA = copiarTablero(tablero);
        actualizarMedios(mv);
        logica.hacerMovimiento(tablero, mv);
        recordarUltimaJugada(mv);
        agregarMarcasUltima(TableroLogica.marcasCambios(antesMovIA, tablero, mv));
        TableroLogica.registrarTipos(antesMovIA, piezasUsadas);
        TableroLogica.registrarTipos(tablero, piezasUsadas);
        if (duck != null) {
            colocarDuck(duck[0], duck[1]);
            int ultimo = movimientosFEN.size() - 1;
            movimientosFEN.set(ultimo, movimientosFEN.get(ultimo) + "θ" + nombreCasilla(duck[0], duck[1]));
        }
        generarZombisLapidas(false);
        registrarHistorialIA(true);

        if (jugadaActual != null) {
            jugadaActual.materialDespues = IA.material(tablero);
            jugadasRevision.add(jugadaActual);
            jugadaActual = null;
        }

        TxtPanelFen.setText(generarHTMLPartida());
        generarTableroVisual();

        boolean victoria = logica.reyLlegoACasillaGanadora(tablero, mv, false);
        boolean tablasMeta = !victoria && logica.reyLlegoACasillaTablas(tablero, mv, false);
        boolean mate = !victoria && !tablasMeta && logica.esJaqueMate(tablero, true);
        boolean ahogado = !victoria && !tablasMeta && !mate && logica.esAhogado(tablero, true);
        boolean insuficiente = !victoria && !tablasMeta && !mate && !ahogado && logica.materialInsuficiente(tablero);
        boolean rivalSinRey = !victoria && !tablasMeta && !mate && logica.perdioSinRey(tablero, false);
        int rep = (victoria || tablasMeta || mate || ahogado || rivalSinRey) ? TableroLogica.REP_NADA : logica.resultadoRepeticion();

        Dialogo.Situacion s = situacionBase();
        s.evalMia = -evBlancas;
        s.evalAnterior = evalAnteriorMia;
        evalAnteriorMia = s.evalMia;
        ultimaEvalMia = s.evalMia;
        s.jaqueAlRival = movIA.contains("+");
        s.jaqueAMi = jaqueDelHumano;
        boolean ahogadoGana = ahogado && logica.ahogadoJaque;
        s.mateAlRival = mate || victoria || ahogadoGana || rep == TableroLogica.REP_PIERDEN_BLANCAS;
        s.tablas = (ahogado && !ahogadoGana) || insuficiente || tablasMeta || rep == TableroLogica.REP_TABLAS;
        s.capturaMia = capMia;
        s.piezaCapturadaMia = nombreCapMia;
        s.capturaRival = ultimaCapturaHumano;
        s.piezaCapturadaRival = nombreCapturaHumano;
        s.jugadas = movimientosFEN.size();
        s.jugador = nombreJugador;
        s.memoria = memoria;
        if (analisis != null && !movHumanoUltimo.isEmpty()) {
            s.similitud = analisis.detectarSimilitud(movHumanoUltimo, plyHumano);
        }
        Dialogo.DialogoInterno d = dialogo.generar(s);
        MiniMaxEscribiendo(dialogo.getCarita(d.emocion), d.frase);

        if (rivalSinRey) {
            reaccionFinal(true);
            terminarPartida(nombreJugador, "¡Ganaste! " + dialogo.nombre + " " + logica.motivoSinRey(tablero, false) + ".", "No king");
            return;
        }
        if (victoria) {
            terminarPartida(dialogo.nombre, "Perdiste: el rey rival llegó a la casilla ganadora.", "King reached goal");
            return;
        }
        if (tablasMeta) {
            terminarPartida(null, "Tablas: el rey rival llegó a la casilla de tablas.", "King reached draw square");
            return;
        }
        if (mate) {
            if (modoDamas) {
                terminarPartida(dialogo.nombre, "Perdiste: te quedaste sin fichas o sin movimientos.", "No moves");
                return;
            }
            marcarMate();
            if (logica.sinRey(tablero, true)) {
                terminarPartida(dialogo.nombre, "Perdiste: tu bando " + logica.motivoSinRey(tablero, true) + ".", "No king");
                return;
            }
            terminarPartida(dialogo.nombre, "Perdiste: jaque mate.", "Checkmate");
            return;
        }
        if (ahogadoGana) {
            terminarPartida(dialogo.nombre, "Perdiste: te ahogaron al rey.", "Stalemate win");
            return;
        }
        if (ahogado) {
            terminarPartida(null, "Tablas por ahogado.", "Stalemate");
            return;
        }
        if (rep == TableroLogica.REP_PIERDEN_BLANCAS) {
            terminarPartida(dialogo.nombre, "Perdiste: jaque perpetuo.", "Perpetual check");
            return;
        }
        if (rep == TableroLogica.REP_PIERDEN_NEGRAS) {
            reaccionPerpetuo(true);
            terminarPartida(nombreJugador, "¡Ganaste! " + dialogo.nombre + " hizo jaque perpetuo.", "Perpetual check");
            return;
        }
        if (rep == TableroLogica.REP_TABLAS) {
            terminarPartida(null, "Tablas: ambos bandos dieron jaque perpetuo.", "Perpetual check");
            return;
        }
        if (insuficiente) {
            terminarPartida(null, "Tablas por material insuficiente.", "Insufficient material");
            return;
        }
        turnoJugador = true;
    }

    private Dialogo.Situacion situacionBase() {
        Dialogo.Situacion s = new Dialogo.Situacion();
        s.jugador = nombreJugador;
        s.modo = ModosJuego.nombreModo(modo);
        s.memoria = memoria;
        s.soyBlancas = false;
        s.jugadas = movimientosFEN.size();
        return s;
    }

    private void reaccionFinal(boolean ganaJugador) {
        Dialogo.Situacion s = situacionBase();
        s.jugador = nombreJugador;
        s.mateAMi = ganaJugador;
        Dialogo.DialogoInterno d = dialogo.generar(s);
        MiniMaxEscribiendo(dialogo.getCarita(d.emocion), d.frase);
    }

    private void reaccionPerpetuo(boolean ganaJugador) {
        Dialogo.Situacion s = situacionBase();
        s.jugador = nombreJugador;
        s.mateAMi = ganaJugador;
        s.mateAlRival = !ganaJugador;
        Dialogo.DialogoInterno d = dialogo.generar(s);
        MiniMaxEscribiendo(dialogo.getCarita(d.emocion), d.frase);
    }

    private void reaccionTablas() {
        Dialogo.Situacion s = situacionBase();
        s.jugador = nombreJugador;
        s.tablas = true;
        Dialogo.DialogoInterno d = dialogo.generar(s);
        MiniMaxEscribiendo(dialogo.getCarita(d.emocion), d.frase);
    }

    private void marcarMate() {
        if (movimientosFEN.isEmpty()) {
            return;
        }
        int i = movimientosFEN.size() - 1;
        String u = movimientosFEN.get(i).replace("+", "");
        int corte = u.length();
        for (char c : new char[]{'@', 'θ'}) {
            int k = u.indexOf(c);
            if (k >= 0 && k < corte) {
                corte = k;
            }
        }
        u = u.substring(0, corte) + "#" + u.substring(corte);
        movimientosFEN.set(i, u);
        TxtPanelFen.setText(generarHTMLPartida());
    }

    private int[] elegirDuckIA(Movimiento mv) {
        int[][] copia = copiarTablero(tablero);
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
                List<Movimiento> hum = logica.generarMovimientosValidos(copia, true);
                int puntos;
                if (hum.isEmpty()) {
                    puntos = logica.enJaque(copia, true) ? 1_000_000 : -500_000;
                } else {
                    int maxCap = 0;
                    for (Movimiento h : hum) {
                        int dd = copia[h.toFila][h.toCol];
                        if (dd != 0 && !TableroLogica.esBloqueador(dd)) {
                            maxCap = Math.max(maxCap, TableroLogica.valorPieza(dd));
                        }
                    }
                    int mias = logica.generarMovimientosValidos(copia, false).size();
                    puntos = -2 * maxCap - 3 * hum.size() + 2 * mias + azar.nextInt(5);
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

    private void terminarPartida(String ganador, String mensaje, String terminacion) {
        if (partidaTerminada) {
            return;
        }
        partidaTerminada = true;
        turnoJugador = false;
        finJuego = terminacion;
        generarTableroVisual();

        guardarPartida(ganador, nombreJugador, dialogo.nombre);

        if (jugadaJazmin != null) {

            jugadaJazmin.materialDespues = -IA.material(tablero);
            jugadaJazmin.evalDespues = ganador == null ? 0 : (ganador.equalsIgnoreCase(dialogo.nombre) ? 1500 : -1500);
            jugadasJazmin.add(jugadaJazmin);
            jugadaJazmin = null;
        }
        final List<Revision.Jugada> copia = new ArrayList<>(jugadasRevision);
        final List<jazmin.Revision.Jugada> copiaJazmin = new ArrayList<>(jugadasJazmin);
        final String archivo = ultimoArchivoPGN;
        final String resultadoTxt = ganador == null ? "Tablas"
                : ganador.equalsIgnoreCase(nombreJugador) ? "Ganaste" : "Perdiste";
        final String term = terminacion;
        final boolean enroque = logica.permitirEnroque;
        final int modoActual = modo;
        final String nombre = nombreJugador;
        revisionWorker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                return dialogo.analizar(nombre, modoActual, enroque, copia, copiaJazmin, resultadoTxt, term, archivo);
            }
        };
        revisionWorker.execute();

        mostrarFinJuego(mensaje);
    }

    private void mostrarAnalisis() {
        if (revisionWorker == null) {
            JOptionPane.showMessageDialog(this, "No hay análisis disponible.");
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            JTextArea area = new JTextArea(revisionWorker.get());
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setCaretPosition(0);
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(580, 430));
            JOptionPane.showMessageDialog(this, sp, "Análisis de la partida", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No pude analizar la partida: " + e.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private static String conPromocion(String notacion, int promocion) {
        if (promocion == 0) {
            return notacion;
        }
        boolean jaque = notacion.endsWith("+");
        String base = jaque ? notacion.substring(0, notacion.length() - 1) : notacion;
        return base + "=" + Piezas.notacionPromocion(promocion) + (jaque ? "+" : "");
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
                if (esUltimaJugada(c.fila, c.col)) {
                    EstiloNeo.resaltar(c, EstiloNeo.ultimaJugada());
                }
                c.setBorderPainted(false);
                c.repaint();
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextField1 = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        TxtJugadores = new javax.swing.JTextField();
        TxtEmocion = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        TxtPanelFen = new javax.swing.JTextPane();
        jButton1 = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 654, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 655, Short.MAX_VALUE)
        );

        TxtJugadores.setEditable(false);
        TxtJugadores.setFont(new java.awt.Font("Arial Black", 0, 12)); // NOI18N
        TxtJugadores.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TxtJugadores.setText("Jugador - 0 : 0 - MiniMax");

        TxtEmocion.setEditable(false);
        TxtEmocion.setFont(new java.awt.Font("Arial Black", 0, 36)); // NOI18N
        TxtEmocion.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TxtEmocion.setText(":)");

        jTextPane1.setEditable(false);
        jTextPane1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jScrollPane2.setViewportView(jTextPane1);

        TxtPanelFen.setEditable(false);
        TxtPanelFen.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jScrollPane1.setViewportView(TxtPanelFen);
        TxtPanelFen.getAccessibleContext().setAccessibleDescription("text/html");

        jButton1.setText("Rendirse");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        btnVolver.setText("Volver");
        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(TxtJugadores, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 313, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(TxtEmocion)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(TxtJugadores, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(TxtEmocion, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 298, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton1)
                            .addComponent(btnVolver))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        if (partidaTerminada) {
            return;
        }
        if (pensando) {
            JOptionPane.showMessageDialog(this, "Espera a que " + dialogo.nombre + " termine de mover.");
            return;
        }
        Dialogo.DialogoInterno rd = dialogo.decir(Dialogo.Emocion.CONFIADO, "rendicion", situacionBase());
        MiniMaxEscribiendo(dialogo.getCarita(rd.emocion), rd.frase);
        terminarPartida(dialogo.nombre, "Te has rendido.", "White resigned");
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        Navegacion.volver(this);
    }//GEN-LAST:event_btnVolverActionPerformed

    public static void main(String args[]) {
        Temas.instalar();

        java.awt.EventQueue.invokeLater(() -> new Tablero().setVisible(true));
    }

    public void reiniciarJuego() {

        PersonalidadIA elegida = new PersonalidadIA();
        if (!elegida.nombre.equals(dialogo.nombre)) {
            dialogo = elegida;
            try {
                analisis = dialogo.crearAnalisis();
            } catch (Exception ex) {
                analisis = null;
            }
            aplicarEstiloNeo();
            if (nombreJugador != null) {
                TxtJugadores.setText(nombreJugador + " - " + puntoJugador + " : " + puntoIA + " - " + dialogo.nombre);
            }
        }

        ModosJuego modos = new ModosJuego();
        finJuego = "Checkmate";
        ModosJuego.ConfiguracionJuego config = modos.gameMode(modo);

        tablero = config.tablero;
        tipoTablero = config.tipoTablero;
        inverso = config.inverso;
        logica.coronaciones = config.coronaciones;

        tamanioTablero = tablero.length;
        columnasTablero = tablero[0].length;

        tableroInicial = copiarTablero(tablero);
        logica.tableroInicial = tableroInicial;

        turnoJugador = true;

        logica.reiniciarEstado();
        logica.iniciarEstadoPeones(tablero);

        modoDuck = config.Duck;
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
        colocandoDuck = false;
        duckFila = duckCol = -1;
        partidaTerminada = false;
        pensando = false;
        generacionPartida++;
        ultDesdeF = ultDesdeC = ultHastaF = ultHastaC = -1;
        casillaSeleccionada = null;
        movimientosFEN.clear();
        piezasUsadas.clear();
        TableroLogica.registrarTipos(tableroInicial, piezasUsadas);
        jugadasRevision.clear();
        jugadasJazmin.clear();
        jugadaJazmin = null;
        jugadaActual = null;
        revisionWorker = null;
        evalAnteriorMia = null;
        ultimaEvalMia = 0;
        ultimaCapturaHumano = 0;
        nombreCapturaHumano = "";
        jaqueDelHumano = false;
        movHumanoUltimo = "";
        partidaRonda = 1;
        motorNeo.nuevaPartida();
        ia.reiniciarHistorial();
        mediosMov = 0;
        registrarHistorialIA(true);

        if (jPanel1 != null && jPanel1.getLayout() instanceof CuadriculaCuadrada) {
            jPanel1.setLayout(new CuadriculaCuadrada(tamanioTablero, columnasTablero));
        }
        generarTableroVisual();
        TxtPanelFen.setText(generarHTMLPartida());
        actualizarDatos();

        if (dialogo != null && nombreJugador != null) {
            memoria = dialogo.cargarMemoria(nombreJugador);
            Dialogo.DialogoInterno g = dialogo.saludo(situacionBase());
            MiniMaxEscribiendo(dialogo.getCarita(g.emocion), g.frase);
        }
    }

    public void cargarTablero() {

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < columnasTablero; j++) {
                tablero[i][j] = 0;
            }
        }
    }

    public void mostrarFinJuego(String mensaje) {

        String[] opciones = {"Ver análisis", "Nueva partida"};
        while (true) {
            int opcion = JOptionPane.showOptionDialog(
                    this,
                    mensaje + "\nLa partida se guardó en la carpeta de partidas.",
                    "Fin del juego",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );
            if (opcion == 0) {
                mostrarAnalisis();
                continue;
            }
            break;
        }
        reiniciarJuego();
    }

    private static String notacionDamas(Movimiento m, int size) {
        StringBuilder sb = new StringBuilder(casillaAlgebraica(m.fromFila, m.fromCol, size));
        if (m.ruta != null) {
            for (int i = 0; i + 1 < m.ruta.length; i += 2) {
                sb.append('x').append(casillaAlgebraica(m.ruta[i], m.ruta[i + 1], size));
            }
        } else {
            sb.append('-').append(casillaAlgebraica(m.toFila, m.toCol, size));
        }
        return sb.toString();
    }

    private static String casillaAlgebraica(int fila, int col, int size) {
        return "" + (char) ('a' + col) + (size - fila);
    }

    private int valorCapturadas(Movimiento m) {
        int total = 0;
        for (int i = 0; i + 1 < m.capturadas.length; i += 2) {
            int p = tablero[m.capturadas[i]][m.capturadas[i + 1]];
            if (p != 0) {
                total += TableroLogica.valorPieza(p);
            }
        }
        return total;
    }

    private String nombreCapturada(Movimiento m) {
        int p = tablero[m.capturadas[0]][m.capturadas[1]];
        return p == 0 ? "" : TableroLogica.nombrePieza(p);
    }

    public String aNotacionSimple(Movimiento m, int[][] tab) {

        int pieza = tab[m.fromFila][m.fromCol];

        if (modoDamas) {
            return notacionDamas(m, tab.length);
        }

        if (TableroLogica.tipo(pieza) == 100 && Math.abs(m.toCol - m.fromCol) == 2) {
            return (m.toCol > m.fromCol) ? "O-O" : "O-O-O";
        }

        if (TableroLogica.esDragon(pieza)) {
            String notacionDragon = logica.notacionDragon(tab, m);
            int[][] copiaDragon = copiarTablero(tab);
            TableroLogica.Estado estadoDragon = logica.guardarEstado();
            logica.hacerMovimiento(copiaDragon, m);
            boolean jaqueDragon = logica.enJaque(copiaDragon, pieza < 0);
            logica.restaurarEstado(estadoDragon);
            return jaqueDragon ? notacionDragon + "+" : notacionDragon;
        }

        Pieza datosPieza = Piezas.get(TableroLogica.tipo(pieza));
        String letra = datosPieza != null ? datosPieza.getNotacion() : "?";

        char colDestino = (char) ('a' + m.toCol);
        int filaDestino = tamanioTablero - m.toFila;

        boolean captura = tab[m.toFila][m.toCol] != 0;

        String notacion;

        if (TableroLogica.tipo(pieza) == 1) {
            if (captura) {
                char colOrigen = (char) ('a' + m.fromCol);
                notacion = "" + colOrigen + "x" + colDestino + filaDestino;
            } else {
                notacion = "" + colDestino + filaDestino;
            }
        } else {
            notacion = letra + (captura ? "x" : "") + colDestino + filaDestino;
        }

        if (TableroLogica.esPeonEspecial(pieza) && ((pieza > 0 && m.toFila == 0) || (pieza < 0 && m.toFila == tab.length - 1))) {
            notacion = notacion + "=" + Piezas.notacionPromocion(TableroLogica.destinoCoronacionEspecial(TableroLogica.tipo(pieza)));
        }

        int[][] copia = copiarTablero(tab);

        TableroLogica.Estado estado = logica.guardarEstado();

        logica.hacerMovimiento(copia, m);

        if (TableroLogica.tipo(pieza) == 95 && (m.fromFila != m.toFila || m.fromCol != m.toCol)
                && copia[m.fromFila][m.fromCol] != 0) {
            char colOrigen = (char) ('a' + m.fromCol);
            int filaOrigen = tab.length - m.fromFila;
            notacion = letra + colDestino + filaDestino + "@" + colOrigen + filaOrigen;
        }

        boolean enemigo = (pieza > 0) ? false : true;

        if (logica.enJaque(copia, enemigo)) {
            notacion += "+";
        }

        logica.restaurarEstado(estado);

        return notacion;
    }

    public void pedirNombre() {
        nombreJugador = javax.swing.JOptionPane.showInputDialog(
                null,
                "Ingresa tu nombre:",
                "Bienvenido",
                javax.swing.JOptionPane.QUESTION_MESSAGE
        );

        if (nombreJugador == null || nombreJugador.trim().isEmpty()) {
            nombreJugador = "Jugador";
        }
    }

    public void MiniMaxEscribiendo(String emocion, String frase) {
        TxtEmocion.setText(emocion);
        jTextPane1.setText(frase);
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

    public String generarFEN(int[][] tab, boolean turnoBlancas) {
        StringBuilder fen = new StringBuilder();

        int n = tab.length;

        for (int i = 0; i < n; i++) {
            int vacias = 0;

            for (int j = 0; j < tab[i].length; j++) {
                int p = tab[i][j];

                if (p == 0) {
                    vacias++;
                    continue;
                }

                if (vacias > 0) {
                    fen.append(vacias);
                    vacias = 0;
                }

                fen.append(piezaAFEN(p));
            }

            if (vacias > 0) {
                fen.append(vacias);
            }

            if (i < n - 1) {
                fen.append("/");
            }
        }

        String enroque = "-";

        if (logica.permitirEnroque) {
            enroque = "KQkq";
        }

        fen.append(" ");
        fen.append(turnoBlancas ? "w" : "b");
        fen.append(" ");
        fen.append(enroque);
        fen.append(" - 0 1");

        return fen.toString();
    }

    public String resultadoPGN(String ganador, String white, String black) {
        if (ganador == null) {
            return "1/2-1/2";
        }

        if (ganador.equalsIgnoreCase(white)) {
            return "1-0";
        }
        if (ganador.equalsIgnoreCase(black)) {
            return "0-1";
        }

        return "1/2-1/2";
    }

    public String variantFromMode(int modo) {
        return switch (modo) {
            case 1 ->
                "Standard";
            case 2 ->
                "Chino";
            case 3 ->
                "AllPieces";
            case 4 ->
                "Fairy";
            case 100 ->
                "Sandbox";
            case 5 ->
                "Chess960";
            case 10 ->
                "Hidra";
            case 12 ->
                "Damas";
            case 14 ->
                "Cementerio";
            case 15 ->
                "6x6";
            case 16 ->
                "Walls";
            case 17 ->
                "King of the mountain";
            case 18 ->
                "4x4";
            case ModosJuego.MODO_PERSONALIZADO ->
                ModosJuego.personalizado.nombreVariante();
            default ->
                ModosJuego.nombreModo(modo);
        };
    }

    public String generarCabeceraPGN(String resultado, int modo, int[][] tab) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy.MM.dd");
        String fecha = LocalDateTime.now().format(f);

        String fen = generarFEN(tab, true);
        TableroLogica.registrarTipos(tab, piezasUsadas);
        TableroLogica.registrarTipos(tablero, piezasUsadas);

        return "[Event \"Bot Match\"]\n"
                + "[Site \"Local Engine\"]\n"
                + "[Date \"" + fecha + "\"]\n"
                + "[Round \"-\"]\n"
                + "[White \"" + nombreJugador + "\"]\n"
                + "[Black \"" + dialogo.nombre + "\"]\n"
                + "[Result \"" + resultado + "\"]\n"
                + "[Variant \"" + variantFromMode(modo) + "\"]\n"
                + (modoDamas ? "[GameType \"26,W," + columnasTablero + "," + tamanioTablero + ",A0,0\"]\n" : "")
                + "[FEN \"" + fen + "\"]\n"
                + "[Termination \"" + finJuego + "\"]\n"
                + Piezas.cabeceraPGN(piezasUsadas) + "\n";
    }

    public String textoMovimientosPGN(String resultado) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < movimientosFEN.size(); i += 2) {
            sb.append(i / 2 + 1).append(". ").append(movimientosFEN.get(i));
            if (i + 1 < movimientosFEN.size()) {
                sb.append(' ').append(movimientosFEN.get(i + 1));
            }
            sb.append('\n');
        }
        sb.append(resultado).append('\n');
        return sb.toString();
    }

    public String generarNombreArchivo() {
        File carpeta = dialogo.carpetaPartidas();

        File[] files = carpeta.listFiles((d, n) -> n.endsWith(".txt"));

        int max = 0;

        if (files != null) {
            for (File f : files) {
                if (f.getName().matches("\\d{3}-.*\\.txt")) {
                    max = Math.max(max,
                            Integer.parseInt(f.getName().substring(0, 3)));
                }
            }
        }

        String limpio = nombreJugador.replaceAll("[\\\\/:*?\"<>|]", "_");
        return String.format("%03d-%s.txt", max + 1, limpio);
    }

    public void guardarPartida(String ganador, String white, String black) {
        try {
            File carpeta = dialogo.carpetaPartidas();

            String resultado = resultadoPGN(ganador, white, black);
            String cabecera = generarCabeceraPGN(resultado, modo, tableroInicial);
            String contenido = cabecera + textoMovimientosPGN(resultado);

            String nombreArchivo = generarNombreArchivo();
            File archivo = new File(carpeta, nombreArchivo);

            try (FileWriter w = new FileWriter(archivo)) {
                w.write(contenido);
            }
            ultimoArchivoPGN = nombreArchivo;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String generarHTMLPartida() {
        return EstiloNeo.htmlJugadas(nombreJugador + " vs " + dialogo.nombre, movimientosFEN);
    }

    private void aplicarEstiloNeo() {
        EstiloNeo.estilizarPanelTablero(jPanel1);
        EstiloNeo.estilizarMarcador(TxtJugadores);
        EstiloNeo.estilizarCarita(TxtEmocion, EstiloNeo.colorNegras());
        EstiloNeo.estilizarFrase(jTextPane1, jScrollPane2, dialogo.nombre + " (negras)", EstiloNeo.colorNegras());
        TxtPanelFen.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        EstiloNeo.aplicarTema(getContentPane());
        if (scrollDatos != null) {
            scrollDatos.setBorder(EstiloNeo.bordeBloque("FEN y piezas", EstiloNeo.colorPrimario()));
        }
    }

    @Override
    public void refrescarTema() {
        aplicarEstiloNeo();
        generarTableroVisual();
        TxtPanelFen.setText(generarHTMLPartida());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField TxtEmocion;
    private javax.swing.JTextField TxtJugadores;
    private javax.swing.JTextPane TxtPanelFen;
    private javax.swing.JButton btnVolver;
    private javax.swing.JButton jButton1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextPane jTextPane1;
    // End of variables declaration//GEN-END:variables
}
