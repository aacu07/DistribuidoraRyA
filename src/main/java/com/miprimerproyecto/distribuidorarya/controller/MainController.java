package com.miprimerproyecto.distribuidorarya.controller;

import com.miprimerproyecto.distribuidorarya.dao.AlcoholDAO;
import com.miprimerproyecto.distribuidorarya.dao.AlcoholDAOImpl;
import com.miprimerproyecto.distribuidorarya.dao.PersistenciaException;
import com.miprimerproyecto.distribuidorarya.model.Alcohol;
import com.miprimerproyecto.distribuidorarya.model.Cerveza;
import com.miprimerproyecto.distribuidorarya.model.Pisco;
import com.miprimerproyecto.distribuidorarya.model.Ron;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class MainController {

    private final AlcoholDAO dao = new AlcoholDAOImpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtNombre;
    @FXML private TextField txtMililitros;
    @FXML private TextField txtPorcentajeAlcohol;

    @FXML private ComboBox<String> cbLupulo;
    @FXML private TextField txtColor;
    @FXML private CheckBox chkTieneGas;
    @FXML private CheckBox chkEsRectificado;
    @FXML private TextField txtAnoAnejamiento;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Alcohol> tabla;
    @FXML private TableColumn<Alcohol, Integer> colId;
    @FXML private TableColumn<Alcohol, String> colTipo;
    @FXML private TableColumn<Alcohol, String> colMarca;
    @FXML private TableColumn<Alcohol, String> colNombre;
    @FXML private TableColumn<Alcohol, Integer> colMililitros;
    @FXML private TableColumn<Alcohol, Double> colPorcentaje;
    @FXML private TableColumn<Alcohol, String> colValor;

    @FXML private Label lblMensaje;

    private Alcohol alcoholEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Cerveza", "Pisco", "Ron"));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbLupulo.setItems(FXCollections.observableArrayList("Industrial", "Premium", "Elegido a mano"));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(obtenerTipo(c.getValue())));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colMililitros.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMililitros()));
        colPorcentaje.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPorcentaje_alcohol()));
        colValor.setCellValueFactory(c ->
                new SimpleStringProperty(formatearValor(calcularValor(c.getValue()))));

        tabla.setPlaceholder(new Label("No hay productos registrados en la Distribuidora R & A."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Alcohol producto;
        try {
            producto = crearProductoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (alcoholEnEdicion == null) {
                dao.insertar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                producto.setId(alcoholEnEdicion.getId());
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
        Alcohol seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        alcoholEnEdicion = seleccionado;
        cbTipo.setValue(obtenerTipo(seleccionado));
        cbTipo.setDisable(true);
        txtMarca.setText(seleccionado.getMarca());
        txtNombre.setText(seleccionado.getNombre());
        txtMililitros.setText(String.valueOf(seleccionado.getMililitros()));
        txtPorcentajeAlcohol.setText(String.valueOf(seleccionado.getPorcentaje_alcohol()));

        if (seleccionado instanceof Cerveza cerveza) {
            cbLupulo.setValue(cerveza.getLupulo());
            txtColor.setText(cerveza.getColor());
            chkTieneGas.setSelected(Boolean.TRUE.equals(cerveza.getTiene_gas()));
        } else if (seleccionado instanceof Pisco pisco) {
            chkEsRectificado.setSelected(Boolean.TRUE.equals(pisco.getEsRectificado()));
        } else if (seleccionado instanceof Ron ron) {
            txtAnoAnejamiento.setText(String.valueOf(ron.getAno_anejamiento()));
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
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Alcohol seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (alcoholEnEdicion != null && alcoholEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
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
            mostrarError("No hay una implementación de AlcoholDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Alcohol crearProductoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de alcohol.");
        }
        String marca = txtMarca.getText();
        String nombre = txtNombre.getText();
        int mililitros = leerEntero(txtMililitros.getText(), "Los mililitros deben ser un número entero.");
        double porcentaje = leerDouble(txtPorcentajeAlcohol.getText(), "El porcentaje de alcohol debe ser un número válido.");

        return switch (tipo) {
            case "Cerveza" -> new Cerveza(
                    marca,
                    nombre,
                    mililitros,
                    porcentaje,
                    cbLupulo.getValue(),
                    txtColor.getText(),
                    chkTieneGas.isSelected()
            );
            case "Pisco" -> new Pisco(
                    marca,
                    nombre,
                    mililitros,
                    porcentaje,
                    chkEsRectificado.isSelected()
            );
            case "Ron" -> new Ron(
                    marca,
                    nombre,
                    mililitros,
                    porcentaje,
                    leerEntero(txtAnoAnejamiento.getText(), "Los años de añejamiento deben ser un número entero.")
            );
            default -> throw new IllegalArgumentException("Tipo de alcohol no válido.");
        };
    }

    private String obtenerTipo(Alcohol alcohol) {
        if (alcohol instanceof Cerveza) return "Cerveza";
        if (alcohol instanceof Pisco) return "Pisco";
        if (alcohol instanceof Ron) return "Ron";
        return "Alcohol";
    }

    private double calcularValor(Alcohol alcohol) {
        if (alcohol instanceof Cerveza cerveza) {
            double valor = 1500.0;
            if (Boolean.FALSE.equals(cerveza.getTiene_gas())) {
                valor -= 1500.0 * 0.15;
            }
            if (cerveza.getLupulo() != null) {
                switch (cerveza.getLupulo().trim().toLowerCase()) {
                    case "industrial" -> valor += 1500.0 * 0.05;
                    case "premium" -> valor += 1500.0 * 0.10;
                    case "elegido a mano" -> valor += 1500.0 * 0.15;
                }
            }
            return valor;
        }
        if (alcohol instanceof Pisco pisco) {
            return Boolean.TRUE.equals(pisco.getEsRectificado()) ? 10000.0 : 9000.0;
        }
        if (alcohol instanceof Ron ron) {
            return 12000.0 + (12000.0 * 0.0001 * ron.getAno_anejamiento());
        }
        return 0.0;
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
    }

    private void limpiarFormulario() {
        alcoholEnEdicion = null;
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
        txtAnoAnejamiento.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Alcohol alcohol) {
        return alcohol.getMarca() + " - " + alcohol.getNombre() + " (" + obtenerTipo(alcohol) + ")";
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