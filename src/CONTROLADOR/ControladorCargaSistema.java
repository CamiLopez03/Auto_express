/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

/**

 */
public class ControladorCargaSistema implements Initializable {

    @FXML
    private ProgressBar progressBar;

    @FXML
    private Label titleLabel;

    @FXML
    private ImageView iconLogo;

    @FXML
    private Label subtitleLabel;

    @FXML
    private Label loadingLabel;

    private Timeline timeline;
    private double progress = 0.0;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupProgressBar();
        startLoading();
    }

    private void setupProgressBar() {
        progressBar.setProgress(0.0);
        progressBar.setStyle("-fx-accent: #009999; -fx-control-inner-background: #004d4d;");
    }

    private void startLoading() {
        timeline = new Timeline(
                new KeyFrame(Duration.millis(40), e -> {
                    progress += 0.01;
                    progressBar.setProgress(progress);

                    updateLoadingText();

                    if (progress >= 1.0) {
                        timeline.stop();
                        openLoginForm();
                    }
                })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void updateLoadingText() {
        String baseText = "Cargando sistema";
        int dots = ((int) (progress * 20) % 4);
        String dotsText = ".".repeat(dots);
        loadingLabel.setText(baseText + dotsText);
    }

    private void openLoginForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/VISTA/LoginAcceso.fxml"));
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(root));
            loginStage.setTitle("Login - Auto Express");
            loginStage.setResizable(false);
            loginStage.show();

            Stage currentStage = (Stage) progressBar.getScene().getWindow();
            currentStage.close();

        } catch (Exception e) {
            Platform.exit();
        }
    }
}
