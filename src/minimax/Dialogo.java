package minimax;

import java.util.Random;

public class Dialogo {

    private Random r = new Random();

    // =========================
    // EMOCIONES
    // =========================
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

    // =========================
    // RESPUESTA
    // =========================
    public static class DialogoInterno {
        public Emocion emocion;
        public String frase;

        public DialogoInterno(Emocion emocion, String frase) {
            this.emocion = emocion;
            this.frase = frase;
        }
    }

    // =========================
    // CARITAS
    // =========================
    public String getCarita(Emocion e) {
        return switch (e) {
            case INICIANDO -> ":)";
            case PRESUMIDO -> ">:)";
            case EMOCIONADO -> "XD";
            case PENSATIVO -> "-_-";
            case CONFUNDIDO -> ":/";
            case FRUSTRADO, TRISTE -> "T-T";
            case ENFADADO -> ">:C";
            default -> "._.";
        };
    }

    // =========================
    // GENERADOR PRINCIPAL 🔥
    // =========================
    public DialogoInterno generarComentario(
            int evalAntes,
            int evalDespues,
            boolean esCaptura,
            boolean esJaque,
            boolean esMate,
            String fase,
            InfoMovimiento similitud
    ) {

        int cambio = evalDespues - evalAntes;

        // =========================
        // 💀 JAQUE MATE
        // =========================
        if (esMate) {
            return new DialogoInterno(
                    Emocion.PRESUMIDO,
                    pick(
                            "Se acabo.",
                            "Jaque mate.",
                            "No habia escapatoria.",
                            "Esto estaba decidido.",
                            "Fin."
                    )
            );
        }

        // =========================
        // 🔍 SIMILITUD
        // =========================
        if (similitud != null) {

            if (similitud.origen.equals("PROPIA")) {
                return new DialogoInterno(
                        Emocion.PENSATIVO,
                        "Esto... se parece a la partida... cuando jugue con " + similitud.white
                );
            } else {
                return new DialogoInterno(
                        Emocion.PENSATIVO,
                        "Esto... se parece a la partida... cuando "
                        + similitud.white + " jugo contra " + similitud.black
                );
            }
        }

        // =========================
        // ⚡ CAMBIOS BRUTALES
        // =========================
        if (cambio > 150) {
            return new DialogoInterno(
                    Emocion.EMOCIONADO,
                    pick(
                            "Eso fue fuerte...",
                            "Ahora si.",
                            "Esto cambia todo.",
                            "Ese movimiento pesa.",
                            "Aqui tomo ventaja."
                    )
            );
        }

        if (cambio < -150) {
            return new DialogoInterno(
                    Emocion.FRUSTRADO,
                    pick(
                            "Hmm... eso no fue buena idea.",
                            "Eso duele.",
                            "Se complico.",
                            "No debi permitir eso.",
                            "Esto va mal."
                    )
            );
        }

        // =========================
        // ♟️ EVENTOS
        // =========================
        if (esCaptura) {
            return new DialogoInterno(
                    Emocion.EMOCIONADO,
                    pick(
                            "Eso cambia material.",
                            "Intercambio interesante.",
                            "Eso tiene consecuencias.",
                            "Material fuera.",
                            "Se abre la posicion."
                    )
            );
        }

        if (esJaque) {
            return new DialogoInterno(
                    Emocion.PRESUMIDO,
                    pick(
                            "Jaque.",
                            "Presion directa.",
                            "Responde a esto.",
                            "Te tengo.",
                            "Veamos como sales."
                    )
            );
        }

        // =========================
        // 🧩 FASES DEL JUEGO
        // =========================
        if (fase.equals("apertura")) {
            return new DialogoInterno(
                    Emocion.INICIANDO,
                    pick(
                            "Esto empieza bien.",
                            "Entrando en juego.",
                            "Veamos la apertura.",
                            "Esto ya tiene forma.",
                            "Buen inicio."
                    )
            );
        }

        if (fase.equals("medio")) {
            return new DialogoInterno(
                    Emocion.PENSATIVO,
                    pick(
                            "Aqui es donde se define.",
                            "Todo se complica ahora.",
                            "Medio juego serio.",
                            "Cada jugada pesa.",
                            "Esto ya no es teoria."
                    )
            );
        }

        if (fase.equals("final")) {
            return new DialogoInterno(
                    Emocion.CONFUNDIDO,
                    pick(
                            "Esto es el final.",
                            "Un error y se acaba.",
                            "Todo cuenta ahora.",
                            "Precision absoluta.",
                            "No hay margen."
                    )
            );
        }

        // =========================
        // ⚖️ NEUTRO / BASE
        // =========================
        if (evalDespues > 100) {
            return new DialogoInterno(
                    Emocion.EMOCIONADO,
                    pick(
                            "Voy mejor.",
                            "Esto pinta bien.",
                            "Tengo ventaja.",
                            "Esto se inclina.",
                            "Voy firme."
                    )
            );
        }

        if (evalDespues < -100) {
            return new DialogoInterno(
                    Emocion.CONFUNDIDO,
                    pick(
                            "Esto se complica.",
                            "No me gusta.",
                            "Estoy bajo presion.",
                            "Esto va mal.",
                            "Necesito reaccionar."
                    )
            );
        }

        return new DialogoInterno(
                Emocion.PENSATIVO,
                pick(
                        "Interesante.",
                        "Veamos.",
                        "Esto sigue.",
                        "Nada claro aun.",
                        "Movimiento a movimiento."
                )
        );
    }

    private String pick(String... frases) {
        return frases[r.nextInt(frases.length)];
    }
}