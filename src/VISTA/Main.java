/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package VISTA;

import MODELO.*;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 *
 * @author fredd
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/VISTA/Carga_Sistema.fxml"));
        Parent root = loader.load();

        primaryStage.setTitle("Sistema de Gestión de Vehículos - AutoExpress");
        primaryStage.setScene(new Scene(root));

        primaryStage.show();

    }

    public static void main(String[] args) {
        MODELO.Conexion_BaseDatos.getInstance();
        launch(args);
    }
}
