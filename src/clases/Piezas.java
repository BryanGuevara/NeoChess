package clases;

import java.util.*;

public class Piezas {

    private static final Map<Integer, Pieza> DB = new LinkedHashMap<>();

  static {

        DB.put(1, new Pieza(1, "Peón", "1", "peon_blanco.png",
                "Avanza hacia adelante", "1 o 2 pasos en primer movimiento, captura en diagonal", true, true));

        DB.put(2, new Pieza(2, "Torre", "5", "torre_blanca.png",
                "Movimiento recto", "Horizontal/Vertical sin límite", true, true));

        DB.put(3, new Pieza(3, "Caballo", "3", "caballo_blanco.png",
                "Movimiento en L", "2 y 1 en perpendicular, puede saltar piezas", true, true));

        DB.put(4, new Pieza(4, "Alfil", "3", "alfil_blanco.png",
                "Movimiento diagonal", "Diagonal sin límite, sin saltar piezas", true, true));

        DB.put(5, new Pieza(5, "Dama", "9", "dama_blanca.png",
                "Reina del tablero", "Combina torre y alfil", true, true));

        DB.put(6, new Pieza(6, "Elefante", "3", "elefante_blanca.png",
                "Salto diagonal corto", "2 casillas en diagonal, puede saltar piezas", true, true));

        DB.put(7, new Pieza(7, "Campeón", "3", "campeon_blanco.png",
                "Movimiento versátil", "2 casillas en cualquier dirección, puede saltar piezas", true, true));

        DB.put(8, new Pieza(8, "Centauro", "3", "centauro_blanca.png",
                "Híbrido Caballo/Rey", "Movimiento en L o 1 casilla en cualquier dirección", true, true));

        DB.put(9, new Pieza(9, "Cañón", "5", "canion_blanca.png",
                "Ataque por salto", "Se mueve como torre, captura saltando exactamente 1 pieza", true, true));

        DB.put(10, new Pieza(10, "Amazona", "12", "amazona_blanca.png",
                "Pieza poderosa", "Movimiento de dama + caballo", true, true));

        DB.put(11, new Pieza(11, "Ficha Dama", "1", "ficha_blanca.png",
                "Evolución de captura", "Diagonal 1 casilla, captura con salto", true, true));

        DB.put(12, new Pieza(12, "Corona", "3", "corona_blanca.png",
                "Forma evolucionada", "Diagonal libre, captura con salto", true, true));

        DB.put(13, new Pieza(13, "Duck", "0", "duck_yellow.png",
                "Bloqueador del tablero", "Después de cada jugada, debe colocarse en cualquier casilla vacía", true, false));

        DB.put(98, new Pieza(98, "Mimic", "??", "mimic_blanco.png",
                "Copia habilidades", "Empieza como Peón y copia piezas capturadas", false, true));

        DB.put(99, new Pieza(99, "Amazona Infección", "??", "amazona_infected_blanca.png",
                "Híbrida peligrosa", "Dama + Caballo + habilidad cañón cada 5 movimientos", false, true));

        DB.put(100, new Pieza(100, "Rey", "∞", "rey_blanca.png",
                "Pieza clave", "1 casilla en cualquier dirección", true, false));
    }


    public static Pieza get(int id) {
        return DB.get(id);
    }

    public static Collection<Pieza> getAll() {
        return DB.values();
    }

    public static Set<Integer> getIds() {
        return DB.keySet();
    }
}