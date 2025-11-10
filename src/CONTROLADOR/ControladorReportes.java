/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import MODELO.*;
import UTILIDADES.*;
import java.io.File;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import javafx.stage.FileChooser;

/**

 */
public class ControladorReportes implements Initializable {

// Componentes FXML - ACTUALIZADOS con los nuevos nombres
    @FXML
    private Label lblValorInventario, lblTotalVehiculos;
    @FXML
    private Label lblUtilidadTotal, lblPorcentajeUtilidad; // Cambiado de lblGananciaTotal
    @FXML
    private Label lblVendidos, lblPorcentajeVendidos;
    @FXML
    private Label lblDisponibles, lblPorcentajeDisponibles;

    @FXML
    private PieChart chartEstado;
    @FXML
    private BarChart<String, Number> chartVentasMensuales;
    @FXML
    private TableView<Vehiculo> tablaRentables;

    @FXML
    private DatePicker datePickerInicio, datePickerFin;
    @FXML
    private Button btnActualizar, btnExportar, btnCerrar, btnFiltrar, btnLimpiarFiltro;

    // Variables
    private Gestor_vehiculoDAO gestorDAO;
    private Gestor_TransaccionesDAO transaccionDAO;
    private Stage stage;
    private List<Vehiculo> todosLosVehiculos;
    private List<Transacciones> todasLasTransacciones;

    private List<Vehiculo> todosLosVehiculosBackup;
    private List<Transacciones> todasLasTransaccionesBackup;
    private boolean filtroActivo = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gestorDAO = new Gestor_vehiculoDAO();
        transaccionDAO = new Gestor_TransaccionesDAO();

