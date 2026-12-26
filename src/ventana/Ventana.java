package ventana;

import clases.Configuracion;
import clases.IconoVentana;
import clases.ModosJuego;
import clases.TableroPersonalizado;
import clases.Temas;
import clases.Tematizable;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeListener;
import java.util.concurrent.Callable;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

/**
 * Única ventana de NeoChess. Muestra el Lobby, una pantalla de carga y la pantalla
 * de juego activa (Tablero, TableroIAs, Visualizador o Ajustes) dentro del mismo marco.
 */
public final class Ventana extends JFrame implements Tematizable, Lobby.Anfitrion {

    static final Dimension TAM_LOBBY = new Dimension(1120, 700);
    private static final Dimension MIN_LOBBY = new Dimension(920, 600);

    private static Ventana instancia;

    private final CardLayout cartas = new CardLayout();
    private final JPanel raiz = new JPanel(cartas);
    private final Lobby lobby;
    private final PantallaCarga carga = new PantallaCarga();

    // CORREGIDO: BorderLayout expande el contenido en toda la ventana.
    private final JPanel juego = new JPanel(new BorderLayout());

    private JFrame actual;
    private PropertyChangeListener oyenteTitulo;
    private boolean cargando;

    /** Si no es null, "Volver" en la partida actual ejecuta esto (por ejemplo, regresar al editor) en vez de ir al Lobby. */
    private Runnable alVolver;

    public static synchronized Ventana instancia() {
        if (instancia == null) {
            instancia = new Ventana();
        }
        return instancia;
    }

    private Ventana() {
        instancia = this;

        setTitle("Neo Chess");
        IconoVentana.aplicar(this, IconoVentana.PEON);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        lobby = new Lobby(this);

        raiz.add(lobby, "lobby");
        raiz.add(carga, "carga");
        raiz.add(juego, "juego");

        getContentPane().add(raiz);

        refrescarTema();

        setMinimumSize(MIN_LOBBY);
        setSize(TAM_LOBBY);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
    }

    // ------------------------------------------------------------------ abrir

    @Override
    public java.awt.Component padre() {
        return this;
    }

    @Override
    public void abrirModo(Modos.Modo modo) {
        if (cargando || actual != null) {
            return;
        }

        Callable<JFrame> fabrica;

        switch (modo.id()) {
            case Modos.IAS:
                fabrica = TableroIAs::new;
                break;

            case Modos.AJUSTES:
                fabrica = Ajustes::new;
                break;

            case Modos.VISUALIZADOR:
                fabrica = Visualizador::new;
                break;

            case Modos.EDITOR:
                fabrica = EditorTablero::new;
                break;

            default:
                String jugador = Configuracion.nombreJugador();
                if (ModosJuego.esMultijugador(modo.id())) {
                    fabrica = () -> new TableroMP(TableroPersonalizado.desdeModo(modo.id()), jugador);
                } else {
                    fabrica = () -> new Tablero(
                            modo.id(),
                            modo.nombre(),
                            jugador
                    );
                }
                break;
        }

        if (modo.esPartida()) {
            Configuracion.establecer(
                    "ultimo_modo",
                    String.valueOf(modo.id())
            );
        }

        cargar(modo, fabrica);
    }

    /**
     * Cierra el editor y juega el tablero que dejó en ModosJuego.personalizado.
     * Al pulsar "Volver" en esa partida se ejecuta "alVolver" (normalmente reabre el editor).
     */
    public void jugarPersonalizado(Runnable alVolver) {
        if (cargando) {
            return;
        }
        this.alVolver = alVolver;
        if (actual != null) {
            cerrarActual();
        }
        Modos.Modo modo = new Modos.Modo(ModosJuego.MODO_PERSONALIZADO, "Tablero personalizado",
                "all_icono.webp", Modos.Categoria.HERRAMIENTAS, "");
        String jugador = Configuracion.nombreJugador();
        TableroPersonalizado personalizado = ModosJuego.personalizado;
        if (personalizado != null && personalizado.multijugador && !personalizado.esDamas()) {
            TableroPersonalizado copia = personalizado.copiar();
            cargar(modo, () -> new TableroMP(copia, jugador));
            return;
        }
        cargar(modo, () -> new Tablero(modo.id(), modo.nombre(), jugador));
    }

