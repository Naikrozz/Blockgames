package cl.duoc.blockgames.model;


/**
 Representa un videojuego disponible para arriendo en Blockgames.
 */
public class Videojuego extends Producto {


    public static final String TIPO = "Videojuego";


    private String genero;
    private String plataforma;
    private String clasificacionEdad;
    private int numeroJugadores;
    private String formatoFisico;


    public Videojuego(String codigo, String titulo, double precioArriendo,
                      int cantidadCopias, String genero, String plataforma,
                      String clasificacionEdad, int numeroJugadores,
                      String formatoFisico) {


        super(codigo, titulo, precioArriendo, cantidadCopias);


        setGenero(genero);
        setPlataforma(plataforma);
        setClasificacionEdad(clasificacionEdad);
        setNumeroJugadores(numeroJugadores);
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


    public String getPlataforma() {
        return plataforma;
    }


    public void setPlataforma(String plataforma) {
        if (plataforma == null || plataforma.isBlank()) {
            throw new IllegalArgumentException("La plataforma no puede estar vacía.");
        }
        this.plataforma = plataforma.trim();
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


    public int getNumeroJugadores() {
        return numeroJugadores;
    }


    public void setNumeroJugadores(int numeroJugadores) {
        if (numeroJugadores <= 0) {
            throw new IllegalArgumentException("El número de jugadores debe ser mayor que cero.");
        }
        this.numeroJugadores = numeroJugadores;
    }


    public String getFormatoFisico() {
        return formatoFisico;
    }


    public void setFormatoFisico(String formatoFisico) {
        if (formatoFisico == null || formatoFisico.isBlank()) {
            throw new IllegalArgumentException("El formato físico no puede estar vacío.");
        }
        this.formatoFisico = formatoFisico.trim();
    }


    @Override
    public String getTipoProducto() {
        return TIPO;
    }
}