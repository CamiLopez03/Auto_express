/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import MODELO.*;
import UTILIDADES.*;
import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Modality;

/**

 */
public class ControladorPrincipal implements Initializable {

    @FXML
    private Label tituloLabel;
    @FXML
    private TableView<Vehiculo> tablaVehiculos;
    @FXML
    private TableColumn<Vehiculo, Integer> colId;
    @FXML
    private TableColumn<Vehiculo, String> colPlaca;
    @FXML
    private TableColumn<Vehiculo, String> colMarca;
    @FXML
    private TableColumn<Vehiculo, String> colModelo;
    @FXML
    private TableColumn<Vehiculo, Integer> colAnio;
    @FXML
    private TableColumn<Vehiculo, Double> colPrecioCompra;
    @FXML
    private TableColumn<Vehiculo, Double> colPrecioVenta;
    @FXML
    private TableColumn<Vehiculo, Integer> colKilometraje;
    @FXML
    private TableColumn<Vehiculo, String> colEstado;
    @FXML
    private TableColumn<Vehiculo, String> colColor;
    @FXML
    private ComboBox<String> comboOrdenar;
    @FXML
    private TextField buscador;
    @FXML
    private Button btnExportar;

    private Gestor_vehiculoDAO gestorDAO;
    private ObservableList<Vehiculo> vehiculosObservable;
    private List<Vehiculo> vehiculosActuales;
    private Logica_Inventario logicaInventario;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gestorDAO = new Gestor_vehiculoDAO();
        configurarTabla();
        configurarComboOrdenar();
        cargarVehiculos();
        logicaInventario = new Logica_Inventario();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colPrecioCompra.setCellValueFactory(new PropertyValueFactory<>("precioCompra"));
        colPrecioVenta.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colKilometraje.setCellValueFactory(new PropertyValueFactory<>("kilometraje"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));

