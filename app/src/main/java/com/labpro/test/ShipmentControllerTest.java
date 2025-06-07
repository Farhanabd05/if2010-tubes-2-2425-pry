package com.labpro.test;

import com.labpro.Admin.Admin;
import com.labpro.Controller.ShipmentController;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;

import javafx.application.Application;

public class ShipmentControllerTest {
    public static void main(String[] args) {
    // Tambahkan beberapa dummy shipment agar terlihat minimal 2 halaman
    Admin repo = Admin.getInstance();
    repo.getAllShipments().getAll().clear();
    for (int i = 1; i <= 15; i++) {
            Shipment s = new DomesticShipment("Test Destination " + i, ShipmentStatus.MENUNGGU_KONFIRMASI,"Sender " + i, "08123456789", "Receiver " + i, "08234567890", null, null);
            repo.addShipment(s);
        }
        // Launch JavaFX
        Application.launch(ShipmentController.class, args);
        assert repo.getAllShipments().getAll().size() == 15 
            : "Jumlah shipment seharusnya 15, tetapi: " + repo.getAllShipments().getAll().size();
    }
}