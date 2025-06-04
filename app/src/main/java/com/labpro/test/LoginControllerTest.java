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
        Stage dummyStage = new Stage();
        controller.showRoleSelection(dummyStage);

        // 1) Cek judul
        assert "Pilih Role".equals(dummyStage.getTitle()) 
            : "[" + dummyStage.getTitle() + "] harusnya 'Pilih Role'";

        // 2) Cek Scene tidak null
        assert dummyStage.getScene() != null 
            : "Scene pada Stage tidak boleh null setelah showRoleSelection";

        System.out.println(">> LoginControllerTest2: Tahap 2 berhasil.");
        // Platform.exit(); 
    }

    public static void main(String[] args) {
        launch(args);
    }
}
