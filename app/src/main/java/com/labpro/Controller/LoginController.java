package com.labpro.Controller;

import com.labpro.DataLoader.DataLoader;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Tahap 1 & 2:
 *  - Tahap 1: Load data XML via DataLoader.loadData(folderPath)
 *  - Tahap 2: Jika load berhasil, tampilkan pilihan role: Admin atau Kurir
 */
public class LoginController extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Load Data OWCA Logistics");

        // Label + TextField untuk memasukkan path folder XML 
        Label label = new Label("Masukkan folder XML (misal: data/xml):");
        TextField folderField = new TextField();
        folderField.setPromptText("contoh: data/xml");

        // Tombol Load Data
        Button loadButton = new Button("Load Data");
        loadButton.setDefaultButton(true);

        loadButton.setOnAction(evt -> {
            String folderPath = folderField.getText().trim();
            boolean loaded = DataLoader.loadData(folderPath);
            if (!loaded) {
                // Jika gagal => tampilkan alert error
                showAlert(Alert.AlertType.ERROR,
                          "Gagal Memuat Data",
                          "Tidak dapat memuat data XML dari \"" + folderPath + "\".\nPeriksa kembali dan coba lagi.");
            } else {
                // Jika berhasil => pindah ke scene pilihan role
                showRoleSelection(primaryStage);
            }
        });

        VBox vbox = new VBox(10, label, folderField, loadButton);
        vbox.setPadding(new Insets(20));

        Scene scene = new Scene(vbox, 400, 180);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Menampilkan pilihan role setelah data berhasil diload.
     * Dua tombol: Admin atau Kurir.
     */
    public void showRoleSelection(Stage stage) {
        stage.setTitle("Pilih Role");

        Label prompt = new Label("Anda login sebagai:");
        Button btnAdmin = new Button("Admin");
        Button btnCourier = new Button("Kurir");

        // Jika klik Admin: buka AdminLoginPage
        btnAdmin.setOnAction(evt -> {
            try {
                // Buat Instance AdminLoginPage dan mulai di Stage baru
                new AdminLoginPage().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            // Tutup window pilihan role
            stage.close();
        });

        // Jika klik Kurir: buka CourierLoginPage
        btnCourier.setOnAction(evt -> {
            try {
                new CourierLoginPage().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            stage.close();
        });

        VBox vbox = new VBox(15, prompt, btnAdmin, btnCourier);
        vbox.setPadding(new Insets(20));
        Scene scene = new Scene(vbox, 300, 140);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Utility untuk menampilkan dialog Alert.
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Bisa dipanggil dari class lain, misal secara langsung: LoginController.show();
     */
    public static void show() {
        Application.launch(LoginController.class);
    }

    public static void main(String[] args) {
        Application.launch(LoginController.class, args);
    }
}
