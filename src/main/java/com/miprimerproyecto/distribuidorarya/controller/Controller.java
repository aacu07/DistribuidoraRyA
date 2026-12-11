package com.miprimerproyecto.distribuidorarya.controller;

import com.miprimerproyecto.distribuidorarya.model.Alcohol;
import com.miprimerproyecto.distribuidorarya.dao.AlcoholDAO;
import com.miprimerproyecto.distribuidorarya.dao.AlcoholDAOImpl;
import com.miprimerproyecto.distribuidorarya.dao.PersistenciaException;
import com.miprimerproyecto.distribuidorarya.model.Cerveza;
import com.miprimerproyecto.distribuidorarya.model.Pisco;
import com.miprimerproyecto.distribuidorarya.model.Ron;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Locale;

public class Controller {

    private final AlcoholDAO dao = new AlcoholDAOImpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtMililitros;
    @FXML private ComboBox<String> cbLupulo;
    @FXML private CheckBox chkTieneGas;
    @FXML private CheckBox chkEsRectificado;
    @FXML private CheckBox chkEnviadoFrecuentemente;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPorcentajeAlcohol;
    @FXML private TextField txtColor;
    @FXML private TextField txtAnoAnejamiento;

    @FXML private TableView<Alcohol> tabla;
    @FXML private TableColumn<Alcohol, Integer> colId;
    @FXML private TableColumn<Alcohol, String> colTipo;
    @FXML private TableColumn<Alcohol, String> colMarca;
    @FXML private TableColumn<Alcohol, String> colNombre;
    @FXML private TableColumn<Alcohol, Integer> colMililitros;
    @FXML private TableColumn<Alcohol, Double> colPorcentajeAlcohol;
    @FXML private TableColumn<Alcohol, String> colValor;

    @FXML private Button btnRegistrar;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    @FXML private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Cerveza", "Pisco", "Ron"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbLupulo.setItems(FXCollections.observableArrayList("Industrial", "Premium", "Elegido a mano"));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMililitros.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMililitros()));
        colPorcentajeAlcohol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPorcentaje_alcohol()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatearValor(c.getValue().calcularcosto())));

        tabla.setPlaceholder(new Label("No hay productos registrados en la Distribuidora R & A."));

        limpiarFormulario();
        cargarTabla();
    }

    private Alcohol EnEdicion;

    @FXML private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Alcohol alcohol;
        try {
            alcohol = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (EnEdicion == null) {
                dao.insertar(alcohol);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(alcohol) + " registrada correctamente.");
            } else {
                alcohol.setId(EnEdicion.getId());
                dao.actualizar(alcohol);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(alcohol) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML private void onEditar() {
        Alcohol seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un alcohol de la tabla para editar.");
            return;
        }
        EnEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtMarca.setText(seleccionada.getMarca());
        txtNombre.setText(seleccionada.getNombre());
        txtMililitros.setText(String.valueOf(seleccionada.getMililitros()));
        txtPorcentajeAlcohol.setText(String.valueOf(seleccionada.getPorcentaje_alcohol()));
        if (seleccionada instanceof Cerveza cerveza) {
            txtColor.setText(String.valueOf(cerveza.getColor()));
            cbLupulo.setValue(cerveza.getLupulo());
            chkTieneGas.setSelected(cerveza.getTiene_gas());
        } else if (seleccionada instanceof Pisco pisco) {
            chkEsRectificado.setSelected(pisco.getEsRectificado());
            chkEnviadoFrecuentemente.setSelected(pisco.isEnviadofrecuentemente());
        } else if (seleccionada instanceof Ron ron) {
            txtAnoAnejamiento.setText(String.valueOf(ron.getAno_anejamiento()));
            chkEnviadoFrecuentemente.setSelected(ron.isEnviadofrecuentemente());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        btnEliminar.setDisable(false);
        txtMarca.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Alcohol seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona alcohol de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (EnEdicion != null && EnEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de AlcoholDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Alcohol crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String marca = txtMarca.getText();
        String nombre = txtNombre.getText();
        int mililitros = leerEntero(txtMililitros.getText(), "Mililitros: deben ser un número entero.");
        double por_alcohol = leerDouble(txtPorcentajeAlcohol.getText(), "Porcentaje de Alcohol: debe ser un número.");

        if (Cerveza.TIPO.equals(tipo)) {
            return new Cerveza(marca, nombre, mililitros, por_alcohol, cbLupulo.getValue(), txtColor.getText(), chkTieneGas.isSelected());
        } else if (Pisco.TIPO.equals(tipo)) {
            return new Pisco(marca, nombre, mililitros, por_alcohol, chkEsRectificado.isSelected(), chkEnviadoFrecuentemente.isSelected());
        } else {
            return new Ron(marca, nombre, mililitros, por_alcohol, leerEntero(txtAnoAnejamiento.getText(), "Año: debe ser un numero entero"), chkEnviadoFrecuentemente.isSelected());
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDouble(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esCerveza = "Cerveza".equals(tipo);
        boolean esPisco = "Pisco".equals(tipo);
        boolean esRon = "Ron".equals(tipo);

        cbLupulo.setDisable(!esCerveza);
        txtColor.setDisable(!esCerveza);
        chkTieneGas.setDisable(!esCerveza);
        chkEsRectificado.setDisable(!esPisco);
        txtAnoAnejamiento.setDisable(!esRon);
        chkEnviadoFrecuentemente.setDisable(!(esPisco || esRon));
    }

    private void limpiarFormulario() {
        EnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtMarca.clear();
        txtNombre.clear();
        txtMililitros.clear();
        txtPorcentajeAlcohol.clear();
        cbLupulo.setValue(null);
        txtColor.clear();
        chkTieneGas.setSelected(false);
        chkEsRectificado.setSelected(false);
        chkEnviadoFrecuentemente.setSelected(false);
        txtAnoAnejamiento.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Alcohol alcohol) {
        return alcohol.getMarca() + " - " + alcohol.getNombre() + " (" + alcohol.getTipo() + ")";
    }

    private String formatearValor(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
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