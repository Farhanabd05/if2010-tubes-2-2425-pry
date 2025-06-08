package com.labpro.Controller;

import com.labpro.Admin.Admin;

import com.labpro.Courier.Courier;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Halaman Login Kurir (JavaFX).
 * Mirip dengan AdminLoginPage, tetapi memanggil loginAsCourier(...) pada Admin.java.
 */
public class CourierLoginPage extends Application {
    /**
     * Validasi login Kurir (dipakai di event handler dan juga untuk testing).
     * @param courierName nama yang dimasukkan user
     * @return true jika loginAsCourier(courierName) sukses, false sebaliknya
     */
    public static boolean validateCourierLogin(String courierName) {
        return Admin.getInstance().loginAsCourier(courierName);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Login Kurir");

        // Add logo at the top
        javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(
                new javafx.scene.image.Image(getClass().getResourceAsStream("/logo/logo.png"))
        );
        logoView.setFitHeight(80);
        logoView.setPreserveRatio(true);
        logoView.getStyleClass().add("app-logo");

        Label label = new Label("Nama Kurir:");
        TextField nameField = new TextField();
        nameField.setPromptText("Masukkan nama kurir");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);

        loginButton.setOnAction(evt -> {
            String courierName = nameField.getText().trim();
            if (validateCourierLogin(courierName)) {

                // ambil objek Courier yang baru saja login
                Courier courier = Admin.getInstance()
                        .getCourierByName(courierName);

                try {
                    FXMLLoader loader =
                            new FXMLLoader(getClass().getResource(
                                    "/fxml/couriershipment.fxml"));
                    Parent root = loader.load();

                    // pasarkan kurirnya
                    CourierShipmentController.showForCourier(courier);
                    primaryStage.close();          // tutup halaman login

                } catch (IOException ex) {
                    ex.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Load Error",
                            "Tidak bisa membuka halaman kurir.");
                }

            } else {
                showAlert(Alert.AlertType.ERROR, "Login Gagal",
                        "Nama Kurir tidak valid atau tidak terdaftar.");
            }
        });

        VBox vbox = new VBox(10, logoView, label, nameField, loginButton);
        vbox.setPadding(new Insets(20));
        vbox.getStyleClass().add("login-container");

        label.getStyleClass().add("login-label");
        nameField.getStyleClass().add("input-field");
        loginButton.getStyleClass().add("primary-button");

        Scene scene = new Scene(vbox, 600, 300);
        scene.getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void show() {
        Application.launch(CourierLoginPage.class);
    }

    public static void main(String[] args) {
        CourierShipmentController.resetNotificationState();
        Application.launch(CourierLoginPage.class, args);
    }
}

