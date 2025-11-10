/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author CAMILA LOPEZ
 */
public class Vehiculo {

    private int id;
    private String placa;
    private String marca;
    private String modelo;
    private int anio;
    private double precioCompra;
    private double precioVenta;
    private int kilometraje;
    private String estado;
    private String descripcion;
    private String color;
    private boolean destacado;
    private boolean vendido;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaVenta;
    private String notas;
    private String rutaImagenes;

    public Vehiculo() {
        this.fechaIngreso = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        this.destacado = false;
        this.vendido = false;
        this.estado = "Disponible";
    }

    public Vehiculo(int id, String placa, String marca, String modelo, int anio, double precioCompra, double precioVenta,
            int kilometraje, String estado, String descripcion, String color, boolean destacado,
            boolean vendido, LocalDateTime fechaIngreso, LocalDateTime fechaActualizacion,
            LocalDateTime fechaVenta, String notas, String rutaImagenes) {
        this.id = id;
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.kilometraje = kilometraje;
        this.estado = estado;
        this.descripcion = descripcion;
        this.color = color;
        this.destacado = destacado;
        this.vendido = vendido;
        this.fechaIngreso = fechaIngreso;
        this.fechaActualizacion = fechaActualizacion;
        this.fechaVenta = fechaVenta;
        this.notas = notas;
        this.rutaImagenes = rutaImagenes;
    }

    public int getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAnio() {
        return anio;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public String getEstado() {
        return estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getColor() {
        return color;
    }

    public boolean isDestacado() {
        return destacado;
    }

    public boolean isVendido() {
        return vendido;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public LocalDateTime getFechaVenta() {
        return fechaVenta;
    }

    public String getNotas() {
        return notas;
    }

    public String getRutaImagenes() {
        return rutaImagenes;
    }

    public String getImagenPrincipal() {
        return getListaImagenes().isEmpty() ? null : getListaImagenes().get(0);
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public void setKilometraje(int kilometraje) {
        this.kilometraje = kilometraje;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setDestacado(boolean destacado) {
        this.destacado = destacado;
    }

    public void setVendido(boolean vendido) {
        this.vendido = vendido;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public void setFechaVenta(LocalDateTime fechaVenta) {
        this.fechaVenta = fechaVenta;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public void setRutaImagenes(String rutaImagenes) {
        this.rutaImagenes = rutaImagenes;
    }

    public void setImagenPrincipal(String rutaImagen) {
        this.rutaImagenes = rutaImagen;
    }

    public List<String> getListaImagenes() {
        List<String> imagenes = new ArrayList<>();
        if (rutaImagenes != null && !rutaImagenes.isEmpty()) {
            String[] rutas = rutaImagenes.split(";");
            for (String ruta : rutas) {
                if (!ruta.trim().isEmpty()) {
                    imagenes.add(ruta.trim());
                }
            }
        }
        return imagenes;
    }

    public void agregarImagen(String rutaImagen) {
        this.rutaImagenes = rutaImagen;
    }

    public double calcularGanancia() {
        return precioVenta - precioCompra;
    }

    public double calcularPorcentajeGanancia() {
        if (precioCompra > 0) {
            return ((precioVenta - precioCompra) / precioCompra) * 100;
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return String.format("%s %s %d - Placa: %s", marca, modelo, anio, placa);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Vehiculo vehiculo = (Vehiculo) obj;
        return placa != null && placa.equals(vehiculo.placa);
    }

    @Override
    public int hashCode() {
        return placa != null ? placa.hashCode() : 0;
    }

    public Object getTipoVehiculo() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Object getCombustible() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Object getTransmision() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public boolean isPromocion() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void setPromocion(boolean promocion) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
