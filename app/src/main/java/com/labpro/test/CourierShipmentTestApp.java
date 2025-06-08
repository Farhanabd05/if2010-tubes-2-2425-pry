package com.labpro.test;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Controller.CourierShipmentController;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDate;

// tes paginasi dan tampilan halaman kurir
public class CourierShipmentTestApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/couriershipment.fxml"));
        Parent root = loader.load();

        CourierShipmentController ctrl = loader.getController();

        Courier courier = new Courier(
                "Kurir Test",
                Gender.MALE,
                "081234567890",
                null,
                LocalDate.of(1990, 1, 1)
        );
        Admin.getInstance().addCourier(courier);

        for (int i = 1; i <= 100; i++) {
            Shipment s = new Shipment(
                    "Alamat " + i,
                    ShipmentType.DOMESTIC,
                    ShipmentStatus.MENUNGGU_KONFIRMASI,
                    "Pengirim " + i,
                    "0812" + String.format("%06d", i),
                    "Penerima " + i,
                    "0822" + String.format("%06d", i),
                    null,
                    null
            );
            s.setCourier(courier);
            Admin.getInstance().addShipment(s);
        }

        primaryStage.setTitle("Courier Shipment Management");
        primaryStage.setScene(new Scene(root,900 , 600));
        ctrl.initForCourier(courier, primaryStage);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
