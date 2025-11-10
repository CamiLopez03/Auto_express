/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import MODELO.Vehiculo;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author CAMILA LOPEZ
 */
public class Gestor_vehiculoDAO {

    private final Connection connection;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public Gestor_vehiculoDAO() {
        this.connection = Conexion_BaseDatos.getInstance().getConnection();
    }

    public int insertar(Vehiculo vehiculo) {
        String sql = """
        INSERT INTO VEHICULO (placa, marca, modelo, anio, precioCompra, precioVenta, 
                              kilometraje, estado, descripcion, color, destacado, vendido,
                              fechaIngreso, fechaActualizacion, fechaVenta, notas, rutaImagenes,
                              promocion, tipoVehiculo, combustible, transmision)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, vehiculo.getPlaca());
            pstmt.setString(2, vehiculo.getMarca());
            pstmt.setString(3, vehiculo.getModelo());
            pstmt.setInt(4, vehiculo.getAnio()); // ✅ Quitar verificación null
            pstmt.setDouble(5, vehiculo.getPrecioCompra()); // ✅ Quitar verificación null
            pstmt.setDouble(6, vehiculo.getPrecioVenta()); // ✅ Quitar verificación null
            pstmt.setInt(7, vehiculo.getKilometraje()); // ✅ Quitar verificación null
            pstmt.setString(8, vehiculo.getEstado());
            pstmt.setString(9, vehiculo.getDescripcion());
            pstmt.setString(10, vehiculo.getColor());
            pstmt.setInt(11, vehiculo.isDestacado() ? 1 : 0);
            pstmt.setInt(12, vehiculo.isVendido() ? 1 : 0);
            pstmt.setString(13, vehiculo.getFechaIngreso().format(formatter));
            pstmt.setString(14, vehiculo.getFechaActualizacion().format(formatter));
            pstmt.setString(15, vehiculo.getFechaVenta() != null ? vehiculo.getFechaVenta().format(formatter) : null);
            pstmt.setString(16, vehiculo.getNotas());
            pstmt.setString(17, vehiculo.getRutaImagenes());

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    vehiculo.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al insertar vehículo: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    public boolean actualizar(Vehiculo vehiculo) {
        String sql = """
        UPDATE VEHICULO SET placa = ?, marca = ?, modelo = ?, anio = ?, 
                           precioCompra = ?, precioVenta = ?, kilometraje = ?,
                           estado = ?, descripcion = ?, color = ?, destacado = ?,
                           vendido = ?, fechaActualizacion = ?, fechaVenta = ?, notas = ?, rutaImagenes = ?,
                           promocion = ?, tipoVehiculo = ?, combustible = ?, transmision = ?
        WHERE id = ?
    """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            vehiculo.setFechaActualizacion(LocalDateTime.now());

            pstmt.setString(1, vehiculo.getPlaca());
            pstmt.setString(2, vehiculo.getMarca());
            pstmt.setString(3, vehiculo.getModelo());
            pstmt.setInt(4, vehiculo.getAnio()); 
            pstmt.setDouble(5, vehiculo.getPrecioCompra());
            pstmt.setDouble(6, vehiculo.getPrecioVenta()); 
            pstmt.setInt(7, vehiculo.getKilometraje()); 
            pstmt.setString(8, vehiculo.getEstado());
            pstmt.setString(9, vehiculo.getDescripcion());
            pstmt.setString(10, vehiculo.getColor());
            pstmt.setInt(11, vehiculo.isDestacado() ? 1 : 0);
            pstmt.setInt(12, vehiculo.isVendido() ? 1 : 0);
            pstmt.setString(13, vehiculo.getFechaActualizacion().format(formatter));
            pstmt.setString(14, vehiculo.getFechaVenta() != null ? vehiculo.getFechaVenta().format(formatter) : null);
            pstmt.setString(15, vehiculo.getNotas());
            pstmt.setString(16, vehiculo.getRutaImagenes());
            pstmt.setInt(21, vehiculo.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("✗ Error al actualizar vehículo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM VEHICULO WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("✗ Error al eliminar vehículo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Vehiculo buscarPorId(int id) {
        String sql = "SELECT * FROM VEHICULO WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearVehiculo(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar vehículo por ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public Vehiculo buscarPorPlaca(String placa) {
        String sql = "SELECT * FROM VEHICULO WHERE placa = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, placa);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapearVehiculo(rs);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar vehículo por placa: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Vehiculo> obtenerTodos() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO ORDER BY fechaIngreso DESC";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener todos los vehículos: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> obtenerDisponibles() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE vendido = 0 ORDER BY fechaIngreso DESC";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener vehículos disponibles: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> obtenerVendidos() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE vendido = 1 ORDER BY fechaActualizacion DESC";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener vehículos vendidos: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> buscar(String criterio) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = """
            SELECT * FROM VEHICULO 
            WHERE placa LIKE ? OR marca LIKE ? OR modelo LIKE ? 
                  OR color LIKE ? OR descripcion LIKE ?
            ORDER BY fechaIngreso DESC
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String patron = "%" + criterio + "%";
            pstmt.setString(1, patron);
            pstmt.setString(2, patron);
            pstmt.setString(3, patron);
            pstmt.setString(4, patron);
            pstmt.setString(5, patron);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar vehículos: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> filtrarPorPrecio(double precioMin, double precioMax) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE precioVenta BETWEEN ? AND ? ORDER BY precioVenta";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, precioMin);
            pstmt.setDouble(2, precioMax);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al filtrar por precio: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public int contarTotal() {
        String sql = "SELECT COUNT(*) FROM VEHICULO";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al contar vehículos: " + e.getMessage());
        }
        return 0;
    }

