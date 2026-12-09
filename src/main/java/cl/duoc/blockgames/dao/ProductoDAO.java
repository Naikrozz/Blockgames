package cl.duoc.blockgames.dao;

import cl.duoc.blockgames.model.Producto;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana de Blockgames.
 */
public interface ProductoDAO {

    /**
     * @return todos los productos almacenados, ya sean películas o videojuegos.
     */
    List<Producto> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un producto nuevo con todos sus datos.
     * El identificador lo genera la base de datos.
     */
    void insertar(Producto producto) throws PersistenciaException;

    /**
     * Modifica todos los datos del producto que tiene el identificador indicado.
     */
    void actualizar(Producto producto) throws PersistenciaException;

    /**
     * Elimina el producto con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}