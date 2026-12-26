package ventana;

import clases.TableroPersonalizado;
import clases.ModosJuego;
import clases.ImagenesMP;
import clases.ConfigMP;
import clases.ColorMP;
import clases.Imagenes;
import clases.Insignias;
import clases.InfoModos;
import clases.Pieza;
import clases.ReglasModos;
import clases.TableroLogica;
import clases.Tema;
import clases.Temas;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

final class PanelDetalleModo extends JPanel {

    private static final int PAD = 14;
    private static final int ICONO_PIEZA = 36;
    private static final int ALTO_IMAGEN = 110;

    private final int anchoTexto;
    private final Function<String, BufferedImage> iconos;
    private final Consumer<Modos.Modo> alJugar;
    private final Runnable alCerrar;
    private final PanelDesplazable contenido;
    private final JScrollPane scroll;
    private final BotonJugar botonJugar;
    private Modos.Modo modo;
    private SwingWorker<Void, IconoCargado> carga;

    private record IconoCargado(FilaPieza fila, BufferedImage imagen) {
    }

    PanelDetalleModo(int ancho, Function<String, BufferedImage> iconos, Consumer<Modos.Modo> alJugar, Runnable alCerrar) {
        super(new BorderLayout());
        this.anchoTexto = ancho - 2 * PAD - 20;
        this.iconos = iconos;
        this.alJugar = alJugar;
        this.alCerrar = alCerrar;
        setOpaque(false);
        setPreferredSize(new Dimension(ancho, 10));

        add(new Cabecera(), BorderLayout.NORTH);

        contenido = new PanelDesplazable(null);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(0, PAD, PAD, 4));
        scroll = new JScrollPane(contenido, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll, BorderLayout.CENTER);

