package cl.duoc.biblioteca.controller;

import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.model.MaterialBibliografico;
import cl.duoc.biblioteca.model.Revista;
import cl.duoc.biblioteca.repository.BibliotecaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

// Controlador principal de la interfaz gráfica (main-view.fxml)
// Conecta la vista con BibliotecaRepository y gestiona el CRUD completo del catálogo
public class MainController {

    // -------------------------------------------------------------------------
    // 1. VINCULACIÓN DE ELEMENTOS DE FXML (@FXML)
    // -------------------------------------------------------------------------

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<MaterialBibliografico> tblMateriales;

    @FXML
    private TableColumn<MaterialBibliografico, String> colCodigo;

    @FXML
    private TableColumn<MaterialBibliografico, String> colTitulo;

    @FXML
    private TableColumn<MaterialBibliografico, String> colTipo;

    @FXML
    private TableColumn<MaterialBibliografico, String> colResultado;

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtTitulo;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private VBox boxPaginas;

    @FXML
    private TextField txtPaginas;

    @FXML
    private VBox boxEdicion;

    @FXML
    private TextField txtNumeroEdicion;

    @FXML
    private Button btnNuevo;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnEliminar;

    // -------------------------------------------------------------------------
    // ATRIBUTOS DE ESTADO Y CAPA REPOSITORY
    // -------------------------------------------------------------------------

    private final BibliotecaRepository bibliotecaRepository = new BibliotecaRepository();
    private final ObservableList<MaterialBibliografico> listaMateriales = FXCollections.observableArrayList();
    private boolean modoEdicion = false;
    private long idSeleccionado = 0L;

    // -------------------------------------------------------------------------
    // INICIALIZACIÓN DEL CONTROLADOR
    // -------------------------------------------------------------------------

    // Se ejecuta automáticamente al cargar main-view.fxml
    @FXML
    public void initialize() {
        configurarTabla();
        configurarFormulario();
        configurarEventosBotones();
        prepararNuevoRegistro();
        cargarTabla();
    }

    // -------------------------------------------------------------------------
    // 2. PREPARACIÓN, BÚSQUEDA Y ACTUALIZACIÓN DE LA TABLA
    // -------------------------------------------------------------------------