        colPrecioCompra.setCellFactory(column -> new TableCell<Vehiculo, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("$%,.0f", item));
                }
            }
        });

        colPrecioVenta.setCellFactory(column -> new TableCell<Vehiculo, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("$%,.0f", item));
                }
            }
        });

        colKilometraje.setCellFactory(column -> new TableCell<Vehiculo, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,d km", item));
                }
            }
        });
    }

    private void configurarComboOrdenar() {
        comboOrdenar.getItems().addAll(
                "Sin ordenar",
                "Precio: Mayor a Menor",
                "Precio: Menor a Mayor",
                "Año: Más reciente",
                "Año: Más antiguo",
                "Kilometraje: Menor a Mayor",
                "Kilometraje: Mayor a Menor",
                "Marca (A-Z)",
                "Estado: Disponibles primero",
                "Estado: Vendidos primero"
        );

        comboOrdenar.setOnAction(evt -> ordenarVehiculos());
    }

    @FXML
    private void ordenarVehiculos() {
        if (vehiculosActuales == null || vehiculosActuales.isEmpty()) {
            return;
        }

        String criterio = comboOrdenar.getValue();
        if (criterio == null) {
            return;
        }

        List<Vehiculo> vehiculosOrdenados = FXCollections.observableArrayList(vehiculosActuales);

        switch (criterio) {
            case "Precio: Mayor a Menor":
                vehiculosOrdenados.sort(Comparator.comparingDouble(Vehiculo::getPrecioVenta).reversed());
                break;
            case "Precio: Menor a Mayor":
                vehiculosOrdenados.sort(Comparator.comparingDouble(Vehiculo::getPrecioVenta));
                break;
            case "Año: Más reciente":
                vehiculosOrdenados.sort(Comparator.comparingInt(Vehiculo::getAnio).reversed());
                break;
            case "Año: Más antiguo":
                vehiculosOrdenados.sort(Comparator.comparingInt(Vehiculo::getAnio));
                break;
            case "Kilometraje: Menor a Mayor":
                vehiculosOrdenados.sort(Comparator.comparingInt(Vehiculo::getKilometraje));
                break;
            case "Kilometraje: Mayor a Menor":
                vehiculosOrdenados.sort(Comparator.comparingInt(Vehiculo::getKilometraje).reversed());
                break;
            case "Marca (A-Z)":
                vehiculosOrdenados.sort(Comparator.comparing(Vehiculo::getMarca));
                break;
            case "Estado: Disponibles primero":
                vehiculosOrdenados.sort((v1, v2) -> {
                    boolean v1Disponible = "Disponible".equalsIgnoreCase(v1.getEstado());
                    boolean v2Disponible = "Disponible".equalsIgnoreCase(v2.getEstado());
                    return Boolean.compare(v2Disponible, v1Disponible);
                });
                break;
            case "Estado: Vendidos primero":
                vehiculosOrdenados.sort((v1, v2) -> {
                    boolean v1Vendido = "Vendido".equalsIgnoreCase(v1.getEstado());
                    boolean v2Vendido = "Vendido".equalsIgnoreCase(v2.getEstado());
                    return Boolean.compare(v2Vendido, v1Vendido);
                });
                break;
            default:
                cargarVehiculos();
                return;
        }

        mostrarVehiculos(vehiculosOrdenados);
    }

    @FXML
    private void agregarVehiculo() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/agregar.fxml"));
            Parent root = loader.load();

            ControladorAgregarVehiculo controlador = loader.getController();
            controlador.setGestorDAO(gestorDAO);

            Stage stage = new Stage();
            controlador.setStage(stage);

            stage.setTitle("Agregar Vehículo");
            stage.setScene(new Scene(root, 800, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controlador.isGuardadoExitoso()) {
                cargarVehiculos();
                actualizarTitulo();
                NotificacionesFX.mostrarExito("Vehículo agregado correctamente", "Éxito");
            }

        } catch (Exception e) {
            NotificacionesFX.mostrarError("No se pudo abrir la ventana de agregar vehículo: " + e.getMessage(), "Error");
        }
    }

    @FXML
    private void editarVehiculo() {
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VISTA/Editar.fxml"));
            Parent root = loader.load();

            ControladorEditarVehiculo controlador = loader.getController();
            controlador.setVehiculo(vehiculo);
            controlador.setGestorDAO(gestorDAO);

            controlador.setOnVehiculoActualizado(() -> {
                tablaVehiculos.refresh();
                actualizarTitulo();
                cargarVehiculos();
            });

            Stage stage = new Stage();
            controlador.setStage(stage);

            stage.setTitle("Editar Vehículo - " + vehiculo.getPlaca());
            stage.setScene(new Scene(root, 800, 600));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            if (controlador.isActualizadoExitoso()) {
                cargarVehiculos();
                NotificacionesFX.mostrarExito("Vehículo actualizado correctamente", "Éxito");
            }

        } catch (Exception e) {
            NotificacionesFX.mostrarError("No se pudo abrir la ventana de editar vehículo: " + e.getMessage(), "Error");
        }
    }

    @FXML
    private void eliminarVehiculo() {
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) {
            return;
        }

        if (NotificacionesFX.confirmar(
                "¿Está seguro que desea eliminar el vehículo?\n\n"
                + "Marca: " + vehiculo.getMarca() + "\n"
                + "Modelo: " + vehiculo.getModelo() + "\n"
                + "Placa: " + vehiculo.getPlaca() + "\n\n"
                + "Esta acción no se puede deshacer.",
                "Confirmar eliminación")) {

            if (gestorDAO.eliminar(vehiculo.getId())) {
                NotificacionesFX.mostrarExito("Vehículo eliminado exitosamente", "Éxito");
                actualizarTitulo();
                cargarVehiculos();
                UTILIDADES.ObservableInventario.getInstance().notificarCambioVehiculo();
            } else {
                NotificacionesFX.mostrarError("Error al eliminar el vehículo", "Error");
            }
        }
    }

    @FXML
    private void marcarComoVendido() {
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) {
            return;
        }

        if (vehiculo.isVendido()) {
            NotificacionesFX.mostrarError("Este vehículo ya está marcado como vendido", "Ya vendido");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Marcar como Vendido");
        dialog.setHeaderText("Información del Nuevo Propietario");
        dialog.setContentText("Nombre del nuevo propietario:");

        dialog.showAndWait().ifPresent(nuevoPropietario -> {
            if (nuevoPropietario.trim().isEmpty()) {
                NotificacionesFX.mostrarError("Debe ingresar el nombre del nuevo propietario", "Error");
                return;
            }

            mostrarVentanaDatosPago(vehiculo, nuevoPropietario.trim());
        });
    }

    @FXML
    private void verDetalles() {
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) {
            return;
        }

        StringBuilder detalles = new StringBuilder();
        detalles.append("═══════════════════════════════════\n");
        detalles.append("       DETALLES DEL VEHÍCULO\n");
        detalles.append("═══════════════════════════════════\n\n");

        detalles.append("ID: ").append(vehiculo.getId()).append("\n");
        detalles.append("Placa: ").append(vehiculo.getPlaca()).append("\n\n");
        detalles.append("Marca: ").append(vehiculo.getMarca()).append("\n");
        detalles.append("Modelo: ").append(vehiculo.getModelo()).append("\n");
        detalles.append("Año: ").append(vehiculo.getAnio()).append("\n");
        detalles.append("Color: ").append(vehiculo.getColor()).append("\n\n");

        detalles.append("Kilometraje: ").append(String.format("%,d", vehiculo.getKilometraje())).append(" km\n");
        detalles.append("Estado: ").append(vehiculo.getEstado()).append("\n\n");
        detalles.append("Precio Compra: $").append(String.format("%,.0f", vehiculo.getPrecioCompra())).append("\n");
        detalles.append("Precio Venta: $").append(String.format("%,.0f", vehiculo.getPrecioVenta())).append("\n");
        detalles.append("Ganancia Potencial: $").append(String.format("%,.0f", vehiculo.calcularGanancia())).append("\n\n");

        if (vehiculo.isVendido()) {
            detalles.append("✓ VENDIDO\n");
        }

        if (vehiculo.getDescripcion() != null && !vehiculo.getDescripcion().isEmpty()) {
            detalles.append("\nDescripción:\n").append(vehiculo.getDescripcion()).append("\n");
        }

        if (vehiculo.getNotas() != null && !vehiculo.getNotas().isEmpty()) {
            detalles.append("\nNotas:\n").append(vehiculo.getNotas()).append("\n");
        }

        detalles.append("\n═══════════════════════════════════");

        TextArea textArea = new TextArea(detalles.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detalles del Vehículo");
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(textArea);
        alert.getDialogPane().setPrefSize(400, 500);
        alert.showAndWait();
    }

    @FXML
    private void abrirCatalogo() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VISTA/Catalogo.fxml"));
            Parent root = loader.load();

            ControladorCatalogo controlador = loader.getController();

            Stage stage = new Stage();
            controlador.setStage(stage);

            stage.setScene(new Scene(root, 1000, 700));
            stage.show();

        } catch (Exception e) {
            NotificacionesFX.mostrarError("No se pudo abrir el catálogo: " + e.getMessage(), "Error");
        }
    }

    @FXML
    private void copiarRutaImagen() {
        Vehiculo vehiculo = obtenerVehiculoSeleccionado();
        if (vehiculo == null) {
            return;
        }

        if (vehiculo.getRutaImagenes() != null && !vehiculo.getRutaImagenes().isEmpty()) {
            String primeraImagen = vehiculo.getListaImagenes().get(0);
            UTILIDADES.GestorImagenesFX.copiarRutaImagenAlPortapapeles(primeraImagen);
            NotificacionesFX.mostrarExito("Ruta de imagen copiada al portapapeles", "Éxito");
        } else {
            NotificacionesFX.mostrarError("Este vehículo no tiene imágenes", "Error");
        }
    }

    @FXML
    private void exportarPDF() {
        List<Vehiculo> vehiculos = gestorDAO.obtenerTodos();

        if (vehiculos.isEmpty()) {
            NotificacionesFX.mostrarError("No hay vehículos para exportar", "Lista vacía");
            return;
        }

        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar Inventario General");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Archivos HTML", "*.html")
            );

            String nombreSugerido = "inventario_general_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html";
            fileChooser.setInitialFileName(nombreSugerido);

            File archivo = fileChooser.showSaveDialog(btnExportar.getScene().getWindow());

            if (archivo != null) {
                if (Exportador.exportar(
                        Exportador.TipoExportacion.INVENTARIO_GENERAL,
                        vehiculos,
                        archivo.getAbsolutePath())) {

                    NotificacionesFX.mostrarExito("Inventario exportado a:\n" + archivo.getAbsolutePath(), "Éxito");
                }
            }
        } catch (Exception e) {
            NotificacionesFX.mostrarError("Error al exportar: " + e.getMessage(), "Error");
        }
    }

    @FXML
    private void buscarVehiculos() {
        String textoBusqueda = buscador.getText().trim();

        if (textoBusqueda.isEmpty()) {
            cargarVehiculos();
            return;
        }

        List<Vehiculo> resultados = gestorDAO.buscar(textoBusqueda);

        if (resultados.isEmpty()) {
            NotificacionesFX.mostrarError("No se encontraron vehículos con: " + textoBusqueda, "Sin resultados");
            return;
        }

        mostrarVehiculos(resultados);
    }

    @FXML
    private void limpiarBusqueda() {
        buscador.setText("");
        cargarVehiculos();
    }

    private void cargarVehiculos() {
        vehiculosActuales = gestorDAO.obtenerTodos();
        mostrarVehiculos(vehiculosActuales);
    }

    private void mostrarVehiculos(List<Vehiculo> vehiculos) {
        vehiculosObservable = FXCollections.observableArrayList(vehiculos);
        tablaVehiculos.setItems(vehiculosObservable);
        actualizarTitulo();
    }

    private void actualizarTitulo() {
        int total = gestorDAO.contarTotal();
        int disponibles = gestorDAO.contarDisponibles();
        tituloLabel.setText(String.format("INVENTARIO DE VEHÍCULOS - Total: %d | Disponibles: %d", total, disponibles));
    }

    private Vehiculo obtenerVehiculoSeleccionado() {
        Vehiculo vehiculo = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (vehiculo == null) {
            NotificacionesFX.mostrarError("Por favor, seleccione un vehículo de la tabla", "Ningún vehículo seleccionado");
            return null;
        }
        return vehiculo;
    }

    public void recargarTabla() {
        cargarVehiculos();
    }

    private void mostrarVentanaDatosPago(Vehiculo vehiculo, String nombreCliente) {
        Stage ventanaPago = new Stage();
        ventanaPago.setTitle("💳 Datos de Venta");

        ventanaPago.initModality(Modality.WINDOW_MODAL);
        ventanaPago.initOwner(tablaVehiculos.getScene().getWindow());

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 1;");

        Label titulo = new Label("💳 Registrar Venta");
        titulo.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox infoVehiculo = new HBox(15);
        infoVehiculo.setStyle("-fx-padding: 10; -fx-background-color: #f8f9fa; -fx-border-radius: 8;");

        VBox info1 = new VBox(3);
        info1.getChildren().addAll(
                new Label(vehiculo.getMarca() + " " + vehiculo.getModelo()),
                new Label("Placa: " + vehiculo.getPlaca())
        );

        VBox info2 = new VBox(3);
        info2.getChildren().addAll(
                new Label("$" + String.format("%,.0f", vehiculo.getPrecioVenta())),
                new Label(vehiculo.getAnio() + " • " + vehiculo.getColor())
        );

        infoVehiculo.getChildren().addAll(info1, info2);

        VBox propietarios = new VBox(8);
        propietarios.setStyle("-fx-padding: 12; -fx-background-color: #e8f4f8; -fx-border-radius: 8;");

        Label tituloPropietarios = new Label("👥 DATOS DE PROPIETARIOS");
        tituloPropietarios.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #2c3e50;");

        Label lblPropAnterior = new Label("Propietario Anterior:");
        TextField txtPropAnterior = new TextField();
        txtPropAnterior.setPromptText("Nombre del propietario anterior");

        Label lblPropNuevo = new Label("Propietario Nuevo:");
        TextField txtPropNuevo = new TextField();
        txtPropNuevo.setText(nombreCliente);
        txtPropNuevo.setPromptText("Nombre del nuevo propietario");

        propietarios.getChildren().addAll(tituloPropietarios, lblPropAnterior, txtPropAnterior, lblPropNuevo, txtPropNuevo);

        VBox datosCliente = new VBox(8);
        datosCliente.setStyle("-fx-padding: 12; -fx-background-color: #fff3cd; -fx-border-radius: 8;");

        Label tituloCliente = new Label("📞 CONTACTO");
        tituloCliente.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #856404;");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Teléfono del cliente");

        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email (opcional)");

        datosCliente.getChildren().addAll(tituloCliente, txtTelefono, txtEmail);

        VBox metodosPago = new VBox(8);
        metodosPago.setStyle("-fx-padding: 12; -fx-background-color: #f4ecf7; -fx-border-radius: 8;");

        Label tituloMetodos = new Label("💳 MÉTODOS DE PAGO");
        tituloMetodos.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #6c3483;");

        HBox checkboxes = new HBox(10);
        CheckBox cbEfectivo = new CheckBox("Efectivo");
        cbEfectivo.setSelected(true);
        CheckBox cbTransferencia = new CheckBox("Transferencia");
        cbTransferencia.setSelected(true);

        checkboxes.getChildren().addAll(cbEfectivo, cbTransferencia);

        Label lblAnticipo = new Label("Anticipo:");
        Slider sliderAnticipo = new Slider(0, 100, 50);
        sliderAnticipo.setShowTickLabels(true);
        sliderAnticipo.setShowTickMarks(true);
        sliderAnticipo.setMajorTickUnit(50);
        sliderAnticipo.setPrefWidth(200);

        Label lblValorAnticipo = new Label("50% - $" + String.format("%,.0f", vehiculo.getPrecioVenta() * 0.5));
        sliderAnticipo.valueProperty().addListener((obs, oldVal, newVal) -> {
            int porcentaje = newVal.intValue();
            double valor = vehiculo.getPrecioVenta() * (porcentaje / 100.0);
            lblValorAnticipo.setText(porcentaje + "% - $" + String.format("%,.0f", valor));
        });

        metodosPago.getChildren().addAll(tituloMetodos, checkboxes, lblAnticipo, sliderAnticipo, lblValorAnticipo);

        HBox botones = new HBox(15);
        botones.setAlignment(javafx.geometry.Pos.CENTER);

        Button btnCancelar = new Button("❌ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");

        Button btnConfirmar = new Button("✅ Confirmar Venta");
        btnConfirmar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");

        btnCancelar.setOnAction(e -> ventanaPago.close());

        btnConfirmar.setOnAction(e -> {
            if (txtPropAnterior.getText().trim().isEmpty()) {
                NotificacionesFX.mostrarError("Ingrese el propietario anterior", "Error");
                txtPropAnterior.requestFocus();
                return;
            }

            if (txtPropNuevo.getText().trim().isEmpty()) {
                NotificacionesFX.mostrarError("Ingrese el nuevo propietario", "Error");
                txtPropNuevo.requestFocus();
                return;
            }

            if (txtTelefono.getText().trim().isEmpty()) {
                NotificacionesFX.mostrarError("Ingrese el teléfono", "Error");
                txtTelefono.requestFocus();
                return;
            }

            ventanaPago.close();
            mostrarComprobanteVenta(vehiculo, txtPropAnterior.getText(), txtPropNuevo.getText(),
                    txtTelefono.getText(), txtEmail.getText(),
                    cbEfectivo.isSelected(), cbTransferencia.isSelected(),
                    sliderAnticipo.getValue());
        });

        botones.getChildren().addAll(btnCancelar, btnConfirmar);

        root.getChildren().addAll(
                titulo,
                infoVehiculo,
                propietarios,
                datosCliente,
                metodosPago,
                botones
        );

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setPadding(new Insets(10));
        scrollPane.setStyle("-fx-background: white; -fx-border-color: white;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Scene scene = new Scene(scrollPane, 500, 600);
        ventanaPago.setScene(scene);
        ventanaPago.setResizable(true);

        ventanaPago.showAndWait();
    }

    private void mostrarComprobanteVenta(Vehiculo vehiculo, String propietarioAnterior, String propietarioNuevo,
            String telefono, String email, boolean efectivo, boolean transferencia,
            double anticipo) {
        Stage ventana = new Stage();
        ventana.setTitle("🎉 Comprobante de Venta");

        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.initOwner(tablaVehiculos.getScene().getWindow());

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 1;");

        Label titulo = new Label("🎉 Venta Registrada");
        titulo.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        VBox infoVehiculo = new VBox(8);
        infoVehiculo.setStyle("-fx-padding: 12; -fx-background-color: #f8f9fa; -fx-border-radius: 8;");

        Label tituloVehiculo = new Label("🚗 VEHÍCULO");
        tituloVehiculo.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        HBox detallesVehiculo = new HBox(15);
        VBox col1 = new VBox(3);
        col1.getChildren().addAll(
                new Label(vehiculo.getMarca() + " " + vehiculo.getModelo()),
                new Label("Placa: " + vehiculo.getPlaca())
        );

        VBox col2 = new VBox(3);
        col2.getChildren().addAll(
                new Label("Año: " + vehiculo.getAnio()),
                new Label("Color: " + vehiculo.getColor())
        );

        detallesVehiculo.getChildren().addAll(col1, col2);

        Label lblPrecio = new Label("Precio: $" + String.format("%,.0f", vehiculo.getPrecioVenta()));
        lblPrecio.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");

        infoVehiculo.getChildren().addAll(tituloVehiculo, detallesVehiculo, lblPrecio);

        VBox transferenciaPropiedad = new VBox(8);
        transferenciaPropiedad.setStyle("-fx-padding: 12; -fx-background-color: #e8f4f8; -fx-border-radius: 8;");

        Label tituloTransferencia = new Label("🔄 TRANSFERENCIA DE PROPIEDAD");
        tituloTransferencia.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        VBox propietarios = new VBox(5);
        propietarios.getChildren().addAll(
                new Label("De: " + propietarioAnterior),
                new Label("A: " + propietarioNuevo)
        );

        transferenciaPropiedad.getChildren().addAll(tituloTransferencia, propietarios);

        VBox datosContacto = new VBox(5);
        datosContacto.setStyle("-fx-padding: 12; -fx-background-color: #fff3cd; -fx-border-radius: 8;");

        Label tituloContacto = new Label("📞 CONTACTO");
        tituloContacto.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        VBox contacto = new VBox(3);
        contacto.getChildren().addAll(
                new Label("Tel: " + telefono),
                new Label("Email: " + (email.isEmpty() ? "No registrado" : email))
        );

        datosContacto.getChildren().addAll(tituloContacto, contacto);

        VBox resumenPago = new VBox(8);
        resumenPago.setStyle("-fx-padding: 12; -fx-background-color: #d5eddb; -fx-border-radius: 8;");

        Label tituloPago = new Label("💰 RESUMEN DE PAGO");
        tituloPago.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        double valorAnticipo = vehiculo.getPrecioVenta() * (anticipo / 100.0);
        double saldoPendiente = vehiculo.getPrecioVenta() - valorAnticipo;

        VBox detallesPago = new VBox(3);
        detallesPago.getChildren().addAll(
                new Label("Métodos: " + (efectivo ? "Efectivo " : "") + (transferencia ? "Transferencia" : "")),
                new Label("Anticipo: " + (int) anticipo + "% - $" + String.format("%,.0f", valorAnticipo)),
                new Label("Saldo: $" + String.format("%,.0f", saldoPendiente))
        );

        resumenPago.getChildren().addAll(tituloPago, detallesPago);

        HBox botones = new HBox(15);
        botones.setAlignment(javafx.geometry.Pos.CENTER);

        Button btnImprimir = new Button("📄 Exportar PDF");
        btnImprimir.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");

        Button btnCerrar = new Button("✅ Cerrar");
        btnCerrar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16;");

        btnImprimir.setOnAction(e -> {
            exportarComprobanteAHTML(vehiculo, propietarioAnterior, propietarioNuevo,
                    telefono, email, efectivo, transferencia,
                    anticipo, valorAnticipo, saldoPendiente);
        });

        btnCerrar.setOnAction(e -> {
            String formaPago = (efectivo ? "Efectivo" : "") + (transferencia ? " Transferencia" : "");
            if (logicaInventario.marcarComoVendido(vehiculo.getId(), formaPago, propietarioNuevo)) {
                vehiculo.setVendido(true);
                vehiculo.setEstado("Vendido");
                tablaVehiculos.refresh();
                actualizarTitulo();
                NotificacionesFX.mostrarExito("Venta registrada correctamente", "Éxito");
            } else {
                NotificacionesFX.mostrarError("Error al registrar la venta", "Error");
            }
            ventana.close();
        });

        botones.getChildren().addAll(btnImprimir, btnCerrar);

        root.getChildren().addAll(
                titulo,
                infoVehiculo,
                transferenciaPropiedad,
                datosContacto,
                resumenPago,
                botones
        );

        ScrollPane scrollPaneComprobante = new ScrollPane();
        scrollPaneComprobante.setContent(root);
        scrollPaneComprobante.setFitToWidth(true);
        scrollPaneComprobante.setPadding(new Insets(10));
        scrollPaneComprobante.setStyle("-fx-background: white; -fx-border-color: white;");
        scrollPaneComprobante.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPaneComprobante.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Scene scene = new Scene(scrollPaneComprobante, 450, 550);
        ventana.setScene(scene);
        ventana.setResizable(true);

        ventana.show();
    }

    private void exportarComprobanteAHTML(Vehiculo vehiculo, String propietarioAnterior, String propietarioNuevo,
            String telefono, String email, boolean efectivo, boolean transferencia,
            double anticipo, double valorAnticipo, double saldoPendiente) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar comprobante como HTML");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Archivos HTML", "*.html")
            );

            String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HHmmss"));
            String nombreArchivo = "Comprobante_Venta_" + vehiculo.getPlaca() + "_"
                    + java.time.LocalDate.now().toString() + "_" + timestamp + ".html";
            fileChooser.setInitialFileName(nombreArchivo);

            File file = fileChooser.showSaveDialog(tablaVehiculos.getScene().getWindow());

            if (file != null) {
                Object[] datosComprobante = {
                    vehiculo, propietarioAnterior, propietarioNuevo, telefono, email,
                    efectivo, transferencia, anticipo, valorAnticipo, saldoPendiente
                };

                if (Exportador.exportar(
                        Exportador.TipoExportacion.COMPROBANTE_VENTA,
                        datosComprobante,
                        file.getAbsolutePath())) {

                    NotificacionesFX.mostrarExito("Comprobante exportado como HTML", "Éxito");

                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("HTML Exportado");
                    alert.setHeaderText("Comprobante guardado exitosamente");
                    alert.setContentText("¿Desea abrir el archivo HTML en el navegador?\n\nRecuerde: Si no ve los cambios, presione Ctrl+F5");

                    if (alert.showAndWait().get() == ButtonType.OK) {
                        java.awt.Desktop.getDesktop().open(file);
                    }
                } else {
                    NotificacionesFX.mostrarError("Error al exportar el comprobante", "Error");
                }
            }
        } catch (Exception ex) {
            NotificacionesFX.mostrarError("Error al exportar HTML: " + ex.getMessage(), "Error");
        }
    }

    @FXML
    private void abrirReportes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VISTA/Reportes.fxml"));
            Parent root = loader.load();

            ControladorReportes controlador = loader.getController();

            Stage reportesStage = new Stage();
            reportesStage.setTitle("📊 Reportes y Estadísticas - AutoExpress");
            reportesStage.setScene(new Scene(root, 1200, 800));
            reportesStage.setResizable(true);

            reportesStage.initModality(Modality.WINDOW_MODAL);
            reportesStage.initOwner(tablaVehiculos.getScene().getWindow());

            controlador.setStage(reportesStage);

            reportesStage.show();

        } catch (Exception e) {
            NotificacionesFX.mostrarError("No se pudo abrir la ventana de reportes: " + e.getMessage(), "Error");
        }
    }
}
