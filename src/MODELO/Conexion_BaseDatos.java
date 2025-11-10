/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author CAMILA LOPEZ
 */
public class Conexion_BaseDatos {

    private static Conexion_BaseDatos instance;
    private Connection connection;
    private static final String DB_NAME = "vehiculos.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_NAME;

    private Conexion_BaseDatos() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            crearTablas();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    public static synchronized Conexion_BaseDatos getInstance() {
        if (instance == null) {
            instance = new Conexion_BaseDatos();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    private void crearTablas() {
        try (Statement stmt = connection.createStatement()) {
            String sqlVehiculo = """
                CREATE TABLE IF NOT EXISTS VEHICULO (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    placa TEXT UNIQUE NOT NULL,
                    marca TEXT,
                    modelo TEXT,
                    anio INTEGER,
                    precioCompra REAL,
                    precioVenta REAL,
                    kilometraje INTEGER,
                    estado TEXT DEFAULT 'Disponible',
                    descripcion TEXT,
                    color TEXT,
                    destacado INTEGER DEFAULT 0,
                    vendido INTEGER DEFAULT 0,
                    fechaIngreso TEXT,
                    fechaActualizacion TEXT,
                    fechaVenta TEXT,
                    notas TEXT,
                    rutaImagenes TEXT,
                    promocion INTEGER DEFAULT 0,
                    tipoVehiculo TEXT,
                    combustible TEXT,
                    transmision TEXT
                )
            """;
            stmt.execute(sqlVehiculo);

            String sqlTransaccion = """
                CREATE TABLE IF NOT EXISTS TRANSACCION (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    idVehiculo INTEGER,
                    tipo TEXT NOT NULL,
                    formaPago TEXT,
                    fecha TEXT,
                    ganancia REAL,
                    monto REAL,
                    descripcion TEXT,
                    clienteProveedor TEXT,
                    numeroComprobante TEXT,
                    rutaComprobante TEXT,
                    FOREIGN KEY (idVehiculo) REFERENCES VEHICULO(id)
                )
            """;
            stmt.execute(sqlTransaccion);

            stmt.execute("CREATE INDEX IF NOT EXISTS idx_vehiculo_placa ON VEHICULO(placa)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_vehiculo_vendido ON VEHICULO(vendido)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_transaccion_vehiculo ON TRANSACCION(idVehiculo)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_transaccion_tipo ON TRANSACCION(tipo)");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void cerrarConexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean realizarBackup() {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("VACUUM");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
