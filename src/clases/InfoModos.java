package clases;

public final class InfoModos {

    private InfoModos() {
    }

    public static String descripcionLarga(int id) {
        switch (id) {
            case 1:
                return "El ajedrez de siempre sobre un tablero de 8×8. Cada bando empieza con dieciséis piezas: rey, dama, "
                        + "dos torres, dos alfiles, dos caballos y ocho peones. Se gana dando jaque mate al rey rival.\n\n"
                        + "Es la base de todos los demás modos y el mejor punto de partida para practicar aperturas, tácticas y finales contra MiniMax.";
            case 3:
                return "Todas las piezas del juego reunidas en un solo tablero grande de 16 columnas. Cada bando se alinea con casi todo el catálogo "
                        + "de piezas especiales, una fila entera de fichas de damas y una fila de peones.\n\n"
                        + "Es un modo de caos controlado: conviene revisar la lista de piezas antes de jugar para saber cómo se mueve cada una.";
            case 4:
                return "Una variante de ajedrez que incorpora piezas especiales y reglas diferentes a las del juego tradicional.\n\n"
                        + "Se conservan los principios fundamentales del ajedrez, como el jaque, el mate y la coronación, "
                        + "pero las nuevas posibilidades de movimiento ofrecen una experiencia de juego diferente.";
            case 5:
                return "Ajedrez de posición inicial aleatoria, también llamado Fischer Random. Las piezas de la primera fila se reparten al azar "
                        + "con dos condiciones: los alfiles quedan en casillas de distinto color y el rey queda entre las dos torres. "
                        + "Ambos bandos reciben la misma disposición.\n\n"
                        + "Como cada partida arranca distinta, memorizar aperturas no sirve: toca entender la posición desde la primera jugada.";
            case 6:
                return "La mezcla de Chess 960 con piezas de fantasía. La fila trasera se reparte al azar siguiendo la regla de Chess 960, "
                        + "pero en cada lugar (torre, caballo, alfil y dama) puede aparecer la pieza clásica o una pieza de fantasía elegida al azar.\n\n"
                        + "Además, los peones de ambos bandos pueden ser de un tipo distinto en cada partida. No hay dos partidas iguales.";
            case 7:
                return "Una variante con un pato neutral sobre el tablero. Después de cada jugada, quien acaba de mover debe colocar el pato "
                        + "en cualquier casilla libre. El pato no pertenece a nadie, no se puede capturar y bloquea el paso y las trayectorias "
                        + "de ataque de todas las piezas.\n\n"
                        + "Hay que pensar en dos cosas a la vez: tu jugada y dónde estorbar con el pato.";
            case 8:
                return "Un jefe con ventaja ofensiva. Las negras cambian su dama por la Amazona Infectada, una pieza que combina dama y caballo "
                        + "y que, cada cinco movimientos, desbloquea una captura especial parecida a la del cañón: infecta la pieza sobre la que salta y la convierte en peón suyo.\n\n"
                        + "Las blancas juegan con el ejército normal: la clave es no dejar piezas al alcance de la Amazona.";
            case 9:
                return "Los peones negros son Mimics. Un Mimic empieza moviéndose como un peón, pero cada vez que captura una pieza adquiere "
                        + "sus movimientos y los acumula; al llegar a la última fila obtiene además los de la dama.\n\n"
                        + "Las blancas juegan con peones normales. Cada captura que hagan las negras con un Mimic las hace más peligrosas.";
            case 10:
                return "Dos jefes en uno. Las negras juegan con la Amazona Infectada en lugar de la dama y con peones Mimic, "
                        + "mientras las blancas mantienen el ejército clásico.\n\n"
                        + "Es el doble de presión: una pieza que infecta a distancia y peones que aprenden de lo que capturan.";
            case 11:
                return "Las negras cambian su dama por la Hidra, una pieza que empieza sin movimientos propios. Cada vez que cae una pieza aliada, "
                        + "la Hidra hereda sus movimientos y los conserva para siempre; tras diez bajas aliadas se vuelve inmune.\n\n"
                        + "Cuantas más piezas negras captures, más peligrosa se vuelve: a veces conviene no tomar.";
            case 12:
                return "Damas sobre un tablero de 8×8 con doce fichas por bando, colocadas en las casillas de un mismo color. "
                        + "Las fichas avanzan en diagonal y capturan saltando sobre una pieza rival.\n\n"
                        + "La captura es obligatoria y debes elegir la secuencia que capture más piezas. Al llegar a la última fila la ficha se corona "
                        + "y se convierte en Corona, que se mueve y captura a cualquier distancia en diagonal.";
            case 13:
                return "El desafío máximo entre los jefes. Las negras juegan en un tablero de 9×9 con la Amazona Infectada, la Hidra y un ejército "
                        + "de Mimics, mientras que las blancas comienzan con dos damas.\n\n"
                        + "Combina las mecánicas de la Amazona Infectada, el Mimic y la Hidra en una sola partida.";
            case 14:
                return "Una lápida en el centro del tablero invoca zombis que se unen a la partida. Cuando un zombi captura una pieza, "
                        + "esa pieza se levanta como zombi aliado y reaparece en la fila opuesta.\n\n"
                        + "Aquí el material nunca está del todo perdido: hay que pensar tanto en el ajedrez como en no alimentar al ejército de muertos.";
            case 15:
                return "Una versión reducida del ajedrez sobre un tablero de 6×6. Cada bando tiene dos torres, dos caballos, la dama, el rey y seis peones; "
                        + "no hay alfiles.\n\n"
                        + "Con menos espacio las piezas entran en contacto desde las primeras jugadas, así que las partidas son más rápidas y tácticas.";
            case 16:
                return "Ajedrez clásico con obstáculos. Al empezar la partida aparecen entre uno y cinco muros en casillas vacías al azar. "
                        + "Los muros bloquean el paso y las trayectorias de ataque y no se pueden capturar.\n\n"
                        + "La posición cambia en cada partida y obliga a repensar las aperturas y las líneas abiertas.";
            case 17:
                return "Ajedrez clásico con un objetivo extra: además del jaque mate, gana quien consiga llevar su rey a una de las cuatro casillas centrales.\n\n"
                        + "El rey deja de ser una pieza que se esconde y pasa a ser una pieza de ataque: hay que vigilar el centro en todo momento.";
            case 18:
                return "Un mini-ajedrez sobre un tablero de 4×4. Cada bando tiene dos torres, la dama, el rey y cuatro peones.\n\n"
                        + "El espacio es tan pequeño que las partidas se deciden en pocas jugadas: ideal para entrenar mates rápidos y cálculo concreto.";
            case 19:
                return "Una carrera entre los dos reyes hacia la última fila del tablero. No hay peones, y dar jaque está prohibido, "
                        + "así que no se puede frenar al rival amenazando a su rey: solo bloqueándole el camino con las piezas.\n\n"
                        + "Los bandos empiezan en las dos filas inferiores, uno en cada mitad del tablero. Gana quien llega primero.";
            case 20:
                return "Todo a la vez. Parte del tablero de All Pieces (16 columnas con casi todo el catálogo de piezas), le suma el pato neutral de Duck Chess "
                        + "y coloca muros al azar sobre las casillas libres.\n\n"
                        + "No hay dos partidas iguales y casi ninguna regla de ajedrez se aplica sin matices.";
            case 23:
                return "Ajedrez para cuatro jugadores en un tablero en forma de cruz. Juegas con las piezas rojas contra tres rivales, "
                        + "y cada uno entra desde un lado distinto.";
            case ID_IAS:
                return "Mira a Jazmín y a MiniMax jugar entre sí. Eliges los modos que quieres ver y cada uno se juega dos veces, cambiando los colores.\n\n"
                        + "Hay marcador, control de nivel, tiempo por jugada, pausa y un análisis de cada partida al terminar.";
            case ID_VISUALIZADOR:
                return "Un tablero libre para explorar las piezas. Elige una pieza, mira sus datos y sus variantes, y observa cómo se mueve y captura "
                        + "desde cualquier casilla.\n\n"
                        + "Sirve para aprender el movimiento de piezas poco conocidas antes de jugar los modos con piezas especiales.";
            case ID_AJUSTES:
                return "Aquí cambias el nombre de jugador, la IA rival que enfrentarás en las partidas, el tema de las ventanas y el estilo de las piezas.\n\n"
                        + "Los cambios de tema y de piezas se aplican de inmediato; el cambio de IA rival se aplica en la siguiente partida.";
            case ID_PERSONALIZADO:
                return "Crea tus propias partidas diseñando tableros personalizados. Coloca las piezas que quieras, configura las casillas especiales y define las reglas de juego a tu manera.\n\n"
                        + "Puedes guardar, exportar e importar tus diseños para conservarlos, modificarlos o compartirlos con quien quieras.";

            default:
                return "";
        }
    }

