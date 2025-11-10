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
import javafx.stage.FileChooser;
import java.net.URL;
import java.util.*;
import java.io.File;
import javafx.fxml.Initializable;

/**

 */
public class ControladorEditarVehiculo implements Initializable {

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
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<String> cmbTipoVehiculo;
    @FXML
    private ComboBox<String> cmbCombustible;
    @FXML
    private ComboBox<String> cmbTransmision;
    @FXML
    private CheckBox chkDestacado;
    @FXML
    private CheckBox chkPromocion;
    @FXML
    private Label lblGanancia;
    @FXML
    private Label lblContadorImagenes;
    @FXML
    private Label lblIdVehiculo;

    private Gestor_vehiculoDAO gestorDAO;
    private Stage stage;
    private Vehiculo vehiculo;
    private List<File> archivosImagenes;
    private boolean actualizadoExitoso = false;
    private Runnable onVehiculoActualizadoCallback;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        archivosImagenes = new ArrayList<>();
        configurarCombos();
        configurarEventos();
        configurarValidaciones();
    }

    public void setOnVehiculoActualizado(Runnable callback) {
        this.onVehiculoActualizadoCallback = callback;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
        cargarDatosVehiculo();
    }

    public void setGestorDAO(Gestor_vehiculoDAO gestorDAO) {
        this.gestorDAO = gestorDAO;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public boolean isActualizadoExitoso() {
        return actualizadoExitoso;
    }

    private void configurarCombos() {
        cmbEstado.getItems().addAll(
                "Disponible", "Reservado", "En Reparación", "Nuevo", "Usado", "Vendido"
        );
    }

    private void configurarEventos() {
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

    private void cargarDatosVehiculo() {
        if (vehiculo != null) {
            lblIdVehiculo.setText("ID: " + vehiculo.getId());
            txtPlaca.setText(vehiculo.getPlaca());
            txtMarca.setText(vehiculo.getMarca());
            txtModelo.setText(vehiculo.getModelo());
            txtAnio.setText(String.valueOf(vehiculo.getAnio()));
            txtColor.setText(vehiculo.getColor());
            txtKilometraje.setText(String.valueOf(vehiculo.getKilometraje()));
            txtPrecioCompra.setText(String.valueOf(vehiculo.getPrecioCompra()));
            txtPrecioVenta.setText(String.valueOf(vehiculo.getPrecioVenta()));
            txtDescripcion.setText(vehiculo.getDescripcion());
            txtNotas.setText(vehiculo.getNotas());
            cmbEstado.setValue(vehiculo.getEstado());
            vehiculo.setVendido("Vendido".equals(vehiculo.getEstado()));
            actualizarContadorImagenesExistentes();
        }
    }

    private void actualizarContadorImagenesExistentes() {
        if (vehiculo != null && vehiculo.getRutaImagenes() != null) {
            int cantidadImagenes = vehiculo.getListaImagenes().size();
            lblContadorImagenes.setText(cantidadImagenes + " imágenes existentes");
        } else {
            lblContadorImagenes.setText("0 imágenes existentes");
        }
    }

    @FXML
    private void seleccionarImagenes() {
        File archivoSeleccionado = GestorImagenesFX.seleccionarImagenes(stage).get(0);
        if (archivoSeleccionado != null) {
            archivosImagenes.clear();
            archivosImagenes.add(archivoSeleccionado);
            actualizarContadorImagenes();
            NotificacionesFX.mostrarExito("Imagen seleccionada: " + archivoSeleccionado.getName(), "Imagen");
        }
    }

    private void actualizarContadorImagenes() {
        int existentes = vehiculo != null && vehiculo.getRutaImagenes() != null
                ? vehiculo.getListaImagenes().size() : 0;
        int nuevas = archivosImagenes.size();
        lblContadorImagenes.setText(existentes + " existentes + " + nuevas + " nuevas");
    }

    @FXML
    private void actualizarVehiculo() {
        if (!validarCampos()) {
            return;
        }
        try {
            actualizarVehiculoDesdeFormulario();
            if (!archivosImagenes.isEmpty()) {
                eliminarImagenesAnteriores();
                List<String> nuevasRutas = GestorImagenesFX.guardarImagenesParaVehiculo(
                        List.of(archivosImagenes.get(0)),
                        vehiculo.getId()
                );
                if (!nuevasRutas.isEmpty()) {
                    vehiculo.setRutaImagenes(nuevasRutas.get(0));
                }
            }
            if (gestorDAO.actualizar(vehiculo)) {
                actualizadoExitoso = true;
                if (onVehiculoActualizadoCallback != null) {
                    onVehiculoActualizadoCallback.run();
                }
                NotificacionesFX.mostrarExito("Vehículo actualizado correctamente", "Éxito");
                stage.close();
            } else {
                NotificacionesFX.mostrarError("Error al actualizar el vehículo", "Error");
            }
        } catch (Exception e) {
            NotificacionesFX.mostrarError("Error inesperado: " + e.getMessage(), "Error");
        }
    }

    private void eliminarImagenesAnteriores() {
        if (vehiculo == null || vehiculo.getRutaImagenes() == null) {
            return;
        }
        try {
            List<String> rutasAnteriores = vehiculo.getListaImagenes();
            for (String ruta : rutasAnteriores) {
                File archivo = new File(ruta);
                if (archivo.exists()) {
                    archivo.delete();
                    File miniatura = new File(archivo.getParent(), "thumb_" + archivo.getName());
                    if (miniatura.exists()) {
                        miniatura.delete();
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void actualizarVehiculoDesdeFormulario() {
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
    }

    private boolean validarCampos() {
        if (txtPlaca.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("La placa es obligatoria", "Campo requerido");
            txtPlaca.requestFocus();
            return false;
        }
        if (txtMarca.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("La marca es obligatoria", "Campo requerido");
            txtMarca.requestFocus();
            return false;
        }
        if (txtModelo.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("El modelo es obligatorio", "Campo requerido");
            txtModelo.requestFocus();
            return false;
        }
        if (txtAnio.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("El año es obligatorio", "Campo requerido");
            txtAnio.requestFocus();
            return false;
        }
        if (txtPrecioCompra.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("El precio de compra es obligatorio", "Campo requerido");
            txtPrecioCompra.requestFocus();
            return false;
        }
        if (txtPrecioVenta.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("El precio de venta es obligatorio", "Campo requerido");
            txtPrecioVenta.requestFocus();
            return false;
        }
        if (txtKilometraje.getText().trim().isEmpty()) {
            NotificacionesFX.mostrarError("El kilometraje es obligatorio", "Campo requerido");
            txtKilometraje.requestFocus();
            return false;
        }
        String nuevoEstado = cmbEstado.getValue();
        vehiculo.setEstado(nuevoEstado);
        vehiculo.setVendido("Vendido".equals(nuevoEstado));
        vehiculo.setDescripcion(txtDescripcion.getText().trim());
        vehiculo.setNotas(txtNotas.getText().trim());
        return true;
    }

    @FXML
    private void limpiarCambios() {
        cargarDatosVehiculo();
        archivosImagenes.clear();
        actualizarContadorImagenes();
    }

    @FXML
    private void cancelar() {
        if (NotificacionesFX.confirmar(
                "¿Está seguro que desea cancelar?\nLos cambios no guardados se perderán.",
                "Confirmar cancelación")) {
            stage.close();
        }
    }
}
