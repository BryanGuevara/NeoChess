package motor;

import java.util.Scanner;

public final class Consola {

    public static void main(String[] args) {
        double seg = args.length > 0 ? Double.parseDouble(args[0]) : 3.0;
        boolean motorBlancas = args.length > 1 && args[1].toLowerCase().startsWith("b");
        Motor m = new Motor(128);
        Scanner in = new Scanner(System.in);
        System.out.println("NeoChess Engine. Tú escribes la jugada del rival (ej. e2e4, e7e8q).");
        System.out.println("El motor juega con " + (motorBlancas ? "blancas" : "negras") + ", " + seg + " s/jugada.");
        boolean primero = motorBlancas;
        while (true) {
            if (m.pos.turno == (motorBlancas ? 0 : 1) || primero) {
                primero = false;
                int libro = Libro.elegir(m.pos);
                Motor.Resultado r = null;
                int mv = libro;
                if (mv == Mov.NINGUNO) {
                    r = m.buscar(Motor.Limites.tiempoFijo((long) (seg * 1000)));
                    mv = r.mejor;
                }
                if (mv == Mov.NINGUNO) {
                    System.out.println("Fin de la partida (mate o tablas).");
                    return;
                }
                m.pos.hacer(mv);
                System.out.println("\n>>> JUEGA: " + Mov.aUCI(mv)
                        + (r != null ? "   (eval " + r.puntos / 100.0 + ", prof " + r.prof + ")" : "   (libro)"));
                System.out.println(m.pos);
            }
            System.out.print("\nJugada del rival: ");
            if (!in.hasNextLine()) {
                return;
            }
            String s = in.nextLine().trim();
            if (s.equals("salir")) {
                return;
            }
            if (s.equals("pasa")) {
                primero = true;
                continue;
            }
            if (s.startsWith("fen ")) {
                m.pos.setFen(s.substring(4));
                continue;
            }
            int mv = UCI.parsearMovimiento(m.pos, s);
            if (mv == Mov.NINGUNO) {
                System.out.println("Jugada ilegal o mal escrita. Usa formato e2e4.");
                continue;
            }
            m.pos.hacer(mv);
        }
    }
}
