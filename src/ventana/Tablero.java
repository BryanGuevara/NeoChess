/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ventana;

import minimax.Dialogo;
import minimax.IA;
import javax.swing.*;
import java.awt.*;
import clases.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author bryan
 */
public class Tablero extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Tablero.class.getName());

    private int tamanioTablero = 1;
    private int[][] tablero;
    private int[][] tableroInicial;
    private Casilla casillaSeleccionada = null;
    private boolean turnoJugador = true;

    private TableroLogica logica;
    private IA ia;
    private Dialogo dialogo;

    private String nombreJugador;
    private String partidaJugada;
    List<String> movimientosFEN = new ArrayList<>();

    String movIA;
    String mov;

    private String partidaJugadaStyle;
    private int partidaRonda = 1;
    private int puntoJugador = 0;
    private int puntoIA = 0;
    private int modo = 5;

    private String finJuego = "Checkmate";

    String tema = "invertir";

    public Tablero() {
    }

    public Tablero(int modoGame, String nameGame, String Player) {
        initComponents();

        setTitle(nameGame);
        setLocationRelativeTo(null);
        nombreJugador = Player;
        modo = modoGame;

        if (nombreJugador == null) {
            pedirNombre();
        }

        partidaJugada = nombreJugador + " vs MiniMax\n";

        TxtJugadores.setFocusable(false);
        TxtEmocion.setFocusable(false);
        jTextPane1.setFocusable(false);

        TxtJugadores.setText(nombreJugador + " - " + puntoJugador + " : " + puntoIA + " - MiniMax");
        jTextPane1.setText("Encantado de conocerte " + nombreJugador + " tengamos una buena partida.");
        TxtPanelFen.setContentType("text/html");
        TxtPanelFen.setText(partidaJugadaStyle);
        partidaJugada = generarHTMLPartida();

        logica = new TableroLogica();

        ia = new IA(logica, 5, this);
        dialogo = new Dialogo();

        tablero = logica.tablero;

        reiniciarJuego();
        jPanel1.setLayout(new GridLayout(tamanioTablero, tamanioTablero));
        generarTableroVisual();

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
        int panelSize = 650;
        int botonSize = panelSize / tamanioTablero;

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {
                Casilla boton = new Casilla(i, j);

                // Asignar imagen de pieza
                int pieza = tablero[i][j];
                if (pieza != 0) {

                    Pieza p = Piezas.get(Math.abs(pieza));
                    String ruta = null;

                    if (p != null) {
                        ruta = p.getImg();
                    }

                    ImageIcon icon;
                    try {
                        BufferedImage img;

                        if (ruta != null) {
                            img = ImageIO.read(getClass().getResourceAsStream(ruta));
                        } else {
                            img = null;
                        }

                        if (img != null && pieza < 0 && pieza != 13) {
                            img = Colorear.aplicarTema(img, tema);
                        }
                        Image scaled = img.getScaledInstance(botonSize, botonSize, Image.SCALE_SMOOTH);
                        icon = new ImageIcon(scaled);

                    } catch (Exception e) {
                        e.printStackTrace();
                        icon = new ImageIcon();
                    }

                    boton.setIcon(icon);
                }

                // Color tipo ajedrez
                if ((i + j) % 2 == 0) {
                    boton.setBackground(Color.WHITE);
                    boton.setForeground(Color.BLACK);
                } else {
                    boton.setBackground(Color.BLACK);
                    boton.setForeground(Color.WHITE);
                }

                boton.setPreferredSize(new Dimension(botonSize, botonSize));
                jPanel1.add(boton);

                boton.addActionListener(e -> manejarClic(boton));
            }
        }

        jPanel1.revalidate();
        jPanel1.repaint();
    }

    public void manejarClic(Casilla c) {

        if (!turnoJugador || tablero == null) {
            return;
        }

        // 🔹 PRIMER CLIC
        if (casillaSeleccionada == null) {

            if (tablero[c.fila][c.col] > 0) {

                quitarColores();
                casillaSeleccionada = c;
                c.setBackground(Color.CYAN);

                List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);

                for (Movimiento m : movimientos) {
                    if (m.fromFila == c.fila && m.fromCol == c.col) {
                        Casilla destino = obtenerCasilla(m.toFila, m.toCol);
                        if (destino != null) {
                            destino.setBackground(
                                    tablero[m.toFila][m.toCol] == 0 ? Color.BLUE : Color.RED
                            );
                        }
                    }
                }
            }
            return;
        }

        // 🔹 SEGUNDO CLIC
        int origenFila = casillaSeleccionada.fila;
        int origenCol = casillaSeleccionada.col;

        List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);

        Movimiento movSeleccionado = null;

        for (Movimiento m : movimientos) {
            if (m.fromFila == origenFila && m.fromCol == origenCol
                    && m.toFila == c.fila && m.toCol == c.col) {
                movSeleccionado = m;
                break;
            }
        }

        if (movSeleccionado != null) {

            mov = aNotacionSimple(movSeleccionado, tablero);

            partidaJugada += partidaRonda + ". " + mov + " ";
            movimientosFEN.add(mov);

            TxtPanelFen.setText(generarHTMLPartida());
            partidaRonda++;
            partidaRonda++;

            int pieza = tablero[movSeleccionado.fromFila][movSeleccionado.fromCol];

            // 🔥 PROMOCIÓN
            if (Math.abs(pieza) == 1
                    && (movSeleccionado.toFila == 0 || movSeleccionado.toFila == tablero.length - 1)) {

                movSeleccionado.promocion = mostrarPromocion();
            }

            logica.hacerMovimiento(tablero, movSeleccionado);

            // 🔥 JAQUE MATE ENEMIGO (JUGADOR GANA)
            if (logica.esJaqueMate(tablero, false)) {

                generarTableroVisual();   // 👈 FIX VISUAL
                jPanel1.repaint();        // 👈 asegura render

                if (partidaJugada.length() > 0) {
                    partidaJugada = partidaJugada.substring(0, partidaJugada.length() - 2) + "#";
                    TxtPanelFen.setText(partidaJugada);
                }

                guardarPartida(nombreJugador, nombreJugador, "MiniMax");
                mostrarFinJuego("Ganaste");
                return;
            }

            turnoJugador = false;
            generarTableroVisual();

            // 🔥 TURNO IA
            SwingWorker<Movimiento, Void> worker = new SwingWorker<>() {

                @Override
                protected Movimiento doInBackground() {
                    return ia.mejorMovimiento(tablero, false);
                }

                @Override
                protected void done() {
                    try {
                        Movimiento movimientoIA = get();

                        if (movimientoIA != null) {
                            movIA = aNotacionSimple(movimientoIA, tablero);

                            partidaJugada += movIA + "\n";
                            movimientosFEN.add(movIA);

                            TxtPanelFen.setText(generarHTMLPartida());
                            logica.hacerMovimiento(tablero, movimientoIA);
                        }

                        // 🔥 JAQUE MATE (IA GANA)
                        if (logica.esJaqueMate(tablero, true)) {

                            generarTableroVisual(); // 👈 FIX VISUAL FINAL
                            jPanel1.repaint();

                            if (partidaJugada.length() > 0) {
                                partidaJugada = partidaJugada.substring(0, partidaJugada.length() - 2) + "#";
                                TxtPanelFen.setText(partidaJugada);
                            }

                            guardarPartida("MiniMax", nombreJugador, "MiniMax");
                            mostrarFinJuego("Perdiste");
                            return;
                        }

                        turnoJugador = true;
                        generarTableroVisual();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };

            worker.execute();

            casillaSeleccionada = null;
            quitarColores();
            return;
        }

        // 🔄 RESELECCIÓN
        if (tablero[c.fila][c.col] > 0) {

            quitarColores();
            casillaSeleccionada = c;
            c.setBackground(Color.CYAN);

            for (Movimiento m : movimientos) {
                if (m.fromFila == c.fila && m.fromCol == c.col) {
                    Casilla destino = obtenerCasilla(m.toFila, m.toCol);
                    if (destino != null) {
                        destino.setBackground(
                                tablero[m.toFila][m.toCol] == 0 ? Color.BLUE : Color.RED
                        );
                    }
                }
            }

        } else {
            casillaSeleccionada = null;
            quitarColores();
        }
    }

    public int mostrarPromocion() {
        String[] opciones = {"Dama", "Torre", "Caballo", "Alfil"};

        int eleccion = JOptionPane.showOptionDialog(
                this,
                "Elige promocion",
                "Promoción",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        return switch (eleccion) {
            case 1 ->
                2;
            case 2 ->
                3;
            case 3 ->
                4;
            default ->
                5;
        };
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
                if ((c.fila + c.col) % 2 == 0) {
                    c.setBackground(Color.WHITE);
                } else {
                    c.setBackground(Color.BLACK);
                }
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        finJuego = "White resigned";
        guardarPartida(nombreJugador, nombreJugador, "MiniMax");
        mostrarFinJuego("Te haz rendido");
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Tablero().setVisible(true));
    }

    public void reiniciarJuego() {

        ModosJuego modos = new ModosJuego();
        finJuego = "Checkmate";
        ModosJuego.ConfiguracionJuego config = modos.gameMode(modo);

        tablero = config.tablero;

        tamanioTablero = tablero.length;

        tableroInicial = copiarTablero(tablero);

        turnoJugador = true;

        logica.permitirEnroque = config.permitirEnroque;

        generarTableroVisual();
    }

    public void cargarTablero() {

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {
                // 0 = lugar vacio (sin pieza)
                tablero[i][j] = 0;
            }
        }
    }

    public void mostrarFinJuego(String mensaje) {

        int opcion = JOptionPane.showOptionDialog(
                this,
                mensaje,
                "Fin del juego",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new Object[]{"Reiniciar"},
                "Reiniciar"
        );

        if (opcion == 0) {
            reiniciarJuego();
        }
    }

    public String aNotacionSimple(Movimiento m, int[][] tab) {

        int pieza = tab[m.fromFila][m.fromCol];

        // =========================
        // ENROQUE
        // =========================
        if (Math.abs(pieza) == 100 && Math.abs(m.toCol - m.fromCol) == 2) {
            return (m.toCol > m.fromCol) ? "O-O" : "O-O-O";
        }

        // =========================
        // LETRAS DE PIEZAS
        // =========================
        String letra = switch (Math.abs(pieza)) {
            case 1 ->
                "";   // Peón
            case 2 ->
                "R";  // Torre
            case 3 ->
                "N";  // Caballo
            case 4 ->
                "B";  // Alfil
            case 5 ->
                "Q";  // Dama
            case 6 ->
                "E";  // Elefante
            case 7 ->
                "C";  // Campeón
            case 8 ->
                "T";  // Centauro
            case 9 ->
                "X";  // Cañón
            case 10 ->
                "A"; // Amazona

            case 11 ->
                "F"; // 🧩 Ficha
            case 12 ->
                "Cr"; // Corona
            case 13 ->
                "D"; // Duck

            case 98 ->
                "M"; // Mimic
            case 99 ->
                "I"; // Infected
            case 100 ->
                "K"; // Rey

            default ->
                "?";
        };

        char colDestino = (char) ('a' + m.toCol);
        int filaDestino = tamanioTablero - m.toFila;

        boolean captura = tab[m.toFila][m.toCol] != 0;

        String notacion;

        // =========================
        // PEONES
        // =========================
        if (Math.abs(pieza) == 1) {
            if (captura) {
                char colOrigen = (char) ('a' + m.fromCol);
                notacion = "" + colOrigen + "x" + colDestino + filaDestino;
            } else {
                notacion = "" + colDestino + filaDestino;
            }
        } else {
            notacion = letra + (captura ? "x" : "") + colDestino + filaDestino;
        }

        // =========================
        // DETECTAR JAQUE (+)
        // =========================
        int[][] copia = copiarTablero(tab);

        // ⚠️ guardar estado de la lógica
        TableroLogica.Estado estado = logica.guardarEstado();

        // hacer el movimiento en la copia
        logica.hacerMovimiento(copia, m);

        // detectar jaque al enemigo
        boolean enemigo = (pieza > 0) ? false : true;

        if (logica.enJaque(copia, enemigo)) {
            notacion += "+";
        }

        // ⚠️ restaurar estado para no romper el motor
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

    public String piezaAFEN(int pieza) {
        return switch (pieza) {

            case 1 ->
                "P";
            case -1 ->
                "p";

            case 2 ->
                "R";
            case -2 ->
                "r";

            case 3 ->
                "N";
            case -3 ->
                "n";

            case 4 ->
                "B";
            case -4 ->
                "b";

            case 5 ->
                "Q";
            case -5 ->
                "q";

            case 100 ->
                "K";
            case -100 ->
                "k";

            // piezas custom
            case 6 ->
                "E";
            case -6 ->
                "e";

            case 7 ->
                "C";
            case -7 ->
                "c";

            case 8 ->
                "T";
            case -8 ->
                "t";

            case 9 ->
                "X";
            case -9 ->
                "x";

            case 10 ->
                "A";
            case -10 ->
                "a";

            case 11 ->
                "F"; // ficha
            case -11 ->
                "f";

            case 12 ->
                "Cr"; // corona (mejor evitar símbolos raros si exportas)
            case -12 ->
                "cr";

            case 13 ->
                "D";
            case -13 ->
                "d";

            case 98 ->
                "M";
            case -98 ->
                "m";

            case 99 ->
                "S";
            case -99 ->
                "s";

            default ->
                "?";
        };
    }

    public String generarFEN(int[][] tab, boolean turnoBlancas) {
        StringBuilder fen = new StringBuilder();

        int n = tab.length;

        for (int i = 0; i < n; i++) {
            int vacias = 0;

            for (int j = 0; j < n; j++) {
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
            default ->
                "Unknown";
        };
    }

    public String generarCabeceraPGN(String resultado, int modo, int[][] tab) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy.MM.dd");
        String fecha = LocalDateTime.now().format(f);

        String fen = generarFEN(tab, true);

        return "[Event \"Bot Match\"]\n"
                + "[Site \"Local Engine\"]\n"
                + "[Date \"" + fecha + "\"]\n"
                + "[Round \"-\"]\n"
                + "[White \"" + nombreJugador + "\"]\n"
                + "[Black \"MiniMax\"]\n"
                + "[Result \"" + resultado + "\"]\n"
                + "[Variant \"" + variantFromMode(modo) + "\"]\n"
                + "[FEN \"" + fen + "\"]\n"
                + "[Termination \"" + finJuego + "\"]\n\n";
    }

    public String generarNombreArchivo() {
        File carpeta = new File("src/partidas");
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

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

        return String.format("%03d-%s.txt", max + 1, nombreJugador);
    }

    public void guardarPartida(String ganador, String white, String black) {
        try {
            File carpeta = new File("src/partidas");
            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }

            String resultado = resultadoPGN(ganador, white, black);
            String cabecera = generarCabeceraPGN(resultado, modo, tableroInicial);

            int salto = partidaJugada.indexOf("\n");

            if (salto != -1) {
                partidaJugada = partidaJugada.substring(salto + 1);
            }

            String contenido = cabecera + partidaJugada;

            File archivo = new File(carpeta, generarNombreArchivo());

            try (FileWriter w = new FileWriter(archivo)) {
                w.write(contenido);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String generarHTMLPartida() {
        StringBuilder html = new StringBuilder();

        html.append("<html><body style='")
                .append("font-family:Segoe UI, sans-serif;")
                .append("background:linear-gradient(135deg,#1e1e1e,#252526);")
                .append("color:white; padding:20px;'>");

        html.append("<div style='max-width:600px; margin:auto; ")
                .append("background:#2d2d30; border-radius:10px; ")
                .append("box-shadow:0 0 15px rgba(0,0,0,0.5); padding:15px;'>");

        html.append("<h2 style='color:#00d4ff; text-align:center; margin-bottom:15px;'>")
                .append(nombreJugador)
                .append(" vs MiniMax</h2>");

        html.append("<table style='width:100%; border-collapse:collapse;'>");

        for (int i = 0; i < movimientosFEN.size(); i += 2) {

            String bgColor = (i / 2) % 2 == 0 ? "#2d2d30" : "#3a3a3d";

            html.append("<tr style='background:")
                    .append(bgColor)
                    .append("; transition:0.2s;'>");

            html.append("<td style='color:#888; padding:6px; width:40px;'>")
                    .append((i / 2) + 1)
                    .append(".</td>");

            html.append("<td style='padding:6px; font-weight:bold;'>")
                    .append(movimientosFEN.get(i))
                    .append("</td>");

            if (i + 1 < movimientosFEN.size()) {
                html.append("<td style='padding:6px; color:#ccc;'>")
                        .append(movimientosFEN.get(i + 1))
                        .append("</td>");
            } else {
                html.append("<td></td>");
            }

            html.append("</tr>");
        }

        html.append("</table>");
        html.append("</div>");
        html.append("</body></html>");

        return html.toString();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField TxtEmocion;
    private javax.swing.JTextField TxtJugadores;
    private javax.swing.JTextPane TxtPanelFen;
    private javax.swing.JButton jButton1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextPane jTextPane1;
    // End of variables declaration//GEN-END:variables
}
