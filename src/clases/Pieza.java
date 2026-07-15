package clases;

public class Pieza {

    private static String baseRuta = "/img/piezas/bits/";

    private int id;
    private String nombre;
    private String valor;
    private String imagen;
    private String descripcion;
    private String movimientos;
    private boolean jugable;
    private boolean capturable;

    public Pieza(int id, String nombre, String valor, String imagen,
                 String descripcion, String movimientos,
                 boolean jugable, boolean capturable) {

        this.id = id;
        this.nombre = nombre;
        this.valor = valor;
        this.imagen = imagen;
        this.descripcion = descripcion;
        this.movimientos = movimientos;
        this.jugable = jugable;
        this.capturable = capturable;
    }

    public String getImg() {
        return baseRuta + imagen;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getValor() { return valor; }
    public String getDescripcion() { return descripcion; }
    public String getMovimientos() { return movimientos; }
    public boolean isJugable() { return jugable; }
    public boolean isCapturable() { return capturable; }

  @Override
public String toString() {
    return nombre;
}
}