package temas;

import clases.Tema;
import java.awt.Color;

public final class Rosa {

    public static final Tema TEMA = new Tema(
            "rosa",                // Identificador interno del tema
            "Rosa",                // Nombre visible para el usuario
            "rosa",                // Clave secundaria
            true,                          // Tema oscuro

            new Color(32, 25, 34),         // Fondo principal
            new Color(43, 32, 46),         // Fondo de paneles y superficies
            new Color(59, 43, 62),         // Elementos elevados y hover
            new Color(91, 65, 91),         // Bordes y separadores

            new Color(239, 224, 237),      // Texto principal
            new Color(176, 151, 175),      // Texto secundario

            new Color(210, 112, 169),      // Color de acento: rosa
            new Color(190, 158, 184),      // Casilla clara del tablero
            new Color(104, 72, 105),       // Casilla oscura del tablero

            new Color(174, 104, 145),      // Último movimiento: rosa apagado
            new Color(235, 145, 190),      // Selección: rosa brillante
            new Color(125, 180, 145),      // Éxito y movimientos válidos
            new Color(218, 91, 112),       // Error, jaque o peligro
            new Color(190, 105, 155),      // Énfasis alternativo: malva
            new Color(177, 137, 199));     // Información y ayudas visuales

    private Rosa() {
    }
}