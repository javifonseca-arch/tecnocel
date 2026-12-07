package cl.duocuc.tecnocel.controller;

import cl.duocuc.tecnocel.dao.EquipoDAO;
import cl.duocuc.tecnocel.dao.EquipoDAOImpl;
import cl.duocuc.tecnocel.conexion.PersistenciaException;
import cl.duocuc.tecnocel.model.Cliente;
import cl.duocuc.tecnocel.model.Equipo;
import cl.duocuc.tecnocel.model.Estado;
import cl.duocuc.tecnocel.model.Smartphone;
import cl.duocuc.tecnocel.model.TelefonoBasico;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Locale;

public class MainController {

    private final EquipoDAO dao = new EquipoDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtImei;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnioFabricacion;
    @FXML private TextField txtFalla;

    @FXML private ComboBox<Integer> cbAlmacenamiento;
    @FXML private ComboBox<String> cbSistemaOperativo;
    @FXML private ComboBox<String> cbTeclado;
    @FXML private ComboBox<Integer> cbCantidadSim;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private CheckBox chkSoloPendientes;

    @FXML private TableView<Equipo> tabla;
    @FXML private TableColumn<Equipo, Integer> colId;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colImei;
    @FXML private TableColumn<Equipo, String> colMarca;
    @FXML private TableColumn<Equipo, String> colModelo;
    @FXML private TableColumn<Equipo, Integer> colAnioFabricacion;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;

    @FXML private Label lblMensaje;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    private Equipo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Smartphone.TIPO, TelefonoBasico.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbAlmacenamiento.setItems(FXCollections.observableArrayList(32, 64, 128, 256, 512, 1024));
        cbSistemaOperativo.setItems(FXCollections.observableArrayList("Android", "iOS"));
        cbTeclado.setItems(FXCollections.observableArrayList("Físico", "Táctil"));
        cbCantidadSim.setItems(FXCollections.observableArrayList(1, 2));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colImei.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getImei()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colAnioFabricacion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoEstimado())));
        tabla.setPlaceholder(new Label("No hay equipos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Equipo equipo;
        try {
            equipo = crearDesdeFormulario();
            if (enEdicion != null) {
                equipo.setEstado(enEdicion.getEstado());
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                validarLimites(equipo, true);
                dao.insertar(equipo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(equipo) + " registrado correctamente. Costo estimado: "
                        + formatearCosto(equipo.calcularCostoEstimado()) + ".");
            } else {
                equipo.setId(enEdicion.getId());
                validarLimites(equipo, !equipo.getCliente().getRut().equals(enEdicion.getCliente().getRut()));
                dao.actualizar(equipo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(equipo) + " actualizado correctamente. Costo estimado: "
                        + formatearCosto(equipo.calcularCostoEstimado()) + ".");
            }
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para editar.");
            return;
        }
        try {
            seleccionado.validarModificable();
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
            return;
        }
        enEdicion = seleccionado;
        txtRut.setText(seleccionado.getCliente().getRut());
        txtNombreCliente.setText(seleccionado.getCliente().getNombre());
        txtTelefono.setText(seleccionado.getCliente().getTelefono());
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtImei.setText(seleccionado.getImei());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtAnioFabricacion.setText(String.valueOf(seleccionado.getAnioFabricacion()));
        txtFalla.setText(seleccionado.getFalla());
        if (seleccionado instanceof Smartphone smartphone) {
            cbAlmacenamiento.setValue(smartphone.getAlmacenamientoGb());
            cbSistemaOperativo.setValue(smartphone.getSistemaOperativo());
        } else if (seleccionado instanceof TelefonoBasico basico) {
            cbTeclado.setValue(basico.getTipoTeclado());
            cbCantidadSim.setValue(basico.getCantidadSim());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtMarca.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onAvanzarEstado() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para avanzar su estado.");
            return;
        }
        try {
            seleccionado.avanzarEstado();
            dao.actualizar(seleccionado);
            cargarTabla();
            mostrarExito(describir(seleccionado) + " ahora está: " + seleccionado.getEstado() + ".");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }
        try {
            seleccionado.validarModificable();
            if (!confirmar("¿Eliminar " + describir(seleccionado) + "?")) {
                return;
            }
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    @FXML
    private void onFiltrar() {
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            List<Equipo> equipos = dao.obtenerTodos();
            actualizarIndicadores(equipos);
            if (chkSoloPendientes.isSelected()) {
                equipos = equipos.stream().filter(e -> !e.estaEntregado()).toList();
            }
            tabla.setItems(FXCollections.observableArrayList(equipos));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            lblCantidad.setText("Equipos registrados: 0");
            lblTotal.setText("Suma de costos estimados: $0");
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }
    private void actualizarIndicadores(List<Equipo> equipos) {
        double total = equipos.stream().mapToDouble(Equipo::calcularCostoEstimado).sum();
        lblCantidad.setText("Equipos registrados: " + equipos.size());
        lblTotal.setText("Suma de costos estimados: " + formatearCosto(total));
    }
    private void validarLimites(Equipo equipo, boolean validarCliente) throws PersistenciaException {
        if (validarCliente && dao.contarPorCliente(equipo.getCliente().getRut()) >= Cliente.MAX_EQUIPOS) {
            throw new IllegalStateException("El cliente ya tiene " + Cliente.MAX_EQUIPOS
                    + " equipos registrados (máximo permitido).");
        }
        if (enEdicion == null
                && dao.contarNoEntregadosPorTipo(equipo.getTipo()) >= equipo.getCapacidadMaxima()) {
            throw new IllegalStateException("El taller ya tiene " + equipo.getCapacidadMaxima()
                    + " equipos de tipo " + equipo.getTipo() + " sin entregar (capacidad máxima).");
        }
    }

    private Equipo crearDesdeFormulario() {
        Cliente cliente = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        int anioFabricacion = leerEntero(txtAnioFabricacion.getText(), "Año: debe ser un número entero.");

        if (Smartphone.TIPO.equals(tipo)) {
            if (cbAlmacenamiento.getValue() == null || cbSistemaOperativo.getValue() == null) {
                throw new IllegalArgumentException("Selecciona el almacenamiento y el sistema operativo.");
            }
            return new Smartphone(cliente, txtImei.getText(), txtMarca.getText(), txtModelo.getText(),
                    anioFabricacion, txtFalla.getText(), cbAlmacenamiento.getValue(), cbSistemaOperativo.getValue());
        }
        if (cbTeclado.getValue() == null || cbCantidadSim.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el tipo de teclado y la cantidad de SIM.");
        }
        return new TelefonoBasico(cliente, txtImei.getText(), txtMarca.getText(), txtModelo.getText(),
                anioFabricacion, txtFalla.getText(), cbTeclado.getValue(), cbCantidadSim.getValue());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esSmartphone = Smartphone.TIPO.equals(cbTipo.getValue());
        boolean esBasico = TelefonoBasico.TIPO.equals(cbTipo.getValue());
        cbAlmacenamiento.setDisable(!esSmartphone);
        cbSistemaOperativo.setDisable(!esSmartphone);
        cbTeclado.setDisable(!esBasico);
        cbCantidadSim.setDisable(!esBasico);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtImei.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnioFabricacion.clear();
        txtFalla.clear();
        cbAlmacenamiento.setValue(null);
        cbSistemaOperativo.setValue(null);
        cbTeclado.setValue(null);
        cbCantidadSim.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Equipo equipo) {
        return equipo.getMarca() + " " + equipo.getModelo() + " (" + equipo.getTipo() + ")";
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

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
