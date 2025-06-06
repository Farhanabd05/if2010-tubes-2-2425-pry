package com.labpro.Controller;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * MainController bertanggung jawab sebagai "navbar" untuk navigasi:
 * - Manajemen Pengiriman (Shipment)
 * - Manajemen Parsel (Parcel)
 * - Manajemen Kurir (Courier)
 * 
 * Sesuai Spesifikasi (hal. 5): semua fitur harus dapat diakses melalui GUI.
 */
public class MainController extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Root layout
        BorderPane root = new BorderPane();

        // HBox sebagai navbar di atas
        HBox navBar = new HBox(10); // spasi horizontal = 10px
        navBar.setPadding(new Insets(10)); // margin di dalam HBox = 10px
        Button shipmentsButton = new Button("Shipments");
        Button parcelsButton   = new Button("Parcels");
        Button couriersButton  = new Button("Couriers");
        navBar.getChildren().addAll(shipmentsButton, parcelsButton, couriersButton);
        root.setTop(navBar);

        // Placeholder awal: tampilkan halaman Shipments
        ShipmentController shipmentController = new ShipmentController();
        root.setCenter(shipmentController.getView());

        // Aksi klik pada tombol "Shipments"
        shipmentsButton.setOnAction(e -> {
            // ShipmentController shipmentController = new ShipmentController();
            root.setCenter(shipmentController.getView());
        });

        // Aksi klik pada tombol "Parcels"
        parcelsButton.setOnAction(e -> {
            // Di tahap berikutnya, ganti dengan panggilan ke ParcelController
            root.setCenter(new Label("Tampilan Manajemen Parsel (ParcelController)"));
        });

        // Aksi klik pada tombol "Couriers"
        couriersButton.setOnAction(e -> {
            // Di tahap berikutnya, ganti dengan panggilan ke CourierController
            root.setCenter(new Label("Tampilan Manajemen Kurir (CourierController)"));
        });

        // Buat dan tampilkan Scene
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("OWCA Logistics - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
