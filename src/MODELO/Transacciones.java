/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import java.time.LocalDateTime;

/**
 * Aqui la clase representa una transacción (compra o venta) de un vehículo.
 *
 * @author CAMILA LOPEZ
 */
public class Transacciones {

    private Integer id;
    private Integer idVehiculo;
    private String tipo;
    private String formaPago;
    private LocalDateTime fecha;
    private Double ganancia;
    private Double monto;
    private String descripcion;
    private String clienteProveedor;
    private String numeroComprobante;
    private String rutaComprobante;

    public Transacciones() {
        this.fecha = LocalDateTime.now();
    }

    public Transacciones(Integer idVehiculo, String tipo, String formaPago, Double monto) {
        this();
        this.idVehiculo = idVehiculo;
        this.tipo = tipo;
        this.formaPago = formaPago;
        this.monto = monto;
    }

    public Transacciones(Integer idVehiculo, String tipo, String formaPago, Double monto, Double ganancia) {
        this(idVehiculo, tipo, formaPago, monto);
        this.ganancia = ganancia;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(Integer idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Double getGanancia() {
        return ganancia;
    }

    public void setGanancia(Double ganancia) {
        this.ganancia = ganancia;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getClienteProveedor() {
        return clienteProveedor;
    }

    public void setClienteProveedor(String clienteProveedor) {
        this.clienteProveedor = clienteProveedor;
    }

    public String getNumeroComprobante() {
        return numeroComprobante;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }

    public String getRutaComprobante() {
        return rutaComprobante;
    }

    public void setRutaComprobante(String rutaComprobante) {
        this.rutaComprobante = rutaComprobante;
    }

    @Override
    public String toString() {
        return String.format("Transacción [%s] - Vehículo ID: %d - Monto: $%.2f - Fecha: %s",
                tipo, idVehiculo, monto, fecha.toString());
    }
}