    public int contarDisponibles() {
        String sql = "SELECT COUNT(*) FROM VEHICULO WHERE vendido = 0";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al contar disponibles: " + e.getMessage());
        }
        return 0;
    }

    public List<Vehiculo> buscarPorMarca(String marca) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE marca LIKE ? ORDER BY fechaIngreso DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + marca + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar por marca: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> buscarPorModelo(String modelo) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE modelo LIKE ? ORDER BY fechaIngreso DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + modelo + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar por modelo: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> buscarPorAnio(int anio) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE anio = ? ORDER BY fechaIngreso DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, anio);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar por año: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> buscarPorPrecioExacto(double precio) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE precioVenta = ? ORDER BY fechaIngreso DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, precio);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar por precio: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> buscarPorKilometraje(int kilometraje) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE kilometraje <= ? ORDER BY kilometraje";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, kilometraje);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al buscar por kilometraje: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> filtrarPorAnio(int anioMin, int anioMax) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE anio BETWEEN ? AND ? ORDER BY anio DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, anioMin);
            pstmt.setInt(2, anioMax);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al filtrar por año: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> filtrarPorEstado(String estado) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE estado = ? ORDER BY fechaIngreso DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, estado);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al filtrar por estado: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> filtrarPorDisponibilidad(boolean disponible) {
        return disponible ? obtenerDisponibles() : obtenerVendidos();
    }

    public List<Vehiculo> ordenarPorPrecio(boolean ascendente) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String orden = ascendente ? "ASC" : "DESC";
        String sql = "SELECT * FROM VEHICULO ORDER BY precioVenta " + orden;

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al ordenar por precio: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> ordenarPorAnio(boolean ascendente) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String orden = ascendente ? "ASC" : "DESC";
        String sql = "SELECT * FROM VEHICULO ORDER BY anio " + orden;

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al ordenar por año: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> obtenerMasNuevosPrimero() {
        return ordenarPorAnio(false);
    }

    public List<Vehiculo> obtenerMasAntiguosPrimero() {
        return ordenarPorAnio(true);
    }

    public List<Vehiculo> obtenerDestacados() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE destacado = 1 ORDER BY fechaIngreso DESC";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener destacados: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> ordenarPorFechaIngreso(boolean ascendente) {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String orden = ascendente ? "ASC" : "DESC";
        String sql = "SELECT * FROM VEHICULO ORDER BY fechaIngreso " + orden;

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al ordenar por fecha de ingreso: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public List<Vehiculo> obtenerEnPromocion() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO WHERE promocion = 1 ORDER BY fechaIngreso DESC";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Error al obtener en promoción: " + e.getMessage());
            e.printStackTrace();
        }
        return vehiculos;
    }

    public boolean marcarComoVendido(int id, LocalDateTime fechaVenta) {
        String sql = "UPDATE VEHICULO SET vendido = 1, estado = 'Vendido', fechaVenta = ?, fechaActualizacion = ? WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, fechaVenta.format(formatter));
            pstmt.setString(2, LocalDateTime.now().format(formatter));
            pstmt.setInt(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("✗ Error al marcar como vendido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(rs.getInt("id"));
        vehiculo.setPlaca(rs.getString("placa"));
        vehiculo.setMarca(rs.getString("marca"));
        vehiculo.setModelo(rs.getString("modelo"));
        vehiculo.setAnio(rs.getInt("anio"));
        vehiculo.setPrecioCompra(rs.getDouble("precioCompra"));
        vehiculo.setPrecioVenta(rs.getDouble("precioVenta"));
        vehiculo.setKilometraje(rs.getInt("kilometraje"));
        vehiculo.setEstado(rs.getString("estado"));
        vehiculo.setDescripcion(rs.getString("descripcion"));
        vehiculo.setColor(rs.getString("color"));
        vehiculo.setDestacado(rs.getInt("destacado") == 1);
        vehiculo.setVendido(rs.getInt("vendido") == 1);

        String fechaIngresoStr = rs.getString("fechaIngreso");
        if (fechaIngresoStr != null) {
            vehiculo.setFechaIngreso(LocalDateTime.parse(fechaIngresoStr, formatter));
        }

        String fechaActStr = rs.getString("fechaActualizacion");
        if (fechaActStr != null) {
            vehiculo.setFechaActualizacion(LocalDateTime.parse(fechaActStr, formatter));
        }

        String fechaVentaStr = rs.getString("fechaVenta");
        if (fechaVentaStr != null) {
            vehiculo.setFechaVenta(LocalDateTime.parse(fechaVentaStr, formatter));
        }

        vehiculo.setNotas(rs.getString("notas"));
        vehiculo.setRutaImagenes(rs.getString("rutaImagenes"));

        return vehiculo;
    }
}
