/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import MODELO.*;
import UTILIDADES.*;
import UTILIDADES.ObservableInventario.InventarioObserver;
import java.io.File;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;

/**

 */
public class ControladorCatalogo implements Initializable {

    @FXML
    private Label lblTitulo;
    @FXML
    private FlowPane flowVehiculos;
    @FXML
    private ScrollPane scrollVehiculos;
    @FXML
    private Button btnActualizar;
    @FXML
    private Button btnExportar;
    @FXML
    private Button btnCerrar;

    private Stage stage;
    private Gestor_vehiculoDAO gestorDAO;
    private List<Vehiculo> todosLosVehiculos;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.gestorDAO = new Gestor_vehiculoDAO();
        cargarTodosLosVehiculos();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * Carga TODOS los vehículos de la base de datos
     */
    private void cargarTodosLosVehiculos() {
        try {
            todosLosVehiculos = gestorDAO.obtenerTodos();
            mostrarVehiculosEnCatalogo();

        } catch (Exception e) {
            System.err.println("Error al cargar vehículos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Muestra todos los vehículos en el catálogo
     */
    private void mostrarVehiculosEnCatalogo() {
        if (flowVehiculos == null) {
            return;
        }

        flowVehiculos.getChildren().clear();

        if (todosLosVehiculos == null || todosLosVehiculos.isEmpty()) {
            Label lblSinVehiculos = new Label("No hay vehículos en el inventario");
            lblSinVehiculos.setStyle("-fx-font-size: 18px; -fx-text-fill: #7f8c8d; -fx-padding: 40px;");
            flowVehiculos.getChildren().add(lblSinVehiculos);
            return;
        }

        if (lblTitulo != null) {
            lblTitulo.setText("CATALOGO GENERAL - " + todosLosVehiculos.size() + " VEHICULOS");
        }

        for (Vehiculo vehiculo : todosLosVehiculos) {
            try {
                VBox tarjetaVehiculo = crearTarjetaVehiculo(vehiculo);
                flowVehiculos.getChildren().add(tarjetaVehiculo);
            } catch (Exception e) {
                System.err.println("Error al crear tarjeta para vehículo: " + vehiculo.getPlaca());
                e.printStackTrace();
            }
        }
    }

    /**
     * Crea una tarjeta visual para cada vehículo
     */
    private VBox crearTarjetaVehiculo(Vehiculo vehiculo) {
        VBox tarjeta = new VBox(10);
        tarjeta.setStyle("-fx-padding: 15px; -fx-background-color: #ffffff; -fx-border-color: #bdc3c7; "
                + "-fx-border-radius: 10px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        tarjeta.setPrefWidth(300);
        tarjeta.setMaxWidth(300);

        try {
            ImageView imageView = new ImageView();
            imageView.setFitWidth(270);
            imageView.setFitHeight(180);
            imageView.setPreserveRatio(true);
            imageView.setStyle("-fx-border-radius: 5px;");

            if (vehiculo.getRutaImagenes() != null && !vehiculo.getRutaImagenes().isEmpty()) {
                List<String> imagenes = vehiculo.getListaImagenes();
                if (!imagenes.isEmpty()) {
                    Image imagen = GestorImagenesFX.cargarMiniaturaFX(imagenes.get(0));
                    if (imagen != null) {
                        imageView.setImage(imagen);
                    }
                }
            }

            if (imageView.getImage() == null) {
                Label lblSinImagen = new Label("🚗 Sin imagen");
                lblSinImagen.setStyle("-fx-font-size: 14px; -fx-text-fill: #95a5a6; -fx-padding: 20px;");
                lblSinImagen.setPrefSize(270, 180);
                lblSinImagen.setAlignment(Pos.CENTER);
                tarjeta.getChildren().add(lblSinImagen);
            } else {
                tarjeta.getChildren().add(imageView);
            }

            Label lblMarcaModelo = new Label(vehiculo.getMarca() + " " + vehiculo.getModelo());
            lblMarcaModelo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            Label lblPlaca = new Label("📍 " + vehiculo.getPlaca());
            lblPlaca.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");

            Label lblAnioColor = new Label("📅 " + vehiculo.getAnio() + " • 🎨 " + vehiculo.getColor());
            lblAnioColor.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

            Label lblPrecio = new Label("💰 $" + String.format("%,.0f", vehiculo.getPrecioVenta()));
            lblPrecio.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

            HBox estadoBox = new HBox(5);
            estadoBox.setAlignment(Pos.CENTER_LEFT);

            Label lblEstado = new Label(vehiculo.getEstado());
            String colorEstado = obtenerColorEstado(vehiculo.getEstado());
            lblEstado.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + colorEstado + "; "
                    + "-fx-padding: 3px 8px; -fx-background-color: " + colorEstado + "20; -fx-background-radius: 10px;");

            if (vehiculo.isDestacado()) {
                Label lblDestacado = new Label("⭐");
                lblDestacado.setStyle("-fx-font-size: 14px;");
                estadoBox.getChildren().add(lblDestacado);
            }

            estadoBox.getChildren().add(lblEstado);

            Label lblKilometraje = new Label("📊 " + String.format("%,d", vehiculo.getKilometraje()) + " km");
            lblKilometraje.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

            Label lblGanancia = new Label("💵 Ganancia: $" + String.format("%,.0f", vehiculo.calcularGanancia()));
            lblGanancia.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

            HBox botonesBox = new HBox(10);
            botonesBox.setAlignment(Pos.CENTER);

            Button btnVerDetalles = new Button("Ver");
            btnVerDetalles.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px; "
                    + "-fx-padding: 5px 10px;");
            btnVerDetalles.setOnAction(e -> mostrarDetallesCompletos(vehiculo));

            Button btnCopiarInfo = new Button("Copiar");
            btnCopiarInfo.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 11px; "
                    + "-fx-padding: 5px 10px;");
            btnCopiarInfo.setOnAction(e -> copiarInformacionVehiculo(vehiculo));

            botonesBox.getChildren().addAll(btnVerDetalles, btnCopiarInfo);

            tarjeta.getChildren().addAll(
                    lblMarcaModelo,
                    lblPlaca,
                    lblAnioColor,
                    lblPrecio,
                    estadoBox,
                    lblKilometraje,
                    lblGanancia,
                    botonesBox
            );

        } catch (Exception e) {
            System.err.println("Error al crear tarjeta para: " + vehiculo.getPlaca());
            Label lblError = new Label("Error al cargar vehículo: " + vehiculo.getPlaca());
            lblError.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
            tarjeta.getChildren().add(lblError);
        }

        return tarjeta;
    }

    /**
     * Obtiene el color según el estado del vehículo
     */
    private String obtenerColorEstado(String estado) {
        switch (estado.toUpperCase()) {
            case "DISPONIBLE":
                return "#27ae60";
            case "VENDIDO":
                return "#e74c3c";
            case "RESERVADO":
                return "#f39c12";
            case "EN REPARACIÓN":
                return "#3498db";
            case "NUEVO":
                return "#9b59b6";
            default:
                return "#95a5a6";
        }
    }

    /**
     * Muestra los detalles completos de un vehículo
     */
    private void mostrarDetallesCompletos(Vehiculo vehiculo) {
        StringBuilder detalles = new StringBuilder();
        detalles.append("DETALLES COMPLETOS - ").append(vehiculo.getPlaca()).append("\n\n");

        detalles.append("Marca: ").append(vehiculo.getMarca()).append("\n");
        detalles.append("Modelo: ").append(vehiculo.getModelo()).append("\n");
        detalles.append("Año: ").append(vehiculo.getAnio()).append("\n");
        detalles.append("Color: ").append(vehiculo.getColor()).append("\n");
        detalles.append("Placa: ").append(vehiculo.getPlaca()).append("\n\n");

        detalles.append("Precio Venta: $").append(String.format("%,.0f", vehiculo.getPrecioVenta())).append("\n");
        detalles.append("Precio Compra: $").append(String.format("%,.0f", vehiculo.getPrecioCompra())).append("\n");
        detalles.append("Ganancia: $").append(String.format("%,.0f", vehiculo.calcularGanancia())).append("\n");
        detalles.append("Kilometraje: ").append(String.format("%,d", vehiculo.getKilometraje())).append(" km\n\n");

        detalles.append("Estado: ").append(vehiculo.getEstado()).append("\n");

        if (vehiculo.getDescripcion() != null && !vehiculo.getDescripcion().isEmpty()) {
            detalles.append("\nDescripción:\n").append(vehiculo.getDescripcion());
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detalles - " + vehiculo.getPlaca());
        alert.setHeaderText(vehiculo.getMarca() + " " + vehiculo.getModelo());
        alert.setContentText(detalles.toString());
        alert.showAndWait();
    }

    /**
     * Copia información básica del vehículo al portapapeles
     */
    private void copiarInformacionVehiculo(Vehiculo vehiculo) {
        String info = vehiculo.getMarca() + " " + vehiculo.getModelo() + " - "
                + vehiculo.getPlaca() + " - $" + String.format("%,.0f", vehiculo.getPrecioVenta());

        java.awt.Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(new java.awt.datatransfer.StringSelection(info), null);

        NotificacionesFX.mostrarExito("Información copiada al portapapeles", "Éxito");
    }

    @FXML
    private void actualizarCatalogo() {
        cargarTodosLosVehiculos();
        NotificacionesFX.mostrarExito("Catálogo actualizado", "Éxito");
    }

    @FXML
    private void exportar() {
        if (todosLosVehiculos == null || todosLosVehiculos.isEmpty()) {
            NotificacionesFX.mostrarError("No hay vehículos para exportar", "Error");
            return;
        }

        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar Catálogo de Vehículos");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Archivos HTML", "*.html")
            );

            String nombreSugerido = "catalogo_vehiculos_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html";
            fileChooser.setInitialFileName(nombreSugerido);

            File archivo = fileChooser.showSaveDialog(btnExportar.getScene().getWindow());

            if (archivo != null) {
                if (Exportador.exportar(
                        Exportador.TipoExportacion.CATALOGO_VEHICULOS,
                        todosLosVehiculos,
                        archivo.getAbsolutePath())) {

                    NotificacionesFX.mostrarExito("Catálogo exportado exitosamente", "Exportación Completada");
                }
            }
        } catch (Exception e) {
            NotificacionesFX.mostrarError("Error al exportar: " + e.getMessage(), "Error");
        }
    }

    @FXML
    private void cerrar() {
        if (stage != null) {
            stage.close();
        }
    }
}
