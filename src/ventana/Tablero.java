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
import java.io.IOException;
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
    private Casilla casillaSeleccionada = null;
    private boolean turnoJugador = true;

    private TableroLogica logica;
    private IA ia;
    private Dialogo dialogo;

    private String nombreJugador;
    private String partidaJugada;
    private int partidaRonda = 1;
    private int puntoJugador = 0;
    private int puntoIA = 0;

    private Map<Integer, String> piezasBlancas = new HashMap<>();

    public Tablero() {
        initComponents();

        setTitle("Neo Chess");
        setLocationRelativeTo(null);

        if (nombreJugador == null) {
            pedirNombre();
        }

        partidaJugada = nombreJugador + " vs MiniMax\n";

        TxtJugadores.setFocusable(false);
        TxtEmocion.setFocusable(false);
        jTextPane1.setFocusable(false);

        TxtJugadores.setText(nombreJugador + " - " + puntoJugador + " : " + puntoIA + " - MiniMax");
        jTextPane1.setText("Encantado de conocerte " + nombreJugador + " tengamos una buena partida.");
        jTextPane2.setText(partidaJugada);

        logica = new TableroLogica();

        ia = new IA(logica, 4, this);
        dialogo = new Dialogo();

        tablero = logica.tablero;

        piezasBlancas.put(1, "img/peon_blanco.png");
        piezasBlancas.put(2, "img/torre_blanca.png");
        piezasBlancas.put(3, "img/caballo_blanco.png");
        piezasBlancas.put(4, "img/alfil_blanco.png");
        piezasBlancas.put(5, "img/dama_blanca.png");
        piezasBlancas.put(6, "img/elefante_blanca.png");
        piezasBlancas.put(7, "img/campeon_blanco.png");
        piezasBlancas.put(8, "img/centauro_blanca.png");
        piezasBlancas.put(9, "img/Canion_blanca.png");
        piezasBlancas.put(10, "img/amazona_blanca.png");
        piezasBlancas.put(99, "img/amazona_infected_blanca.png");
        piezasBlancas.put(100, "img/rey_blanca.png");

        reiniciarJuego();
        jPanel1.setLayout(new GridLayout(tamanioTablero, tamanioTablero));
        generarTableroVisual();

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
                    String ruta = piezasBlancas.get(Math.abs(pieza));
                    ImageIcon icon;
                    try {
                        BufferedImage img;
                        if (pieza > 0) {
                            img = ImageIO.read(getClass().getResourceAsStream("/img/" + new File(ruta).getName()));
                        } else {
                            img = ImageIO.read(getClass().getResourceAsStream("/img/" + new File(ruta).getName()));
                            // invertir colores
                            BufferedImage invertida = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
                            for (int x = 0; x < img.getWidth(); x++) {
                                for (int y = 0; y < img.getHeight(); y++) {
                                    int rgb = img.getRGB(x, y);
                                    int alpha = (rgb >> 24) & 0xff;
                                    int red = 255 - ((rgb >> 16) & 0xff);
                                    int green = 255 - ((rgb >> 8) & 0xff);
                                    int blue = 255 - (rgb & 0xff);
                                    int nuevoRGB = (alpha << 24) | (red << 16) | (green << 8) | blue;
                                    invertida.setRGB(x, y, nuevoRGB);
                                }
                            }
                            img = invertida;
                        }

                        // Escalar al tamaño del botón
                        Image scaled = img.getScaledInstance(botonSize, botonSize, Image.SCALE_SMOOTH);
                        icon = new ImageIcon(scaled);

                    } catch (IOException e) {
                        e.printStackTrace();
                        icon = new ImageIcon(); // imagen vacía en caso de error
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

        // ✅ SI ES MOVIMIENTO VÁLIDO
        if (movSeleccionado != null) {

            System.out.println(nombreJugador + ": " + aNotacionSimple(movSeleccionado, tablero));
            partidaJugada += partidaRonda + "." + aNotacionSimple(movSeleccionado, tablero) + " ";
            jTextPane2.setText(partidaJugada);
            partidaRonda++;

            int pieza = tablero[movSeleccionado.fromFila][movSeleccionado.fromCol];

            // 🔥 PROMOCIÓN
            if (Math.abs(pieza) == 1
                    && (movSeleccionado.toFila == 0 || movSeleccionado.toFila == tablero.length - 1)) {

                movSeleccionado.promocion = mostrarPromocion();
            }

            logica.hacerMovimiento(tablero, movSeleccionado);

            // 🔥 JAQUE MATE ENEMIGO
            if (logica.esJaqueMate(tablero, false)) {
                if (partidaJugada.length() > 0) {
                    partidaJugada = partidaJugada.substring(0, partidaJugada.length() - 1) + "#";
                    jTextPane2.setText(partidaJugada);
                }
                guardarPartida(nombreJugador);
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
                            System.out.println("MiniMax: " + aNotacionSimple(movimientoIA, tablero));
                            partidaJugada += aNotacionSimple(movimientoIA, tablero) + "\n";
                            jTextPane2.setText(partidaJugada);
                            logica.hacerMovimiento(tablero, movimientoIA);
                        }

                        if (logica.esJaqueMate(tablero, true)) {

                            if (partidaJugada.length() > 0) {
                                partidaJugada = partidaJugada.substring(0, partidaJugada.length() - 1) + "#";
                                jTextPane2.setText(partidaJugada);
                            }
                            guardarPartida("MimiMax");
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

        // 🔄 SI NO ES MOVIMIENTO VÁLIDO → CAMBIAR SELECCIÓN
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
            // ❌ clic en vacío → limpiar selección
            casillaSeleccionada = null;
            quitarColores();
        }
    }

    public int mostrarPromocion() {
        String[] opciones = {"Dama", "Torre", "Caballo", "Alfil"};

        int eleccion = JOptionPane.showOptionDialog(
                this,
                "Elige promoción",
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
        jTextPane2 = new javax.swing.JTextPane();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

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

        jTextPane2.setEditable(false);
        jScrollPane1.setViewportView(jTextPane2);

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
                    .addComponent(TxtEmocion))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(TxtJugadores, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(TxtEmocion, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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

        tablero = modos.gameMode(1);

        tamanioTablero = tablero.length;

        for (int i = 0; i < tablero.length; i++) {
            System.out.println(Arrays.toString(tablero[i]));
        }

        turnoJugador = true;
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
            if (m.toCol > m.fromCol) {
                return "O-O"; // corto
            } else {
                return "O-O-O"; // largo
            }
        }

        // =========================
        // LETRAS DE PIEZAS
        // =========================
        String letra = switch (Math.abs(pieza)) {
            case 1 ->
                "";   // Peón
            case 2 ->
                "R"; // Torre
            case 3 ->
                "N"; // Caballo
            case 4 ->
                "B"; // Alfil
            case 5 ->
                "Q"; // Dama
            case 6 ->
                "E"; // Elefante
            case 7 ->
                "C"; // Campeón
            case 8 ->
                "T"; // Centauro
            case 9 ->
                "X"; // Cañón
            case 10 ->
                "A"; // Amazona
            case 100 ->
                "K";
            default ->
                "?";
        };

        char colDestino = (char) ('a' + m.toCol);
        int filaDestino = tamanioTablero - m.toFila;

        boolean captura = tab[m.toFila][m.toCol] != 0;

        if (Math.abs(pieza) == 1 && captura) {
            char colOrigen = (char) ('a' + m.fromCol);
            return "" + colOrigen + "x" + colDestino + filaDestino;
        }

        return letra + (captura ? "x" : "") + colDestino + filaDestino;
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

    public void guardarPartida(String ganador) {
        try {
            File carpeta = new File("src/partidas");

            if (!carpeta.exists()) {
                carpeta.mkdirs();
            }
            String contenido = partidaJugada;

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            String time = LocalDateTime.now().format(formato);

            String cabecera = "[Jugador \"" + nombreJugador + "\"]\n"
                    + "[IA \"MiniMax\"]\n"
                    + "[Ganador \"" + ganador + "\"]\n"
                    + "[Fecha \"" + time + "\"]\n\n";

            contenido = contenido.replace(nombreJugador + " vs MiniMax\n", cabecera);

            File[] archivos = carpeta.listFiles((dir, name) -> name.endsWith(".txt"));

            int maxNumero = 0;

            if (archivos != null) {
                for (File f : archivos) {
                    String nombre = f.getName();

                    if (nombre.matches("\\d{3}-.*\\.txt")) {
                        int numero = Integer.parseInt(nombre.substring(0, 3));
                        if (numero > maxNumero) {
                            maxNumero = numero;
                        }
                    }
                }
            }

            int nuevoNumero = maxNumero + 1;

            String nombreArchivo = String.format("%03d-%s.txt", nuevoNumero, nombreJugador);

            File archivoNuevo = new File(carpeta, nombreArchivo);

            FileWriter writer = new FileWriter(archivoNuevo);
            writer.write(contenido);
            writer.close();

            System.out.println("Partida guardada en: " + archivoNuevo.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField TxtEmocion;
    private javax.swing.JTextField TxtJugadores;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextPane jTextPane1;
    private javax.swing.JTextPane jTextPane2;
    // End of variables declaration//GEN-END:variables
}
