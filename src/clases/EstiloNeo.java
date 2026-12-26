package clases;

import clases.Casilla;
import clases.TableroLogica;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.util.function.BiFunction;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;

public final class EstiloNeo {

    public static final Font FUENTE_MARCADOR = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font FUENTE_CARITA = new Font(Font.SANS_SERIF, Font.BOLD, 28);
    public static final Font FUENTE_FRASE = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    public static final Font FUENTE_TITULO_BLOQUE = new Font(Font.SANS_SERIF, Font.BOLD, 12);

    private EstiloNeo() {
    }

    public static Color colorPrimario() {
        return Temas.actual().colorPrimario();
    }

    public static Color colorSecundario() {
        return Temas.actual().colorSecundario();
    }

    public static Color casillaClara() {
        return colorPrimario();
    }

    public static Color casillaOscura() {
        return colorSecundario();
    }

    public static Color ultimaJugada() {
        return Temas.actual().ultimaJugada();
    }

    public static Color seleccion() {
        return Temas.actual().seleccion();
    }

    public static Color destino() {
        return Temas.actual().destino();
    }

    public static Color captura() {
        return Temas.actual().captura();
    }

    public static Color duck() {
        return Temas.actual().ultimaJugada();
    }

    public static Color colorBlancas() {
        return Temas.actual().blancas();
    }

    public static Color colorNegras() {
        return Temas.actual().negras();
    }

    public static Color colorCasilla(int fila, int col) {
        return (fila + col) % 2 == 0 ? casillaClara() : casillaOscura();
    }

    private static boolean esClara(Casilla c) {
        return ((c.fila + c.col) % 2 == 0) != c.inversa;
    }

    /**
     * Indica a la casilla qué estilo de tablero usa (ModosJuego.TABLERO_*) y
     * las dimensiones totales. Debe llamarse antes de decorar() y fondoNormal().
     */
    public static void configurarTablero(Casilla c, int tipoTablero, int filas, int columnas) {
        c.tipoTablero = tipoTablero;
        c.filasTablero = filas;
        c.columnasTablero = columnas;
    }

    /** Copia a la casilla el río y los palacios definidos en la lógica (para dibujar el tablero Xiangqi). */
    public static void configurarXiangqi(Casilla c, TableroLogica logica) {
        c.rio = logica.esRio(c.fila, c.col);
        c.rioArriba = logica.esRio(c.fila - 1, c.col);
        c.rioAbajo = logica.esRio(c.fila + 1, c.col);
        c.centrosPalacio = logica.centrosPalacio;
    }

    public static void configurarVacias(Casilla c, TableroLogica logica) {
        c.vacia = logica.esVacia(c.fila, c.col);
        c.vaciaArriba = logica.esVacia(c.fila - 1, c.col);
        c.vaciaAbajo = logica.esVacia(c.fila + 1, c.col);
        c.vaciaIzquierda = logica.esVacia(c.fila, c.col - 1);
        c.vaciaDerecha = logica.esVacia(c.fila, c.col + 1);
        c.setOpaque(!c.vacia);
    }

    public static void fondoNormal(Casilla c) {
        c.resalte = null;
        if (c.tipoTablero == ModosJuego.TABLERO_XIANGQI) {
            c.textura = null;
            c.colorLinea = casillaOscura();
            c.setBackground(casillaClara());
        } else {
            boolean clara = esClara(c);
            c.textura = Texturas.obtener(Temas.actual(), clara ? Texturas.Tipo.CLARA : Texturas.Tipo.OBSCURA);
            c.setBackground(clara ? casillaClara() : casillaOscura());
        }
        c.repaint();
    }

    public static void resaltar(Casilla c, Color color) {
        c.resalte = color;
        c.repaint();
    }

    public static void fondoDuck(Casilla c) {
        c.resalte = null;
        c.textura = Texturas.obtener(Temas.actual(), Texturas.Tipo.DUCK);
        c.setBackground(duck());
        c.repaint();
    }

    public static void decorar(Casilla c, int tamanio) {
        c.etiquetaFila = c.col == 0 ? String.valueOf(tamanio - c.fila) : null;
        c.etiquetaColumna = c.fila == tamanio - 1 ? String.valueOf((char) ('a' + c.col)) : null;
        if (c.tipoTablero == ModosJuego.TABLERO_XIANGQI) {
            c.colorLinea = casillaOscura();
            c.colorEtiqueta = casillaOscura();
            return;
        }
        boolean clara = esClara(c);
        Color fondo = clara ? casillaClara() : casillaOscura();
        Color etiqueta = clara ? casillaOscura() : casillaClara();

        c.colorEtiqueta = Math.abs(brillo(etiqueta) - brillo(fondo)) < 70 ? Temas.actual().texto() : etiqueta;
    }