    // Configura las columnas de la tabla y detecta la selección de filas
    private void configurarTabla() {
        colCodigo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCodigo()));

        colTitulo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitulo()));

        colTipo.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getClass().getSimpleName()));

        colResultado.setCellValueFactory(cellData -> {
            MaterialBibliografico material = cellData.getValue();
            if (material instanceof Libro) {
                return new SimpleStringProperty(((Libro) material).getPaginas() + " páginas");
            } else if (material instanceof Revista) {
                return new SimpleStringProperty("Edición " + ((Revista) material).getNumeroEdicion());
            }
            return new SimpleStringProperty("");
        });

        tblMateriales.setItems(listaMateriales);

        // Al seleccionar una fila de la tabla, carga sus datos en el formulario para modificar o eliminar
        tblMateriales.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        cargarMaterialEnFormulario(seleccionado);
                    }
                }
        );
    }

    // Obtiene todos los materiales desde BibliotecaRepository y refresca la tabla
    private void cargarTabla() {
        try {
            List<MaterialBibliografico> datos = bibliotecaRepository.obtenerTodos();
            listaMateriales.setAll(datos);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo cargar el catálogo desde Oracle:\n" + e.getMessage());
        }
    }

    // Filtra los registros en tiempo real por código o título usando BibliotecaRepository
    private void filtrarTabla(String filtro) {
        try {
            List<MaterialBibliografico> resultados = bibliotecaRepository.buscarMateriales(filtro);
            listaMateriales.setAll(resultados);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Búsqueda",
                    "Ocurrió un problema al buscar en el catálogo:\n" + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // 3. CONTROL Y VALIDACIÓN DE FORMULARIOS
    // -------------------------------------------------------------------------

    // Configura las opciones del ComboBox y la búsqueda dinámica al escribir
    private void configurarFormulario() {
        cmbTipo.setItems(FXCollections.observableArrayList("Libro", "Revista"));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevoTipo) ->
                actualizarCamposSegunTipo(nuevoTipo));

        txtBuscar.textProperty().addListener((obs, anterior, textoNuevo) ->
                filtrarTabla(textoNuevo));
    }

    // Alterna dinámicamente entre el campo de páginas (Libro) y edición (Revista)
    private void actualizarCamposSegunTipo(String tipo) {
        boolean esLibro = "Libro".equalsIgnoreCase(tipo);
        boolean esRevista = "Revista".equalsIgnoreCase(tipo);

        boxPaginas.setVisible(esLibro);
        boxPaginas.setManaged(esLibro);

        boxEdicion.setVisible(esRevista);
        boxEdicion.setManaged(esRevista);
    }

    // Limpia el formulario y lo deja listo para ingresar un registro nuevo
    private void prepararNuevoRegistro() {
        modoEdicion = false;
        idSeleccionado = 0L;
        tblMateriales.getSelectionModel().clearSelection();

        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtTitulo.clear();
        txtPaginas.clear();
        txtNumeroEdicion.clear();

        cmbTipo.setValue("Libro");
        actualizarCamposSegunTipo("Libro");
        btnEliminar.setDisable(true);
        txtCodigo.requestFocus();
    }

    // Carga los datos de la fila seleccionada en el formulario para modificar o eliminar
    private void cargarMaterialEnFormulario(MaterialBibliografico material) {
        modoEdicion = true;
        idSeleccionado = material.getId();

        txtCodigo.setText(material.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(material.getTitulo());

        if (material instanceof Libro) {
            Libro libro = (Libro) material;
            cmbTipo.setValue("Libro");
            actualizarCamposSegunTipo("Libro");
            txtPaginas.setText(String.valueOf(libro.getPaginas()));
            txtNumeroEdicion.clear();
        } else if (material instanceof Revista) {
            Revista revista = (Revista) material;
            cmbTipo.setValue("Revista");
            actualizarCamposSegunTipo("Revista");
            txtNumeroEdicion.setText(String.valueOf(revista.getNumeroEdicion()));
            txtPaginas.clear();
        }

        btnEliminar.setDisable(false);
    }

    // -------------------------------------------------------------------------
    // 4. EVENTOS DE LOS BOTONES (NUEVO, GUARDAR, CANCELAR, ELIMINAR)
    // -------------------------------------------------------------------------

    // Vincula cada botón de la interfaz con su acción correspondiente
    private void configurarEventosBotones() {
        btnNuevo.setOnAction(event -> prepararNuevoRegistro());
        btnGuardar.setOnAction(event -> guardarMaterial());
        btnCancelar.setOnAction(event -> prepararNuevoRegistro());
        btnEliminar.setOnAction(event -> eliminarMaterial());
    }

    // Valida los datos del formulario y guarda o modifica el material mediante el repositorio
    private void guardarMaterial() {
        try {
            String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim() : "";
            String titulo = txtTitulo.getText() != null ? txtTitulo.getText().trim() : "";
            String tipo = cmbTipo.getValue();

            // Validaciones básicas de campos obligatorios
            if (codigo.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debe ingresar el código del material.");
                txtCodigo.requestFocus();
                return;
            }
            if (titulo.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debe ingresar el título del material.");
                txtTitulo.requestFocus();
                return;
            }
            if (tipo == null || tipo.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debe seleccionar el tipo de material.");
                return;
            }

            // Construcción del objeto Libro o Revista pasando por sus validaciones de modelo
            MaterialBibliografico material;
            long idActual = modoEdicion ? idSeleccionado : 0L;

            if ("Libro".equalsIgnoreCase(tipo)) {
                int paginas = parsearEnteroPositivo(txtPaginas.getText(), "cantidad de páginas");
                material = new Libro(idActual, codigo, titulo, paginas);
            } else {
                int edicion = parsearEnteroPositivo(txtNumeroEdicion.getText(), "número de edición");
                material = new Revista(idActual, codigo, titulo, edicion);
            }

            // Ejecuta actualización o inserción según el estado del formulario
            if (modoEdicion) {
                bibliotecaRepository.actualizarMaterial(material);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa",
                        "El material fue modificado correctamente.");
            } else {
                if (bibliotecaRepository.verificarCodigoExistente(codigo)) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Código Duplicado",
                            "Ya existe un material registrado con el código: " + codigo);
                    txtCodigo.requestFocus();
                    return;
                }
                bibliotecaRepository.agregarMaterial(material);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                        "El material fue guardado correctamente en el catálogo.");
            }

            // Refresca la tabla manteniendo el filtro activo si existe y limpia el formulario
            filtrarTabla(txtBuscar.getText());
            prepararNuevoRegistro();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo guardar el registro en Oracle:\n" + e.getMessage());
        }
    }

    // Solicita confirmación y elimina el registro seleccionado mediante el repositorio
    private void eliminarMaterial() {
        MaterialBibliografico seleccionado = tblMateriales.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida",
                    "Seleccione un material de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Desea eliminar el material seleccionado?");
        confirmacion.setContentText(seleccionado.getCodigo() + " - " + seleccionado.getTitulo());

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                bibliotecaRepository.eliminarMaterial(seleccionado.getCodigo());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado",
                        "El material fue eliminado del catálogo.");
                filtrarTabla(txtBuscar.getText());
                prepararNuevoRegistro();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar",
                        "No se pudo eliminar el registro en Oracle:\n" + e.getMessage());
            }
        }
    }

    // -------------------------------------------------------------------------
    // MÉTODOS UTILITARIOS DE VALIDACIÓN Y ALERTAS
    // -------------------------------------------------------------------------

    // Valida que el texto ingresado sea un número entero mayor a cero
    private int parsearEnteroPositivo(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el valor para " + nombreCampo + ".");
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor <= 0) {
                throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser mayor a 0.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero válido.");
        }
    }

    // Muestra cuadros de diálogo informativos, de advertencia o de error
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}