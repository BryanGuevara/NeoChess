package ventana;

import clases.Casilla;
import clases.EstiloNeo;
import clases.IconoPieza;
import clases.Imagenes;
import clases.ModosJuego;
import clases.TableroLogica;
import clases.TableroPersonalizado;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import javax.swing.JPanel;

final class MiniTablero extends JPanel {

    private static final int LADO = 220;

    MiniTablero(TableroPersonalizado t, IntFunction<BufferedImage> imagen, IntFunction<Color> tinte, Runnable alPulsar) {
        this(t, imagen, null, tinte, alPulsar);
    }

    /** imagenMP: (pieza, índice del jugador) -> imagen con el color del jugador, para tableros multijugador. */
    MiniTablero(TableroPersonalizado t, IntFunction<BufferedImage> imagen,
            java.util.function.BiFunction<Integer, Integer, BufferedImage> imagenMP,
            IntFunction<Color> tinte, Runnable alPulsar) {
        super(new CuadriculaCuadrada(t.filas, t.columnas));
        setOpaque(false);
        setPreferredSize(new Dimension(LADO, LADO));
        TableroLogica logica;
        try {
            logica = t.crearLogica();
        } catch (RuntimeException e) {
            logica = new TableroLogica();
        }
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                alPulsar.run();
            }
        };
        Cursor mano = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        Map<Integer, IconoPieza> iconos = new HashMap<>();
        int[][] vista = new int[t.filas][];
        for (int i = 0; i < t.filas; i++) {
            vista[i] = t.piezas[i].clone();
        }
        try {
            TableroLogica.expandirDragones(vista);
        } catch (IllegalArgumentException e) {
            for (int i = 0; i < t.filas; i++) {
                vista[i] = t.piezas[i].clone();
            }
        }
        for (int i = 0; i < t.filas; i++) {
            for (int j = 0; j < t.columnas; j++) {
                Casilla c = new Casilla(i, j);
                EstiloNeo.configurarTablero(c, t.tipo, t.filas, t.columnas);
                c.inversa = t.inverso;
                EstiloNeo.estilizarCasilla(c);
                EstiloNeo.fondoNormal(c);
                if (t.tipo == ModosJuego.TABLERO_XIANGQI) {
                    EstiloNeo.configurarXiangqi(c, logica);
                    c.resalte = tinte.apply(t.zonas[i][j]);
                }
                c.marco = logica.marcoMeta(i, j);
                EstiloNeo.configurarVacias(c, logica);
                int p = vista[i][j];
                if (p != 0) {
                    int dueno = t.multijugador && imagenMP != null ? t.duenos[i][j] : 0;
                    int cuadrante = TableroLogica.cuadranteDragon(p);
                    int base = cuadrante >= 0 ? (p > 0 ? TableroLogica.ID_DRAGON : -TableroLogica.ID_DRAGON) : p;
                    if (cuadrante >= 0 && t.multijugador && imagenMP != null) {
                        int[] ancla = TableroLogica.anclaDragon(vista, i, j);
                        if (ancla != null) {
                            dueno = t.duenos[ancla[0]][ancla[1]];
                        }
                    }
                    BufferedImage crudo = dueno > 0 && dueno <= t.mp.jugadores
                            ? imagenMP.apply(base, dueno - 1) : imagen.apply(base);
                    BufferedImage img = Imagenes.cuadranteDragon(crudo, cuadrante);
                    if (img != null) {
                        int clave = dueno > 0 ? p * 31 + dueno : p;
                        c.setIcon(iconos.computeIfAbsent(clave, k -> new IconoPieza(img)));
                    }
                    c.insignias = TableroLogica.insignias(p);
                    c.insigniaNegra = p < 0;
                }
                c.setCursor(mano);
                c.addMouseListener(raton);
                add(c);
            }
        }
    }
}
