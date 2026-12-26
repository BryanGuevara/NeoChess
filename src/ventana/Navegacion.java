package ventana;

import java.awt.Window;

/** Navegación entre pantallas: ahora todo ocurre dentro de la ventana única. */
public final class Navegacion {

    private Navegacion() {
    }

    public static void volver(Window actual) {
        Ventana.instancia().volverAlLobby();
    }
}
