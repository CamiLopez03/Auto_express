/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author CAMILA LOPEZ
 */
public class Logica_Inventario {

    private final Gestor_vehiculoDAO vehiculoDAO;
    private final Gestor_TransaccionesDAO transaccionDAO;

    public Logica_Inventario() {
        this.vehiculoDAO = new Gestor_vehiculoDAO();
        this.transaccionDAO = new Gestor_TransaccionesDAO();
    }

    public int registrarVehiculo(Vehiculo vehiculo) throws IllegalArgumentException {
        if (vehiculoDAO.buscarPorPlaca(vehiculo.getPlaca()) != null) {
            throw new IllegalArgumentException("Ya existe un vehículo con la placa: " + vehiculo.getPlaca());
        }

        vehiculo.setFechaIngreso(LocalDateTime.now());
        vehiculo.setFechaActualizacion(LocalDateTime.now());

        int id = vehiculoDAO.insertar(vehiculo);

        if (id > 0 && vehiculo.getPrecioCompra() > 0) {
            Transacciones transaccion = new Transacciones();
            transaccion.setIdVehiculo(id);
            transaccion.setTipo("COMPRA");
            transaccion.setMonto(vehiculo.getPrecioCompra());
            transaccion.setFecha(vehiculo.getFechaIngreso());
            transaccion.setDescripcion("Compra de vehículo: " + vehiculo.getMarca() + " " + vehiculo.getModelo());
            transaccionDAO.insertar(transaccion);
        }

        return id;
    }

    public boolean actualizarVehiculo(Vehiculo vehiculo) throws IllegalArgumentException {
        Vehiculo existente = vehiculoDAO.buscarPorPlaca(vehiculo.getPlaca());
        if (existente != null && existente.getId() != vehiculo.getId()) {
            throw new IllegalArgumentException("Ya existe otro vehículo con la placa: " + vehiculo.getPlaca());
        }

        return vehiculoDAO.actualizar(vehiculo);
    }

    public double calcularValorInventario() {
        List<Vehiculo> disponibles = vehiculoDAO.obtenerDisponibles();
        return disponibles.stream()
                .mapToDouble(Vehiculo::getPrecioVenta)
                .sum();
    }

    public boolean eliminarVehiculo(int id) {
        List<Transacciones> transacciones = transaccionDAO.obtenerPorVehiculo(id);
        for (Transacciones t : transacciones) {
            transaccionDAO.eliminar(t.getId());
        }

        return vehiculoDAO.eliminar(id);
    }

    public boolean marcarComoVendido(int id, String formaPago, String clienteProveedor) {
        Vehiculo vehiculo = vehiculoDAO.buscarPorId(id);
        if (vehiculo == null) {
            return false;
        }

        vehiculo.setVendido(true);
        vehiculo.setEstado("Vendido");
        vehiculo.setFechaActualizacion(LocalDateTime.now());

        boolean actualizado = vehiculoDAO.actualizar(vehiculo);

        if (actualizado) {
            Transacciones transaccion = new Transacciones();
            transaccion.setIdVehiculo(id);
            transaccion.setTipo("VENTA");
            transaccion.setFormaPago(formaPago);
            transaccion.setMonto(vehiculo.getPrecioVenta());
            transaccion.setGanancia(vehiculo.calcularGanancia());
            transaccion.setClienteProveedor(clienteProveedor);
            transaccion.setDescripcion("Venta de vehículo: " + vehiculo.getMarca() + " " + vehiculo.getModelo());
            transaccionDAO.insertar(transaccion);
        }

        return actualizado;
    }

    public boolean marcarDestacado(int id, boolean destacado) {
        Vehiculo vehiculo = vehiculoDAO.buscarPorId(id);
        if (vehiculo == null) {
            return false;
        }

        vehiculo.setDestacado(destacado);
        vehiculo.setFechaActualizacion(LocalDateTime.now());
        return vehiculoDAO.actualizar(vehiculo);
    }

    public boolean agregarNota(int id, String nota) {
        Vehiculo vehiculo = vehiculoDAO.buscarPorId(id);
        if (vehiculo == null) {
            return false;
        }

        String notasActuales = vehiculo.getNotas();
        if (notasActuales == null || notasActuales.isEmpty()) {
            vehiculo.setNotas(nota);
        } else {
            vehiculo.setNotas(notasActuales + "\n---\n" + nota);
        }

        vehiculo.setFechaActualizacion(LocalDateTime.now());
        return vehiculoDAO.actualizar(vehiculo);
    }

    public List<Vehiculo> obtenerTodosLosVehiculos() {
        return vehiculoDAO.obtenerTodos();
    }

    public List<Vehiculo> obtenerVehiculosDisponibles() {
        return vehiculoDAO.obtenerDisponibles();
    }

    public List<Vehiculo> obtenerVehiculosVendidos() {
        return vehiculoDAO.obtenerVendidos();
    }

    public List<Vehiculo> buscarVehiculos(String criterio) {
        return vehiculoDAO.buscar(criterio);
    }

    public List<Vehiculo> filtrarPorPrecio(double precioMin, double precioMax) {
        return vehiculoDAO.filtrarPorPrecio(precioMin, precioMax);
    }

    public Vehiculo obtenerVehiculoPorId(int id) {
        return vehiculoDAO.buscarPorId(id);
    }

    public int[] obtenerEstadisticas() {
        int total = vehiculoDAO.contarTotal();
        int disponibles = vehiculoDAO.contarDisponibles();
        int vendidos = total - disponibles;
        return new int[]{total, disponibles, vendidos};
    }

    public double calcularGananciaEsperada() {
        List<Vehiculo> disponibles = vehiculoDAO.obtenerDisponibles();
        return disponibles.stream()
                .mapToDouble(Vehiculo::calcularGanancia)
                .sum();
    }

    public double obtenerGananciaTotalVentas() {
        return transaccionDAO.calcularGananciaTotal();
    }
}
