package cl.duoc.maquinaria.controller;


import cl.duoc.maquinaria.dao.ProductoDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.dao.ProductoDAOMySQL;
import cl.duoc.maquinaria.model.Producto;
import cl.duoc.maquinaria.model.Pelicula;
import cl.duoc.maquinaria.model.Videojuego;


import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;


import java.util.Locale;


public class MainController {


    private final ProductoDAO dao = new ProductoDAOMySQL();


    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");


    @FXML private ComboBox<String> cbTipo;


    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtPrecioArriendo;
    @FXML private TextField txtCantidadCopias;


    @FXML private TextField txtGenero;
    @FXML private TextField txtClasificacionEdad;
    @FXML private TextField txtFormatoFisico;


    @FXML private TextField txtDirector;
    @FXML private TextField txtDuracionMinutos;


    @FXML private TextField txtPlataforma;
    @FXML private TextField txtNumeroJugadores;


    @FXML private VBox contenedorDatosPelicula;
    @FXML private VBox contenedorDatosVideojuego;


    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;


    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTitulo;
    @FXML private TableColumn<Producto, String> colPrecioArriendo;
    @FXML private TableColumn<Producto, Integer> colCantidadCopias;


    @FXML private Label lblMensaje;


    private Producto enEdicion;


    @FXML
    private void initialize() {


        cbTipo.setItems(FXCollections.observableArrayList(
                Pelicula.TIPO,
                Videojuego.TIPO
        ));


        cbTipo.valueProperty().addListener(
                (obs, anterior, actual) -> actualizarCamposPorTipo()
        );


        colId.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getId()));


        colTipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getTipoProducto()));


        colCodigo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCodigo()));


        colTitulo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getTitulo()));


        colPrecioArriendo.setCellValueFactory(c ->
                new SimpleStringProperty(
                        formatearCosto(c.getValue().getPrecioArriendo())
                ));


        colCantidadCopias.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().getCantidadCopias()));


        tabla.setPlaceholder(new Label("No hay productos para mostrar."));


        limpiarFormulario();
        cargarTabla();
    }


    // ---------------------------------------------------------
    // ACCIONES
    // ---------------------------------------------------------


    @FXML
    private void onRegistrar() {


        Producto producto;


        try {
            producto = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }


        try {
            if (enEdicion == null) {


                dao.insertar(producto);
                cargarTabla();
                limpiarFormulario();


                mostrarExito(describir(producto) + " registrado correctamente.");


            } else {


                producto.setId(enEdicion.getId());
                dao.actualizar(producto);
                cargarTabla();
                limpiarFormulario();


                mostrarExito(describir(producto) + " actualizado correctamente.");
            }


        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    @FXML
    private void onEditar() {


        Producto seleccionada = tabla.getSelectionModel().getSelectedItem();


        if (seleccionada == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }


        enEdicion = seleccionada;


        cbTipo.setValue(seleccionada.getTipoProducto());
        cbTipo.setDisable(true);


        txtCodigo.setText(seleccionada.getCodigo());
        txtTitulo.setText(seleccionada.getTitulo());
        txtPrecioArriendo.setText(String.valueOf(seleccionada.getPrecioArriendo()));
        txtCantidadCopias.setText(String.valueOf(seleccionada.getCantidadCopias()));


        if (seleccionada instanceof Pelicula pelicula) {


            txtGenero.setText(pelicula.getGenero());
            txtDirector.setText(pelicula.getDirector());
            txtDuracionMinutos.setText(String.valueOf(pelicula.getDuracionMinutos()));
            txtClasificacionEdad.setText(pelicula.getClasificacionEdad());
            txtFormatoFisico.setText(pelicula.getFormatoFisico());


        } else if (seleccionada instanceof Videojuego videojuego) {


            txtGenero.setText(videojuego.getGenero());
            txtPlataforma.setText(videojuego.getPlataforma());
            txtClasificacionEdad.setText(videojuego.getClasificacionEdad());
            txtNumeroJugadores.setText(String.valueOf(videojuego.getNumeroJugadores()));
            txtFormatoFisico.setText(videojuego.getFormatoFisico());
        }


        actualizarCamposPorTipo();


        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);


        txtCodigo.requestFocus();


        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }


    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }


    @FXML
    private void onEliminar() {


        Producto seleccionada = tabla.getSelectionModel().getSelectedItem();


        if (seleccionada == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }


        try {


            dao.eliminar(seleccionada.getId());


            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }


            cargarTabla();


            mostrarExito(describir(seleccionada) + " eliminado correctamente.");


        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }


    // ---------------------------------------------------------
    // CARGA DE DATOS
    // ---------------------------------------------------------


    private void cargarTabla() {


        try {
            tabla.setItems(
                    FXCollections.observableArrayList(dao.obtenerTodos())
            );


        } catch (PersistenciaException e) {


            tabla.getItems().clear();


            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }


    // ---------------------------------------------------------
    // CREACIÓN DE PRODUCTOS
    // ---------------------------------------------------------


    private Producto crearDesdeFormulario() {


        String tipo = cbTipo.getValue();


        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de producto.");
        }


        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();


        double precioArriendo = leerDecimal(
                txtPrecioArriendo.getText(),
                "Precio de arriendo: debe ser un número."
        );


        int cantidadCopias = leerEntero(
                txtCantidadCopias.getText(),
                "Cantidad de copias: debe ser un número entero."
        );


        String genero = txtGenero.getText();
        String clasificacionEdad = txtClasificacionEdad.getText();
        String formatoFisico = txtFormatoFisico.getText();


        if (Pelicula.TIPO.equals(tipo)) {


            return new Pelicula(
                    codigo,
                    titulo,
                    precioArriendo,
                    cantidadCopias,
                    genero,
                    txtDirector.getText(),
                    leerEntero(
                            txtDuracionMinutos.getText(),
                            "Duración: debe ser un número entero."
                    ),
                    clasificacionEdad,
                    formatoFisico
            );
        }


        return new Videojuego(
                codigo,
                titulo,
                precioArriendo,
                cantidadCopias,
                genero,
                txtPlataforma.getText(),
                clasificacionEdad,
                leerEntero(
                        txtNumeroJugadores.getText(),
                        "Número de jugadores: debe ser un número entero."
                ),
                formatoFisico
        );
    }


    // ---------------------------------------------------------
    // VALIDACIONES
    // ---------------------------------------------------------


    private int leerEntero(String texto, String mensajeError) {


        try {
            return Integer.parseInt(texto.trim());


        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }


    private double leerDecimal(String texto, String mensajeError) {


        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));


        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }


    // ---------------------------------------------------------
    // VISIBILIDAD DE LOS CAMPOS
    // ---------------------------------------------------------


    private void actualizarCamposPorTipo() {


        boolean esPelicula = Pelicula.TIPO.equals(cbTipo.getValue());
        boolean esVideojuego = Videojuego.TIPO.equals(cbTipo.getValue());


        contenedorDatosPelicula.setVisible(esPelicula);
        contenedorDatosPelicula.setManaged(esPelicula);


        contenedorDatosVideojuego.setVisible(esVideojuego);
        contenedorDatosVideojuego.setManaged(esVideojuego);
    }


    // ---------------------------------------------------------
    // LIMPIEZA DEL FORMULARIO
    // ---------------------------------------------------------


    private void limpiarFormulario() {


        enEdicion = null;


        cbTipo.setDisable(false);
        cbTipo.setValue(null);


        txtCodigo.clear();
        txtTitulo.clear();
        txtPrecioArriendo.clear();
        txtCantidadCopias.clear();


        txtGenero.clear();
        txtClasificacionEdad.clear();
        txtFormatoFisico.clear();


        txtDirector.clear();
        txtDuracionMinutos.clear();


        txtPlataforma.clear();
        txtNumeroJugadores.clear();


        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);


        actualizarCamposPorTipo();


        tabla.getSelectionModel().clearSelection();
    }


    // ---------------------------------------------------------
    // MENSAJES
    // ---------------------------------------------------------


    private String describir(Producto registro) {
        return registro.getCodigo() + " (" + registro.getTipoProducto() + ")";
    }


    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }


    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }


    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }


    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }


    private void mostrarMensaje(
            String mensaje,
            String fondo,
            String borde,
            String texto
    ) {


        lblMensaje.setStyle(
                "-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                        + "; -fx-border-color: " + borde
                        + "; -fx-text-fill: " + texto + ";"
        );


        lblMensaje.setText(mensaje);
    }
}