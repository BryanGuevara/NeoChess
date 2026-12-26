package ventana;

import java.util.ArrayList;
import java.util.List;

public final class Modos {

    public enum Categoria {

        CLASICOS("Clásicos", "Modos tradicionales de ajedrez y sus principales variantes."),
        HISTORICOS("Históricos", "Recreaciones de juegos de ajedrez históricos y sus reglas tradicionales."),
        ESPECIALES("Especiales", "Modos de juego con reglas, objetivos y mecánicas alternativas."),
        BOSSES("Bosses", "Desafíos especiales con jefes y mecánicas únicas."),
        HERRAMIENTAS("Herramientas", "Utilidades para explorar piezas, configurar y gestionar NeoChess.");

        public final String titulo;
        public final String descripcion;

        Categoria(String titulo, String descripcion) {
            this.titulo = titulo;
            this.descripcion = descripcion;
        }
    }

    public record Modo(int id, String nombre, String icono, Categoria categoria, String detalle) {

        public boolean esPartida() {
            return id < 100;
        }
    }

    public static final int VISUALIZADOR = 101;
    public static final int IAS = 102;
    public static final int AJUSTES = 103;
    public static final int EDITOR = 104;

    private static final List<Modo> TODOS = List.of(
            // CLÁSICOS
            new Modo(1, "Internacional", "standar_icono.webp", Categoria.CLASICOS, "Ajedrez clásico 8x8"),
            new Modo(15, "6x6", "6x6_icono.webp", Categoria.CLASICOS, "Tablero reducido de 6x6"),
            new Modo(18, "4x4", "4x4_icono.webp", Categoria.CLASICOS, "Tablero mini de 4x4"),
            new Modo(5, "Chess 960", "960_icono.webp", Categoria.CLASICOS, "Posición inicial aleatoria"),
            new Modo(7, "Duck Chess", "duck_icono.webp", Categoria.CLASICOS, "Un pato bloquea una casilla tras cada jugada"),
            new Modo(16, "Muros", "muros_icono.webp", Categoria.CLASICOS, "Restricciones de casillas"),
            new Modo(23, "4 Jugadores", "multijugador_icono.webp", Categoria.CLASICOS, "Ajedrez de 4 jugadores contra IAs"),
            new Modo(12, "Damas", "checkers_icono.webp", Categoria.CLASICOS, "Damas internacionales"),
            // HISTÓRICOS
            new Modo(2, "Xiangqi", "xiangqi_icono.webp", Categoria.HISTORICOS, "Ajedrez chino tradicional | Siglo V - VII"),
            new Modo(24, "Shatranj", "shatranj_icono.webp", Categoria.HISTORICOS, "Ajedrez persa | Siglo VII - X"),
            new Modo(22, "Ajedrez Courier", "courier_icono.webp", Categoria.HISTORICOS, "Ajedrez medieval europeo | Siglo XII - XIX"),
            new Modo(21, "Ajedrez de Tamerlán", "tamerlan_icono.webp", Categoria.HISTORICOS, "Ajedrez persa ampliado | Siglo XIV"),
            // ESPECIALES
            new Modo(4, "Fairy", "fairy_icono.webp", Categoria.ESPECIALES, "Piezas especiales"),
            new Modo(6, "Fairy Chess 960", "960_fairy_icono.webp", Categoria.ESPECIALES, "Piezas Fairy con posición 960"),
            new Modo(3, "All Pieces", "all_icono.webp", Categoria.ESPECIALES, "Todas las piezas en un solo lugar"),
            new Modo(17, "Rey de la Montaña", "rey_de_la_montana_icono.webp", Categoria.ESPECIALES, "Gana llevando tu rey al centro del tablero"),
            new Modo(19, "Carrera de reyes", "carrera_de_reyes_icono.webp", Categoria.ESPECIALES, "Gana llevando tu rey a la ultima fila del tablero"),
            new Modo(20, "Ultimate Chaos", "ultimate_chaos_icono.webp", Categoria.ESPECIALES, "Modos especiales juntos en este lugar"),
            // BOSSES
            new Modo(8, "Amazon Infección", "infected_icono.webp", Categoria.BOSSES, "La Amazona infecta cada 5 movimientos"),
            new Modo(9, "Mimic", "mimic_icono.webp", Categoria.BOSSES, "Copia habilidades al capturar"),
            new Modo(11, "Hidra", "hidra_icono.webp", Categoria.BOSSES, "Copia habilidades de compañeros caidos"),
            new Modo(10, "Doblete", "doblete_icono.webp", Categoria.BOSSES, "Amazona Infectada + Mimic"),
            new Modo(13, "Triple", "triple_icono.webp", Categoria.BOSSES, "Amazona Infectada + Mimic + Hidra"),
            new Modo(14, "Cementerio", "cementerio_icono.webp", Categoria.BOSSES, "El regreso de las piezas vivientes"),
            // HERRAMIENTAS
            new Modo(EDITOR, "Tablero personalizado", "personalizado_icono.webp", Categoria.HERRAMIENTAS, "Crea tu propio modo y juégalo"),
            new Modo(VISUALIZADOR, "Visualizador", "visualizar_icono.webp", Categoria.HERRAMIENTAS, "Mira cada pieza y cómo se mueve"),
            new Modo(IAS, "Enfrentamiento de IAs", "ias_icono.webp", Categoria.HERRAMIENTAS, "Jazmin contra MiniMax"),
            new Modo(AJUSTES, "Configuración", "ajustes_icono.webp", Categoria.HERRAMIENTAS, "Tema, piezas, nombre e IA")
    );

    private Modos() {
    }

    public static List<Modo> todos() {
        return TODOS;
    }

    public static List<Modo> de(Categoria c) {
        List<Modo> r = new ArrayList<>();
        for (Modo m : TODOS) {
            if (m.categoria() == c) {
                r.add(m);
            }
        }
        return r;
    }

    public static Modo porId(int id) {
        for (Modo m : TODOS) {
            if (m.id() == id) {
                return m;
            }
        }
        return null;
    }
}
