package cl.duoc.blockgames.dao;

import cl.duoc.blockgames.conexion.ConexionBD;
import cl.duoc.blockgames.model.Pelicula;
import cl.duoc.blockgames.model.Videojuego;
import cl.duoc.blockgames.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import cl.duoc.blockgames.conexion.InicializadorBD;




public class ProductoDAOMySQL implements ProductoDAO {

    private final PersistenciaException errorInicializacion;

    public ProductoDAOMySQL() {
        PersistenciaException error = null;

        try {
            InicializadorBD.inicializar();
        } catch (SQLException e) {
            error = new PersistenciaException(
                    "No se pudo inicializar la base de datos.",
                    e
            );
        }

        this.errorInicializacion = error;
    }


    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        if (errorInicializacion != null) {
            throw errorInicializacion;
        }


        List<Producto> productos = new ArrayList<>();


        String sql = """
        SELECT p.id, p.id_tipo, p.codigo, p.titulo,
               p.precio_arriendo, p.cantidad_copias,
               d.genero, d.director, d.duracion_minutos,
               d.plataforma, d.clasificacion_edad,
               d.numero_jugadores, d.formato_fisico
        FROM producto p
        INNER JOIN detalle_producto d
            ON p.id = d.id_producto
        ORDER BY p.id
        """;


        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {


            while (resultado.next()) {


                int id = resultado.getInt("id");
                int idTipo = resultado.getInt("id_tipo");


                String codigo = resultado.getString("codigo");
                String titulo = resultado.getString("titulo");
                double precio = resultado.getDouble("precio_arriendo");
                int cantidadCopias = resultado.getInt("cantidad_copias");


                String genero = resultado.getString("genero");
                String clasificacion = resultado.getString("clasificacion_edad");
                String formato = resultado.getString("formato_fisico");


                Producto producto;


                if (idTipo == 1) {


                    producto = new Pelicula(
                            codigo,
                            titulo,
                            precio,
                            cantidadCopias,
                            genero,
                            resultado.getString("director"),
                            resultado.getInt("duracion_minutos"),
                            clasificacion,
                            formato
                    );


                } else if (idTipo == 2) {


                    producto = new Videojuego(
                            codigo,
                            titulo,
                            precio,
                            cantidadCopias,
                            genero,
                            resultado.getString("plataforma"),
                            clasificacion,
                            resultado.getInt("numero_jugadores"),
                            formato
                    );


                } else {
                    continue;
                }


                producto.setId(id);
                productos.add(producto);
            }


            return productos;


        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al obtener los productos desde MySQL.", e
            );
        }
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {


        String sqlProducto = """
        INSERT INTO producto
        (id_tipo, codigo, titulo, precio_arriendo, cantidad_copias)
        VALUES (?, ?, ?, ?, ?)
        """;


        String sqlDetalle = """
        INSERT INTO detalle_producto
        (id_producto, genero, director, duracion_minutos,
         plataforma, clasificacion_edad, numero_jugadores, formato_fisico)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;


        try (Connection conexion = ConexionBD.getConnection()) {


            conexion.setAutoCommit(false);


            try {
                int idTipo;


                if (producto instanceof Pelicula) {
                    idTipo = 1;
                } else if (producto instanceof Videojuego) {
                    idTipo = 2;
                } else {
                    throw new PersistenciaException("Tipo de producto no válido.");
                }


                int idProducto;


                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlProducto,
                                     java.sql.Statement.RETURN_GENERATED_KEYS)) {


                    sentencia.setInt(1, idTipo);
                    sentencia.setString(2, producto.getCodigo());
                    sentencia.setString(3, producto.getTitulo());
                    sentencia.setDouble(4, producto.getPrecioArriendo());
                    sentencia.setInt(5, producto.getCantidadCopias());


                    sentencia.executeUpdate();


                    try (ResultSet resultado = sentencia.getGeneratedKeys()) {
                        if (!resultado.next()) {
                            throw new PersistenciaException(
                                    "No se pudo obtener el ID del producto."
                            );
                        }


                        idProducto = resultado.getInt(1);
                    }
                }


                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlDetalle)) {


                    sentencia.setInt(1, idProducto);


                    if (producto instanceof Pelicula pelicula) {


                        sentencia.setString(2, pelicula.getGenero());
                        sentencia.setString(3, pelicula.getDirector());
                        sentencia.setInt(4, pelicula.getDuracionMinutos());
                        sentencia.setNull(5, java.sql.Types.VARCHAR);
                        sentencia.setString(6, pelicula.getClasificacionEdad());
                        sentencia.setNull(7, java.sql.Types.INTEGER);
                        sentencia.setString(8, pelicula.getFormatoFisico());


                    } else if (producto instanceof Videojuego videojuego) {


                        sentencia.setString(2, videojuego.getGenero());
                        sentencia.setNull(3, java.sql.Types.VARCHAR);
                        sentencia.setNull(4, java.sql.Types.INTEGER);
                        sentencia.setString(5, videojuego.getPlataforma());
                        sentencia.setString(6, videojuego.getClasificacionEdad());
                        sentencia.setInt(7, videojuego.getNumeroJugadores());
                        sentencia.setString(8, videojuego.getFormatoFisico());
                    }


                    sentencia.executeUpdate();
                }


                conexion.commit();


                producto.setId(idProducto);


            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw e;
            }


        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al insertar el producto en MySQL.", e
            );
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {


        String sqlProducto = """
        UPDATE producto
        SET codigo = ?, titulo = ?, precio_arriendo = ?, cantidad_copias = ?
        WHERE id = ?
        """;


        String sqlDetalle = """
        UPDATE detalle_producto
        SET genero = ?, director = ?, duracion_minutos = ?,
            plataforma = ?, clasificacion_edad = ?,
            numero_jugadores = ?, formato_fisico = ?
        WHERE id_producto = ?
        """;


        try (Connection conexion = ConexionBD.getConnection()) {


            conexion.setAutoCommit(false);


            try {
                int idTipo;


                if (producto instanceof Pelicula) {
                    idTipo = 1;
                } else if (producto instanceof Videojuego) {
                    idTipo = 2;
                } else {
                    throw new PersistenciaException("Tipo de producto no válido.");
                }


                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlProducto)) {


                    sentencia.setString(1, producto.getCodigo());
                    sentencia.setString(2, producto.getTitulo());
                    sentencia.setDouble(3, producto.getPrecioArriendo());
                    sentencia.setInt(4, producto.getCantidadCopias());
                    sentencia.setInt(5, producto.getId());


                    int filas = sentencia.executeUpdate();


                    if (filas == 0) {
                        throw new PersistenciaException(
                                "No se encontró el producto que desea actualizar."
                        );
                    }
                }


                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     "UPDATE producto SET id_tipo = ? WHERE id = ?")) {


                    sentencia.setInt(1, idTipo);
                    sentencia.setInt(2, producto.getId());
                    sentencia.executeUpdate();
                }


                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlDetalle)) {


                    if (producto instanceof Pelicula pelicula) {


                        sentencia.setString(1, pelicula.getGenero());
                        sentencia.setString(2, pelicula.getDirector());
                        sentencia.setInt(3, pelicula.getDuracionMinutos());
                        sentencia.setNull(4, java.sql.Types.VARCHAR);
                        sentencia.setString(5, pelicula.getClasificacionEdad());
                        sentencia.setNull(6, java.sql.Types.INTEGER);
                        sentencia.setString(7, pelicula.getFormatoFisico());


                    } else if (producto instanceof Videojuego videojuego) {


                        sentencia.setString(1, videojuego.getGenero());
                        sentencia.setNull(2, java.sql.Types.VARCHAR);
                        sentencia.setNull(3, java.sql.Types.INTEGER);
                        sentencia.setString(4, videojuego.getPlataforma());
                        sentencia.setString(5, videojuego.getClasificacionEdad());
                        sentencia.setInt(6, videojuego.getNumeroJugadores());
                        sentencia.setString(7, videojuego.getFormatoFisico());
                    }


                    sentencia.setInt(8, producto.getId());


                    int filas = sentencia.executeUpdate();


                    if (filas == 0) {
                        throw new PersistenciaException(
                                "No se encontró el detalle del producto."
                        );
                    }
                }


                conexion.commit();


            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw e;
            }


        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar el producto en MySQL.", e
            );
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {


        String sql = "DELETE FROM producto WHERE id = ?";


        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {


            sentencia.setInt(1, id);


            int filas = sentencia.executeUpdate();


            if (filas == 0) {
                throw new PersistenciaException(
                        "No se encontró el producto que desea eliminar."
                );
            }


        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar el producto desde MySQL.", e
            );
        }

    }
    }