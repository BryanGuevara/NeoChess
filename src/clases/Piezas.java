package clases;

import java.util.*;

public class Piezas {

    private static final Map<Integer, Pieza> DB = new LinkedHashMap<>();

    static {

        DB.put(1, new Pieza(1, "Peón", "", "Peón", "1", "peon_blanco.webp",
                "Avance y coronación",
                "Avanza una casilla hacia adelante, siempre que esté libre. En su primer movimiento puede avanzar dos casillas, si la regla de doble salto está habilitada y ambas casillas están libres.\n\n"
                + "Captura desplazándose una casilla en diagonal hacia adelante.\n\n"
                + "Al alcanzar la última fila del tablero, puede promocionar a cualquiera de las piezas permitidas en la partida.",
                true, true, true));

        DB.put(2, new Pieza(2, "Torre", "R", "Pieza Mayor", "5", "torre_blanca.webp",
                "Movimiento ortogonal",
                "Se desplaza horizontal o verticalmente cualquier cantidad de casillas, siempre que su trayectoria esté libre.\n\n"
                + "Puede capturar a la primera pieza enemiga que encuentre en cualquiera de esas direcciones. No puede atravesar otras piezas.",
                true, true, false));

        DB.put(3, new Pieza(3, "Caballo", "N", "Pieza Menor", "3", "caballo_blanco.webp",
                "Salto en L",
                "Salta dos casillas en una dirección y una casilla en dirección perpendicular, formando un movimiento en L.\n\n"
                + "Puede saltar sobre otras piezas, ya que su trayectoria no depende de las casillas intermedias. Captura al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(4, new Pieza(4, "Alfil", "B", "Pieza Menor", "3", "alfil_blanco.webp",
                "Movimiento diagonal",
                "Se desplaza diagonalmente cualquier cantidad de casillas, siempre que su trayectoria esté libre.\n\n"
                + "Puede capturar a la primera pieza enemiga que encuentre en su recorrido. No puede atravesar otras piezas.",
                true, true, false));

        DB.put(5, new Pieza(5, "Dama", "Q", "Pieza Mayor", "9", "dama_blanca.webp",
                "Movimiento omnidireccional",
                "Se desplaza horizontal, vertical o diagonalmente cualquier cantidad de casillas, siempre que su trayectoria esté libre.\n\n"
                + "Puede capturar a la primera pieza enemiga que encuentre en cualquiera de esas direcciones. No puede atravesar otras piezas.",
                true, true, false));

        DB.put(6, new Pieza(6, "Elefante", "E", "Pieza Menor", "3", "elefante_blanca.webp",
                "Saltos diagonales variables",
                "Puede saltar una o dos casillas en diagonal, en cualquiera de las cuatro direcciones diagonales.\n\n"
                + "Puede elegir entre ambas distancias y saltar sobre otras piezas, ya que no necesita que las casillas intermedias estén libres.\n\n"
                + "Captura al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(7, new Pieza(7, "Campeón", "Ch", "Pieza Menor", "3", "campeon_blanco.webp",
                "Salto omnidireccional",
                "Salta exactamente dos casillas en horizontal, vertical o diagonal, en cualquiera de las ocho direcciones.\n\n"
                + "Puede atravesar otras piezas y captura al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(8, new Pieza(8, "Centauro", "Cn", "Pieza Menor", "4", "centauro_blanca.webp",
                "Movimiento combinado",
                "Combina los movimientos de la rey y el caballo.\n\n"
                + "Puede desplazarse horizontal, vertical o diagonalmente una casilla, siempre que la trayectoria esté libre. También puede realizar saltos en L como el caballo.\n\n"
                + "Sus movimientos lineales no pueden atravesar otras piezas, mientras que sus saltos de caballo sí.",
                true, true, false));

        DB.put(9, new Pieza(9, "Cañón", "C", "Pieza Mayor", "5", "canion_blanca.webp",
                "Artillería con pantalla",
                "Se desplaza horizontal o verticalmente por casillas libres, como una torre. Durante estos desplazamientos no puede capturar piezas.\n\n"
                + "Para capturar necesita una pieza que actúe como pantalla entre él y su objetivo. Después de saltar esa pieza, captura al primer enemigo que encuentre detrás de ella.\n\n"
                + "La pantalla no es capturada y debe existir una única pieza intermedia antes del objetivo.",
                true, true, false));

        DB.put(10, new Pieza(10, "Amazona", "A", "Pieza Suprema", "12", "amazona_blanca.webp",
                "Dama y Caballo",
                "Combina los movimientos de la dama y el caballo.\n\n"
                + "Puede desplazarse horizontal, vertical o diagonalmente cualquier cantidad de casillas, siempre que la trayectoria esté libre. También puede realizar saltos en L como el caballo.\n\n"
                + "Sus movimientos lineales no pueden atravesar otras piezas, mientras que sus saltos de caballo sí.",
                true, true, false));

        DB.put(11, new Pieza(11, "Ficha", "F", "Peón", "1", "ficha_blanca.webp",
                "Avance diagonal y captura por salto",
                "Avanza una casilla en diagonal hacia adelante, siempre que la casilla de destino esté libre.\n\n"
                + "Para capturar, salta sobre una pieza enemiga situada en una casilla diagonal adyacente y aterriza en la casilla libre inmediatamente posterior, siguiendo la misma diagonal.\n\n"
                + "Al alcanzar la última fila del tablero, se transforma en Corona.",
                true, true, true));

        DB.put(12, new Pieza(12, "Corona", "Cr", "Pieza Menor", "4", "corona_blanca.webp",
                "Movimiento y captura diagonal por salto",
                "Se desplaza diagonalmente cualquier cantidad de casillas libres.\n\n"
                + "Para capturar, debe encontrar una pieza enemiga en su diagonal y saltar sobre ella. Después puede aterrizar en cualquiera de las casillas libres que se encuentren detrás de esa pieza, siguiendo la misma dirección.\n\n"
                + "No puede atravesar otras piezas ni saltar sobre más de una pieza en un mismo movimiento.",
                true, true, false));

        DB.put(13, new Pieza(13, "Duck", "θ", "Muro", "0", "duck_yellow.webp",
                "Obstáculo neutral móvil",
                "Es una pieza neutral que no pertenece a ningún jugador y no puede ser capturada.\n\n"
                + "Bloquea el paso y las trayectorias de movimiento y ataque de todas las piezas.\n\n"
                + "Después de realizar su movimiento, el jugador debe colocar el Duck en una casilla disponible del tablero.",
                true, false, false));

        DB.put(14, new Pieza(14, "Camello", "Cm", "Pieza Menor", "3", "camello_blanco.webp",
                "Salto 3x1",
                "Salta tres casillas en una dirección y una casilla en dirección perpendicular, formando un movimiento de 3x1.\n\n"
                + "Puede realizar este salto en cualquiera de las ocho orientaciones, atravesar otras piezas y capturar al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(15, new Pieza(15, "Night Rider", "Nr", "Pieza Menor", "4", "knightRider_blanco.webp",
                "Caballo en cadena",
                "Realiza una sucesión de saltos de caballo, manteniendo la misma dirección y orientación durante todo el recorrido.\n\n"
                + "Puede detenerse en cualquiera de las posiciones alcanzadas mediante esos saltos consecutivos, siempre que las casillas anteriores de la trayectoria estén libres.\n\n"
                + "Puede capturar al aterrizar sobre una pieza enemiga en cualquiera de las posiciones permitidas. No puede continuar más allá de una pieza que bloquee su recorrido.",
                true, true, false));

        DB.put(16, new Pieza(16, "Cebra", "Z", "Pieza Menor", "3", "zebra_blanca.webp",
                "Salto 3x2",
                "Salta tres casillas en una dirección y dos en dirección perpendicular, formando un movimiento de 3x2.\n\n"
                + "Puede realizar este salto en cualquiera de las ocho orientaciones, atravesar otras piezas y capturar al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(17, new Pieza(17, "Jirafa", "J", "Pieza Menor", "4", "jirafa_blanca.webp",
                "Saltos de largo alcance",
                "Realiza saltos de dos o cuatro casillas en una dirección y una casilla en dirección perpendicular, formando movimientos de 2x1 o 4x1.\n\n"
                + "Puede realizar estos saltos en cualquiera de las ocho orientaciones y atravesar otras piezas.\n\n"
                + "Captura al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(18, new Pieza(18, "Muro", "X", "Muro", "0", "muro_gris.webp",
                "Obstáculo permanente",
                "Es un obstáculo inmóvil que no pertenece a ningún jugador y no puede ser capturado.\n\n"
                + "Bloquea el paso y las trayectorias de ataque de todas las piezas. Ninguna pieza puede atravesarlo ni ocupar su casilla.",
                false, false, false));

        DB.put(19, new Pieza(19, "Resortera", "Re", "Pieza Mayor/Artilleria", "7", "resortera_blanca.webp",
                "Artillería de doble objetivo",
                "Puede desplazarse horizontal o verticalmente cualquier cantidad de casillas libres, como una torre. También puede atacar a distancia sin abandonar su posición.\n\n"
                + "Para atacar, necesita encontrar una pieza enemiga en una de sus líneas ortogonales. Si detrás de ese enemigo no hay otra pieza, puede capturarlo directamente.\n\n"
                + "Si existe otro enemigo inmediatamente detrás del primero, puede capturar a ese segundo objetivo utilizando al primero como pantalla. No puede atravesar piezas amigas ni alcanzar objetivos que no cumplan estas condiciones.",
                true, true, false));

        DB.put(20, new Pieza(20, "Rey adventicio", "Ra", "Rey", "∞", "rey_adventicio_blanca.webp",
                "Rey nacido de un peón",
                "Se desplaza exactamente una casilla en cualquier dirección: horizontal, vertical o diagonal.\n\n"
                + "No puede realizar enroque.\n\n"
                + "Su condición de rey depende de las reglas de la partida y de la cantidad de reyes que tenga su bando.",
                true, true, false));

        DB.put(21, new Pieza(21, "Visir", "W", "Pieza Menor", "2", "visir_blanco.webp",
                "Movimiento ortogonal corto",
                "Se desplaza exactamente una casilla en horizontal o vertical, en cualquiera de las cuatro direcciones ortogonales.\n\n"
                + "Puede capturar una pieza enemiga que se encuentre en una de esas casillas adyacentes.",
                true, true, false));

        DB.put(22, new Pieza(22, "General", "Fz", "Pieza Menor", "2", "general_blanco.webp",
                "Movimiento diagonal corto",
                "Se desplaza exactamente una casilla en diagonal, en cualquiera de las cuatro direcciones diagonales.\n\n"
                + "Puede capturar una pieza enemiga que se encuentre en una de esas casillas adyacentes.",
                true, true, false));

        DB.put(23, new Pieza(23, "Máquina de guerra", "Mg", "Pieza Menor", "3", "maquina_guerra_blanca.webp",
                "Salto ortogonal",
                "Salta exactamente dos casillas en horizontal o vertical, en cualquiera de las cuatro direcciones ortogonales.\n\n"
                + "Puede atravesar la casilla intermedia y capturar al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false));

        DB.put(24, new Pieza(24, "Explorador", "Ex", "Pieza menor", "3", "explorador_blanco.webp",
                "Alfil de desarrollo",
                "En su primer movimiento, necesita que la casilla diagonal inmediatamente adyacente esté libre. Desde allí puede avanzar diagonalmente hasta cualquier distancia, comenzando a partir de la segunda casilla.\n\n"
                + "Durante ese primer movimiento no puede atravesar piezas y puede capturar al primer enemigo que encuentre en su recorrido.\n\n"
                + "Después de haber realizado su primer movimiento, se desplaza como un alfil convencional, recorriendo cualquier distancia en diagonal siempre que su trayectoria esté libre.",
                true, true, false));

        DB.put(25, new Pieza(25, "Courier", "Cu", null, null, "curier_blanco.webp",
                null, null, null, null, null));

        DB.put(26, new Pieza(26, "Caballo", null, null, "2", "馬",
                "Caballo de paso",
                "Primero avanza una casilla en línea recta y después una casilla en diagonal hacia uno de los lados, formando un movimiento similar al del caballo convencional.\n\n"
                + "A diferencia del caballo convencional, no puede saltar sobre otras piezas. La casilla del primer paso debe estar libre para completar el movimiento.\n\n"
                + "Si esa primera casilla está ocupada, el movimiento queda bloqueado.",
                null, null, null, 26));

        DB.put(27, new Pieza(27, "Jirafa", null, null, null, "ز",
                "Salto diagonal y deslizamiento",
                "Primero se desplaza una casilla en diagonal. Desde esa nueva posición puede continuar horizontal o verticalmente, siguiendo la dirección del desplazamiento diagonal inicial.\n\n"
                + "El tramo recto debe medir al menos tres casillas. La casilla diagonal inicial y las casillas recorridas deben estar libres para continuar el movimiento.\n\n"
                + "Puede capturar a la primera pieza enemiga que encuentre durante el tramo recto, siempre que se encuentre a una distancia mínima de tres casillas desde el punto de giro. No puede atravesar otras piezas.",
                null, null, null, 27));

        DB.put(28, new Pieza(28, "Soldado", "S", null, null, "soldado_blanco.webp",
                "Avance frontal y lateral.",
                "Avanza una casilla hacia adelante y captura de la misma manera. No puede avanzar en diagonal para capturar.\n\n"
                + "Después de cruzar el río, también puede desplazarse una casilla horizontalmente hacia cualquiera de los lados.\n\n"
                + "No puede avanzar dos casillas en su primer movimiento ni retroceder. Nunca promociona.",
                null, null, false));

        DB.put(29, new Pieza(29, "Elefante", null, null, "2", "象",
                "Salto diagonal restringido",
                "Se desplaza exactamente dos casillas en diagonal.\n\n"
                + "No puede saltar sobre otras piezas. La casilla intermedia, conocida como el ojo del elefante, debe estar libre para completar el movimiento.\n\n"
                + "No puede cruzar el río ni desplazarse hacia el lado contrario del tablero.",
                null, null, null, 29));

        DB.put(30, new Pieza(30, "Bufon", "Bu", null, null, "bufon_blanco.webp",
                "Movimiento diagonal corto.", null, null, null, null));

        DB.put(31, new Pieza(31, "Hombre", "Mn", "Pieza Menor", "3", "hombre_blanco.webp",
                "Paso omnidireccional",
                "Se desplaza exactamente una casilla en cualquier dirección: horizontal, vertical o diagonal.\n\n"
                + "Puede capturar una pieza enemiga que se encuentre en cualquiera de las ocho casillas adyacentes.",
                true, true, false, 31));

        DB.put(32, new Pieza(32, "Arzobispo", "Ab", "Pieza Mayor", "6", "arzobispo_blanco.webp",
                "Deslizamiento diagonal o salto de caballo",
                "Se desplaza diagonalmente cualquier cantidad de casillas, siempre que su trayectoria esté libre, siguiendo las mismas reglas de movimiento del alfil.\n\n"
                + "También puede saltar dos casillas en una dirección y una casilla en dirección perpendicular, formando un movimiento en L, como el caballo. Este salto le permite ignorar las piezas intermedias.\n\n"
                + "Puede capturar a la primera pieza enemiga que encuentre en sus recorridos diagonales o al aterrizar sobre una casilla ocupada por un enemigo durante su salto.",
                true, true, false, 32));

        DB.put(33, new Pieza(33, "Canciller", "Cl", "Pieza Mayor", "8", "cansiller_blanco.webp",
                "Deslizamiento ortogonal o salto de caballo",
                "Se desplaza horizontal o verticalmente cualquier cantidad de casillas, siempre que su trayectoria esté libre, siguiendo las mismas reglas de movimiento de la torre.\n\n"
                + "También puede saltar dos casillas en una dirección y una casilla en dirección perpendicular, formando un movimiento en L, como el caballo. Este salto le permite ignorar las piezas intermedias.\n\n"
                + "Puede capturar a la primera pieza enemiga que encuentre en sus recorridos ortogonales o al aterrizar sobre una casilla ocupada por un enemigo durante su salto.",
                true, true, false, 33));

        DB.put(34, new Pieza(34, "Pastor", "Pa", "Rey/Artilleria", "∞", "pastor_blanco.webp",
                "En delicados campos me hara descanzar",
                "Se desplaza una casilla en cualquier dirección, horizontal, vertical o diagonal, siguiendo las mismas reglas de movimiento del rey.\n\n"
                + "Además, posee la capacidad de atacar sin desplazarse de su posición, alcanzando casillas situadas a una o dos casillas de distancia en cualquier dirección. Puede atacar horizontal, vertical o diagonalmente, siempre que las casillas intermedias de su trayectoria estén libres.\n\n"
                + "Este ataque le permite capturar piezas enemigas a distancia sin ocupar la casilla de la pieza capturada. Su capacidad de ataque no depende de su movimiento y puede utilizarse manteniendo su posición en el tablero.",
                true, true, false, 34));

        DB.put(35, new Pieza(35, "Oveja", "O", "Peón", "1", "oveja_blanca.webp",
                "Peón del rebaño",
                "Se desplaza una casilla hacia adelante, a la izquierda, a la derecha o en diagonal hacia adelante.\n\n"
                + "No puede entrar en una casilla atacada por una pieza enemiga mientras tenga al menos otro movimiento legal disponible. Si todos sus movimientos posibles están amenazados, puede elegir cualquiera de ellos.\n\n"
                + "Puede capturar a una pieza enemiga que ocupe cualquiera de las casillas de su movimiento. Al alcanzar la última fila, corona automáticamente en Lobo.",
                true, true, true, 35));

        DB.put(36, new Pieza(36, "Lobo", "Lo", "Pieza Mayor", "6", "lobo_blanco.webp",
                "Lobo vestido de oveja",
                "Se desplaza como una dama, en horizontal, vertical o diagonal, hasta un máximo de tres casillas. No puede atravesar otras piezas y captura a la primera pieza enemiga que encuentre en su recorrido.",
                true, true, false, 36));

        DB.put(37, new Pieza(37, "Heroé", "He", "Pieza Mayor/Artilleria", "6", "heroe_blanco.webp",
                "Se desplaza una casilla en cualquier dirección y dispara a distancia en línea recta.",
                "Puede desplazarse una casilla en horizontal, vertical o diagonal. También puede realizar disparos en línea recta horizontal o vertical, utilizando una pieza como pantalla para alcanzar a otra detrás de ella, sin abandonar su posición. No tiene límite de alcance.",
                true, true, false, 37));

        DB.put(38, new Pieza(38, "1 point Queen", null, null, "1", "1",
                null, null, null, null, null));

        DB.put(39, new Pieza(39, "Unicornio", "U", "Pieza Menor", "3", "unicornio_blanco.webp",
                "Saltos diagonales variables",
                "Puede saltar una, dos o tres casillas en diagonal, en cualquiera de las cuatro direcciones diagonales.\n\n"
                + "Puede elegir entre las tres distancias y saltar sobre otras piezas, ya que no necesita que las casillas intermedias estén libres.\n\n"
                + "Captura al aterrizar sobre una casilla ocupada por un enemigo.",
                true, true, false, 39));

        DB.put(40, new Pieza(40, "Unicornio", null, "Pieza Micro", "2", "麟",
                "Saltos diagonales",
                "Puede saltar tres casillas en diagonal, en cualquiera de las cuatro direcciones diagonales.\n\n"
                + "Puede saltar sobre otras piezas, ya que no necesita que las casillas intermedias estén libres.\n\n"
                + "Captura al aterrizar sobre una casilla ocupada por un enemigo.",
                null, null, null, 38));

        DB.put(41, new Pieza(41, "Grifo", "Gf", "Pieza Suprema", "15", "dragon_blanco.webp",
                "Creatura mitologica",
                "Combina los movimientos de la dama, Unicornio y Cebra.\n\n"
                + "Puede desplazarse horizontal, vertical o diagonalmente cualquier cantidad de casillas, siempre que la trayectoria esté libre"
                + "Tabién puede dar un salto de 1, 2 o 3 casillas en diagonal. También puede realizar saltos en L larga como cebra.\n\n"
                + "Sus movimientos lineales no pueden atravesar otras piezas, mientras que sus saltos de caballo sí.",
                true, true, false, 41));

        DB.put(93, new Pieza(93, "Cuerpo de Dragón", "", "Boss/Cuerpo", "0", "dragon_blanco.webp",
                "Parte del cuerpo de un Dragón",
                "Casilla ocupada por una parte del cuerpo de un Dragón. No se mueve por sí sola.",
                false, true, false));

        DB.put(94, new Pieza(94, "Dragón", "Dr", "Boss/Unidad de gran tamaño", "???", "dragon_blanco.webp",
                "Guardián alado de cuatro casillas",
                "Ocupa un bloque de 2×2 casillas y se desplaza como una dama: horizontal, vertical o diagonalmente, trasladando su cuerpo completo.\n\n"
                + "El cuerpo entero debe caber durante todo el recorrido. No puede atravesar piezas ni obstáculos, sean aliados o enemigos, y no captura durante el trayecto.\n\n"
                + "Al llegar a su destino captura las piezas enemigas que se encuentren en las casillas que pisa su cuerpo en ese último paso: hasta dos piezas si avanza en línea recta y solo la de la esquina si avanza en diagonal. Las casillas laterales de un avance diagonal deben estar libres.\n\n"
                + "Para dar jaque debe existir una trayectoria válida para su cuerpo completo. Si una pieza estorba el recorrido no hay jaque, aunque esté en diagonal a la trayectoria de una pieza convencional.\n\n"
                + "Salto dracónico: después de diez movimientos del Dragón puede saltar a cualquier espacio libre de 2×2 del tablero, sin recorrer las casillas intermedias. El salto no captura y puede dar jaque o librar de un jaque al caer. Si no existe ningún espacio libre de 2×2, el salto espera hasta que haya uno.\n\n"
                + "Cualquier pieza puede capturarlo atacando una sola de sus cuatro casillas, y cae el cuerpo entero.",
                false, true, false));

        DB.put(95, new Pieza(95, "Parca", "Pk", "Boss/Artilleria", "???", "parca_blanca.webp",
                "Coleccionista de almas",
                "Puede desplazarse una casilla en cualquier dirección hacia una casilla libre. También puede desplazarse exactamente dos casillas en línea recta, horizontal, vertical o diagonal, para capturar una pieza enemiga en su destino, siempre que la casilla intermedia esté libre.\n\n"
                + "También puede atacar a las piezas enemigas que se encuentren "
                + "a su alrededor utilizando su guadaña, sin abandonar su posición.\n\n"
                + "Cada vez que captura una pieza adyacente mediante la guadaña, sin desplazarse, almacena su alma y conserva el valor completo de la pieza capturada, incluidos sus movimientos y habilidades especiales. Las capturas realizadas desplazándose dos casillas no almacenan almas.\n\n"
                + "Por cada cinco movimientos de la Parca, libera una de las almas almacenadas en la casilla de origen de ese desplazamiento. Las almas se liberan en el mismo orden en que fueron capturadas.\n\n"
                + "Cada alma solamente puede utilizarse una vez. Si no quedan "
                + "almas almacenadas, la habilidad de reencarnación deja de "
                + "activarse hasta que consiga capturar otra pieza.\n\n"
                + "Las piezas reencarnadas conservan todos los movimientos y "
                + "habilidades que poseían al momento de ser capturadas.",
                false, true, false));

        DB.put(96, new Pieza(96, "Lápida", "Xl", "Muro/Boss", "???", "lapida_blanca.webp",
                "Generadora de zombis",
                "Permanece inmóvil y no puede ser capturada.\n\n"
                + "Genera zombis en casillas adyacentes que se encuentren libres. Las unidades creadas dependen del conjunto de piezas disponible para cada generación.\n\n"
                + "Durante determinados eventos puede generar unidades de una categoría más poderosa. Su capacidad de generación está sujeta a las reglas del modo Cementerio.",
                false, false, false));

        DB.put(97, new Pieza(97, "Hidra", "H", "Boss", "???", "hidra_blanca.webp",
                "Venganza de cabezas caídas",
                "Comienza la partida sin movimientos propios.\n\n"
                + "Cada vez que una pieza aliada es capturada, la Hidra adquiere sus movimientos y los incorpora permanentemente a sus habilidades.\n\n"
                + "Puede acumular movimientos de diferentes piezas y utilizarlos conjuntamente, ampliando progresivamente sus posibilidades de movimiento.\n\n"
                + "Al alcanzar diez bajas aliadas, obtiene inmunidad frente a los ataques enemigos.",
                false, true, false));

        DB.put(98, new Pieza(98, "Mimic", "M", "Peón/Boss", "???", "mimic_blanco.webp",
                "Depredador adaptable",
                "Comienza con los movimientos de un peón.\n\n"
                + "Cada vez que captura una pieza enemiga, adquiere sus movimientos y los incorpora permanentemente a sus habilidades anteriores.\n\n"
                + "Puede acumular movimientos de diferentes piezas y utilizarlos conjuntamente. También puede heredar habilidades de otras unidades especiales.\n\n"
                + "Al alcanzar la última fila, obtiene los movimientos de la dama sin perder las habilidades que haya adquirido.",
                false, true, true));

        DB.put(99, new Pieza(99, "Amazona Infectada", "I", "Boss", "???", "amazona_infected_blanca.webp",
                "Infección por captura",
                "Combina los movimientos de la dama y el caballo. Puede desplazarse horizontal, vertical o diagonalmente cualquier cantidad de casillas, además de realizar saltos en L.\n\n"
                + "Después de completar cinco movimientos, desbloquea una captura especial similar a la del cañón. Para realizarla necesita exactamente una pieza intermedia en una trayectoria horizontal o vertical.\n\n"
                + "Si la pieza intermedia pertenece al enemigo, la infecta y la convierte en un peón de su propio bando. La pieza situada detrás funciona como objetivo de la captura.\n\n"
                + "No puede infectar reyes ni a otras Hidras.",
                false, true, false));

        DB.put(100, new Pieza(100, "Rey", "K", "Rey", "∞", "rey_blanca.webp",
                "Objetivo principal",
                "Se desplaza exactamente una casilla en cualquier dirección: horizontal, vertical o diagonal.\n\n"
                + "No puede moverse a una casilla amenazada por una pieza enemiga. Puede realizar enroque si esta regla está habilitada y se cumplen todas las condiciones necesarias.\n\n"
                + "La partida termina cuando recibe jaque mate, de acuerdo con las reglas del modo de juego.",
                true, true, false));

        DB.put(200, new Pieza(200, "Príncipe", "Pr", "Rey", "∞", "principe_blanco.webp",
                "Heredero del rey",
                "Se desplaza exactamente una casilla en cualquier dirección: horizontal, vertical o diagonal.\n\n"
                + "Está sujeto a las reglas de jaque cuando su bando tiene un único rey. No puede realizar enroque ni utilizar las casillas especiales de tablas reservadas para el rey.\n\n"
                + "Cuando un bando tiene más de un rey, ninguno recibe jaque ni jaque mate y todos pueden ser capturados. Cuando solamente queda uno, vuelve a estar sujeto a las reglas de jaque y jaque mate.",
                true, true, false, 200));

        DB.put(201, new Pieza(201, "Peón de peones", "", "Peón", "1", "peon_peones_blanco.webp",
                "Peón supremo",
                "Avanza una casilla hacia adelante. En su primer movimiento puede avanzar dos casillas, siempre que ambas estén libres y la regla de doble salto esté habilitada.\n\n"
                + "Captura desplazándose una casilla en diagonal hacia adelante.\n\n"
                + "Al alcanzar la última fila del tablero, corona automáticamente en Rey adventicio.",
                true, true, true));

    }

    private static final Map<Integer, Pieza> GENERADAS = new java.util.concurrent.ConcurrentHashMap<>();

    private static final int CODIGO_REY_ZOMBI = 190;
    private static final int CODIGO_PRINCIPE_ZOMBI = 191;

    private static final String TEXTO_ZOMBI = "Cuando captura una pieza, esa pieza no desaparece, se levanta como zombi aliado "
            + "en la fila opuesta del tablero, en la casilla libre más cercana a la columna de la captura.";

    private static final String TEXTO_REY_ZOMBI = "No recibe jaque ni jaque mate, no puede enrocar y cuenta como una pieza más.";

    public static int codigoZombi(int base) {
        if (base == 100) {
            return CODIGO_REY_ZOMBI;
        }
        if (base == 200) {
            return CODIGO_PRINCIPE_ZOMBI;
        }
        return base + 100;
    }

    public static int baseDeZombi(int codigo) {
        if (codigo == CODIGO_REY_ZOMBI) {
            return 100;
        }
        if (codigo == CODIGO_PRINCIPE_ZOMBI) {
            return 200;
        }
        return codigo - 100;
    }

    public static boolean zombiGenerable(int base) {
        if (base == 93 || base == 94) {
            return false;
        }
        Pieza b = DB.get(base);
        if (b == null || b.getTipo() == null || b.getTipo().contains("Muro")) {
            return false;
        }
        return (base >= 1 && base <= 99) || base == 100 || base == 200;
    }

    public static boolean peonEspecializable(int base) {
        if (base == 93 || base == 94) {
            return false;
        }
        Pieza b = DB.get(base);
        return b != null && base >= 2 && base <= 100 && !b.getTipo().contains("Peón") && !b.getTipo().contains("Muro");
    }

    public static Pieza generarZombi(int base) {
        if (!zombiGenerable(base)) {
            return null;
        }
        return GENERADAS.computeIfAbsent(codigoZombi(base), k -> {
            Pieza b = DB.get(base);
            if (b.getTipo().contains("Rey")) {
                return new Pieza(k, b.getNombre() + " zombie", b.getNotacion(), b.getTipo() + "/Zombie", "3", b.getImagen(),
                        "Rey convertido en zombi",
                        "Se desplaza una casilla en cualquier dirección.\n\n" + TEXTO_ZOMBI + "\n\n" + TEXTO_REY_ZOMBI,
                        b.isJugable(), b.isCapturable(), b.isCoronable(), b.getVarianteMovimiento());
            }
            return new Pieza(k, b.getNombre() + " zombie", b.getNotacion(), b.getTipo() + "/Zombie", b.getValor(), b.getImagen(),
                    b.getDescripcion(), b.getMovimientos() + "\n\n" + TEXTO_ZOMBI,
                    b.isJugable(), b.isCapturable(), b.isCoronable(), b.getVarianteMovimiento());
        });
    }

    public static Pieza generarPeonEspecial(int base) {
        if (!peonEspecializable(base)) {
            return null;
        }
        return GENERADAS.computeIfAbsent(base + 200, k -> {
            Pieza b = DB.get(base);
            Pieza peon = DB.get(1);
            Pieza destino = DB.get(TableroLogica.destinoCoronacionEspecial(k));
            String nombreDestino = destino != null ? destino.getNombre() : b.getNombre();
            String notacionBase = b.getNotacion() == null || b.getNotacion().isEmpty() ? "?" : b.getNotacion();
            String movPeon = peon.getMovimientos();
            int corte = movPeon.lastIndexOf("\n\n");

            boolean jugable = true;

            if (base > 89 && base < 100) {
                jugable = false;
            }

            String sinCoronacion = corte >= 0 ? movPeon.substring(0, corte) : movPeon;
            String mov = sinCoronacion + "\n\nAl alcanzar la última fila corona automáticamente en " + nombreDestino + ".";
            return new Pieza(k, "Peón de " + b.getNombre(), "(" + notacionBase + ")", "Peón", peon.getValor(),
                    b.getImagen(), peon.getDescripcion(), mov, jugable, true, true);
        });
    }

    public static java.util.List<Pieza> generadas() {
        java.util.List<Pieza> r = new java.util.ArrayList<>();
        for (int b = 1; b <= 200; b++) {
            Pieza z = generarZombi(b);
            if (z != null) {
                r.add(z);
            }
        }
        for (int b = 2; b <= 100; b++) {
            Pieza e = generarPeonEspecial(b);
            if (e != null) {
                r.add(e);
            }
        }
        return r;
    }

    public static String notacionPromocion(int id) {
        Pieza p = DB.get(id);
        if (p == null || p.getNotacion() == null || p.getNotacion().isEmpty()) {
            return "Q";
        }
        return p.getNotacion();
    }

    public static String cabeceraPGN(java.util.Set<Integer> usadas) {
        StringBuilder sb = new StringBuilder("[Piezas: ");
        boolean primero = true;
        for (Map.Entry<Integer, Pieza> e : DB.entrySet()) {
            if (usadas != null && !usadas.contains(e.getKey())) {
                continue;
            }
            Pieza p = e.getValue();
            String n = p.getNotacion();
            if (n == null || n.isEmpty()) {
                n = "P";
            }
            if (!primero) {
                sb.append(", ");
            }
            primero = false;
            sb.append('"').append(n).append(" = ").append(p.getNombre()).append('"');
        }
        if (usadas != null) {
            for (Integer id : new java.util.TreeSet<>(usadas)) {
                if (DB.containsKey(id)) {
                    continue;
                }
                Pieza p = get(id);
                if (p == null) {
                    continue;
                }
                if (!primero) {
                    sb.append(", ");
                }
                primero = false;
                sb.append('"').append(p.getNotacion()).append(" = ").append(p.getNombre()).append('"');
            }
        }
        return sb.append("]\n").toString();
    }

    public static Pieza get(int id) {
        if (id > 100 && id < 200) {
            int base = baseDeZombi(id);
            Pieza z = generarZombi(base);
            return z != null ? z : DB.get(base);
        }
        if (id >= 202 && id <= 300) {
            Pieza e = generarPeonEspecial(id - 200);
            if (e != null) {
                return e;
            }
        }
        return DB.get(id);
    }

    private static final Map<Integer, int[]> FAMILIAS = new LinkedHashMap<>();

    static {
        int[] estandar = {1, 2, 3, 4, 5, 6, 7, 8, 9,
            10, 12, 14, 15, 16, 19, 21, 22, 23, 24,
            25, 26, 27, 28, 29, 30, 31, 32, 33};
        for (int id : estandar) {
            FAMILIAS.put(id, new int[]{id, codigoZombi(id), id + 200});
        }

        FAMILIAS.put(1, new int[]{1, 101, 201, TableroLogica.ID_SOLDADO});
        FAMILIAS.put(2, new int[]{2, 102, 202});
        FAMILIAS.put(3, new int[]{3, 26, 103, 126, 203, 226});
        FAMILIAS.put(4, new int[]{4, 25, 104, 125, 204, 225});
        FAMILIAS.put(5, new int[]{5, 38, 105, 138, 205, 238});
        FAMILIAS.put(6, new int[]{6, TableroLogica.ID_ELEFANTE_XIANGQI, 106, 129, 206, 229});
        FAMILIAS.put(7, new int[]{7, 107, 207});
        FAMILIAS.put(8, new int[]{8, 108, 208});
        FAMILIAS.put(9, new int[]{9, 109, 209});
        FAMILIAS.put(10, new int[]{10, 110, 210});
        FAMILIAS.put(11, new int[]{11, 111});
        FAMILIAS.put(12, new int[]{12, 112, 212});
        FAMILIAS.put(13, new int[]{13});
        FAMILIAS.put(14, new int[]{14, 114, 214});
        FAMILIAS.put(15, new int[]{15, 115, 215});
        FAMILIAS.put(16, new int[]{16, 116, 216});
        FAMILIAS.put(17, new int[]{17, 27, 117, 127, 217, 227});
        FAMILIAS.put(18, new int[]{18});
        FAMILIAS.put(19, new int[]{19, 119, 219});
        FAMILIAS.put(20, new int[]{20, 120, 220});
        FAMILIAS.put(21, new int[]{21, 30, 121, 130, 221, 230});
        FAMILIAS.put(22, new int[]{22, 122, 222});
        FAMILIAS.put(23, new int[]{23, 123, 223});
        FAMILIAS.put(24, new int[]{24, 124, 224});
        FAMILIAS.put(25, new int[]{31, 131, 231});
        FAMILIAS.put(26, new int[]{32, 132, 232});
        FAMILIAS.put(27, new int[]{33, 133, 233});
        FAMILIAS.put(28, new int[]{34, 134, 234});
        FAMILIAS.put(29, new int[]{35, 135});
        FAMILIAS.put(30, new int[]{36, 136, 236});
        FAMILIAS.put(31, new int[]{37, 137, 237});
        FAMILIAS.put(32, new int[]{39, 40, 139, 140, 239, 240});
        FAMILIAS.put(33, new int[]{41, 141, 241});

        FAMILIAS.put(94, new int[]{94});
        FAMILIAS.put(95, new int[]{95, 195, 295});
        FAMILIAS.put(96, new int[]{96, 196});
        FAMILIAS.put(97, new int[]{97});
        FAMILIAS.put(98, new int[]{98, 198});
        FAMILIAS.put(99, new int[]{99, 199, 299});

        FAMILIAS.put(100, new int[]{
            100, 200,
            CODIGO_REY_ZOMBI,
            CODIGO_PRINCIPE_ZOMBI,
            300
        });

        java.util.List<Integer> orden = new java.util.ArrayList<>(FAMILIAS.keySet());
        java.util.Collections.sort(orden);
        Map<Integer, int[]> ordenadas = new LinkedHashMap<>();
        for (int id : orden) {
            ordenadas.put(id, FAMILIAS.get(id));
        }
        FAMILIAS.clear();
        FAMILIAS.putAll(ordenadas);
        for (int[] codigos : FAMILIAS.values()) {
            Pieza principal = DB.get(codigos[0]);
            for (int c : codigos) {
                if ((c >= 25 && c <= 30) || (c == 38 || c == 40)) {
                    DB.get(c).setRespaldo(principal);
                }
            }
        }
    }

    public static java.util.Set<Integer> familias() {
        return FAMILIAS.keySet();
    }

    public static int totalVariantes(int familia) {
        int[] c = FAMILIAS.get(familia);
        return c == null ? 0 : c.length;
    }

    public static int codigo(int familia, int variante) {
        int[] c = FAMILIAS.get(familia);
        if (c == null || variante < 1 || variante > c.length) {
            throw new IllegalArgumentException("Variante inexistente: {" + familia + "," + variante + "}");
        }
        return c[variante - 1];
    }

    public static int[] par(int codigo) {
        for (Map.Entry<Integer, int[]> e : FAMILIAS.entrySet()) {
            int[] c = e.getValue();
            for (int i = 0; i < c.length; i++) {
                if (c[i] == codigo) {
                    return new int[]{e.getKey(), i + 1};
                }
            }
        }
        return new int[]{codigo, 1};
    }

    public static Pieza get(int familia, int variante) {
        return get(codigo(familia, variante));
    }

    public static int familiaDe(int codigo) {
        for (Map.Entry<Integer, int[]> e : FAMILIAS.entrySet()) {
            for (int c : e.getValue()) {
                if (c == codigo) {
                    return e.getKey();
                }
            }
        }
        return codigo;
    }

    public static int variantePeon(int familia) {
        int[] c = FAMILIAS.get(familia);
        if (c == null) {
            return 1;
        }
        for (int i = 0; i < c.length; i++) {
            if (c[i] >= 201 && c[i] <= 300) {
                return i + 1;
            }
        }
        return 1;
    }

    public static int[] resolver(int[][] fila) {
        if (fila == null) {
            return null;
        }
        int[] r = new int[fila.length];
        for (int i = 0; i < fila.length; i++) {
            r[i] = fila[i][0] == 0 ? 0 : codigo(fila[i][0], fila[i].length > 1 ? fila[i][1] : 1);
        }
        return r;
    }

    public static int[][] resolver(int[][][] filas) {
        if (filas == null) {
            return null;
        }
        int[][] r = new int[filas.length][];
        for (int i = 0; i < filas.length; i++) {
            r[i] = resolver(filas[i]);
        }
        return r;
    }

    public static Collection<Pieza> getAll() {
        return DB.values();
    }

    public static Set<Integer> getIds() {
        return DB.keySet();
    }
}