        configurarTablaRentables();
        cargarDatos();
        configurarEventos();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void configurarTablaRentables() {
        // Configurar columnas de la tabla - ACTUALIZADO con nuevos nombres
        TableColumn<Vehiculo, String> colMarca = new TableColumn<>("Marca");
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));

        TableColumn<Vehiculo, String> colModelo = new TableColumn<>("Modelo");
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));

        // Cambiado de "Ganancia" a "Utilidad"
        TableColumn<Vehiculo, Double> colUtilidad = new TableColumn<>("Utilidad");
        colUtilidad.setCellValueFactory(cellData -> {
            Vehiculo v = cellData.getValue();
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(v.calcularGanancia());
        });
        colUtilidad.setCellFactory(column -> new TableCell<Vehiculo, Double>() {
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

        // Cambiado de "% Ganancia" a "% Utilidad"
        TableColumn<Vehiculo, Double> colPorcentaje = new TableColumn<>("% Utilidad");
        colPorcentaje.setCellValueFactory(cellData -> {
            Vehiculo v = cellData.getValue();
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(v.calcularPorcentajeGanancia());
        });
        colPorcentaje.setCellFactory(column -> new TableCell<Vehiculo, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f%%", item));
                }
            }
        });

        TableColumn<Vehiculo, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tablaRentables.getColumns().setAll(colMarca, colModelo, colUtilidad, colPorcentaje, colEstado);
    }

    private void configurarEventos() {
        btnActualizar.setOnAction(e -> cargarDatos());
        btnExportar.setOnAction(e -> exportarReporte());
        btnCerrar.setOnAction(e -> cerrar());
        btnFiltrar.setOnAction(e -> aplicarFiltro());
        btnLimpiarFiltro.setOnAction(e -> limpiarFiltro());
    }

    private void cargarDatos() {
        try {
            todosLosVehiculos = gestorDAO.obtenerTodos();
            todasLasTransacciones = transaccionDAO.obtenerTodas();

            // ✅ GUARDAR BACKUP para el filtrado
            todosLosVehiculosBackup = new ArrayList<>(todosLosVehiculos);
            todasLasTransaccionesBackup = new ArrayList<>(todasLasTransacciones);

            // DEBUG TEMPORAL
            System.out.println("=== DEBUG BASE DE DATOS ===");
            System.out.println("Total vehículos: " + todosLosVehiculos.size());
            System.out.println("Total transacciones: " + todasLasTransacciones.size());

            // ✅ SOLUCIÓN TEMPORAL: Si no hay transacciones, crearlas
            if (todasLasTransacciones.isEmpty()) {
                System.out.println("🔄 No hay transacciones, creando automáticamente...");
                crearTransaccionesParaDatosExistentes();
                // Recargar transacciones después de crearlas
                todasLasTransacciones = transaccionDAO.obtenerTodas();
                // Actualizar backup
                todasLasTransaccionesBackup = new ArrayList<>(todasLasTransacciones);
                System.out.println("Transacciones después de creación: " + todasLasTransacciones.size());
            }

            long ventas = todasLasTransacciones.stream()
                    .filter(t -> "VENTA".equals(t.getTipo()))
                    .count();
            long compras = todasLasTransacciones.stream()
                    .filter(t -> "COMPRA".equals(t.getTipo()))
                    .count();
            System.out.println("Transacciones VENTA: " + ventas);
            System.out.println("Transacciones COMPRA: " + compras);

            long vehiculosVendidos = todosLosVehiculos.stream()
                    .filter(Vehiculo::isVendido)
                    .count();
            System.out.println("Vehículos vendidos: " + vehiculosVendidos);
            System.out.println("===========================");

            calcularEstadisticas();
            generarGraficos();
            cargarTablaRentables();

        } catch (Exception e) {
            System.err.println("❌ Error al cargar datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void calcularEstadisticas() {
        if (todosLosVehiculos == null) {
            return;
        }

        // Totales
        int totalVehiculos = todosLosVehiculos.size();
        long vendidos = todosLosVehiculos.stream().filter(Vehiculo::isVendido).count();
        long disponibles = totalVehiculos - vendidos;

        // Valor del inventario (solo disponibles)
        double valorInventario = todosLosVehiculos.stream()
                .filter(v -> !v.isVendido())
                .mapToDouble(Vehiculo::getPrecioVenta)
                .sum();

        // Ganancias de transacciones de venta
        double utilidadTotal = 0;
        double inversionTotal = 0;

        if (todasLasTransacciones != null) {
            utilidadTotal = todasLasTransacciones.stream()
                    .filter(t -> t.getTipo() != null && t.getTipo().equals("VENTA"))
                    .mapToDouble(t -> t.getGanancia() != null ? t.getGanancia() : 0)
                    .sum();

            inversionTotal = todasLasTransacciones.stream()
                    .filter(t -> t.getTipo() != null && t.getTipo().equals("COMPRA"))
                    .mapToDouble(t -> t.getMonto() != null ? t.getMonto() : 0)
                    .sum();
        }

        double porcentajeUtilidad = inversionTotal > 0 ? (utilidadTotal / inversionTotal) * 100 : 0;

        // ✅ AGREGAR INDICADOR DE FILTRO EN LOS LABELS
        String indicadorFiltro = filtroActivo ? " ⏰" : "";

        // Actualizar labels
        lblValorInventario.setText(String.format("$%,.0f", valorInventario));
        lblTotalVehiculos.setText(totalVehiculos + " vehículos" + indicadorFiltro);
        lblUtilidadTotal.setText(String.format("$%,.0f", utilidadTotal));
        lblPorcentajeUtilidad.setText(String.format("%.1f%%", porcentajeUtilidad) + indicadorFiltro);
        lblVendidos.setText(String.valueOf(vendidos));
        lblPorcentajeVendidos.setText(String.format("%.1f%%", totalVehiculos > 0 ? (vendidos * 100.0 / totalVehiculos) : 0));
        lblDisponibles.setText(String.valueOf(disponibles));
        lblPorcentajeDisponibles.setText(String.format("%.1f%%", totalVehiculos > 0 ? (disponibles * 100.0 / totalVehiculos) : 0));
    }

    private void generarGraficos() {
        generarGraficoEstados();
        generarGraficoVentasMensuales();
    }

    private void generarGraficoEstados() {
        if (todosLosVehiculos == null || todosLosVehiculos.isEmpty()) {
            chartEstado.setData(FXCollections.observableArrayList(
                    new PieChart.Data("Sin datos", 1)
            ));
            return;
        }

        Map<String, Long> conteoEstados = todosLosVehiculos.stream()
                .collect(Collectors.groupingBy(Vehiculo::getEstado, Collectors.counting()));

        ObservableList<PieChart.Data> datosPie = FXCollections.observableArrayList();
        conteoEstados.forEach((estado, count) -> {
            datosPie.add(new PieChart.Data(estado + " (" + count + ")", count));
        });

        chartEstado.setData(datosPie);
        chartEstado.setTitle("Distribución por Estado (" + todosLosVehiculos.size() + " vehículos)");
    }

    private void generarGraficoVentasMensuales() {
        chartVentasMensuales.getData().clear();

        if (todasLasTransacciones == null || todasLasTransacciones.isEmpty()) {
            // Mostrar datos de ejemplo si no hay transacciones
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            String nombreSerie = filtroActivo ? "Sin datos en el periodo" : "Sin datos";
            series.setName(nombreSerie);
            series.getData().add(new XYChart.Data<>("No hay ventas", 0));
            chartVentasMensuales.getData().add(series);
            return;
        }

        // Agrupar ventas por mes
        Map<String, Double> ventasPorMes = todasLasTransacciones.stream()
                .filter(t -> t.getTipo() != null && t.getTipo().equals("VENTA"))
                .collect(Collectors.groupingBy(
                        t -> t.getFecha().format(DateTimeFormatter.ofPattern("MM/yyyy")),
                        Collectors.summingDouble(t -> t.getMonto() != null ? t.getMonto() : 0)
                ));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        String nombreSerie = filtroActivo ? "Ventas Mensuales (Filtrado)" : "Ventas Mensuales";
        series.setName(nombreSerie);

        // Ordenar por mes y año
        ventasPorMes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                });

        chartVentasMensuales.getData().add(series);

        // ✅ Actualizar título del gráfico si hay filtro
        if (filtroActivo) {
            chartVentasMensuales.setTitle("Ventas Mensuales (Datos Filtrados)");
        } else {
            chartVentasMensuales.setTitle("Ventas Mensuales");
        }
    }

    private void cargarTablaRentables() {
        if (todosLosVehiculos == null || todosLosVehiculos.isEmpty()) {
            tablaRentables.setItems(FXCollections.observableArrayList());
            return;
        }

        // Ordenar por ganancia descendente y tomar top 10
        List<Vehiculo> rentables = todosLosVehiculos.stream()
                .sorted((v1, v2) -> Double.compare(v2.calcularGanancia(), v1.calcularGanancia()))
                .limit(10)
                .collect(Collectors.toList());

        tablaRentables.setItems(FXCollections.observableArrayList(rentables));
    }

    private void limpiarFiltro() {
        datePickerInicio.setValue(null);
        datePickerFin.setValue(null);

        if (filtroActivo) {
            // ✅ Restaurar datos originales
            todasLasTransacciones = new ArrayList<>(todasLasTransaccionesBackup);
            todosLosVehiculos = new ArrayList<>(todosLosVehiculosBackup);
            filtroActivo = false;

            calcularEstadisticas();
            generarGraficos();
            cargarTablaRentables();

            NotificacionesFX.mostrarExito("Filtro limpiado - Mostrando todos los datos", "Éxito");
        } else {
            NotificacionesFX.mostrarExito("Filtro limpiado", "Éxito");
        }
    }

    private void exportarReporte() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar Reporte Completo");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Archivos HTML", "*.html")
            );

            String nombreSugerido = "reporte_completo_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html";
            fileChooser.setInitialFileName(nombreSugerido);

            File archivo = fileChooser.showSaveDialog(
                    stage != null ? stage : btnExportar.getScene().getWindow()
            );

            if (archivo != null) {
                Object[] datos = {todosLosVehiculos, todasLasTransacciones};

                if (Exportador.exportar(
                        Exportador.TipoExportacion.REPORTE_COMPLETO,
                        datos,
                        archivo.getAbsolutePath())) {

                    NotificacionesFX.mostrarExito("Reporte exportado exitosamente a:\n" + archivo.getAbsolutePath(), "Éxito");
                } else {
                    NotificacionesFX.mostrarError("Error al exportar el reporte", "Error");
                }
            }
        } catch (Exception e) {
            NotificacionesFX.mostrarError("Error al exportar: " + e.getMessage(), "Error");
            e.printStackTrace();
        }
    }


