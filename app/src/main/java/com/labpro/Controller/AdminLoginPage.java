package com.labpro.Controller;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.labpro.Admin.Admin;
/**
 * Halaman Login Admin (JavaFX). 
 * Spesifikasi mewajibkan JavaFX sebagai GUI :contentReference[oaicite:1]{index=1}.
 */
public class AdminLoginPage extends Application {
    /**
     * Validasi login Admin (dipakai di event handler dan juga untuk testing).
     * @param username nama yang dimasukkan user
     * @return true jika loginAsAdmin(username) sukses, false sebaliknya
     */
    public static boolean validateAdminLogin(String username) {
        return Admin.getInstance().loginAsAdmin(username);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Login Admin");

        // Add logo at the top
        javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(
                new javafx.scene.image.Image(getClass().getResourceAsStream("/logo/logo.png"))
        );
        logoView.setFitHeight(80);
        logoView.setPreserveRatio(true);
        logoView.getStyleClass().add("app-logo");

        // Label dan field untuk username
        Label label = new Label("Username Admin:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Masukkan username");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);

        // Ketika tombol Login ditekan
        loginButton.setOnAction(evt -> {
            String username = usernameField.getText().trim();
            if (validateAdminLogin(username)) {
                // showAlert(Alert.AlertType.INFORMATION, "Login Sukses", "Anda berhasil login sebagai Admin."); 
                // TODO: panggil AdminDashboard.show(); (belum diimplementasi)
                try {
                    new MainController().start(new Stage());
                    primaryStage.close(); // Tutup AdminLoginPage setelah berhasil membuka ShipmentController
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Login Gagal", "Username Admin tidak valid.");
            }
        });

        // Layout: VBox dengan spasi 10px dan padding 20px
        VBox vbox = new VBox(10, logoView, label, usernameField, loginButton);
        vbox.getStyleClass().add("login-container");
        label.getStyleClass().add("login-label");
        usernameField.getStyleClass().add("input-field");
        loginButton.getStyleClass().add("primary-button");

        vbox.setPadding(new Insets(20));

        Scene scene = new Scene(vbox, 600, 300);
        scene.getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /** 
     * Helper untuk menampilkan dialog Alert. 
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Method ini bisa dipanggil dari class lain untuk langsung menampilkan Login Admin,
     * misal: AdminLoginPage.show();
     */
    public static void show() {
        Application.launch(AdminLoginPage.class);
    }

    public static void main(String[] args) {
        Application.launch(AdminLoginPage.class, args);
    }
}