    /** Abre el editor con un tablero concreto (por ejemplo al volver de probarlo). */
    public void abrirEditor(TableroPersonalizado tablero) {
        if (cargando) {
            return;
        }
        if (actual != null) {
            cerrarActual();
        }
        Modos.Modo modo = Modos.porId(Modos.EDITOR);
        cargar(modo, () -> new EditorTablero(tablero));
    }

    private void cargar(Modos.Modo modo, Callable<JFrame> fabrica) {
        cargando = true;

        carga.iniciar("Cargando " + modo.nombre());
        cartas.show(raiz, "carga");

        new SwingWorker<JFrame, Void>() {

            @Override
            protected JFrame doInBackground() throws Exception {
                return fabrica.call();
            }

            @Override
            protected void done() {
                try {
                    JFrame f = get();
                    carga.completar(() -> adoptar(f));

                } catch (Exception ex) {
                    ex.printStackTrace();

                    carga.completar(() -> {
                        cargando = false;
                        volverAlLobby();

                        JOptionPane.showMessageDialog(
                                Ventana.this,
                                "No se pudo abrir " + modo.nombre() + "."
                        );
                    });
                }
            }

        }.execute();
    }

    /**
     * Integra el contenido de otra pantalla dentro de esta única ventana.
     */
    private void adoptar(JFrame f) {
        cargando = false;
        actual = f;

        // Limpiar el contenido anterior.
        juego.removeAll();

        // CORREGIDO: ocupar todo el espacio disponible.
        juego.add(f.getContentPane(), BorderLayout.CENTER);

        // Actualizar título.
        setTitle(f.getTitle());

        if (f.getIconImages() != null && !f.getIconImages().isEmpty()) {
            setIconImages(f.getIconImages());
        }

        oyenteTitulo = ev -> SwingUtilities.invokeLater(
                () -> setTitle(String.valueOf(ev.getNewValue()))
        );

        f.addPropertyChangeListener("title", oyenteTitulo);

        setMinimumSize(MIN_LOBBY);
        setResizable(true);

        cartas.show(raiz, "juego");

        maximizar();

        juego.revalidate();
        juego.repaint();

        // Notificar que la pantalla ya está abierta.
        f.dispatchEvent(
                new WindowEvent(f, WindowEvent.WINDOW_OPENED)
        );

        juego.revalidate();
        juego.repaint();
    }

    // ------------------------------------------------------------------ volver

    /**
     * Cierra la pantalla activa y muestra nuevamente el Lobby.
     */
    public void volverAlLobby() {

        if (actual != null) {
            cerrarActual();
        }

        if (alVolver != null) {
            Runnable destino = alVolver;
            alVolver = null;
            destino.run();
            return;
        }

        setResizable(true);
        setTitle("Neo Chess");

        IconoVentana.aplicar(this, IconoVentana.PEON);

        lobby.mostrar();

        cartas.show(raiz, "lobby");

        setMinimumSize(MIN_LOBBY);
        maximizar();

        juego.revalidate();
        juego.repaint();
    }

    private void maximizar() {
        int estado = getExtendedState();
        if ((estado & JFrame.MAXIMIZED_BOTH) != JFrame.MAXIMIZED_BOTH) {
            setExtendedState(estado | JFrame.MAXIMIZED_BOTH);
        }
    }

    private void cerrarActual() {
        JFrame f = actual;
        actual = null;

        if (f == null) {
            return;
        }

        if (oyenteTitulo != null) {
            f.removePropertyChangeListener("title", oyenteTitulo);
            oyenteTitulo = null;
        }

        juego.removeAll();

        f.dispatchEvent(
                new WindowEvent(f, WindowEvent.WINDOW_CLOSING)
        );

        f.dispatchEvent(
                new WindowEvent(f, WindowEvent.WINDOW_CLOSED)
        );

        f.dispose();
    }

    private void salir() {
        if (actual != null) {
            cerrarActual();
        }

        dispose();
        System.exit(0);
    }

    // ------------------------------------------------------------------ tema

    @Override
    public void refrescarTema() {

        if (lobby != null) {
            lobby.refrescarTema();
        }

        juego.setBackground(Temas.actual().fondo());
        raiz.setBackground(Temas.actual().fondo());

        repaint();
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) {

        Temas.instalar();

        EventQueue.invokeLater(() ->
                instancia().setVisible(true)
        );
    }
}
