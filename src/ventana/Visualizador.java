/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ventana;

import javax.swing.*;
import java.awt.*;
import clases.*;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.imageio.ImageIO;

/**
 *
 * @author bryan
 */
public class Visualizador extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Visualizador.class.getName());

    private int tamanioTablero = 8;
    private int[][] tablero = new int[tamanioTablero][tamanioTablero];
    private Casilla casillaSeleccionada = null;
    int idPieza = 0;
    String tema = "invertir";

    private TableroLogica logica;

    public Visualizador() {
        initComponents();

        setTitle("Visualizador");
        setLocationRelativeTo(null);
        CheckJugable.setEnabled(false);
        CheckCapturable.setEnabled(false);
        logica = new TableroLogica();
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

        // 🧪 prueba
        tablero[3][3] = idPieza;

        // 🔥 sincronizar con lógica
        logica.tablero = tablero;
    }

    public void configurarPanel() {
        jPanel1.setLayout(new GridLayout(tamanioTablero, tamanioTablero));
    }

    public void generarTableroVisual() {

        jPanel1.removeAll();

        int size = 650;
        int botonSize = size / tamanioTablero;

        for (int i = 0; i < tamanioTablero; i++) {
            for (int j = 0; j < tamanioTablero; j++) {

                Casilla c = new Casilla(i, j);

                // 🎨 color
                if ((i + j) % 2 == 0) {
                    c.setBackground(Color.WHITE);
                } else {
                    c.setBackground(Color.BLACK);
                }

                // 🧩 pieza
                int pieza = tablero[i][j];

                if (pieza != 0) {

                    try {
                        Pieza p = Piezas.get(Math.abs(pieza));
                        String ruta = null;

                        if (p != null) {
                            ruta = p.getImg();
                        }

                        if (ruta != null) {

                            BufferedImage img = ImageIO.read(getClass().getResourceAsStream(ruta));

                            if (pieza < 0 && pieza != 13) {
                                img = Colorear.aplicarTema(img, tema);
                            }

                            Image scaled = img.getScaledInstance(70, 70, Image.SCALE_SMOOTH);
                            c.setIcon(new ImageIcon(scaled));
                            c.setText(""); // importante limpiar texto

                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        c.setText(String.valueOf(pieza));
                    }

                } else {
                    c.setIcon(null);
                    c.setText("");
                }

                c.setPreferredSize(new Dimension(botonSize, botonSize));

                // 🔥 CLICK REAL (ESTO ES LO QUE TE FALTABA)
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

        if (logica == null) {
            return;
        }

        int pieza = tablero[c.fila][c.col];

        // 🔹 1. seleccionar pieza
        if (casillaSeleccionada == null) {

            if (pieza > 0) { // jugador blanco

                quitarColores();

                casillaSeleccionada = c;
                c.setBackground(Color.CYAN);

                mostrarMovimientos(c);

            }

            return;
        }

        // 🔹 2. intentar mover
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

            logica.hacerMovimiento(tablero, elegido);

            casillaSeleccionada = null;
            quitarColores();
            generarTableroVisual();

            return;
        }

        // 🔄 cambiar selección
        if (pieza > 0) {
            casillaSeleccionada = c;
            quitarColores();
            c.setBackground(Color.CYAN);
            mostrarMovimientos(c);
        } else {
            casillaSeleccionada = null;
            quitarColores();
        }
    }

    private void mostrarMovimientos(Casilla origen) {

        List<Movimiento> movimientos = logica.generarMovimientosValidos(tablero, true);

        for (Movimiento m : movimientos) {

            if (m.fromFila == origen.fila && m.fromCol == origen.col) {

                Casilla destino = obtenerCasilla(m.toFila, m.toCol);

                if (destino != null) {

                    if (tablero[m.toFila][m.toCol] == 0) {
                        destino.setBackground(Color.BLUE);
                    } else {
                        destino.setBackground(Color.RED);
                    }
                }
            }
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
        CmbPiezas = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        CheckJugable = new javax.swing.JCheckBox();
        CheckCapturable = new javax.swing.JCheckBox();
        TxtMov = new javax.swing.JTextField();
        TxtValor = new javax.swing.JTextField();
        TxtDescripcion = new javax.swing.JTextField();
        btnPiezaBlanca = new javax.swing.JButton();
        btnPiezaNegra = new javax.swing.JButton();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        CmbPiezas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Piezas" }));
        CmbPiezas.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CmbPiezasItemStateChanged(evt);
            }
        });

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

        CheckJugable.setText("Jugable");

        CheckCapturable.setText("Capturable");

        TxtMov.setEditable(false);

        TxtValor.setEditable(false);
        TxtValor.setText("Valor:");

        TxtDescripcion.setEditable(false);

        btnPiezaBlanca.setBackground(new java.awt.Color(255, 255, 255));
        btnPiezaBlanca.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        btnPiezaNegra.setBackground(new java.awt.Color(0, 0, 0));
        btnPiezaNegra.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(CheckJugable)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(CheckCapturable)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(TxtValor, javax.swing.GroupLayout.DEFAULT_SIZE, 128, Short.MAX_VALUE))
                            .addComponent(TxtMov)
                            .addComponent(CmbPiezas, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(TxtDescripcion, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnPiezaBlanca, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPiezaNegra, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(55, 55, 55))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(CmbPiezas, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(CheckCapturable)
                            .addComponent(CheckJugable)
                            .addComponent(TxtValor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(TxtMov, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(TxtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(btnPiezaBlanca, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnPiezaNegra, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void CmbPiezasItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CmbPiezasItemStateChanged
        String item = (String) CmbPiezas.getSelectedItem();

        if (item != null) {

            int id = Integer.parseInt(item.split(" - ")[0].trim());

            Pieza p = Piezas.get(id);

            if (p != null) {

                idPieza = id;

                TxtValor.setText(p.getValor());
                TxtDescripcion.setText(p.getDescripcion());
                TxtMov.setText(p.getMovimientos());

                CheckJugable.setSelected(p.isJugable());
                CheckCapturable.setSelected(p.isCapturable());

                cargarSpritesPieza(p);
            }
        }

        inicializarTablero();
        generarTableroVisual();
    }//GEN-LAST:event_CmbPiezasItemStateChanged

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
        java.awt.EventQueue.invokeLater(() -> new Visualizador().setVisible(true));
    }

    private void cargarSpritesPieza(Pieza p) {

        try {
            String ruta = p.getImg();
            BufferedImage imgBlanca = ImageIO.read(getClass().getResourceAsStream(ruta));

            int wB = btnPiezaBlanca.getWidth();
            int hB = btnPiezaBlanca.getHeight();

            Image iconBlanco = imgBlanca.getScaledInstance(wB, hB, Image.SCALE_SMOOTH);
            btnPiezaBlanca.setIcon(new ImageIcon(iconBlanco));

            BufferedImage imgNegra;

            if (p.getId() != 13) {
                imgNegra = Colorear.aplicarTema(imgBlanca, tema);
            } else {
                imgNegra = imgBlanca;
            }

            int wN = btnPiezaNegra.getWidth();
            int hN = btnPiezaNegra.getHeight();

            Image iconNegro = imgNegra.getScaledInstance(wN, hN, Image.SCALE_SMOOTH);
            btnPiezaNegra.setIcon(new ImageIcon(iconNegro));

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
                // 0 = lugar vacio (sin pieza)
                tablero[i][j] = 0;
            }
        }
    }

    public void cargarCmb() {

        CmbPiezas.removeAllItems();

        for (Pieza p : Piezas.getAll()) {
            CmbPiezas.addItem(p.getId() + " - " + p.getNombre());
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox CheckCapturable;
    private javax.swing.JCheckBox CheckJugable;
    private javax.swing.JComboBox<String> CmbPiezas;
    private javax.swing.JTextField TxtDescripcion;
    private javax.swing.JTextField TxtMov;
    private javax.swing.JTextField TxtValor;
    private javax.swing.JButton btnPiezaBlanca;
    private javax.swing.JButton btnPiezaNegra;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
