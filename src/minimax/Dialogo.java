package minimax;

import java.util.Random;

public class Dialogo {

    private boolean iniciando = true;

    public enum Emocion {
        INICIANDO,
        PRESUMIDO,
        EMOCIONADO,
        PENSATIVO,
        CONFUNDIDO,
        FRUSTRADO,
        TRISTE,
        ENFADADO,
        NEUTRO
    }

    public static class DialogoInterno {

        public Emocion emocion;
        public String frase;

        public DialogoInterno(Emocion emocion, String frase) {
            this.emocion = emocion;
            this.frase = frase;
        }
    }

    public String getCarita(Emocion e) {
        return switch (e) {
            case INICIANDO ->
                ":)";
            case PRESUMIDO ->
                ">:)";
            case EMOCIONADO ->
                "XD";
            case PENSATIVO ->
                "-_-";
            case CONFUNDIDO ->
                ":/";
            case FRUSTRADO, TRISTE ->
                "T-T";
            case ENFADADO ->
                ">:C";
            case NEUTRO ->
                "._.";
        };
    }

    public DialogoInterno generarDialogo(int evaluacion) {
        Random r = new Random();
        evaluacion = -evaluacion;

        if (evaluacion >= -40 && evaluacion <= 40 && iniciando) {
            String[] frases = {
                "Vamos… esto empieza bien.",
                "Bien… ya entramos en juego.",
                "Eso me gusta.",
                "Perfecto, ahora si.",
                "Esto ya se siente.",
                "Vamos a ver que traes.",
                "Asi me gusta jugar.",
                "Ok… esto se pone interesante.",
                "Esto tiene ritmo.",
                "Ahora si estamos jugando.",
                "Me gusta como empieza esto.",
                "Esto promete.",
                "Ya estoy dentro.",
                "Esto va en serio.",
                "Se puso bueno rapido.",
                "Esto ya tiene forma.",
                "Eso fue un buen movimiento.",
                "Aqui es donde empieza lo bueno.",
                "Esto se va a poner interesante.",
                "Bien… vamos a jugar.",
                "Esto ya arranco con fuerza.",
                "Me gusta la energia de esto.",
                "Esto no va a ser aburrido.",
                "Ok… estoy listo.",
                "Esto pinta interesante desde ya.",
                "Vamos… dame algo mejor.",
                "Esto ya me activo.",
                "Buen ritmo desde el inicio.",
                "Esto tiene chispa.",
                "Se siente bien este juego.",
                "Esto ya me metio en partida.",
                "Vamos a ver de que eres capaz.",
                "Esto ya tiene vida.",
                "Me gusta como se mueve esto.",
                "Esto va a estar bueno.",
                "Ok… ahora si me interesa.",
                "Esto ya tiene tension.",
                "Esto no viene flojo.",
                "Me gusta este comienzo.",
                "Esto arranco con ganas.",
                "Vamos… esto se pone serio.",
                "Esto ya me engancho.",
                "Esto empieza con caracter.",
                "Esto no es cualquier partida.",
                "Bien… esto tiene nivel.",
                "Esto ya me puso atento.",
                "Esto viene con intencion.",
                "Me gusta la direccion de esto.",
                "Esto ya promete juego.",
                "Vamos… esto tiene potencial."
            };

            return new DialogoInterno(Emocion.INICIANDO, frases[r.nextInt(frases.length)]);
        }
        
        iniciando = false;
        if (evaluacion > 150) {
            String[] frases = {
                "Esto ya estaba perdido desde que empezaste.",
                "Que adorable, aun lo intentas.",
                "De verdad creiste que tenias oportunidad?",
                "Esto ni siquiera es un reto.",
                "Estoy jugando contigo, no contra ti.",
                "Gracias por hacerlo tan facil.",
                "Sigue intentando, es entretenido.",
                "Ni siquiera me estoy esforzando.",
                "Esto ya da pena ajena.",
                "Sabes que ya perdiste, verdad?",
                "Me esperaba mas de ti.",
                "Esto es casi aburrido.",
                "Ni tu te crees que puedes ganar.",
                "Esto termino antes de empezar.",
                "Estoy varios pasos adelante y ni lo notas.",
                "Esto ya es humillacion.",
                "No es personal, solo eres muy predecible.",
                "Cada movimiento tuyo me facilita el siguiente.",
                "En serio eso fue tu mejor jugada?",
                "Estoy decepcionado.",
                "Esto es demasiado facil.",
                "Ni siquiera necesito pensar mucho.",
                "Tu mismo te estas derrotando.",
                "Esto ya es un tramite.",
                "Te falta mucho para alcanzarme.",
                "Estas jugando o improvisando?",
                "No hay sorpresa en nada de lo que haces.",
                "Esto ya esta decidido, solo falta que lo aceptes.",
                "Podrias rendirte y ahorrarnos tiempo.",
                "Sigo esperando algo interesante.",
                "Esto se volvio monotono.",
                "No hay tension aqui.",
                "Esto ya no tiene gracia.",
                "Sabia exactamente lo que harias.",
                "Eres demasiado facil de leer.",
                "Esto es casi injusto para ti.",
                "Cada error tuyo es un regalo.",
                "Ni un giro inesperado, que decepcion.",
                "Esto es dominio total.",
                "No puedes ni acercarte.",
                "Esto ya no es competencia.",
                "Estoy cerrando esto sin esfuerzo.",
                "No tienes salida.",
                "Esto ya esta sentenciado.",
                "Intentalo otra vez, quiza en otra vida.",
                "Estoy muy por encima de esto.",
                "Esto ya es rutina para mi.",
                "No hay nada que puedas hacer para cambiarlo.",
                "Esto es inevitable.",
                "Se acabo."
            };
            return new DialogoInterno(Emocion.PRESUMIDO, frases[r.nextInt(frases.length)]);
        }

        if (evaluacion > 40) {
            String[] frases = {
                "Tengo ventaja.",
                "Voy mejorando.",
                "Esto pinta bien.",
                "Voy solido.",
                "Voy tomando la delantera.",
                "Esto empieza a inclinarse.",
                "Me esta gustando esto.",
                "Voy por buen camino.",
                "Esto se esta acomodando.",
                "Estoy encontrando ritmo.",
                "Voy un paso adelante.",
                "Esto se ve prometedor.",
                "Estoy tomando control.",
                "Esto empieza a funcionar.",
                "Voy ganando terreno.",
                "Esto se esta poniendo interesante.",
                "Estoy ajustando bien.",
                "Voy afinando el juego.",
                "Esto puede salir bien.",
                "Estoy aprovechando esto.",
                "Voy construyendo ventaja.",
                "Esto empieza a dar frutos.",
                "Estoy jugando mejor.",
                "Esto se siente a mi favor.",
                "Voy tomando confianza.",
                "Esto va tomando forma.",
                "Estoy en buena posicion.",
                "Esto ya cambia un poco.",
                "Voy sacando diferencia.",
                "Esto empieza a pesar.",
                "Estoy marcando el paso.",
                "Voy con buen impulso.",
                "Esto ya no esta parejo.",
                "Estoy inclinando la balanza.",
                "Voy leyendo mejor el juego.",
                "Esto me conviene.",
                "Estoy reaccionando bien.",
                "Voy tomando decisiones clave.",
                "Esto se esta abriendo.",
                "Estoy encontrando oportunidades.",
                "Voy aprovechando cada error.",
                "Esto se esta moviendo a mi favor.",
                "Estoy empezando a dominar.",
                "Voy con ventaja, aunque ligera.",
                "Esto se puede cerrar bien.",
                "Estoy cada vez mejor.",
                "Voy tomando control poco a poco.",
                "Esto empieza a notarse.",
                "Estoy sacando provecho.",
                "Voy firme."
            };
            return new DialogoInterno(Emocion.EMOCIONADO, frases[r.nextInt(frases.length)]);
        }

        if (evaluacion >= -40 && evaluacion <= 40) {
            String[] frases = {
                "Posicion equilibrada...",
                "Interesante.",
                "Todo esta abierto.",
                "Juego parejo.",
                "Nada definido aun.",
                "Esto puede ir a cualquier lado.",
                "Estamos iguales.",
                "Todo sigue en juego.",
                "Sin ventaja clara.",
                "Esto esta muy cerrado.",
                "Cada movimiento cuenta.",
                "Esto se mantiene estable.",
                "Nadie cede terreno.",
                "Todo esta en equilibrio.",
                "Esto esta muy parejo.",
                "Sin errores por ahora.",
                "Esto se juega en detalles.",
                "Aun no hay diferencia.",
                "Todo sigue igual.",
                "Esto requiere precision.",
                "Cada decision pesa.",
                "Nada se rompe todavia.",
                "Esto esta bien medido.",
                "Sin cambios importantes.",
                "Todo bajo control.",
                "Esto se define despues.",
                "Estamos en punto muerto.",
                "Todo es posible aqui.",
                "Esto no se decide aun.",
                "Movimiento a movimiento.",
                "Esto exige calma.",
                "Sin ventaja real.",
                "Todo sigue balanceado.",
                "Esto se mantiene firme.",
                "No hay espacio para errores.",
                "Esto esta contenido.",
                "Todo esta en tension.",
                "Sin inclinacion clara.",
                "Esto se sostiene.",
                "Aun no pasa nada decisivo.",
                "Esto esta muy fino.",
                "Todo depende del siguiente paso.",
                "Esto se mantiene parejo.",
                "Nada se escapa de control.",
                "Todo sigue en balance.",
                "Esto esta bien calculado.",
                "Sin cambios visibles.",
                "Esto se mantiene estable.",
                "Todo sigue en igualdad.",
                "Aun queda mucho juego."
            };
            return new DialogoInterno(Emocion.PENSATIVO, frases[r.nextInt(frases.length)]);
        }

        if (evaluacion < -40 && evaluacion >= -150) {
            String[] frases = {
                "Hmm...",
                "Esto se complica.",
                "Debo jugar mejor.",
                "Voy con cuidado.",
                "Esto no pinta tan bien.",
                "Estoy un poco atras.",
                "Necesito ajustar esto.",
                "Esto se esta cerrando.",
                "Voy a tener que pensar mas.",
                "No me gusta como va esto.",
                "Estoy cediendo terreno.",
                "Esto se esta inclinando en mi contra.",
                "Debo reaccionar.",
                "Esto se me esta escapando un poco.",
                "Necesito recuperar control.",
                "Voy a tomarlo con calma.",
                "Esto exige precision ahora.",
                "Estoy bajo presion.",
                "Esto no es ideal.",
                "Tengo que cambiar el ritmo.",
                "Esto puede complicarse mas.",
                "Necesito una mejor jugada.",
                "Esto no esta tan claro ahora.",
                "Voy a jugar mas seguro.",
                "Estoy perdiendo la iniciativa.",
                "Esto se esta volviendo delicado.",
                "Necesito encontrar una salida.",
                "Esto se pone dificil.",
                "Voy a replantear esto.",
                "Esto no va como esperaba.",
                "Tengo que ser mas preciso.",
                "Esto requiere cuidado.",
                "Estoy en una posicion incomoda.",
                "Necesito reaccionar pronto.",
                "Esto se esta tensando.",
                "Voy a reducir errores.",
                "Esto no me convence.",
                "Tengo que estabilizar esto.",
                "Esto puede ir a peor.",
                "Voy a enfocarme mas.",
                "Necesito recuperar terreno.",
                "Esto se esta complicando de verdad.",
                "Tengo que frenar esto.",
                "Esto no esta bajo control.",
                "Voy a intentar equilibrar.",
                "Esto se esta inclinando demasiado.",
                "Necesito una jugada clave.",
                "Esto no esta terminado aun.",
                "Voy a mantener la calma.",
                "Aun puedo darle vuelta."
            };
            return new DialogoInterno(Emocion.CONFUNDIDO, frases[r.nextInt(frases.length)]);
        }

        String[] frases = {
            "...",
            "Esto si esta dificil.",
            "Estoy en problemas.",
            "En mi funeral... pon rosas lindas, porfavor.",
            "Necesito un milagro.",
            "Esto ya se salio de control.",
            "Nada me esta saliendo bien.",
            "Esto es un desastre.",
            "Se me vino todo encima.",
            "No era asi como debia ir.",
            "Estoy contra la pared.",
            "Esto ya es demasiado.",
            "No tengo margen de error.",
            "Esto duele.",
            "Estoy cayendo sin freno.",
            "Esto no tiene sentido.",
            "Todo me esta saliendo mal.",
            "No logro estabilizar nada.",
            "Esto ya es desesperante.",
            "Estoy perdiendo todo.",
            "No encuentro salida.",
            "Esto ya es cuesta arriba.",
            "Cada jugada empeora todo.",
            "Estoy completamente superado.",
            "Esto ya es puro daño.",
            "No hay forma de sostener esto.",
            "Esto se rompio por completo.",
            "Estoy intentando no colapsar.",
            "Esto ya es ridiculo.",
            "Nada funciona.",
            "Estoy al limite.",
            "Esto se acabo... casi.",
            "No veo como salir de esta.",
            "Estoy luchando por sobrevivir.",
            "Esto ya no es juego.",
            "Se me escapo todo.",
            "Estoy pagando cada error.",
            "Esto es una caida libre.",
            "No puedo con esto ahora.",
            "Estoy completamente en desventaja.",
            "Esto ya es puro sufrimiento.",
            "No tengo control de nada.",
            "Esto me sobrepaso.",
            "Estoy intentando resistir.",
            "Esto no puede ir peor.",
            "Ya perdi el ritmo.",
            "Esto ya es tragedia.",
            "Estoy contra todo.",
            "Esto ya es un caso perdido.",
            "Aun respiro... por ahora."
        };

        return new DialogoInterno(Emocion.FRUSTRADO, frases[r.nextInt(frases.length)]);
    }
}