// Método para exportar comprobante de venta
    public void exportarComprobanteVenta(Vehiculo vehiculo, String propietarioAnterior, String propietarioNuevo,
            String telefono, String email, boolean efectivo, boolean transferencia,
            double anticipo, double valorAnticipo, double saldoPendiente) {
        try {
            String nombreArchivo = "comprobante_" + vehiculo.getPlaca() + "_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html";

            Object[] datos = {vehiculo, propietarioAnterior, propietarioNuevo, telefono, email,
                efectivo, transferencia, anticipo, valorAnticipo, saldoPendiente};

            if (Exportador.exportar(
                    Exportador.TipoExportacion.COMPROBANTE_VENTA,
                    datos,
                    nombreArchivo)) {

                NotificacionesFX.mostrarExito("Comprobante generado: " + nombreArchivo, "Éxito");
            }
        } catch (Exception e) {
            NotificacionesFX.mostrarError("Error al generar comprobante: " + e.getMessage(), "Error");
        }
    }

    private void crearTransaccionesParaDatosExistentes() {
        try {
            Gestor_TransaccionesDAO transaccionDAO = new Gestor_TransaccionesDAO();
            int transaccionesCreadas = 0;

            for (Vehiculo vehiculo : todosLosVehiculos) {
                // Crear transacción de COMPRA para todos los vehículos
                Transacciones compra = new Transacciones();
                compra.setIdVehiculo(vehiculo.getId());
                compra.setTipo("COMPRA");
                compra.setFecha(vehiculo.getFechaIngreso());
                compra.setMonto(vehiculo.getPrecioCompra());
                compra.setGanancia(0.0);
                compra.setDescripcion("Compra inicial: " + vehiculo.getMarca() + " " + vehiculo.getModelo());
                compra.setClienteProveedor("Proveedor");

                if (transaccionDAO.insertar(compra) > 0) {
                    transaccionesCreadas++;
                }

                // Crear transacción de VENTA para vehículos vendidos
                if (vehiculo.isVendido() && vehiculo.getFechaVenta() != null) {
                    Transacciones venta = new Transacciones();
                    venta.setIdVehiculo(vehiculo.getId());
                    venta.setTipo("VENTA");
                    venta.setFecha(vehiculo.getFechaVenta());
                    venta.setMonto(vehiculo.getPrecioVenta());
                    venta.setGanancia(vehiculo.calcularGanancia());
                    venta.setDescripcion("Venta: " + vehiculo.getMarca() + " " + vehiculo.getModelo());
                    venta.setClienteProveedor("Cliente");

                    if (transaccionDAO.insertar(venta) > 0) {
                        transaccionesCreadas++;
                    }
                }
            }

            System.out.println("✅ Transacciones creadas: " + transaccionesCreadas);

        } catch (Exception e) {
            System.err.println("❌ Error al crear transacciones: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void aplicarFiltro() {
        LocalDate inicio = datePickerInicio.getValue();
        LocalDate fin = datePickerFin.getValue();

        if (inicio == null || fin == null) {
            NotificacionesFX.mostrarError("Seleccione ambas fechas para filtrar", "Error");
            return;
        }

        if (inicio.isAfter(fin)) {
            NotificacionesFX.mostrarError("La fecha de inicio no puede ser mayor a la fecha fin", "Error");
            return;
        }

        try {
            // Convertir LocalDate a LocalDateTime
            LocalDateTime fechaInicio = inicio.atStartOfDay();
            LocalDateTime fechaFin = fin.atTime(23, 59, 59);

            System.out.println("🔍 Aplicando filtro: " + fechaInicio + " a " + fechaFin);

            // ✅ 1. Filtrar transacciones por fecha
            List<Transacciones> transaccionesFiltradas = transaccionDAO.obtenerPorRangoFechas(fechaInicio, fechaFin);

            // ✅ 2. Obtener IDs de vehículos que tienen transacciones en el periodo
            Set<Integer> idsVehiculosEnPeriodo = transaccionesFiltradas.stream()
                    .map(Transacciones::getIdVehiculo)
                    .collect(Collectors.toSet());

            // ✅ 3. Filtrar vehículos que tienen transacciones en el periodo
            List<Vehiculo> vehiculosFiltrados = todosLosVehiculosBackup.stream()
                    .filter(v -> idsVehiculosEnPeriodo.contains(v.getId()))
                    .collect(Collectors.toList());

            // ✅ 4. Actualizar datos con filtro
            todasLasTransacciones = transaccionesFiltradas;
            todosLosVehiculos = vehiculosFiltrados;
            filtroActivo = true;

            // ✅ 5. Actualizar UI
            calcularEstadisticas();
            generarGraficos();
            cargarTablaRentables();

            // ✅ 6. Mostrar resumen del filtro
            String mensaje = String.format(
                    "Filtro aplicado:\n%s a %s\n\n"
                    + "📊 Resultados:\n"
                    + "• Transacciones: %d\n"
                    + "• Vehículos: %d\n"
                    + "• Ventas: %d\n"
                    + "• Compras: %d",
                    inicio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    fin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    transaccionesFiltradas.size(),
                    vehiculosFiltrados.size(),
                    transaccionesFiltradas.stream().filter(t -> "VENTA".equals(t.getTipo())).count(),
                    transaccionesFiltradas.stream().filter(t -> "COMPRA".equals(t.getTipo())).count()
            );

            NotificacionesFX.mostrarExito(mensaje, "Filtro Aplicado");

        } catch (Exception e) {
            System.err.println("❌ Error al aplicar filtro: " + e.getMessage());
            e.printStackTrace();
            NotificacionesFX.mostrarError("Error al aplicar el filtro: " + e.getMessage(), "Error");
        }
    }

    private void actualizarEstadisticasConFiltro(List<Transacciones> transaccionesFiltradas) {
        if (transaccionesFiltradas == null || transaccionesFiltradas.isEmpty()) {
            // Si no hay transacciones en el filtro, mostrar ceros
            lblUtilidadTotal.setText("$0");
            lblPorcentajeUtilidad.setText("0%");
            return;
        }

        double utilidadTotal = transaccionesFiltradas.stream()
                .filter(t -> "VENTA".equals(t.getTipo()))
                .mapToDouble(t -> t.getGanancia() != null ? t.getGanancia() : 0)
                .sum();

        double inversionTotal = transaccionesFiltradas.stream()
                .filter(t -> "COMPRA".equals(t.getTipo()))
                .mapToDouble(t -> t.getMonto() != null ? t.getMonto() : 0)
                .sum();

        double porcentajeUtilidad = inversionTotal > 0 ? (utilidadTotal / inversionTotal) * 100 : 0;

        lblUtilidadTotal.setText(String.format("$%,.0f", utilidadTotal));
        lblPorcentajeUtilidad.setText(String.format("%.1f%%", porcentajeUtilidad));

        actualizarGraficoVentasFiltrado(transaccionesFiltradas);
    }

    private void actualizarGraficoVentasFiltrado(List<Transacciones> transaccionesFiltradas) {
        chartVentasMensuales.getData().clear();

        if (transaccionesFiltradas.isEmpty()) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Sin datos en el periodo");
            series.getData().add(new XYChart.Data<>("No hay ventas", 0));
            chartVentasMensuales.getData().add(series);
            return;
        }

        // Agrupar ventas filtradas por mes
        Map<String, Double> ventasPorMes = transaccionesFiltradas.stream()
                .filter(t -> t.getTipo() != null && t.getTipo().equals("VENTA"))
                .collect(Collectors.groupingBy(
                        t -> t.getFecha().format(DateTimeFormatter.ofPattern("MM/yyyy")),
                        Collectors.summingDouble(t -> t.getMonto() != null ? t.getMonto() : 0)
                ));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Ventas Mensuales (Filtrado)");

        ventasPorMes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                });

        chartVentasMensuales.getData().add(series);
    }

    private void cerrar() {
        if (stage != null) {
            stage.close();
        }
    }
}
