package cl.duoc.blockgames.model;


/**
 Representa una película disponible para arriendo en Blockgames.
 */
public class Pelicula extends Producto {


    public static final String TIPO = "Película";


    private String genero;
    private String director;
    private int duracionMinutos;
    private String clasificacionEdad;
    private String formatoFisico;


    public Pelicula(String codigo, String titulo, double precioArriendo,
                    int cantidadCopias, String genero, String director,
                    int duracionMinutos, String clasificacionEdad,
                    String formatoFisico) {


        super(codigo, titulo, precioArriendo, cantidadCopias);


        setGenero(genero);
        setDirector(director);
        setDuracionMinutos(duracionMinutos);
        setClasificacionEdad(clasificacionEdad);
        setFormatoFisico(formatoFisico);
    }


    public String getGenero() {
        return genero;
    }


    public void setGenero(String genero) {
        if (genero == null || genero.isBlank()) {
            throw new IllegalArgumentException("El género no puede estar vacío.");
        }
        this.genero = genero.trim();
    }


    public String getDirector() {
        return director;
    }


    public void setDirector(String director) {
        if (director == null || director.isBlank()) {
            throw new IllegalArgumentException("El director no puede estar vacío.");
        }
        this.director = director.trim();
    }


    public int getDuracionMinutos() {
        return duracionMinutos;
    }


    public void setDuracionMinutos(int duracionMinutos) {
        if (duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero.");
        }
        this.duracionMinutos = duracionMinutos;
    }


    public String getClasificacionEdad() {
        return clasificacionEdad;
    }


    public void setClasificacionEdad(String clasificacionEdad) {
        if (clasificacionEdad == null || clasificacionEdad.isBlank()) {
            throw new IllegalArgumentException("La clasificación no puede estar vacía.");
        }
        this.clasificacionEdad = clasificacionEdad.trim();
    }


    public String getFormatoFisico() {
        return formatoFisico;
    }


    public void setFormatoFisico(String formatoFisico) {
        if (formatoFisico == null ||
                !(formatoFisico.equalsIgnoreCase("DVD") ||
                        formatoFisico.equalsIgnoreCase("Blu-ray"))) {
            throw new IllegalArgumentException("El formato debe ser DVD o Blu-ray.");
        }
        this.formatoFisico = formatoFisico;
    }


    @Override
    public String getTipoProducto() {
        return TIPO;
    }
}