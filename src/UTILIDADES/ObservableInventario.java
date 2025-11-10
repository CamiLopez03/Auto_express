/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UTILIDADES;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author fredd
 */
public class ObservableInventario {

    private static ObservableInventario instance;
    private List<InventarioObserver> observers;

    private ObservableInventario() {
        observers = new ArrayList<>();
    }

    public static ObservableInventario getInstance() {
        if (instance == null) {
            instance = new ObservableInventario();
        }
        return instance;
    }

    public void agregarObserver(InventarioObserver observer) {
        observers.add(observer);
    }

    public void removerObserver(InventarioObserver observer) {
        observers.remove(observer);
    }

    public void notificarCambioVehiculo() {
        for (InventarioObserver observer : observers) {
            observer.onVehiculoCambiado();
        }
    }

    public interface InventarioObserver {

        void onVehiculoCambiado();
    }
}
