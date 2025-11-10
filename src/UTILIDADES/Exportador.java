/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UTILIDADES;

import MODELO.*;
import MODELO.Vehiculo;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author fredd
 */
public class Exportador {

    public enum TipoExportacion {
        REPORTE_COMPLETO,
        CATALOGO_VEHICULOS,
        COMPROBANTE_VENTA,
        INVENTARIO_GENERAL
    }

    public static boolean exportar(TipoExportacion tipo, Object datos, String nombreArchivo) {
        try {
            String contenido = "";

            switch (tipo) {
                case REPORTE_COMPLETO:
                    Object[] datosArray = (Object[]) datos;
                    List<Vehiculo> vehiculos = (List<Vehiculo>) datosArray[0];
                    List<Transacciones> transacciones = (List<Transacciones>) datosArray[1];
                    contenido = generarReporteCompleto(vehiculos, transacciones);
                    break;
                case CATALOGO_VEHICULOS:
                    contenido = generarCatalogoVehiculos((List<Vehiculo>) datos);
                    break;
                case COMPROBANTE_VENTA:
                    contenido = generarComprobanteVenta((Object[]) datos);
                    break;
                case INVENTARIO_GENERAL:
                    contenido = generarInventarioGeneral((List<Vehiculo>) datos);
                    break;
            }

            guardarArchivo(contenido, nombreArchivo);
            return true;

        } catch (Exception e) {
            System.err.println("Error en exportación: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private static String generarReporteCompleto(List<Vehiculo> vehiculos, List<Transacciones> transacciones) {
        int totalVehiculos = vehiculos.size();
        long vendidos = vehiculos.stream().filter(Vehiculo::isVendido).count();
        long disponibles = totalVehiculos - vendidos;
        double valorInventario = vehiculos.stream()
                .filter(v -> !v.isVendido())
                .mapToDouble(Vehiculo::getPrecioVenta)
                .sum();

        double utilidadTotal = transacciones.stream()
                .filter(t -> "VENTA".equals(t.getTipo()))
                .mapToDouble(t -> t.getGanancia() != null ? t.getGanancia() : 0)
                .sum();

        return generarHTMLBase("REPORTE COMPLETO DEL SISTEMA")
                .append(generarSeccionEstadisticas(totalVehiculos, vendidos, disponibles, valorInventario, utilidadTotal))
                .append(generarSeccionVehiculosRentables(vehiculos))
                .append(generarSeccionInventarioCompleto(vehiculos))
                .append(generarPiePagina())
                .toString();
    }

    private static String generarComprobanteVenta(Object[] datos) {
        Vehiculo vehiculo = (Vehiculo) datos[0];
        String propietarioAnterior = (String) datos[1];
        String propietarioNuevo = (String) datos[2];
        String telefono = (String) datos[3];
        String email = (String) datos[4];
        boolean efectivo = (boolean) datos[5];
        boolean transferencia = (boolean) datos[6];
        double anticipo = (double) datos[7];
        double valorAnticipo = (double) datos[8];
        double saldoPendiente = (double) datos[9];

        return generarComprobanteHTML(vehiculo, propietarioAnterior, propietarioNuevo,
                telefono, email, efectivo, transferencia,
                anticipo, valorAnticipo, saldoPendiente);
    }

    private static StringBuilder generarHTMLBase(String titulo) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n")
                .append("<html lang='es'>\n")
                .append("<head>\n")
                .append("    <meta charset='UTF-8'>\n")
                .append("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n")
                .append("    <title>").append(titulo).append("</title>\n")
                .append("    <style>\n")
                .append("        * { margin: 0; padding: 0; box-sizing: border-box; }\n")
                .append("        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; background: #f8f9fa; padding: 20px; }\n")
                .append("        .container { max-width: 1200px; margin: 0 auto; background: white; border-radius: 10px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); overflow: hidden; }\n")
                .append("        .header { background: linear-gradient(135deg, #2c3e50, #3498db); color: white; padding: 30px; text-align: center; }\n")
                .append("        .header h1 { font-size: 2.2em; margin-bottom: 10px; }\n")
                .append("        .fecha { text-align: right; padding: 15px 30px; background: #ecf0f1; color: #7f8c8d; }\n")
                .append("        .section { margin: 20px; padding: 25px; border-radius: 8px; border-left: 4px solid #3498db; background: #f8f9fa; }\n")
                .append("        .section h2 { color: #2c3e50; margin-bottom: 15px; border-bottom: 2px solid #3498db; padding-bottom: 8px; }\n")
                .append("        .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin: 20px 0; }\n")
                .append("        .stat-card { background: white; padding: 20px; border-radius: 8px; text-align: center; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }\n")
                .append("        .stat-value { font-size: 1.8em; font-weight: bold; margin: 10px 0; }\n")
                .append("        .inventory { color: #27ae60; }\n")
                .append("        .profit { color: #e74c3c; }\n")
                .append("        .sold { color: #3498db; }\n")
                .append("        table { width: 100%; border-collapse: collapse; margin: 15px 0; background: white; }\n")
                .append("        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }\n")
                .append("        th { background: #3498db; color: white; }\n")
                .append("        tr:nth-child(even) { background: #f2f2f2; }\n")
                .append("        .footer { text-align: center; padding: 20px; background: #ecf0f1; color: #7f8c8d; margin-top: 30px; }\n")
                .append("    </style>\n")
                .append("</head>\n")
                .append("<body>\n")
                .append("    <div class='container'>\n")
                .append("        <div class='header'>\n")
                .append("            <h1>").append(titulo).append("</h1>\n")
                .append("            <p>Sistema de Gestión de Vehículos</p>\n")
                .append("        </div>\n")
                .append("        <div class='fecha'>\n")
                .append("            Generado: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n")
                .append("        </div>\n");
        return html;
    }

    private static StringBuilder generarSeccionEstadisticas(int totalVehiculos, long vendidos, long disponibles,
            double valorInventario, double utilidadTotal) {
        StringBuilder html = new StringBuilder();
        html.append("    <div class='section'>\n")
                .append("        <h2>📊 ESTADÍSTICAS GENERALES</h2>\n")
                .append("        <div class='stats-grid'>\n")
                .append("            <div class='stat-card'>\n")
                .append("                <h3>VALOR INVENTARIO</h3>\n")
                .append("                <div class='stat-value inventory'>$").append(String.format("%,.0f", valorInventario)).append("</div>\n")
                .append("                <p>").append(totalVehiculos).append(" vehículos</p>\n")
                .append("            </div>\n")
                .append("            <div class='stat-card'>\n")
                .append("                <h3>UTILIDAD TOTAL</h3>\n")
                .append("                <div class='stat-value profit'>$").append(String.format("%,.0f", utilidadTotal)).append("</div>\n")
                .append("                <p>Ganancias acumuladas</p>\n")
                .append("            </div>\n")
                .append("            <div class='stat-card'>\n")
                .append("                <h3>VENDIDOS</h3>\n")
                .append("                <div class='stat-value sold'>").append(vendidos).append("</div>\n")
                .append("                <p>").append(String.format("%.1f%%", totalVehiculos > 0 ? (vendidos * 100.0 / totalVehiculos) : 0)).append(" del total</p>\n")
                .append("            </div>\n")
                .append("            <div class='stat-card'>\n")
                .append("                <h3>DISPONIBLES</h3>\n")
                .append("                <div class='stat-value inventory'>").append(disponibles).append("</div>\n")
                .append("                <p>").append(String.format("%.1f%%", totalVehiculos > 0 ? (disponibles * 100.0 / totalVehiculos) : 0)).append(" del total</p>\n")
                .append("            </div>\n")
                .append("        </div>\n")
                .append("    </div>\n");
        return html;
    }

    private static StringBuilder generarSeccionVehiculosRentables(List<Vehiculo> vehiculos) {
        StringBuilder html = new StringBuilder();
        List<Vehiculo> rentables = vehiculos.stream()
                .sorted((v1, v2) -> Double.compare(v2.calcularGanancia(), v1.calcularGanancia()))
                .limit(10)
                .collect(Collectors.toList());

        html.append("    <div class='section'>\n")
                .append("        <h2>🚀 VEHÍCULOS MÁS RENTABLES</h2>\n")
                .append("        <table>\n")
                .append("            <thead>\n")
                .append("                <tr>\n")
                .append("                    <th>Marca</th>\n")
                .append("                    <th>Modelo</th>\n")
                .append("                    <th>Utilidad</th>\n")
                .append("                    <th>% Utilidad</th>\n")
                .append("                    <th>Estado</th>\n")
                .append("                </tr>\n")
                .append("            </thead>\n")
                .append("            <tbody>\n");

        for (Vehiculo v : rentables) {
            html.append("                <tr>\n")
                    .append("                    <td>").append(v.getMarca()).append("</td>\n")
                    .append("                    <td>").append(v.getModelo()).append("</td>\n")
                    .append("                    <td style='color: #27ae60; font-weight: bold;'>$").append(String.format("%,.0f", v.calcularGanancia())).append("</td>\n")
                    .append("                    <td>").append(String.format("%.1f%%", v.calcularPorcentajeGanancia())).append("</td>\n")
                    .append("                    <td>").append(v.getEstado()).append("</td>\n")
                    .append("                </tr>\n");
        }

        html.append("            </tbody>\n")
                .append("        </table>\n")
                .append("    </div>\n");
        return html;
    }

    private static StringBuilder generarSeccionInventarioCompleto(List<Vehiculo> vehiculos) {
        StringBuilder html = new StringBuilder();
        html.append("    <div class='section'>\n")
                .append("        <h2>📋 INVENTARIO COMPLETO</h2>\n")
                .append("        <table>\n")
                .append("            <thead>\n")
                .append("                <tr>\n")
                .append("                    <th>Marca</th>\n")
                .append("                    <th>Modelo</th>\n")
                .append("                    <th>Año</th>\n")
                .append("                    <th>Placa</th>\n")
                .append("                    <th>Precio Compra</th>\n")
                .append("                    <th>Precio Venta</th>\n")
                .append("                    <th>Estado</th>\n")
                .append("                    <th>Vendido</th>\n")
                .append("                </tr>\n")
                .append("            </thead>\n")
                .append("            <tbody>\n");

        for (Vehiculo v : vehiculos) {
            html.append("                <tr>\n")
                    .append("                    <td>").append(v.getMarca()).append("</td>\n")
                    .append("                    <td>").append(v.getModelo()).append("</td>\n")
                    .append("                    <td>").append(v.getAnio()).append("</td>\n")
                    .append("                    <td>").append(v.getPlaca()).append("</td>\n")
                    .append("                    <td>$").append(String.format("%,.0f", v.getPrecioCompra())).append("</td>\n")
                    .append("                    <td style='font-weight: bold;'>$").append(String.format("%,.0f", v.getPrecioVenta())).append("</td>\n")
                    .append("                    <td>").append(v.getEstado()).append("</td>\n")
                    .append("                    <td style='color: ").append(v.isVendido() ? "#e74c3c" : "#27ae60").append("; font-weight: bold;'>")
                    .append(v.isVendido() ? "SÍ" : "NO").append("</td>\n")
                    .append("                </tr>\n");
        }

        html.append("            </tbody>\n")
                .append("        </table>\n")
                .append("    </div>\n");
        return html;
    }

    private static StringBuilder generarSeccionCatalogo(List<Vehiculo> vehiculos) {
        StringBuilder html = new StringBuilder();
        List<Vehiculo> disponibles = vehiculos.stream()
                .filter(v -> !v.isVendido())
                .collect(Collectors.toList());

        html.append("    <div class='section'>\n")
                .append("        <h2>🚗 CATÁLOGO DE VEHÍCULOS DISPONIBLES</h2>\n")
                .append("        <table>\n")
                .append("            <thead>\n")
                .append("                <tr>\n")
                .append("                    <th>Marca</th>\n")
                .append("                    <th>Modelo</th>\n")
                .append("                    <th>Año</th>\n")
                .append("                    <th>Color</th>\n")
                .append("                    <th>Placa</th>\n")
                .append("                    <th>Precio</th>\n")
                .append("                    <th>Estado</th>\n")
                .append("                </tr>\n")
                .append("            </thead>\n")
                .append("            <tbody>\n");

        for (Vehiculo v : disponibles) {
            html.append("                <tr>\n")
                    .append("                    <td>").append(v.getMarca()).append("</td>\n")
                    .append("                    <td>").append(v.getModelo()).append("</td>\n")
                    .append("                    <td>").append(v.getAnio()).append("</td>\n")
                    .append("                    <td>").append(v.getColor()).append("</td>\n")
                    .append("                    <td>").append(v.getPlaca()).append("</td>\n")
                    .append("                    <td style='color: #e74c3c; font-weight: bold;'>$").append(String.format("%,.0f", v.getPrecioVenta())).append("</td>\n")
                    .append("                    <td>").append(v.getEstado()).append("</td>\n")
                    .append("                </tr>\n");
        }

        html.append("            </tbody>\n")
                .append("        </table>\n")
                .append("    </div>\n");
        return html;
    }

    private static String generarComprobanteHTML(Vehiculo vehiculo, String propietarioAnterior, String propietarioNuevo,
            String telefono, String email, boolean efectivo, boolean transferencia,
            double anticipo, double valorAnticipo, double saldoPendiente) {

        String fecha = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String metodosPago = "";
        if (efectivo) {
            metodosPago += "Efectivo ";
        }
        if (transferencia) {
            metodosPago += "Transferencia";
        }

        return "<!DOCTYPE html>\n"
                + "<html lang=\"es\">\n"
                + "<head>\n"
                + "    <meta charset=\"UTF-8\">\n"
                + "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
                + "    <title>Comprobante de Venta - " + vehiculo.getPlaca() + "</title>\n"
                + "    <style>\n"
                + "        * { margin: 0; padding: 0; box-sizing: border-box; }\n"
                + "        body { \n"
                + "            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; \n"
                + "            line-height: 1.6; \n"
                + "            color: #333; \n"
                + "            background: linear-gradient(135deg, #0affe2 0%, #159687 100%);\n"
                + "            min-height: 100vh;\n"
                + "            padding: 20px;\n"
                + "        }\n"
                + "        .container {\n"
                + "            max-width: 800px;\n"
                + "            margin: 0 auto;\n"
                + "            background: white;\n"
                + "            border-radius: 15px;\n"
                + "            box-shadow: 0 10px 30px rgba(0,0,0,0.3);\n"
                + "            overflow: hidden;\n"
                + "        }\n"
                + "        .header { \n"
                + "            background: linear-gradient(135deg, #27ae60, #2ecc71);\n"
                + "            color: white; \n"
                + "            text-align: center; \n"
                + "            padding: 30px 20px; \n"
                + "            position: relative;\n"
                + "        }\n"
                + "        .header h1 { \n"
                + "            font-size: 2.5em; \n"
                + "            margin-bottom: 10px; \n"
                + "            text-shadow: 2px 2px 4px rgba(0,0,0,0.3);\n"
                + "        }\n"
                + "        .header::after {\n"
                + "            content: '';\n"
                + "            position: absolute;\n"
                + "            bottom: -10px;\n"
                + "            left: 0;\n"
                + "            right: 0;\n"
                + "            height: 20px;\n"
                + "            background: white;\n"
                + "            border-radius: 50% 50% 0 0;\n"
                + "        }\n"
                + "        .fecha { \n"
                + "            text-align: right; \n"
                + "            font-style: italic; \n"
                + "            color: #666; \n"
                + "            padding: 20px 30px 10px;\n"
                + "            background: white;\n"
                + "        }\n"
                + "        .section { \n"
                + "            margin: 20px 30px; \n"
                + "            padding: 25px; \n"
                + "            border-radius: 12px; \n"
                + "            border-left: 5px solid;\n"
                + "            transition: transform 0.3s ease, box-shadow 0.3s ease;\n"
                + "        }\n"
                + "        .section:hover {\n"
                + "            transform: translateY(-2px);\n"
                + "            box-shadow: 0 5px 15px rgba(0,0,0,0.1);\n"
                + "        }\n"
                + "        .vehiculo { \n"
                + "            background-color: #f8f9fa; \n"
                + "            border-left-color: #3498db;\n"
                + "        }\n"
                + "        .transferencia { \n"
                + "            background-color: #e8f4f8; \n"
                + "            border-left-color: #2980b9;\n"
                + "        }\n"
                + "        .contacto { \n"
                + "            background-color: #fff3cd; \n"
                + "            border-left-color: #f39c12;\n"
                + "        }\n"
                + "        .pago { \n"
                + "            background-color: #d5eddb; \n"
                + "            border-left-color: #27ae60;\n"
                + "        }\n"
                + "        h2 { \n"
                + "            color: #2c3e50; \n"
                + "            margin-bottom: 15px; \n"
                + "            font-size: 1.4em;\n"
                + "            border-bottom: 2px solid currentColor;\n"
                + "            padding-bottom: 8px;\n"
                + "        }\n"
                + "        .info-grid {\n"
                + "            display: grid;\n"
                + "            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));\n"
                + "            gap: 15px;\n"
                + "            margin-top: 15px;\n"
                + "        }\n"
                + "        .info-item {\n"
                + "            background: rgba(255,255,255,0.7);\n"
                + "            padding: 12px;\n"
                + "            border-radius: 8px;\n"
                + "            border-left: 3px solid #3498db;\n"
                + "        }\n"
                + "        .info-item strong {\n"
                + "            color: #2c3e50;\n"
                + "            display: block;\n"
                + "            font-size: 0.9em;\n"
                + "            margin-bottom: 5px;\n"
                + "        }\n"
                + "        .total { \n"
                + "            font-size: 1.3em; \n"
                + "            font-weight: bold; \n"
                + "            color: #e74c3c; \n"
                + "            text-align: center;\n"
                + "            background: linear-gradient(135deg, #e74c3c, #c0392b);\n"
                + "            color: white;\n"
                + "            padding: 15px;\n"
                + "            border-radius: 8px;\n"
                + "            margin-top: 15px;\n"
                + "        }\n"
                + "        .footer {\n"
                + "            text-align: center; \n"
                + "            margin: 30px;\n"
                + "            color: #666; \n"
                + "            font-style: italic; \n"
                + "            padding-top: 20px;\n"
                + "            border-top: 1px solid #eee;\n"
                + "        }\n"
                + "        .badge {\n"
                + "            display: inline-block;\n"
                + "            background: #e74c3c;\n"
                + "            color: white;\n"
                + "            padding: 5px 12px;\n"
                + "            border-radius: 20px;\n"
                + "            font-size: 0.8em;\n"
                + "            margin-left: 10px;\n"
                + "        }\n"
                + "        @media print {\n"
                + "            body { background: white !important; }\n"
                + "            .container { box-shadow: none !important; margin: 0 !important; }\n"
                + "            .section { break-inside: avoid; }\n"
                + "        }\n"
                + "    </style>\n"
                + "</head>\n"
                + "<body>\n"
                + "    <div class=\"container\">\n"
                + "        <div class=\"header\">\n"
                + "            <h1>🎉 COMPROBANTE DE VENTA</h1>\n"
                + "            <p style=\"font-size: 1.2em; opacity: 0.9;\">Transacción completada exitosamente</p>\n"
                + "        </div>\n"
                + "        \n"
                + "        <div class=\"fecha\">\n"
                + "            <strong>Fecha de generación:</strong> " + fecha + "\n"
                + "        </div>\n"
                + "        \n"
                + "        <div class=\"section vehiculo\">\n"
                + "            <h2>🚗 INFORMACIÓN DEL VEHÍCULO</h2>\n"
                + "            <div class=\"info-grid\">\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Marca</strong>\n"
                + "                    " + vehiculo.getMarca() + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Modelo</strong>\n"
                + "                    " + vehiculo.getModelo() + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Placa</strong>\n"
                + "                    " + vehiculo.getPlaca() + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Año</strong>\n"
                + "                    " + vehiculo.getAnio() + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Color</strong>\n"
                + "                    " + vehiculo.getColor() + "\n"
                + "                </div>\n"
                + "            </div>\n"
                + "            <div class=\"total\">\n"
                + "                💰 Precio de venta: $" + String.format("%,.0f", vehiculo.getPrecioVenta()) + "\n"
                + "            </div>\n"
                + "        </div>\n"
                + "        \n"
                + "        <div class=\"section transferencia\">\n"
                + "            <h2>🔄 TRANSFERENCIA DE PROPIEDAD</h2>\n"
                + "            <div class=\"info-grid\">\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Propietario Anterior</strong>\n"
                + "                    " + propietarioAnterior + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Propietario Nuevo</strong>\n"
                + "                    " + propietarioNuevo + "\n"
                + "                    <span class=\"badge\">NUEVO</span>\n"
                + "                </div>\n"
                + "            </div>\n"
                + "        </div>\n"
                + "        \n"
                + "        <div class=\"section contacto\">\n"
                + "            <h2>📞 DATOS DE CONTACTO</h2>\n"
                + "            <div class=\"info-grid\">\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Teléfono</strong>\n"
                + "                    📱 " + telefono + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Email</strong>\n"
                + "                    ✉️ " + (email.isEmpty() ? "No registrado" : email) + "\n"
                + "                </div>\n"
                + "            </div>\n"
                + "        </div>\n"
                + "        \n"
                + "        <div class=\"section pago\">\n"
                + "            <h2>💰 RESUMEN DE PAGO</h2>\n"
                + "            <div class=\"info-grid\">\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Métodos de Pago</strong>\n"
                + "                    💳 " + metodosPago + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Anticipo</strong>\n"
                + "                    ⭐ " + (int) anticipo + "% - $" + String.format("%,.0f", valorAnticipo) + "\n"
                + "                </div>\n"
                + "                <div class=\"info-item\">\n"
                + "                    <strong>Saldo Pendiente</strong>\n"
                + "                    ⏳ $" + String.format("%,.0f", saldoPendiente) + "\n"
                + "                </div>\n"
                + "            </div>\n"
                + "            <div class=\"total\">\n"
                + "                🎯 TOTAL: $" + String.format("%,.0f", vehiculo.getPrecioVenta()) + "\n"
                + "            </div>\n"
                + "        </div>\n"
                + "        \n"
                + "        <div class=\"footer\">\n"
                + "            <p>Comprobante generado automáticamente • " + fecha + "</p>\n"
                + "            <p style=\"margin-top: 10px; font-size: 0.9em;\">\n"
                + "                💡 <strong>Consejo:</strong> Puede imprimir este comprobante como PDF usando Ctrl+P\n"
                + "            </p>\n"
                + "        </div>\n"
                + "    </div>\n"
                + "</body>\n"
                + "</html>";
    }

    private static StringBuilder generarPiePagina() {
        StringBuilder html = new StringBuilder();
        html.append("        <div class='footer'>\n")
                .append("        </div>\n")
                .append("    </div>\n")
                .append("</body>\n")
                .append("</html>");
        return html;
    }

    private static void guardarArchivo(String contenido, String nombreArchivo) throws IOException {
        try (FileWriter writer = new FileWriter(nombreArchivo)) {
            writer.write(contenido);
        }
    }

    private static String generarCatalogoVehiculos(List<Vehiculo> vehiculos) {
        try {
            System.out.println("🖼️ Generando catálogo con imágenes...");

            List<Vehiculo> disponibles = vehiculos.stream()
                    .filter(v -> !v.isVendido())
                    .collect(Collectors.toList());

            StringBuilder html = new StringBuilder();

            html.append("<!DOCTYPE html>\n")
                    .append("<html lang='es'>\n")
                    .append("<head>\n")
                    .append("    <meta charset='UTF-8'>\n")
                    .append("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n")
                    .append("    <title>Catálogo de Vehículos</title>\n")
                    .append("    <style>\n")
                    .append("        * { margin: 0; padding: 0; box-sizing: border-box; }\n")
                    .append("        body { \n")
                    .append("            font-family: 'Arial', sans-serif; \n")
                    .append("            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n")
                    .append("            padding: 20px;\n")
                    .append("        }\n")
                    .append("        .container {\n")
                    .append("            max-width: 1200px;\n")
                    .append("            margin: 0 auto;\n")
                    .append("        }\n")
                    .append("        .header {\n")
                    .append("            background: white;\n")
                    .append("            padding: 30px;\n")
                    .append("            border-radius: 15px;\n")
                    .append("            text-align: center;\n")
                    .append("            margin-bottom: 30px;\n")
                    .append("            box-shadow: 0 10px 30px rgba(0,0,0,0.1);\n")
                    .append("        }\n")
                    .append("        .header h1 {\n")
                    .append("            color: #2c3e50;\n")
                    .append("            font-size: 2.5em;\n")
                    .append("            margin-bottom: 10px;\n")
                    .append("        }\n")
                    .append("        .catalogo-grid {\n")
                    .append("            display: grid;\n")
                    .append("            grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));\n")
                    .append("            gap: 25px;\n")
                    .append("            margin-top: 20px;\n")
                    .append("        }\n")
                    .append("        .vehiculo-card {\n")
                    .append("            background: white;\n")
                    .append("            border-radius: 15px;\n")
                    .append("            overflow: hidden;\n")
                    .append("            box-shadow: 0 8px 25px rgba(0,0,0,0.1);\n")
                    .append("            transition: transform 0.3s ease, box-shadow 0.3s ease;\n")
                    .append("        }\n")
                    .append("        .vehiculo-card:hover {\n")
                    .append("            transform: translateY(-5px);\n")
                    .append("            box-shadow: 0 15px 35px rgba(0,0,0,0.2);\n")
                    .append("        }\n")
                    .append("        .vehiculo-imagen {\n")
                    .append("            width: 100%;\n")
                    .append("            height: 200px;\n")
                    .append("            background: linear-gradient(135deg, #74b9ff, #0984e3);\n")
                    .append("            display: flex;\n")
                    .append("            align-items: center;\n")
                    .append("            justify-content: center;\n")
                    .append("            color: white;\n")
                    .append("            font-size: 3em;\n")
                    .append("        }\n")
                    .append("        .vehiculo-info {\n")
                    .append("            padding: 20px;\n")
                    .append("        }\n")
                    .append("        .vehiculo-marca {\n")
                    .append("            font-size: 1.4em;\n")
                    .append("            font-weight: bold;\n")
                    .append("            color: #2c3e50;\n")
                    .append("            margin-bottom: 5px;\n")
                    .append("        }\n")
                    .append("        .vehiculo-modelo {\n")
                    .append("            font-size: 1.1em;\n")
                    .append("            color: #7f8c8d;\n")
                    .append("            margin-bottom: 10px;\n")
                    .append("        }\n")
                    .append("        .vehiculo-details {\n")
                    .append("            display: grid;\n")
                    .append("            grid-template-columns: 1fr 1fr;\n")
                    .append("            gap: 10px;\n")
                    .append("            margin: 15px 0;\n")
                    .append("        }\n")
                    .append("        .detail-item {\n")
                    .append("            background: #f8f9fa;\n")
                    .append("            padding: 8px;\n")
                    .append("            border-radius: 8px;\n")
                    .append("            text-align: center;\n")
                    .append("        }\n")
                    .append("        .vehiculo-precio {\n")
                    .append("            font-size: 1.5em;\n")
                    .append("            font-weight: bold;\n")
                    .append("            color: #e74c3c;\n")
                    .append("            text-align: center;\n")
                    .append("            margin: 15px 0;\n")
                    .append("        }\n")
                    .append("        .estado-disponible {\n")
                    .append("            background: #27ae60;\n")
                    .append("            color: white;\n")
                    .append("            padding: 5px 15px;\n")
                    .append("            border-radius: 20px;\n")
                    .append("            text-align: center;\n")
                    .append("            font-weight: bold;\n")
                    .append("        }\n")
                    .append("        .footer {\n")
                    .append("            text-align: center;\n")
                    .append("            margin-top: 40px;\n")
                    .append("            color: white;\n")
                    .append("            opacity: 0.8;\n")
                    .append("        }\n")
                    .append("    </style>\n")
                    .append("</head>\n")
                    .append("<body>\n")
                    .append("    <div class='container'>\n")
                    .append("        <div class='header'>\n")
                    .append("            <h1>🚗 Catálogo de Vehículos</h1>\n")
                    .append("            <p>Vehículos disponibles para venta</p>\n")
                    .append("            <div style='margin-top: 15px; padding: 10px; background: #f8f9fa; border-radius: 10px;'>\n")
                    .append("                <strong>Total de vehículos disponibles:</strong> ").append(disponibles.size()).append("\n")
                    .append("            </div>\n")
                    .append("        </div>\n")
                    .append("        <div class='catalogo-grid'>\n");

            for (Vehiculo v : disponibles) {
                String imagenHTML = generarImagenVehiculo(v);
                String precioFormateado;
                try {
                    if (v.getPrecioVenta() % 1 == 0) {
                        precioFormateado = "$" + (long) v.getPrecioVenta();
                    } else {
                        precioFormateado = "$" + String.format("%,.0f", v.getPrecioVenta());
                    }
                } catch (Exception e) {
                    precioFormateado = "$" + v.getPrecioVenta();
                }

                String color = v.getColor() != null ? v.getColor() : "No especificado";
                String placa = v.getPlaca() != null ? v.getPlaca() : "Sin placa";
                String estado = v.getEstado() != null ? v.getEstado() : "Usado";
                String marca = v.getMarca() != null ? v.getMarca() : "Sin marca";
                String modelo = v.getModelo() != null ? v.getModelo() : "Sin modelo";
                int anio = v.getAnio() > 0 ? v.getAnio() : 0;

                html.append("            <div class='vehiculo-card'>\n")
                        .append("                ").append(imagenHTML).append("\n")
                        .append("                <div class='vehiculo-info'>\n")
                        .append("                    <div class='vehiculo-marca'>").append(marca).append("</div>\n")
                        .append("                    <div class='vehiculo-modelo'>").append(modelo).append("</div>\n")
                        .append("                    <div class='vehiculo-details'>\n")
                        .append("                        <div class='detail-item'>📅 ").append(anio).append("</div>\n")
                        .append("                        <div class='detail-item'>🎨 ").append(color).append("</div>\n")
                        .append("                        <div class='detail-item'>🔢 ").append(placa).append("</div>\n")
                        .append("                        <div class='detail-item'>⚡ ").append(estado).append("</div>\n")
                        .append("                    </div>\n")
                        .append("                    <div class='vehiculo-precio'>").append(precioFormateado).append("</div>\n")
                        .append("                    <div class='estado-disponible'>DISPONIBLE</div>\n")
                        .append("                </div>\n")
                        .append("            </div>\n");
            }

            return html.toString();

        } catch (Exception e) {
            System.err.println("ERROR en catálogo: " + e.getMessage());
            e.printStackTrace();
            return "<html><body><h1>Error generando catálogo</h1><p>" + e.getMessage() + "</p></body></html>";
        }
    }

    private static String generarInventarioGeneral(List<Vehiculo> vehiculos) {
        try {
            System.out.println("🔍 DEBUG - Generando inventario para " + vehiculos.size() + " vehículos");

            StringBuilder html = new StringBuilder();

            html.append("<!DOCTYPE html>\n")
                    .append("<html lang='es'>\n")
                    .append("<head>\n")
                    .append("    <meta charset='UTF-8'>\n")
                    .append("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n")
                    .append("    <title>Inventario General</title>\n")
                    .append("    <style>\n")
                    .append("        body { font-family: Arial, sans-serif; margin: 20px; background: #f8f9fa; }\n")
                    .append("        .container { max-width: 1400px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); }\n")
                    .append("        .header { text-align: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 2px solid #3498db; }\n")
                    .append("        table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n")
                    .append("        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }\n")
                    .append("        th { background: #3498db; color: white; }\n")
                    .append("        tr:nth-child(even) { background: #f2f2f2; }\n")
                    .append("    </style>\n")
                    .append("</head>\n")
                    .append("<body>\n")
                    .append("    <div class='container'>\n")
                    .append("        <div class='header'>\n")
                    .append("            <h1>📋 Inventario General</h1>\n")
                    .append("            <p>Generado el: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("</p>\n")
                    .append("        </div>\n")
                    .append("        <table>\n")
                    .append("            <thead>\n")
                    .append("                <tr>\n")
                    .append("                    <th>Marca</th>\n")
                    .append("                    <th>Modelo</th>\n")
                    .append("                    <th>Año</th>\n")
                    .append("                    <th>Placa</th>\n")
                    .append("                    <th>Precio Venta</th>\n")
                    .append("                    <th>Estado</th>\n")
                    .append("                </tr>\n")
                    .append("            </thead>\n")
                    .append("            <tbody>\n");

            for (Vehiculo v : vehiculos) {
                html.append("                <tr>\n")
                        .append("                    <td>").append(v.getMarca() != null ? v.getMarca() : "").append("</td>\n")
                        .append("                    <td>").append(v.getModelo() != null ? v.getModelo() : "").append("</td>\n")
                        .append("                    <td>").append(v.getAnio()).append("</td>\n")
                        .append("                    <td>").append(v.getPlaca() != null ? v.getPlaca() : "").append("</td>\n")
                        .append("                    <td>$").append(String.format("%,.0f", v.getPrecioVenta())).append("</td>\n")
                        .append("                    <td>").append(v.getEstado() != null ? v.getEstado() : "").append("</td>\n")
                        .append("                </tr>\n");
            }

            html.append("            </tbody>\n")
                    .append("        </table>\n")
                    .append("    </div>\n")
                    .append("</body>\n")
                    .append("</html>");

            System.out.println("✅ DEBUG - HTML generado exitosamente");
            return html.toString();

        } catch (Exception e) {
            System.err.println("❌ ERROR en generarInventarioGeneral: " + e.getMessage());
            e.printStackTrace();
            return "<html><body><h1>Error generando inventario</h1><p>" + e.getMessage() + "</p></body></html>";
        }
    }

    private static String generarImagenVehiculo(Vehiculo vehiculo) {
        try {
            System.out.println("📸 Procesando imagen para: " + vehiculo.getPlaca());

            if (vehiculo.getRutaImagenes() != null && !vehiculo.getRutaImagenes().isEmpty()) {
                List<String> imagenes = vehiculo.getListaImagenes();
                if (imagenes != null && !imagenes.isEmpty()) {
                    for (String rutaImagen : imagenes) {
                        if (rutaImagen != null && !rutaImagen.trim().isEmpty()) {
                            File archivoImagen = new File(rutaImagen.trim());
                            System.out.println("🔍 Buscando imagen en: " + archivoImagen.getAbsolutePath());

                            if (archivoImagen.exists() && archivoImagen.isFile()) {
                                try {
                                    String base64 = convertirImagenABase64(archivoImagen);
                                    System.out.println("✅ Imagen convertida a base64: " + archivoImagen.getName());
                                    return "<div class='vehiculo-imagen'>"
                                            + "<img src='data:image/jpeg;base64," + base64 + "' "
                                            + "style='width: 100%; height: 200px; object-fit: cover;' "
                                            + "alt='" + vehiculo.getMarca() + " " + vehiculo.getModelo() + "' />"
                                            + "</div>";
                                } catch (Exception e) {
                                    System.out.println("⚠️ No se pudo convertir imagen: " + e.getMessage());
                                }
                            } else {
                                System.out.println("Archivo no existe: " + archivoImagen.getAbsolutePath());
                            }
                        }
                    }
                }
            }

            String icono = obtenerIconoVehiculo(vehiculo.getMarca());
            System.out.println("🚗 Usando icono por defecto: " + icono);
            return "<div class='vehiculo-imagen'>" + icono + "</div>";

        } catch (Exception e) {
            System.err.println("❌ Error al generar imagen para: " + vehiculo.getPlaca() + " - " + e.getMessage());
            String icono = obtenerIconoVehiculo(vehiculo.getMarca());
            return "<div class='vehiculo-imagen'>" + icono + "</div>";
        }
    }

    private static String convertirImagenABase64(File archivoImagen) {
        try {
            byte[] fileContent = java.nio.file.Files.readAllBytes(archivoImagen.toPath());
            return java.util.Base64.getEncoder().encodeToString(fileContent);
        } catch (Exception e) {
            throw new RuntimeException("Error convirtiendo imagen a base64: " + e.getMessage());
        }
    }

    private static String obtenerIconoVehiculo(String marca) {
        if (marca == null) {
            return "🚗";
        }

        String marcaLower = marca.toLowerCase();
        if (marcaLower.contains("chevrolet") || marcaLower.contains("chevy")) {
            return "🚙";
        }
        if (marcaLower.contains("toyota")) {
            return "🚗";
        }
        if (marcaLower.contains("honda")) {
            return "🚘";
        }
        if (marcaLower.contains("ford")) {
            return "🚙";
        }
        if (marcaLower.contains("nissan")) {
            return "🚘";
        }
        if (marcaLower.contains("mazda")) {
            return "🚗";
        }
        if (marcaLower.contains("bmw") || marcaLower.contains("mercedes") || marcaLower.contains("audi")) {
            return "🚙";
        }
        if (marcaLower.contains("kia") || marcaLower.contains("hyundai")) {
            return "🚗";
        }
        return "🚗";
    }

    private static String generarContenidoError(String mensaje) {
        return "<html><body><h1>Error</h1><p>" + mensaje + "</p></body></html>";
    }
}
