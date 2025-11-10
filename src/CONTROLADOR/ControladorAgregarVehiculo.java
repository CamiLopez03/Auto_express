/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import MODELO.*;
import UTILIDADES.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.util.*;
import java.io.File;
import javafx.fxml.Initializable;
import javafx.stage.FileChooser;

/**

 */
public class ControladorAgregarVehiculo implements Initializable {

    // Campos del formulario
    @FXML
    private TextField txtPlaca;
    @FXML
    private TextField txtMarca;
    @FXML
    private TextField txtModelo;
    @FXML
    private TextField txtAnio;
    @FXML
    private TextField txtColor;
    @FXML
    private TextField txtKilometraje;
    @FXML
    private TextField txtPrecioCompra;
    @FXML
    private TextField txtPrecioVenta;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextArea txtNotas;
    @FXML
    private TextField txtRutaImagen;

    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private Label lblGanancia;

    // Variables de instancia
    private Gestor_vehiculoDAO gestorDAO;
    private Stage stage;
    private List<File> archivosImagenes;
    private boolean guardadoExitoso = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gestorDAO = new Gestor_vehiculoDAO();
        archivosImagenes = new ArrayList<>();
        configurarCombos();
        configurarEventos();
        configurarValidaciones();
    }

    public void setGestorDAO(Gestor_vehiculoDAO gestorDAO) {
        this.gestorDAO = gestorDAO;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void configurarCombos() {
        // Estados
        cmbEstado.getItems().addAll("Disponible", "Reservado", "En Reparación", "Nuevo", "Usado");
        cmbEstado.setValue("Disponible");
    }

    private void configurarEventos() {
        // Auto-mayúsculas en placa
        txtPlaca.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtPlaca.setText(newVal.toUpperCase());
            }
        });
    }

    private void configurarValidaciones() {
        configurarCampoNumerico(txtAnio);
        configurarCampoNumerico(txtKilometraje);
        configurarCampoDecimal(txtPrecioCompra);
        configurarCampoDecimal(txtPrecioVenta);
    }

    private void configurarCampoNumerico(TextField field) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                field.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });
    }

    private void configurarCampoDecimal(TextField field) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*(\\.\\d*)?")) {
                field.setText(oldVal);
            }
        });
    }

    @FXML
    private void seleccionarImagen() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Imagen del Vehículo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File archivoSeleccionado = fileChooser.showOpenDialog(stage);
        if (archivoSeleccionado != null) {
            txtRutaImagen.setText(archivoSeleccionado.getAbsolutePath());
        }
    }

    @FXML
    private void guardarVehiculo() {
        if (!validarCampos()) {
            return;
        }

        try {
            Logica_Inventario logicaInventario = new Logica_Inventario();
            Vehiculo vehiculo = crearVehiculoDesdeFormulario();

            int id = logicaInventario.registrarVehiculo(vehiculo);

            if (id > 0) {
                guardadoExitoso = true;
                mostrarAlerta("Éxito",
                        "✓ Vehículo agregado exitosamente\n\n"
                        + "ID: " + id + "\n"
                        + "Placa: " + vehiculo.getPlaca() + "\n"
                        + "Marca: " + vehiculo.getMarca() + " " + vehiculo.getModelo(),
                        Alert.AlertType.INFORMATION);

                ButtonType respuesta = mostrarConfirmacion("Agregar otro",
                        "¿Desea agregar otro vehículo?");

                if (respuesta == ButtonType.YES) {
                    limpiarCampos();
                } else {
                    stage.close();
                }
                UTILIDADES.ObservableInventario.getInstance().notificarCambioVehiculo();
            } else {
                mostrarAlerta("Error",
                        "✗ Error al agregar el vehículo\n\nVerifique que la placa no esté duplicada.",
                        Alert.AlertType.ERROR);
            }

        } catch (IllegalArgumentException e) {
            mostrarAlerta("Error de validación",
                    "✗ " + e.getMessage(),
                    Alert.AlertType.ERROR);
        } catch (Exception e) {
            mostrarAlerta("Error",
                    "✗ Error inesperado: " + e.getMessage(),
                    Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private Vehiculo crearVehiculoDesdeFormulario() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPlaca(txtPlaca.getText().trim().toUpperCase());
        vehiculo.setMarca(txtMarca.getText().trim());
        vehiculo.setModelo(txtModelo.getText().trim());
        vehiculo.setAnio(Integer.parseInt(txtAnio.getText().trim()));
        vehiculo.setColor(txtColor.getText().trim());
        vehiculo.setPrecioCompra(Double.parseDouble(txtPrecioCompra.getText().trim()));
        vehiculo.setPrecioVenta(Double.parseDouble(txtPrecioVenta.getText().trim()));
        vehiculo.setKilometraje(Integer.parseInt(txtKilometraje.getText().trim()));
        vehiculo.setEstado(cmbEstado.getValue());
        vehiculo.setDescripcion(txtDescripcion.getText().trim());
        vehiculo.setNotas(txtNotas.getText().trim());

        if (!txtRutaImagen.getText().trim().isEmpty()) {
            vehiculo.setRutaImagenes(txtRutaImagen.getText().trim());
        }

        return vehiculo;
    }

    private boolean validarCampos() {
        if (txtPlaca.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "La placa es obligatoria", Alert.AlertType.WARNING);
            txtPlaca.requestFocus();
            return false;
        }

        if (txtMarca.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "La marca es obligatoria", Alert.AlertType.WARNING);
            txtMarca.requestFocus();
            return false;
        }

        if (txtModelo.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "El modelo es obligatorio", Alert.AlertType.WARNING);
            txtModelo.requestFocus();
            return false;
        }

        if (txtAnio.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "El año es obligatorio", Alert.AlertType.WARNING);
            txtAnio.requestFocus();
            return false;
        }

        if (txtPrecioCompra.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "El precio de compra es obligatorio", Alert.AlertType.WARNING);
            txtPrecioCompra.requestFocus();
            return false;
        }

        if (txtPrecioVenta.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "El precio de venta es obligatorio", Alert.AlertType.WARNING);
            txtPrecioVenta.requestFocus();
            return false;
        }
    
    double precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
    double precioVenta = Double.parseDouble(txtPrecioVenta.getText().trim());

    if (precioCompra > precioVenta) {
        mostrarAlerta("Validación de precios",
                "El precio de compra no puede ser mayor que el precio de venta.",
                Alert.AlertType.WARNING);
        txtPrecioCompra.requestFocus();
        return false;
    }

        if (txtKilometraje.getText().trim().isEmpty()) {
            mostrarAlerta("Campo requerido", "El kilometraje es obligatorio", Alert.AlertType.WARNING);
            txtKilometraje.requestFocus();
            return false;
        }

        return true;
        
    }
    

    @FXML
    private void limpiarCampos() {
        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtAnio.setText("");
        txtColor.setText("");
        txtKilometraje.setText("");
        txtPrecioCompra.setText("");
        txtPrecioVenta.setText("");
        txtDescripcion.setText("");
        txtNotas.setText("");
        txtRutaImagen.setText("");
        cmbEstado.setValue("Disponible");
        txtPlaca.requestFocus();
    }

    @FXML
    private void cancelar() {
        ButtonType confirmacion = mostrarConfirmacion("Confirmar cancelación",
                "¿Está seguro que desea cancelar?\nLos datos no guardados se perderán.");

        if (confirmacion == ButtonType.YES) {
            stage.close();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private ButtonType mostrarConfirmacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        return alert.showAndWait().orElse(ButtonType.CANCEL);
    }
}
