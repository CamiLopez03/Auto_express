/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author CAMILA LOPEZ
 */
public class Gestor_TransaccionesDAO {

    private final Connection connection;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Gestor_TransaccionesDAO() {
        this.connection = Conexion_BaseDatos.getInstance().getConnection();
    }

    public int insertar(Transacciones transaccion) {
        String sql = """
            INSERT INTO TRANSACCION (idVehiculo, tipo, formaPago, fecha, ganancia, monto, descripcion, clienteProveedor, numeroComprobante, rutaComprobante)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, transaccion.getIdVehiculo());
            pstmt.setString(2, transaccion.getTipo());
            pstmt.setString(3, transaccion.getFormaPago());
            pstmt.setString(4, transaccion.getFecha().format(formatter));
            pstmt.setDouble(5, transaccion.getGanancia() != null ? transaccion.getGanancia() : 0.0);
            pstmt.setDouble(6, transaccion.getMonto() != null ? transaccion.getMonto() : 0.0);
            pstmt.setString(7, transaccion.getDescripcion());
            pstmt.setString(8, transaccion.getClienteProveedor());
            pstmt.setString(9, transaccion.getNumeroComprobante());
            pstmt.setString(10, transaccion.getRutaComprobante());
            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    transaccion.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<Transacciones> obtenerTodas() {
        List<Transacciones> transacciones = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACCION ORDER BY fecha DESC";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                transacciones.add(mapearTransaccion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transacciones;
    }

    public List<Transacciones> obtenerPorTipo(String tipo) {
        List<Transacciones> transacciones = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACCION WHERE tipo = ? ORDER BY fecha DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, tipo);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transacciones.add(mapearTransaccion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transacciones;
    }

    public List<Transacciones> obtenerPorVehiculo(int idVehiculo) {
        List<Transacciones> transacciones = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACCION WHERE idVehiculo = ? ORDER BY fecha DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idVehiculo);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transacciones.add(mapearTransaccion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transacciones;
    }

    public double calcularGananciaTotal() {
        String sql = "SELECT SUM(ganancia) FROM TRANSACCION WHERE tipo = 'VENTA'";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int contarPorTipo(String tipo) {
        String sql = "SELECT COUNT(*) FROM TRANSACCION WHERE tipo = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, tipo);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM TRANSACCION WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Transacciones> obtenerPorRangoFechas(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<Transacciones> transacciones = new ArrayList<>();
        String sql = "SELECT * FROM TRANSACCION WHERE fecha BETWEEN ? AND ? ORDER BY fecha DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, fechaInicio.format(formatter));
            pstmt.setString(2, fechaFin.format(formatter));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transacciones.add(mapearTransaccion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transacciones;
    }

    public List<Transacciones> obtenerHistorialCompras() {
        return obtenerPorTipo("COMPRA");
    }

    public List<Transacciones> obtenerHistorialVentas() {
        return obtenerPorTipo("VENTA");
    }

    public double obtenerGananciaTotal() {
        return calcularGananciaTotal();
    }

    public double obtenerGananciaPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        String sql = "SELECT SUM(ganancia) FROM TRANSACCION WHERE tipo = 'VENTA' AND fecha BETWEEN ? AND ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, fechaInicio.format(formatter));
            pstmt.setString(2, fechaFin.format(formatter));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private Transacciones mapearTransaccion(ResultSet rs) throws SQLException {
        Transacciones transaccion = new Transacciones();
        transaccion.setId(rs.getInt("id"));
        transaccion.setIdVehiculo(rs.getInt("idVehiculo"));
        transaccion.setTipo(rs.getString("tipo"));
        transaccion.setFormaPago(rs.getString("formaPago"));
        String fechaStr = rs.getString("fecha");
        if (fechaStr != null) {
            transaccion.setFecha(LocalDateTime.parse(fechaStr, formatter));
        }
        transaccion.setGanancia(rs.getDouble("ganancia"));
        transaccion.setMonto(rs.getDouble("monto"));
        transaccion.setDescripcion(rs.getString("descripcion"));
        transaccion.setClienteProveedor(rs.getString("clienteProveedor"));
        transaccion.setNumeroComprobante(rs.getString("numeroComprobante"));
        transaccion.setRutaComprobante(rs.getString("rutaComprobante"));
        return transaccion;
    }
}