    public static String historia(int id) {
        switch (id) {
            case 2:
                return "Como el ajedrez occidental, el xiangqi pertenece a la familia de juegos que descienden del chaturanga, un juego de estrategia "
                        + "de la India. Su origen exacto se discute entre los historiadores.\n\n"
                        + "Las primeras descripciones escritas fiables aparecen en la China de la dinastía Tang, hacia el siglo IX, y se considera que "
                        + "su forma moderna, con el río central, los palacios y el cañón, se consolidó durante la dinastía Song (siglos X al XIII).\n\n"
                        + "Hoy es uno de los juegos de mesa más jugados del mundo, sobre todo en China y Vietnam.";
            case 21:
                return "La tradición lo asocia con Timur, conocido en Occidente como Tamerlán (1336–1405), conquistador de Asia Central y aficionado al shatranj, "
                        + "el ajedrez medieval. Lo que se conoce como «ajedrez perfecto» (shatranj kamil) amplía ese juego con un tablero mayor "
                        + "y muchas más piezas.\n\n"
                        + "Las descripciones del juego llegaron en manuscritos persas y árabes posteriores. Entre sus rasgos más curiosos están "
                        + "las ciudadelas, casillas extra a los lados del tablero, y los peones con identidad propia que coronan en la pieza de la que son peón.\n\n"
                        + "Su reconstrucción actual combina varias fuentes y ninguna es una versión oficial única.";
            case 22:
                return "El ajedrez Courier (Kurierspiel) fue una variante histórica practicada en Europa Central, "
                        + "especialmente en Alemania, desde el siglo XII. Se jugaba en un tablero de 12 × 8 casillas "
                        + "y conservaba características del ajedrez medieval.\n\n"
                        + "Entre sus piezas distintivas destaca el mensajero (Courier), que se mueve en diagonal "
                        + "como el alfil moderno. Su práctica se extendió durante varios siglos, con variaciones "
                        + "en sus reglas según la época y la región.";
            case 24:
                return "El Shatranj fue una antigua forma de ajedrez originada a partir del chaturanga indio, "
                        + "que se extendió por Persia y el mundo islámico durante los primeros siglos de nuestra era.\n\n"
                        + "Alcanzó gran popularidad durante la Edad Media y llegó a Europa a través de las rutas "
                        + "comerciales y culturales, convirtiéndose en uno de los principales antecedentes del ajedrez moderno.";
            default:
                return null;
        }
    }

    private static final int ID_IAS = 102;
    private static final int ID_VISUALIZADOR = 101;
    private static final int ID_AJUSTES = 103;
    private static final int ID_PERSONALIZADO = 104;
}
