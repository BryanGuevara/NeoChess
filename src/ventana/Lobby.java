package ventana;

import clases.Configuracion;
import clases.Tema;
import clases.Temas;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/** Pantalla principal: barra lateral con categorías, inicio y cuadrícula de modos. */
final class Lobby extends JPanel {

    private static final String RUTA_ICONOS = "/img/iconos/";
    private static final int ANCHO_BARRA = 300;

    /** Lo que el Lobby necesita de quien lo aloja (la ventana única). */
    interface Anfitrion {

        void abrirModo(Modos.Modo modo);

        Component padre();
    }

    private final Anfitrion anfitrion;
    private final CardLayout cartas = new CardLayout();
    private final JPanel paginas = new JPanel(cartas);
    private final JPanel barra = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            g.setColor(t.superficie());
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(t.borde());
            g.fillRect(getWidth() - 1, 0, 1, getHeight());
        }
    };
    private final List<ItemMenu> items = new ArrayList<>();
    private final Map<String, BufferedImage> iconos = new ConcurrentHashMap<>();
    private final BufferedImage logo = Ui.cargar("/img/piezas/Madera/peon_blanco.webp");
    private ChipJugador chip;
    private String actual = "inicio";
    private PanelDetalleModo detalle;
    private Modos.Modo seleccionado;

    Lobby(Anfitrion anfitrion) {
        super(new BorderLayout());
        this.anfitrion = anfitrion;
        paginas.setOpaque(true);
        construirBarra();
        add(barra, BorderLayout.WEST);
        add(paginas, BorderLayout.CENTER);
        detalle = new PanelDetalleModo(ANCHO_BARRA, iconos::get, this::abrir, this::cerrarDetalle);
        detalle.setVisible(false);
        add(detalle, BorderLayout.EAST);
        construirPaginas();
        cargarIconos();
        refrescarTema();
    }

    // ---------------------------------------------------------------- estructura

    private void construirBarra() {
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setPreferredSize(new Dimension(ANCHO_BARRA, 0));
        barra.setBorder(new EmptyBorder(18, 12, 16, 12));
        barra.setOpaque(false);
        barra.add(new Marca());
        barra.add(Box.createVerticalStrut(18));
        agregarItem("inicio", "Inicio", -1);
        for (Modos.Categoria c : Modos.Categoria.values()) {
            agregarItem(c.name(), c.titulo, Modos.de(c).size());
        }
        barra.add(Box.createVerticalGlue());
        chip = new ChipJugador();
        barra.add(chip);
    }

    private void agregarItem(String clave, String texto, int contador) {
        ItemMenu item = new ItemMenu(clave, texto, contador);
        items.add(item);
        barra.add(item);
        barra.add(Box.createVerticalStrut(4));
    }

    private void construirPaginas() {
        paginas.removeAll();
        JScrollPane inicio = envolver(crearInicio());
        inicio.setName("inicio");
        paginas.add(inicio, "inicio");
        for (Modos.Categoria c : Modos.Categoria.values()) {
            paginas.add(envolver(crearCategoria(c)), c.name());
        }
        cartas.show(paginas, actual);
        paginas.revalidate();
        paginas.repaint();
    }

    private JScrollPane envolver(JComponent contenido) {
        JScrollPane sp = new JScrollPane(contenido, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(28);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        return sp;
    }

    private void cargarIconos() {
        new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() {
                for (Modos.Modo m : Modos.todos()) {
                    BufferedImage img = Ui.cargar(RUTA_ICONOS + m.icono());
                    if (img != null) {
                        iconos.put(m.icono(), Ui.escalar(Ui.recortar(img), 300));
                        publish(m.icono());
                    }
                }
                return null;
            }

            @Override
            protected void process(List<String> lote) {
                paginas.repaint();
            }
        }.execute();
    }

    // ---------------------------------------------------------------- navegación

    private void ir(String clave) {
        cerrarDetalle();
        actual = clave;
        if ("inicio".equals(clave)) {
            reconstruirInicio();
        }
        cartas.show(paginas, clave);
        barra.repaint();
    }

    /** Se llama cada vez que se vuelve al Lobby para refrescar último modo e historial. */
    void mostrar() {
        reconstruirInicio();
        cartas.show(paginas, actual);
        barra.repaint();
    }

    private void reconstruirInicio() {
        for (Component c : paginas.getComponents()) {
            if (c instanceof JScrollPane && "inicio".equals(c.getName())) {
                paginas.remove(c);
                break;
            }
        }
        JScrollPane sp = envolver(crearInicio());
        sp.setName("inicio");
        paginas.add(sp, "inicio");
        paginas.revalidate();
        paginas.repaint();
    }

    void refrescarTema() {
        Tema t = Temas.actual();
        setBackground(t.fondo());
        paginas.setBackground(t.fondo());
        construirPaginas();
        if (seleccionado != null) {
            detalle.mostrar(seleccionado);
        }
        repaint();
    }

    private void seleccionar(Modos.Modo m) {
        seleccionado = m;
        detalle.mostrar(m);
        detalle.setVisible(true);
        revalidate();
        repaint();
    }

    private void cerrarDetalle() {
        if (seleccionado == null) {
            return;
        }
        seleccionado = null;
        detalle.setVisible(false);
        revalidate();
        repaint();
    }

    private void abrir(Modos.Modo m) {
        anfitrion.abrirModo(m);
    }

    private void cambiarNombre() {
        Object r = JOptionPane.showInputDialog(anfitrion.padre(), "Nombre de jugador", "Tu nombre",
                JOptionPane.PLAIN_MESSAGE, null, null, Configuracion.nombreJugador());
        if (r != null && !r.toString().trim().isEmpty()) {
            Configuracion.establecerNombreJugador(r.toString());
            chip.repaint();
            reconstruirInicio();
        }
    }

    // ---------------------------------------------------------------- páginas

    private JLabel etiqueta(String texto, Font f, Color c) {
        JLabel l = new JLabel(texto);
        l.setFont(f);
        l.setForeground(c);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent crearInicio() {
        Tema t = Temas.actual();
        PanelDesplazable p = new PanelDesplazable(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(30, 38, 30, 38));

        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(etiqueta("Hola, " + Configuracion.nombreJugador(), Ui.fuente(Font.BOLD, 30), t.texto()));
        textos.add(Box.createVerticalStrut(4));
        textos.add(etiqueta("¿Qué quieres jugar hoy?", Ui.fuente(Font.PLAIN, 15), t.textoSecundario()));
        cab.add(textos, BorderLayout.WEST);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        cab.add(derecha, BorderLayout.EAST);
        cab.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        p.add(cab);

        p.add(Box.createVerticalStrut(26));
        p.add(etiqueta("Continuar", Ui.fuente(Font.BOLD, 16), t.texto()));
        p.add(Box.createVerticalStrut(10));
        p.add(new BloqueContinuar());

        p.add(Box.createVerticalStrut(28));
        p.add(etiqueta("Historial", Ui.fuente(Font.BOLD, 16), t.texto()));
        p.add(Box.createVerticalStrut(10));
        List<Historial.Entrada> recientes = Historial.recientes(12);
        if (recientes.isEmpty()) {
            p.add(etiqueta("Todavía no hay partidas guardadas.", Ui.fuente(Font.PLAIN, 14), t.textoSecundario()));
        } else {
            String jugador = Configuracion.nombreJugador();
            for (Historial.Entrada e : recientes) {
                p.add(new FilaPartida(e, jugador));
                p.add(Box.createVerticalStrut(6));
            }
        }
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JComponent crearCategoria(Modos.Categoria c) {
        Tema t = Temas.actual();
        PanelDesplazable p = new PanelDesplazable(new BorderLayout());
        p.setBorder(new EmptyBorder(30, 38, 30, 38));

        JPanel cab = new JPanel();
        cab.setOpaque(false);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.add(etiqueta(c.titulo, Ui.fuente(Font.BOLD, 30), t.texto()));
        cab.add(Box.createVerticalStrut(4));
        cab.add(etiqueta(c.descripcion, Ui.fuente(Font.PLAIN, 15), t.textoSecundario()));
        cab.add(Box.createVerticalStrut(18));
        p.add(cab, BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new WrapLayout(java.awt.FlowLayout.LEFT, 6, 6));
        rejilla.setOpaque(false);
        for (Modos.Modo m : Modos.de(c)) {
            rejilla.add(new TarjetaModo(m, iconos::get, this::seleccionar, m2 -> m2.equals(seleccionado)));
        }
        p.add(rejilla, BorderLayout.CENTER);
        return p;
    }

    // ---------------------------------------------------------------- componentes

    private final class Marca extends JComponent {

        Marca() {
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(ANCHO_BARRA - 24, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            int x = 8;
            if (logo != null) {
                g2.drawImage(logo, x, 4, 36, 36, null);
                x += 46;
            }
            g2.setFont(Ui.fuente(Font.BOLD, 22));
            g2.setColor(t.texto());
            g2.drawString("NeoChess", x, 29);
            g2.dispose();
        }
    }

    private final class ItemMenu extends JComponent {

        private final String clave;
        private final String texto;
        private final int contador;
        private boolean hover;

        ItemMenu(String clave, String texto, int contador) {
            this.clave = clave;
            this.texto = texto;
            this.contador = contador;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(ANCHO_BARRA - 24, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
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
                    if (contains(e.getPoint())) {
                        ir(ItemMenu.this.clave);
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            boolean sel = clave.equals(actual);
            int w = getWidth();
            int h = getHeight();
            if (sel) {
                g2.setColor(Ui.alfa(t.acento(), 38));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.setColor(t.acento());
                g2.fillRoundRect(0, 9, 4, h - 18, 4, 4);
            } else if (hover) {
                g2.setColor(Ui.alfa(t.texto(), 18));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            }
            g2.setFont(Ui.fuente(sel ? Font.BOLD : Font.PLAIN, 15));
            g2.setColor(sel ? t.acento() : t.texto());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, 16, (h + fm.getAscent() - fm.getDescent()) / 2);
            if (contador >= 0) {
                g2.setFont(Ui.fuente(Font.PLAIN, 12));
                g2.setColor(t.textoSecundario());
                String n = String.valueOf(contador);
                g2.drawString(n, w - 14 - g2.getFontMetrics().stringWidth(n), (h + 8) / 2);
            }
            g2.dispose();
        }
    }

    private final class ChipJugador extends JComponent {

        ChipJugador() {
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(ANCHO_BARRA - 24, 54));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Cambiar nombre de jugador");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (contains(e.getPoint())) {
                        cambiarNombre();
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
            g2.setColor(t.superficie());
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.setColor(t.borde());
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            String nombre = Configuracion.nombreJugador();
            g2.setColor(t.acento());
            g2.fillOval(10, 11, 32, 32);
            g2.setColor(Color.WHITE);
            g2.setFont(Ui.fuente(Font.BOLD, 16));
            String ini = nombre.substring(0, 1).toUpperCase();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(ini, 26 - fm.stringWidth(ini) / 2, 33);
            g2.setColor(t.texto());
            g2.setFont(Ui.fuente(Font.BOLD, 14));
            g2.drawString(nombre, 52, 24);
            g2.setColor(t.textoSecundario());
            g2.setFont(Ui.fuente(Font.PLAIN, 12));
            g2.drawString("Cambiar nombre", 52, 41);
            g2.dispose();
        }
    }

    private final class BloqueContinuar extends JComponent {

        private final Modos.Modo modo;
        private boolean hover;

        BloqueContinuar() {
            Modos.Modo m = null;
            try {
                m = Modos.porId(Integer.parseInt(Configuracion.obtener("ultimo_modo", "")));
            } catch (NumberFormatException e) {
                m = null;
            }
            this.modo = m;
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(400, 150));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            if (modo != null) {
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
                        if (contains(e.getPoint())) {
                            abrir(modo);
                        }
                    }
                });
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(t.superficie());
            g2.fillRoundRect(0, 0, w - 1, h - 1, 22, 22);
            g2.setColor(hover ? t.acento() : t.borde());
            g2.setStroke(new BasicStroke(hover ? 2f : 1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 22, 22);
            if (modo == null) {
                g2.setColor(t.textoSecundario());
                g2.setFont(Ui.fuente(Font.PLAIN, 15));
                g2.drawString("Elige un modo en la barra lateral para empezar.", 28, h / 2 + 5);
                g2.dispose();
                return;
            }
            BufferedImage img = iconos.get(modo.icono());
            if (img != null) {
                int alto = h - 24;
                int ancho = (int) (alto * (double) img.getWidth() / img.getHeight());
                g2.drawImage(img, 18, 12, ancho, alto, null);
            }
            int x = 18 + (h - 24) + 28;
            g2.setColor(t.textoSecundario());
            g2.setFont(Ui.fuente(Font.PLAIN, 13));
            g2.drawString("Último modo", x, 44);
            g2.setColor(t.texto());
            g2.setFont(Ui.fuente(Font.BOLD, 26));
            g2.drawString(modo.nombre(), x, 78);
            if (modo.detalle() != null) {
                g2.setColor(t.textoSecundario());
                g2.setFont(Ui.fuente(Font.PLAIN, 14));
                g2.drawString(modo.detalle(), x, 102);
            }
            int bw = 110;
            int bh = 34;
            g2.setColor(hover ? t.acento().darker() : t.acento());
            g2.fillRoundRect(w - bw - 24, h - bh - 22, bw, bh, 18, 18);
            g2.setColor(Color.WHITE);
            g2.setFont(Ui.fuente(Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("Jugar", w - bw - 24 + (bw - fm.stringWidth("Jugar")) / 2, h - bh - 22 + 22);
            g2.dispose();
        }
    }

    private final class FilaPartida extends JComponent {

        private final Historial.Entrada entrada;
        private final String jugador;

        FilaPartida(Historial.Entrada entrada, String jugador) {
            this.entrada = entrada;
            this.jugador = jugador;
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getPreferredSize() {
            int ancho = getWidth() > 0 ? getWidth() : 800;
            int extra = lineas(getFontMetrics(Ui.fuente(Font.PLAIN, 12)), ancho).size() - 1;
            return new Dimension(400, 52 + Math.max(0, extra) * 16);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        public void setBounds(int x, int y, int ancho, int alto) {
            boolean cambia = ancho != getWidth();
            super.setBounds(x, y, ancho, alto);
            if (cambia) {
                revalidate();
            }
        }

        private List<String> lineas(FontMetrics fm, int ancho) {
            List<String> partes = new ArrayList<>(entrada.partes());
            if (!entrada.fecha().isEmpty()) {
                partes.add(" ·  " + entrada.fecha());
            }
            List<String> r = new ArrayList<>();
            String linea = "";
            for (String parte : partes) {
                String junta = linea.isEmpty() ? parte : linea + " " + parte;
                if (!linea.isEmpty() && fm.stringWidth(junta) > ancho / 2 - 18) {
                    r.add(linea);
                    linea = parte;
                } else {
                    linea = junta;
                }
            }
            r.add(linea);
            return r;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Tema t = Temas.actual();
            Graphics2D g2 = Ui.g2(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(t.superficie());
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(t.borde());
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            g2.setColor(t.texto());
            g2.setFont(Ui.fuente(Font.BOLD, 14));
            g2.drawString(entrada.modo(), 18, 22);
            g2.setColor(t.textoSecundario());
            g2.setFont(Ui.fuente(Font.PLAIN, 12));
            int y = 40;
            for (String linea : lineas(g2.getFontMetrics(), w)) {
                g2.drawString(linea, 18, y);
                y += 16;
            }

            Object[] r = Historial.resultadoPara(entrada, jugador);
            String texto = (String) r[0];
            int tipo = (Integer) r[1];
            Color base = tipo > 0 ? new Color(46, 160, 67) : tipo < 0 ? t.captura() : t.textoSecundario();
            g2.setFont(Ui.fuente(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int pw = fm.stringWidth(texto) + 24;
            int px = w - pw - 16;
            g2.setColor(Ui.alfa(base, 40));
            g2.fillRoundRect(px, (h - 26) / 2, pw, 26, 26, 26);
            g2.setColor(tipo == 0 ? t.textoSecundario() : base);
            g2.drawString(texto, px + 12, (h - 26) / 2 + 17);
            g2.dispose();
        }
    }
}
