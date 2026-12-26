package clases;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ReglasModos {

    public record GrupoPiezas(String titulo, List<Pieza> piezas) {

    }

    private static final int MODO_FAIRY_960 = 6;
    private static final int MODO_FAIRY = 4;

    private ReglasModos() {
    }

    public static List<String> reglas(int modo) {
        ModosJuego.ConfiguracionJuego c = new ModosJuego().gameMode(modo);
        List<String> r = new ArrayList<>();
        int filas = c.tablero.length;
        int cols = c.tablero[0].length;
        boolean xiangqi = c.tipoTablero == ModosJuego.TABLERO_XIANGQI;
        boolean ciudadelas = c.casillaTablas != null || c.casillaTablasBlanca != null || c.casillaTablasNegra != null;
        boolean meta = c.casillaGanadora != null || c.casillaGanadoraBlanca != null || c.casillaGanadoraNegra != null;

        if (xiangqi) {
            r.add("Tablero de " + filas + "×" + cols + ": las piezas se colocan sobre las intersecciones de las líneas, no dentro de las casillas.");
        } else if (ciudadelas && columnaVacia(c, 0) && columnaVacia(c, cols - 1)) {
            r.add("Tablero de " + filas + "×" + (cols - 2) + " casillas, más una ciudadela (una casilla extra) a cada lado.");
        } else {
            r.add("Tablero de " + filas + "×" + cols + " casillas.");
        }

        if (c.multiJugador) {
            TableroPersonalizado t = TableroPersonalizado.desdeModo(modo);
            boolean equipos = java.util.Arrays.stream(t.mp.equipos, 0, t.mp.jugadores).distinct().count() < t.mp.jugadores;
            r.add("Juegan " + t.mp.jugadores + " jugadores y cada uno avanza en su propia dirección.");
            r.add("El primero en recibir jaque mate deja sus piezas como obstáculos capturables y su rey se mueve diez turnos más. Los siguientes quedan fuera.");
            r.add(equipos ? "Gana el último equipo que quede en pie." : "Gana el último jugador que quede en pie.");
            r.add("Quien no tenga jugadas legales y no esté en jaque pierde su turno.");
        } else if (c.damas) {
            r.add("Gana quien deja al rival sin fichas o sin jugadas posibles.");
        } else if (meta) {
            objetivoConMeta(c, r, filas, cols);
        } else {
            r.add("Gana quien da jaque mate al rey rival.");
        }

        if (c.sinJaques) {
            r.add("Está prohibido dar jaque: cualquier jugada que deje al rey rival en jaque es ilegal. Tampoco puedes dejar al tuyo en jaque.");
        }
        if (c.Duck) {
            r.add("Después de cada jugada, quien acaba de mover debe colocar el pato en una casilla libre. El pato no se puede capturar y bloquea el paso y los ataques.");
        }
        if (c.damas) {
            r.add("La captura es obligatoria y debes elegir la secuencia que capture más piezas.");
            r.add("Las fichas avanzan una casilla en diagonal hacia adelante y capturan saltando en cualquier dirección diagonal.");
            r.add("Al llegar a la última fila una ficha se corona. La Corona se mueve y captura a cualquier distancia en diagonal.");
        }
        if (c.cementerio) {
            r.add("Hay una Lápida en el centro del tablero. No se mueve ni se captura, e invoca zombis en las casillas libres adyacentes.");
            r.add("Cuando un zombi captura una pieza, esa pieza se levanta como zombi aliado en la fila opuesta.");
            r.add("Un rey convertido en zombi deja de ser rey: no recibe jaque ni jaque mate y no puede enrocar.");
        }
        if (c.muros) {
            r.add("Al empezar se colocan entre 1 y 5 muros en casillas libres al azar. Los muros bloquean el paso y los ataques y no se pueden capturar.");
        }
        if (modo != MODO_FAIRY_960 && modo != MODO_FAIRY && c.casillaRio != null) {
            r.add("Un río divide el tablero en dos mitades: el Elefante no puede cruzarlo y el Soldado gana el movimiento lateral al cruzarlo.");
        }
        if (c.casillaPalacioBlanca != null || c.casillaPalacioNegra != null) {
            String quienes = c.piezasPalacio == null ? "El rey" : nombres(c.piezasPalacio);
            r.add("Cada bando tiene un palacio de 3×3. " + quienes + " no pueden salir de él.");
        }
        if (c.piezaVoladora != null && c.piezaVoladora.length > 0) {
            if (c.piezaVoladora.length == 1 && c.piezaVoladora[0] == 100) {
                r.add("Los dos reyes no pueden quedar frente a frente en la misma columna sin ninguna pieza entre ellos.");
            } else {
                r.add("Piezas voladoras (" + nombres(c.piezaVoladora) + "): dos de bandos contrarios no pueden quedar frente a frente en una columna sin nada en medio.");
            }
        }
        if (c.casillaVacia != null) {
            r.add("Las casillas vacías no forman parte del tablero: ninguna pieza puede ocuparlas ni deslizarse a través de ellas.");
        }
        if (!c.damas && !c.multiJugador && (TableroLogica.contarReales(c.tablero, 1) == 0 || TableroLogica.contarReales(c.tablero, -1) == 0)) {
            r.add("Un bando sin rey pierde si se queda sin piezas, sin jugadas legales o sin forma de dar jaque al rey rival.");
        }
        if (ciudadelas) {
            r.add("Si un rey entra en la ciudadela del rival, la partida termina en tablas.");
            if (c.puedenEntrar != null && c.puedenEntrar.length > 0) {
                r.add("Solo " + nombres(c.puedenEntrar) + " pueden pisar las ciudadelas.");
            }
        }
        if (modo == MODO_FAIRY_960) {
            r.add("La fila trasera se reparte al azar como en Chess 960: el rey queda entre las dos piezas del primer grupo y las dos piezas del tercer grupo ocupan casillas de distinto color.");
        }
        if (modo == MODO_FAIRY_960 && modo == MODO_FAIRY) {
            r.add("Si el peón elegido es el Soldado, el tablero tiene un río en el centro y el Soldado gana el movimiento lateral al cruzarlo.");
            r.add("Cada tipo de peón corona a su manera: consulta su descripción en la lista de piezas.");
        }
        bosses(c, r);
        if (c.permitirEnroque) {
            r.add("Se permite el enroque: el rey y la torre que aún no se han movido pueden cambiar de lugar si no hay piezas entre ellos ni amenazas en el camino del rey.");
        }
        if (c.dobleSalto) {
            r.add("Doble salto: los peones pueden hacer un salto de 2 casillas en su primer movimiento.");
        }
        if (c.multiJugador) {
            r.add("Un peón que llega a su zona de coronación corona, y puedes elegir entre " + nombres(c.coronaciones) + ".");
        } else if (modo != MODO_FAIRY_960 || modo != MODO_FAIRY) {
            coronacion(c, r);
        }
        if (!c.damas && !c.multiJugador) {
            if (c.ahogadoJaque) {
                r.add("Ahogar al rey rival cuenta como una victoria: si al rival no le quedan jugadas legales y su rey no está en jaque, ganas.");
            } else {
                r.add("Si al jugador que debe mover no le quedan jugadas legales y su rey no está en jaque, la partida termina en tablas por ahogado.");
            }
        }
        if (c.jaquePerpetuo) {
            r.add("Si una misma posición se repite tres veces, pierde el bando que dio jaque en todas sus jugadas del ciclo. Si ambos lo hicieron, es empate.");
        }
        if (!c.damas && !c.cementerio && !meta && !c.multiJugador) {
            if (modo == MODO_FAIRY_960 || modo == MODO_FAIRY) {
                r.add("Es empate si no queda material suficiente para dar mate.");
            } else {
                r.add(materialInsuficiente(c.tablero));
            }
        }
        return r;
    }

    public static List<GrupoPiezas> piezas(int modo) {
        List<GrupoPiezas> grupos = new ArrayList<>();
        if (modo == MODO_FAIRY_960 || modo == MODO_FAIRY) {
            grupos.add(new GrupoPiezas("Reyes (uno al azar)", lista(ModosJuego.FAIRY_GRUPO_REY)));
            grupos.add(new GrupoPiezas("Ortogonal (uno al azar)", lista(ModosJuego.FAIRY_GRUPO_1)));
            grupos.add(new GrupoPiezas("Saltadores (uno al azar)", lista(ModosJuego.FAIRY_GRUPO_2)));
            grupos.add(new GrupoPiezas("Monocromáticos (uno al azar)", lista(ModosJuego.FAIRY_GRUPO_3)));
            grupos.add(new GrupoPiezas("Omnidireccionales (uno al azar)", lista(ModosJuego.FAIRY_GRUPO_4)));
            grupos.add(new GrupoPiezas("Peones (uno al azar)", peonesFairy()));
            return grupos;
        }

        ModosJuego.ConfiguracionJuego c = new ModosJuego().gameMode(modo);
        Set<Integer> ids = new LinkedHashSet<>();
        for (int[] fila : c.tablero) {
            for (int p : fila) {
                if (p != 0) {
                    ids.add(TableroLogica.tipo(p));
                }
            }
        }
        if (c.Duck) {
            ids.add(13);
        }
        Set<Integer> destinos = new LinkedHashSet<>();
        for (int id : ids) {
            if (id >= 201 && id <= 300) {
                destinos.add(TableroLogica.destinoCoronacionEspecial(id));
            }
        }
        ids.addAll(destinos);
        List<Pieza> piezas = new ArrayList<>();
        for (int id : ids) {
            Pieza p = Piezas.get(id);
            if (p != null) {
                piezas.add(p);
            }
        }
        piezas.sort(Comparator
                .comparing((Pieza p) -> !"Rey".equals(p.getTipo()))
                .thenComparingInt(Pieza::getId));
        grupos.add(new GrupoPiezas(null, piezas));
        return grupos;
    }

    private static List<Pieza> lista(int[] ids) {
        List<Pieza> r = new ArrayList<>();
        for (int id : ids) {
            Pieza p = Piezas.get(id);
            if (p != null) {
                r.add(p);
            }
        }
        return r;
    }

    private static List<Pieza> peonesFairy() {
        List<Pieza> r = new ArrayList<>();
        for (int id : ModosJuego.FAIRY_PEON) {
            if (id != 0) {
                Pieza p = Piezas.get(id);
                if (p != null) {
                    r.add(p);
                }
            }
        }
        for (int num : ModosJuego.FAIRY_PEON_ESPECIAL) {
            Pieza p = Piezas.get(Piezas.codigo(num, Piezas.variantePeon(num)));
            if (p != null) {
                r.add(p);
            }
        }
        return r;
    }

    private static void objetivoConMeta(ModosJuego.ConfiguracionJuego c, List<String> r, int filas, int cols) {
        if (c.casillaGanadora != null) {
            String destino = describirCasillas(c.casillaGanadora, filas, cols);
            if (c.sinJaques) {
                r.add("Gana el primero que lleve su rey a " + destino + ".");
            } else {
                r.add("Gana quien da jaque mate al rey rival o lleva su propio rey a " + destino + ".");
            }
        }
        if (c.casillaGanadoraBlanca != null) {
            r.add("Las blancas ganan si su rey llega a " + describirCasillas(c.casillaGanadoraBlanca, filas, cols) + ".");
        }
        if (c.casillaGanadoraNegra != null) {
            r.add("Las negras ganan si su rey llega a " + describirCasillas(c.casillaGanadoraNegra, filas, cols) + ".");
        }
    }

    private static void bosses(ModosJuego.ConfiguracionJuego c, List<String> r) {
        String lado99 = lado(c.tablero, 99);
        if (lado99 != null) {
            r.add("La Amazona Infectada (" + lado99 + ") combina dama y caballo. Cada cinco movimientos puede hacer una captura especial parecida a la del cañón: infecta la pieza sobre la que salta y la convierte en peón suyo. Los reyes y la Hidra son inmunes.");
        }
        String lado98 = lado(c.tablero, 98);
        if (lado98 != null) {
            r.add("Los Mimics (" + lado98 + ") empiezan moviéndose como peones. Al capturar adquieren los movimientos de la pieza capturada y al llegar a la última fila obtienen los de la dama.");
        }
        String lado97 = lado(c.tablero, 97);
        if (lado97 != null) {
            r.add("La Hidra (" + lado97 + ") hereda los movimientos de cada aliado que cae. Tras diez bajas aliadas se vuelve inmune a los ataques.");
        }
        if (lado99 != null || lado98 != null || lado97 != null) {
            int blancas = contar(c.tablero, 5, true);
            int negras = contar(c.tablero, 5, false);
            if (blancas != negras) {
                if (blancas > negras && blancas > 1) {
                    r.add("Las blancas empiezan con " + blancas + " damas.");
                } else if (negras > blancas && negras > 1) {
                    r.add("Las negras empiezan con " + negras + " damas.");
                }
            }
        }
    }

    private static void coronacion(ModosJuego.ConfiguracionJuego c, List<String> r) {
        int blancas = contar(c.tablero, 1, true);
        int negras = contar(c.tablero, 1, false);
        if (blancas == 0 && negras == 0) {
            return;
        }
        String opciones = nombres(c.coronaciones);
        if (blancas > 0 && negras > 0) {
            r.add("Un peón que llega a la última fila corona, y puedes elegir entre " + opciones + ".");
        } else {
            String bando = blancas > 0 ? "blancos" : "negros";
            r.add("Los peones " + bando + " que llegan a la última fila coronan, y puedes elegir entre " + opciones + ".");
        }
    }

    private static String materialInsuficiente(int[][] tablero) {
        boolean caballo = contar(tablero, 3, true) + contar(tablero, 3, false) > 0;
        boolean alfil = contar(tablero, 4, true) + contar(tablero, 4, false) > 0;
        String menor = null;
        if (caballo && alfil) {
            menor = "un único alfil o caballo";
        } else if (caballo) {
            menor = "un único caballo";
        } else if (alfil) {
            menor = "un único alfil";
        }
        String detalle = menor == null
                ? " (solo quedan los reyes)."
                : " (por ejemplo, solo los reyes, o los reyes con " + menor + ").";
        return "Es empate si no queda material suficiente para dar mate" + detalle;
    }

    private static String lado(int[][] tablero, int tipo) {
        boolean blancas = false;
        boolean negras = false;
        for (int[] fila : tablero) {
            for (int p : fila) {
                if (p != 0 && TableroLogica.tipo(p) == tipo) {
                    if (p > 0) {
                        blancas = true;
                    } else {
                        negras = true;
                    }
                }
            }
        }
        if (blancas && negras) {
            return "ambos bandos";
        }
        if (blancas) {
            return "blancas";
        }
        return negras ? "negras" : null;
    }

    private static int contar(int[][] tablero, int tipo, boolean blancas) {
        int n = 0;
        for (int[] fila : tablero) {
            for (int p : fila) {
                if (p != 0 && TableroLogica.tipo(p) == tipo && (p > 0) == blancas) {
                    n++;
                }
            }
        }
        return n;
    }

    private static boolean columnaVacia(ModosJuego.ConfiguracionJuego c, int col) {
        if (c.casillaVacia == null) {
            return false;
        }
        for (int[] v : c.casillaVacia) {
            if (v[1] - 1 == col) {
                return true;
            }
        }
        return false;
    }

    private static String describirCasillas(int[][] cas, int filas, int cols) {
        if (cas.length == 4 && esCentro(cas, filas, cols)) {
            return "una de las cuatro casillas centrales";
        }
        int f0 = cas[0][0];
        boolean mismaFila = true;
        for (int[] c : cas) {
            if (c[0] != f0) {
                mismaFila = false;
            }
        }
        if (mismaFila && cas.length == cols) {
            int fila = filas - f0 + 1;
            if (f0 == 1) {
                return "cualquier casilla de la fila " + fila + ", el borde superior del tablero";
            }
            if (f0 == filas) {
                return "cualquier casilla de la fila " + fila + ", el borde inferior del tablero";
            }
            return "cualquier casilla de la fila " + fila;
        }
        return cas.length == 1 ? "la casilla marcada" : "una de las " + cas.length + " casillas marcadas";
    }

    private static boolean esCentro(int[][] cas, int filas, int cols) {
        int f1 = filas / 2;
        int c1 = cols / 2;
        for (int[] c : cas) {
            boolean filaOk = c[0] == f1 || c[0] == f1 + 1;
            boolean colOk = c[1] == c1 || c[1] == c1 + 1;
            if (!filaOk || !colOk) {
                return false;
            }
        }
        return true;
    }

    private static String nombres(int[] ids) {
        List<String> n = new ArrayList<>();
        for (int id : ids) {
            Pieza p = Piezas.get(id);
            String nombre = p != null ? p.getNombre() : "pieza " + id;
            if (!n.contains(nombre)) {
                n.add(nombre);
            }
        }
        return unir(n);
    }

    private static String unir(List<String> n) {
        if (n.isEmpty()) {
            return "";
        }
        if (n.size() == 1) {
            return n.get(0);
        }
        return String.join(", ", n.subList(0, n.size() - 1)) + " y " + n.get(n.size() - 1);
    }
}
