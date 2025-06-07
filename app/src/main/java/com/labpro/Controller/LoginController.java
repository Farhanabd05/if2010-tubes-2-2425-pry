package com.labpro.Controller;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.File;

import com.labpro.DataLoaderSaver.DataLoader;

import javafx.stage.DirectoryChooser;
import javafx.scene.control.ComboBox;
/**
 * Tahap 1 & 2:
 *  - Tahap 1: Load data XML via DataLoader.loadData(folderPath)
 *  - Tahap 2: Jika load berhasil, tampilkan pilihan role: Admin atau Kurir
 */
public class LoginController extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Load Data OWCA Logistics");

        // Add logo at the top
        javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(
                new javafx.scene.image.Image(getClass().getResourceAsStream("/logo/logo.png"))
        );
        logoView.setFitHeight(80);
        logoView.setPreserveRatio(true);
        logoView.getStyleClass().add("app-logo");

        // Label + TextField untuk memasukkan path folder XML/JSON
        Label label = new Label("Masukkan folder XML/JSON (misal: data/xml):");
        TextField folderField = new TextField();
        folderField.setPromptText("contoh: data/xml");
        //
        ComboBox<String> formatDropdown = new ComboBox<>();
        formatDropdown.getItems().addAll("XML", "JSON");
        formatDropdown.setValue("XML"); // Default ke XML
        Button browseButton = new Button("Browse");

        browseButton.setOnAction(evt -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Pilih Folder XML/JSON");

            String currentDir = System.getProperty("user.dir");
            String extension = formatDropdown.getValue();
            String testPath = currentDir.substring(0, currentDir.lastIndexOf(File.separator)) + File.separator + "app" + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "data" + File.separator + extension;
            File initialDirectory = new File(testPath);
            System.out.println("Initial Directory: " + initialDirectory.getAbsolutePath());
            if (initialDirectory.exists()) {
                directoryChooser.setInitialDirectory(initialDirectory);
            }
            
            File selectedDirectory = directoryChooser.showDialog(primaryStage);
            if (selectedDirectory != null) {
            folderField.setText(selectedDirectory.getAbsolutePath());
            }
        });

        // HBox untuk TextField dan Browse button
        HBox pathBox = new HBox(10, folderField, formatDropdown, browseButton);
        pathBox.setAlignment(Pos.CENTER);
        // Tombol Load Data
        Button loadButton = new Button("Load Data");
        loadButton.setDisable(true);
        loadButton.setDefaultButton(true);

        // validasi jika folderfieldnya kosong
        folderField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.trim().isEmpty()) {
                loadButton.setDisable(true);
            } else {
                loadButton.setDisable(false);
            }
        });
        loadButton.setOnAction(evt -> {
            String folderPath = folderField.getText().trim();
            boolean loaded = DataLoader.loadData(folderPath, formatDropdown.getValue());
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

        VBox vbox = new VBox(10, logoView, label, pathBox, loadButton);
        vbox.setAlignment(Pos.CENTER); // Tambahkan ini
        vbox.setPadding(new Insets(20));
        vbox.getStyleClass().add("login-container");

        label.getStyleClass().add("login-label");
        folderField.getStyleClass().add("input-field");
        browseButton.getStyleClass().add("primary-button");
        loadButton.getStyleClass().add("primary-button");

        Scene scene = new Scene(vbox, 600, 300);
        scene.getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Menampilkan pilihan role setelah data berhasil diload.
     * Dua tombol: Admin atau Kurir.
     */
    public void showRoleSelection(Stage stage) {
        stage.setTitle("Pilih Role");

        // Add logo at the top
        javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(
                new javafx.scene.image.Image(getClass().getResourceAsStream("/logo/logo.png"))
        );
        logoView.setFitHeight(80);
        logoView.setPreserveRatio(true);
        logoView.getStyleClass().add("app-logo");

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

        VBox vbox = new VBox(15,logoView, prompt, btnAdmin, btnCourier);
        vbox.setAlignment(Pos.CENTER); // Tambahkan ini
        vbox.setPadding(new Insets(20));
        vbox.getStyleClass().add("role-container");

        prompt.getStyleClass().add("login-label");
        btnAdmin.getStyleClass().add("role-button");
        btnCourier.getStyleClass().add("role-button");

        Scene scene = new Scene(vbox, 600, 300);
        scene.getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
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
