package cl.duoc.maquinaria.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {

    private static final String URL_SERVIDOR =
            "jdbc:mysql://localhost:3306/";

    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static void inicializar() throws SQLException {

        try (Connection conexion = DriverManager.getConnection(
                URL_SERVIDOR, USUARIO, CLAVE);
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS blockgames " +
                            "CHARACTER SET utf8mb4 " +
                            "COLLATE utf8mb4_spanish_ci"
            );
        }

        String urlBD = "jdbc:mysql://localhost:3306/blockgames";

        try (Connection conexion = DriverManager.getConnection(
                urlBD, USUARIO, CLAVE);
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate("""
    CREATE TABLE IF NOT EXISTS tipo_producto (
        id_tipo INT NOT NULL,
        descripcion VARCHAR(30) NOT NULL,
        CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
        CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
    )
    """);

            sentencia.executeUpdate("""
    CREATE TABLE IF NOT EXISTS producto (
        id INT NOT NULL AUTO_INCREMENT,
        id_tipo INT NOT NULL,
        codigo VARCHAR(80) NOT NULL,
        titulo VARCHAR(150) NOT NULL,
        precio_arriendo DECIMAL(10,2) NOT NULL,
        cantidad_copias INT NOT NULL,
        CONSTRAINT pk_producto PRIMARY KEY (id),
        CONSTRAINT uq_producto_codigo UNIQUE (codigo),
        CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo)
            REFERENCES tipo_producto (id_tipo),
        CONSTRAINT ck_producto_precio CHECK (precio_arriendo > 0),
        CONSTRAINT ck_producto_copias CHECK (cantidad_copias >= 0)
    )
    """);

            sentencia.executeUpdate("""
    CREATE TABLE IF NOT EXISTS detalle_producto (
        id_producto INT NOT NULL,
        genero VARCHAR(60) NOT NULL,
        director VARCHAR(120) NULL,
        duracion_minutos INT NULL,
        plataforma VARCHAR(40) NULL,
        clasificacion_edad VARCHAR(20) NOT NULL,
        numero_jugadores INT NULL,
        formato_fisico VARCHAR(40) NOT NULL,
        CONSTRAINT pk_detalle_producto PRIMARY KEY (id_producto),
        CONSTRAINT fk_detalle_producto_producto
            FOREIGN KEY (id_producto) REFERENCES producto (id)
            ON DELETE CASCADE,
        CONSTRAINT ck_detalle_duracion
            CHECK (duracion_minutos IS NULL OR duracion_minutos > 0),
        CONSTRAINT ck_detalle_jugadores
            CHECK (numero_jugadores IS NULL OR numero_jugadores > 0)
    )
    """);

            sentencia.executeUpdate("""
    INSERT IGNORE INTO tipo_producto (id_tipo, descripcion)
    VALUES (1, 'Película'), (2, 'Videojuego')
    """);
        }
    }
}
