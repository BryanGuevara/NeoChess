package minimax;

public class InfoMovimiento {

    public int valor;
    public String white;
    public String black;
    public String origen; // PROPIA o EXTRA

    public InfoMovimiento(int valor, String white, String black, String origen) {
        this.valor = valor;
        this.white = white;
        this.black = black;
        this.origen = origen;
    }
}