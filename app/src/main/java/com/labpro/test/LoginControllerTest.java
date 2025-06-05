package com.labpro.test;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import com.labpro.Controller.LoginController;
import com.labpro.Logistic.enums.ParcelStatus;
/**
 * Test Tahap 2:
 * - Inisialisasi JavaFX via new JFXPanel()
 * - Panggil showRoleSelection(...) dan cek:
 *   - Judul Stage adalah "Pilih Role"
 *   - Scene pada Stage tidak null
 */
public class LoginControllerTest extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        LoginController controller = new LoginController();
        controller.start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
