package clases;

import java.awt.Color;

public record Tema(
        String id,
        String nombre,
        String carpeta,
        boolean oscuro,
        Color fondo,
        Color superficie,
        Color superficieAlterna,
        Color borde,
        Color texto,
        Color textoSecundario,
        Color acento,
        Color colorPrimario,
        Color colorSecundario,
        Color ultimaJugada,
        Color seleccion,
        Color destino,
        Color captura,
        Color blancas,
        Color negras) {
}
