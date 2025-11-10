/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import UTILIDADES.NotificacionesFX;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**

 */
public class ControladorLogin {

    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtContraseña;

    @FXML
    private void login() {
        String usuario = txtUsuario.getText();
        String contra = txtContraseña.getText();

        if (usuario.equals("CamiLopez") && contra.equals("Cami1234")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/VISTA/Principal.fxml"));
                Parent root = loader.load();

                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Catálogo");
                stage.show();
                stage.setMaximized(true);

                Stage currentStage = (Stage) txtUsuario.getScene().getWindow();
                
                currentStage.close();

            } catch (IOException e) {
                NotificacionesFX.mostrarError("Usuario o contraseña incorrectos", "Error");
            }
        } else {
            NotificacionesFX.mostrarError("Usuario o contraseña incorrectos", "Error");
        }
    }
}
