package clases;

import java.awt.Color;

/**
 * Colores disponibles para los jugadores del modo multijugador. El orden es el
 * de la lista del editor (1 = Rojo ... 10 = Morado).
 */
public enum ColorMP {

    ROJO("Rojo", "rojo", "rojo", "roja", new Color(200, 45, 45)),
    AZUL("Azul", "azul", "azul", "azul", new Color(45, 95, 205)),
    AMARILLO("Amarillo", "amarillo", "amarillo", "amarilla", new Color(235, 200, 40)),
    VERDE("Verde", "verde", "verde", "verde", new Color(45, 160, 75)),
    TURQUESA("Turquesa", "turquesa", "turquesa", "turquesa", new Color(30, 175, 170)),
    NARANJA("Naranja", "naranja", "naranja", "naranja", new Color(240, 130, 35)),
    ROSA("Rosa", "rosa", "rosa", "rosa", new Color(240, 135, 185)),
    CELESTE("Celeste", "celeste", "celeste", "celeste", new Color(120, 200, 245)),
    MARRON("Marrón", "marron", "marron", "marron", new Color(120, 78, 45)),
    MORADO("Morado", "morado", "morado", "morada", new Color(135, 65, 175));

    public final String nombre;
    public final String carpeta;
    public final String masculino;
    public final String femenino;
    public final Color color;

    ColorMP(String nombre, String carpeta, String masculino, String femenino, Color color) {
        this.nombre = nombre;
        this.carpeta = carpeta;
        this.masculino = masculino;
        this.femenino = femenino;
        this.color = color;
    }

    @Override
    public String toString() {
        return nombre;
    }

    public static ColorMP[] alfabetico() {
        ColorMP[] todos = values();
        java.util.Arrays.sort(todos, java.util.Comparator.comparing(c -> c.carpeta));
        return todos;
    }
}
