package clases;

import temas.*;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

public final class Temas {

    private static final List<Tema> DISPONIBLES = new ArrayList<>(
            List.of(Claro.TEMA,
                    Obscuro.TEMA,
                    Checkers.TEMA,
                    Rosa.TEMA,
                    Cesped.TEMA,
                    Oceano.TEMA));

    private static Tema actual = buscar(Configuracion.obtener("tema", Claro.TEMA.id()));

    private Temas() {
    }

    public static List<Tema> disponibles() {
        return Collections.unmodifiableList(DISPONIBLES);
    }

    public static Tema actual() {
        return actual;
    }

    public static synchronized void registrar(Tema tema) {
        for (Tema t : DISPONIBLES) {
            if (t.id().equals(tema.id())) {
                return;
            }
        }
        DISPONIBLES.add(tema);
    }

    private static Tema buscar(String id) {
        for (Tema t : DISPONIBLES) {
            if (t.id().equals(id)) {
                return t;
            }
        }
        return Claro.TEMA;
    }

    public static void instalar() {
        Tema t = actual;
        UIManager.put("control", t.fondo());
        UIManager.put("info", t.superficie());
        UIManager.put("text", t.texto());
        UIManager.put("nimbusLightBackground", t.superficie());
        UIManager.put("nimbusBase", t.oscuro() ? t.superficieAlterna() : t.borde());
        UIManager.put("nimbusBlueGrey", t.oscuro() ? t.borde() : t.superficieAlterna());
        UIManager.put("nimbusBorder", t.borde());
        UIManager.put("nimbusFocus", t.acento());
        UIManager.put("nimbusSelectionBackground", t.acento());
        UIManager.put("nimbusSelectedText", t.oscuro() ? t.fondo() : Color.WHITE);
        UIManager.put("nimbusDisabledText", t.textoSecundario());
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }
    }

    public static void establecer(Tema tema) {
        actual = tema;
        Configuracion.establecer("tema", tema.id());
        refrescarVentanas(true);
    }

    public static void establecerEstiloPiezas(String id) {
        Estilos.establecer(id);
        refrescarVentanas(false);
    }

    private static void refrescarVentanas(boolean reinstalar) {
        Runnable aplicar = () -> {
            if (reinstalar) {
                instalar();
            }
            for (Window w : Window.getWindows()) {
                if (reinstalar) {
                    SwingUtilities.updateComponentTreeUI(w);
                }
                if (w instanceof Tematizable) {
                    ((Tematizable) w).refrescarTema();
                }
                w.repaint();
            }
        };
        if (EventQueue.isDispatchThread()) {
            aplicar.run();
        } else {
            EventQueue.invokeLater(aplicar);
        }
    }
}
