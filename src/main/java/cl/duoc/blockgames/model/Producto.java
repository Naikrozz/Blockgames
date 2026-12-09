package cl.duoc.blockgames.model;

/**
 * Datos comunes de todos los registros de tipo máquina.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Producto {

    private int id;
    private String codigo;
    private String titulo;
    private double precioArriendo;
    private int cantidadCopias;

    protected Producto(String codigo, String titulo, double precioArriendo, int cantidadCopias) {
        setCodigo(codigo);
        setTitulo(titulo);
        setPrecioArriendo(precioArriendo);
        setCantidadCopias(cantidadCopias);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar el registro (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public double getPrecioArriendo() {
        return precioArriendo;
    }

    public void setPrecioArriendo(double precioArriendo) {
        if (precioArriendo <= 0) {
            throw new IllegalArgumentException("El precio de arriendo debe ser mayor que cero.");
        }
        this.precioArriendo = precioArriendo;
    }

    public int getCantidadCopias() {
        return cantidadCopias;
    }

    public void setCantidadCopias(int cantidadCopias) {
        if (cantidadCopias < 0) {
            throw new IllegalArgumentException("La cantidad de copias no puede ser negativa.");
        }
        this.cantidadCopias = cantidadCopias;
    }

    public abstract String getTipoProducto();
}