        botonJugar = new BotonJugar();
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(8, PAD, PAD, PAD));
        pie.add(botonJugar, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
    }

    Modos.Modo modo() {
        return modo;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Tema t = Temas.actual();
        g.setColor(t.superficie());
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(t.borde());
        g.fillRect(0, 0, 1, getHeight());
    }

    void mostrar(Modos.Modo m) {
        modo = m;
        if (carga != null) {
            carga.cancel(true);
        }
        Tema t = Temas.actual();
        contenido.removeAll();

        contenido.add(new ImagenModo(iconos.apply(m.icono())));
        contenido.add(espacio(10));
        contenido.add(texto(m.nombre(), 19, Font.BOLD, t.texto()));
        contenido.add(espacio(2));
        contenido.add(texto(m.detalle(), 12, Font.PLAIN, t.textoSecundario()));

        String larga = InfoModos.descripcionLarga(m.id());
        if (!larga.isEmpty()) {
            seccion("Acerca de", t);
            contenido.add(texto(larga, 13, Font.PLAIN, t.texto()));
        }
        String historia = InfoModos.historia(m.id());
        if (historia != null) {
            seccion("Historia", t);
            contenido.add(texto(historia, 13, Font.PLAIN, t.texto()));
        }

        List<FilaPieza> filas = new ArrayList<>();
        if (m.esPartida()) {
            try {
                seccion("Reglas", t);
                for (String regla : ReglasModos.reglas(m.id())) {
                    contenido.add(vineta(regla, t));
                }
                seccion("Piezas", t);
                ModosJuego.ConfiguracionJuego config = new ModosJuego().gameMode(m.id());
                ColorMP[] colores = null;
                if (config.multiJugador) {
                    ConfigMP mp = TableroPersonalizado.desdeModo(m.id()).mp;
                    colores = java.util.Arrays.copyOf(mp.colores, mp.jugadores);
                }
                for (ReglasModos.GrupoPiezas grupo : ReglasModos.piezas(m.id())) {
                    if (grupo.titulo() != null) {
                        contenido.add(espacio(6));
                        contenido.add(texto(grupo.titulo(), 12, Font.BOLD, t.textoSecundario()));
                        contenido.add(espacio(4));
                    }
                    for (Pieza p : grupo.piezas()) {
                        FilaPieza fila = new FilaPieza(p, t, colores);
                        filas.add(fila);
                        contenido.add(fila);
                    }
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
                contenido.add(texto("No se pudieron cargar las reglas de este modo.", 12, Font.PLAIN, t.textoSecundario()));
            }
        }

        botonJugar.setTexto(m.esPartida() ? "Jugar" : "Abrir");
        contenido.revalidate();
        contenido.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
        cargarIconos(filas);
    }

    private void cargarIconos(List<FilaPieza> filas) {
        if (filas.isEmpty()) {
            carga = null;
            return;
        }
        carga = new SwingWorker<Void, IconoCargado>() {
            @Override
            protected Void doInBackground() {
                for (FilaPieza f : filas) {
                    if (isCancelled()) {
                        return null;
                    }
                    publish(new IconoCargado(f, f.colores == null ? imagenPieza(f.pieza) : imagenColores(f.pieza, f.colores)));
                }
                return null;
            }

            @Override
            protected void process(List<IconoCargado> lote) {
                for (IconoCargado c : lote) {
                    if (isCancelled()) {
                        return;
                    }
                    if (c.imagen() != null) {
                        c.fila().icono.setIcon(new ImageIcon(c.imagen()));
                    }
                }
            }
        };
        carga.execute();
    }

    private static BufferedImage imagenColores(Pieza p, ColorMP[] colores) {
        int columnas = Math.min(5, colores.length);
        int filas = (colores.length + columnas - 1) / columnas;
        BufferedImage hoja = new BufferedImage(columnas * ICONO_PIEZA, filas * ICONO_PIEZA, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = hoja.createGraphics();
        try {
            for (int i = 0; i < colores.length; i++) {
                g.drawImage(Ui.escalar(ImagenesMP.pieza(p.getId(), colores[i]), ICONO_PIEZA),
                        i % columnas * ICONO_PIEZA, i / columnas * ICONO_PIEZA, null);
            }
        } catch (java.io.IOException e) {
            return null;
        } finally {
            g.dispose();
        }
        return hoja;
    }

    private static BufferedImage imagenPieza(Pieza p) {
        try {
            int id = p.getId();
            BufferedImage img = Imagenes.cargarPieza(p.getImg(false), false, TableroLogica.tonoPieza(id), TableroLogica.escalaPieza(id));
            return Ui.escalar(Insignias.propia(img, id), ICONO_PIEZA);
        } catch (Exception e) {
            return null;
        }
    }

    private JComponent espacio(int alto) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(1, alto));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private TextoAjustado texto(String s, float tamano, int estilo, Color color) {
        return new TextoAjustado(s, Ui.fuente(estilo, tamano), color, anchoTexto, false, 0, 0);
    }

    private TextoAjustado vineta(String s, Tema t) {
        return new TextoAjustado(s, Ui.fuente(Font.PLAIN, 13), t.texto(), anchoTexto, true, 0, 6);
    }

    private void seccion(String titulo, Tema t) {
        contenido.add(espacio(16));
        JLabel l = new JLabel(titulo.toUpperCase());
        l.setFont(Ui.fuente(Font.BOLD, 12));
        l.setForeground(t.acento());
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        contenido.add(l);
    }

    private final class Cabecera extends JPanel {

        Cabecera() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, PAD, 4, 8));
            add(new BotonCerrar(), BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            g2.setColor(t.textoSecundario());
            g2.setFont(Ui.fuente(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("DETALLES", PAD, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    private final class BotonCerrar extends JComponent {

        private boolean hover;

        BotonCerrar() {
            setPreferredSize(new Dimension(28, 28));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Cerrar");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (contains(e.getPoint())) {
                        alCerrar.run();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            int w = getWidth();
            int h = getHeight();
            if (hover) {
                g2.setColor(Ui.alfa(t.texto(), 22));
                g2.fillOval(0, 0, w, h);
            }
            g2.setColor(hover ? t.texto() : t.textoSecundario());
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int m = 9;
            g2.drawLine(m, m, w - m, h - m);
            g2.drawLine(w - m, m, m, h - m);
            g2.dispose();
        }
    }

    private final class BotonJugar extends JComponent {

        private String texto = "Jugar";
        private boolean hover;

        BotonJugar() {
            setPreferredSize(new Dimension(10, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (contains(e.getPoint()) && modo != null) {
                        alJugar.accept(modo);
                    }
                }
            });
        }

        void setTexto(String t) {
            texto = t;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(hover ? t.acento().brighter() : t.acento());
            g2.fillRoundRect(0, 0, w, h, 16, 16);
            g2.setColor(Color.WHITE);
            g2.setFont(Ui.fuente(Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, (w - fm.stringWidth(texto)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    private final class ImagenModo extends JComponent {

        private final BufferedImage imagen;

        ImagenModo(BufferedImage origen) {
            BufferedImage escalada = null;
            if (origen != null) {
                int ancho = Math.min(anchoTexto, Math.round(ALTO_IMAGEN * (float) origen.getWidth() / origen.getHeight()));
                escalada = Ui.escalar(origen, Math.max(1, ancho));
            }
            this.imagen = escalada;
            int alto = escalada == null ? 0 : escalada.getHeight();
            setPreferredSize(new Dimension(anchoTexto, alto));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (imagen == null) {
                return;
            }
            Graphics2D g2 = Ui.g2(g);
            g2.drawImage(imagen, (anchoTexto - imagen.getWidth()) / 2, 0, null);
            g2.dispose();
        }
    }

    private final class FilaPieza extends JPanel {

        private final Pieza pieza;
        private final Tema tema;
        private final JLabel icono = new JLabel();
        private final JLabel flecha = new JLabel("▸");
        private TextoAjustado detalle;
        private boolean abierta;

        private final ColorMP[] colores;

        FilaPieza(Pieza p, Tema t, ColorMP[] colores) {
            super(new BorderLayout());
            this.pieza = p;
            this.tema = t;
            this.colores = colores;
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

            JPanel cabecera = new JPanel(new BorderLayout(8, 0));
            cabecera.setOpaque(false);
            cabecera.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            icono.setPreferredSize(new Dimension(ICONO_PIEZA, ICONO_PIEZA));
            icono.setHorizontalAlignment(JLabel.CENTER);
            if (colores == null) {
                cabecera.add(icono, BorderLayout.WEST);
            }

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            JLabel nombre = new JLabel(p.getNombre());
            nombre.setFont(Ui.fuente(Font.BOLD, 13));
            nombre.setForeground(t.texto());
            nombre.setAlignmentX(LEFT_ALIGNMENT);
            if (colores != null) {
                int columnas = Math.min(5, colores.length);
                int filasIconos = (colores.length + columnas - 1) / columnas;
                icono.setPreferredSize(new Dimension(columnas * ICONO_PIEZA, filasIconos * ICONO_PIEZA));
                icono.setAlignmentX(LEFT_ALIGNMENT);
                icono.setMaximumSize(icono.getPreferredSize());
                info.add(icono);
            }
            info.add(nombre);
            String valor = p.getValor() == null || p.getValor().isBlank() ? "" : "Valor " + p.getValor();
            String titulo = p.getDescripcion() == null ? "" : p.getDescripcion();
            String sub = valor.isEmpty() ? titulo : titulo.isEmpty() ? valor : valor + " · " + titulo;
            if (!sub.isBlank()) {
                info.add(new TextoAjustado(sub, Ui.fuente(Font.PLAIN, 11), t.textoSecundario(),
                        anchoTexto - ICONO_PIEZA - 8 - 16, false, 0, 0));
            }
            cabecera.add(info, BorderLayout.CENTER);

            flecha.setFont(Ui.fuente(Font.PLAIN, 13));
            flecha.setForeground(t.textoSecundario());
            cabecera.add(flecha, BorderLayout.EAST);
            add(cabecera, BorderLayout.NORTH);

            cabecera.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (cabecera.contains(e.getPoint())) {
                        alternar();
                    }
                }
            });
        }

        private void alternar() {
            abierta = !abierta;
            if (abierta && detalle == null) {
                detalle = new TextoAjustado(pieza.getMovimientos(), Ui.fuente(Font.PLAIN, 12), tema.texto(), anchoTexto, false, 6, 4);
                add(detalle, BorderLayout.CENTER);
            }
            if (detalle != null) {
                detalle.setVisible(abierta);
            }
            flecha.setText(abierta ? "▾" : "▸");
            revalidate();
            contenido.revalidate();
            contenido.repaint();
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }
}
