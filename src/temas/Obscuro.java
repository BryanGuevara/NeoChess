package temas;

import clases.Tema;
import java.awt.Color;


public final class Obscuro {

    public static final Tema TEMA = new Tema(
            "obscuro",                   // Identificador interno del tema
            "Obscuro",                   // Nombre visible para el usuario
            "obscuro",                  // Clave secundaria (archivo, ícono o variante)
            true,                       // Indica que es un tema oscuro
            new Color(30, 33, 40),      // Fondo principal (el más oscuro)
            new Color(39, 43, 52),      // Fondo de paneles y superficies
            new Color(50, 55, 66),      // Fondo de elementos elevados (tarjetas, hover)
            new Color(74, 81, 96),      // Bordes y separadores
            new Color(228, 231, 237),   // Texto principal
            new Color(150, 158, 172),   // Texto secundario (menos énfasis)
            new Color(96, 165, 250),    // Color de acento (azul)
            new Color(178, 187, 203),   // Casilla clara del tablero
            new Color(98, 112, 138),    // Casilla oscura del tablero
            new Color(204, 180, 76),    // Resaltado del último movimiento (amarillo apagado)
            new Color(240, 185, 60),    // Resaltado de selección (ámbar)
            new Color(110, 190, 140),   // Verde: éxito o movimientos válidos
            new Color(222, 82, 82),     // Rojo: error, jaque o peligro
            new Color(240, 106, 168),   // Rosa: color de énfasis alternativo
            new Color(108, 176, 228));  // Azul claro: información o ayudas visuales

    private Obscuro() {
    }
}