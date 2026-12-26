package clases;

public class Pieza {

    private final Integer id;
    private final String nombre;
    private final String notacion;
    private final String tipo;
    private final String valor;
    private final String imagen;
    private final String descripcion;
    private final String movimientos;
    private final Boolean jugable;
    private final Boolean capturable;
    private final Boolean coronable;
    private final Integer varianteMovimiento;
    private Pieza respaldo;

    public Pieza(Integer id, String nombre, String notacion, String tipo, String valor, String imagen,
                 String descripcion, String movimientos,
                 Boolean jugable, Boolean capturable, Boolean coronable, Integer varianteMovimiento) {

        this.id = id;
        this.nombre = nombre;
        this.notacion = notacion;
        this.tipo = tipo;
        this.valor = valor;
        this.imagen = imagen;
        this.descripcion = descripcion;
        this.movimientos = movimientos;
        this.jugable = jugable;
        this.capturable = capturable;
        this.coronable = coronable;
        this.varianteMovimiento = varianteMovimiento;
    }

    public Pieza(Integer id, String nombre, String notacion, String tipo, String valor, String imagen,
                 String descripcion, String movimientos,
                 Boolean jugable, Boolean capturable, Boolean coronable) {
        this(id, nombre, notacion, tipo, valor, imagen, descripcion, movimientos, jugable, capturable, coronable, null);
    }

    void setRespaldo(Pieza respaldo) {
        this.respaldo = respaldo == this ? null : respaldo;
    }

    public Pieza getRespaldo() {
        return respaldo;
    }

    private String texto(String propio, java.util.function.Function<Pieza, String> lector) {
        if (propio != null) {
            return propio;
        }
        return respaldo != null ? lector.apply(respaldo) : null;
    }

    private boolean logico(Boolean propio, java.util.function.Function<Pieza, Boolean> lector) {
        if (propio != null) {
            return propio;
        }
        return respaldo != null && lector.apply(respaldo);
    }

    public String getImagen() {
        if (imagen != null && Estilos.existePieza(imagen)) {
            return imagen;
        }
        return respaldo != null ? respaldo.getImagen() : imagen;
    }

    public String getInsignia() {
        if (imagen == null || Estilos.existePieza(imagen)) {
            return null;
        }
        String texto = imagen.trim();
        int largo = texto.codePointCount(0, texto.length());
        return largo > 0 && largo < 3 ? texto : null;
    }

    public String getImg(boolean negra) {
        String base = getImagen();
        String archivo = negra ? base.replace("blanco", "negro").replace("blanca", "negra") : base;
        return Estilos.rutaPieza(archivo);
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNotacion() { return texto(notacion, Pieza::getNotacion); }
    public String getTipo() { return texto(tipo, Pieza::getTipo); }
    public String getValor() { return texto(valor, Pieza::getValor); }
    public String getDescripcion() { return texto(descripcion, Pieza::getDescripcion); }
    public String getMovimientos() { return texto(movimientos, Pieza::getMovimientos); }
    public boolean isJugable() { return logico(jugable, Pieza::isJugable); }
    public boolean isCapturable() { return logico(capturable, Pieza::isCapturable); }
    public boolean isCoronable() { return logico(coronable, Pieza::isCoronable); }

    public Integer getVarianteMovimiento() {
        if (varianteMovimiento != null) {
            return varianteMovimiento;
        }
        return respaldo != null ? respaldo.getVarianteMovimiento() : null;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