    private static int brillo(Color c) {
        return (c.getRed() * 299 + c.getGreen() * 587 + c.getBlue() * 114) / 1000;
    }

    public static void marcarDestino(Casilla c, boolean captura) {
        Color texto = Temas.actual().texto();
        c.marca = captura ? Casilla.Marca.ANILLO : Casilla.Marca.PUNTO;
        c.colorMarca = captura ? captura() : new Color(texto.getRed(), texto.getGreen(), texto.getBlue(), 95);
        c.repaint();
    }

    public static void quitarMarca(Casilla c) {
        c.marca = Casilla.Marca.NINGUNA;
        c.repaint();
    }

    public static void marcarJaques(int[][] tab, TableroLogica logica, BiFunction<Integer, Integer, Casilla> casilla) {
        for (boolean blancas : new boolean[]{true, false}) {
            if (!logica.enJaque(tab, blancas)) {
                continue;
            }
            for (int[] pos : logica.realesEnJaque(tab, blancas)) {
                Casilla c = casilla.apply(pos[0], pos[1]);
                if (c != null) {
                    c.enJaque = true;
                    c.repaint();
                }
            }
        }
    }

    public static void estilizarCasilla(Casilla c) {
        c.setFocusable(false);
        c.setFocusPainted(false);
        c.setRolloverEnabled(false);
    }

    public static Border bordeBloque(String titulo, Color color) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(color, 2), titulo,
                TitledBorder.LEFT, TitledBorder.TOP,
                FUENTE_TITULO_BLOQUE, color);
    }

    public static void estilizarMarcador(JTextComponent t) {
        t.setFont(FUENTE_MARCADOR);
    }

    public static void estilizarCarita(JTextComponent t, Color color) {
        t.setFont(FUENTE_CARITA);
        if (t instanceof JComponent) {
            ((JComponent) t).setBorder(BorderFactory.createLineBorder(color, 2));
        }
    }

    public static void estilizarFrase(JTextComponent texto, JScrollPane scroll, String titulo, Color color) {
        texto.setFont(FUENTE_FRASE);
        scroll.setBorder(bordeBloque(titulo, color));
    }

    public static void estilizarPanelTablero(JPanel p) {
        p.setBorder(BorderFactory.createLineBorder(Temas.actual().borde(), 1));
    }

    public static void aplicarTema(Container raiz) {
        aplicar(raiz, Temas.actual());
    }

    private static void aplicar(Component c, Tema t) {
        if (c instanceof Casilla) {
            return;
        }
        if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            sp.setBackground(t.fondo());
            sp.getViewport().setBackground(t.superficie());
        } else if (c instanceof JTextComponent) {
            JTextComponent tc = (JTextComponent) c;
            tc.setBackground(t.superficie());
            tc.setForeground(t.texto());
            tc.setCaretColor(t.texto());
        } else if (c instanceof JLabel) {
            c.setForeground(t.texto());
        } else if (c instanceof JCheckBox) {
            c.setForeground(t.texto());
            c.setBackground(t.fondo());
        } else if (c instanceof JPanel) {
            c.setBackground(t.fondo());
        }
        if (c instanceof Container) {
            for (Component hijo : ((Container) c).getComponents()) {
                aplicar(hijo, t);
            }
        }
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static String htmlJugadas(String titulo, java.util.List<String> jugadas) {
        Tema t = Temas.actual();
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:sans-serif; background:")
                .append(hex(t.superficie())).append("; font-size:10px; color:").append(hex(t.texto())).append("; padding:6px;'>");
        html.append("<h3 style='color:").append(hex(t.texto()))
                .append("; text-align:center; margin:2px; font-size:11px;'>")
                .append(titulo).append("</h3>");
        html.append("<table style='width:100%; border-collapse:collapse;'>");
        for (int i = 0; i < jugadas.size(); i += 2) {
            String bg = (i / 2) % 2 == 0 ? hex(t.superficie()) : hex(t.superficieAlterna());
            html.append("<tr style='background:").append(bg).append(";'>");
            html.append("<td style='color:").append(hex(t.textoSecundario()))
                    .append("; padding:3px; width:36px;'>").append(i / 2 + 1).append(".</td>");
            html.append("<td style='padding:3px; font-weight:bold; color:")
                    .append(hex(t.blancas())).append(";'>").append(jugadas.get(i)).append("</td>");
            if (i + 1 < jugadas.size()) {
                html.append("<td style='padding:3px; color:").append(hex(t.negras()))
                        .append(";'>").append(jugadas.get(i + 1)).append("</td>");
            } else {
                html.append("<td></td>");
            }
            html.append("</tr>");
        }
        html.append("</table></body></html>");
        return html.toString();
    }
}
