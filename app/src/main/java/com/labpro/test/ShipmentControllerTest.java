package com.labpro.test;

import com.labpro.Admin.Admin;
import com.labpro.Controller.ShipmentController;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.InternationalShipment;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.ShipmentLog;
import com.labpro.Logistic.enums.ShipmentStatus;

import javafx.application.Application;

public class ShipmentControllerTest {
    public static void main(String[] args) {
        // Tambahkan beberapa dummy shipment agar terlihat minimal 2 halaman
        Admin repo = Admin.getInstance();
        repo.getAllShipments().getAll().clear();
        for (int i = 1; i <= 15; i++) {
            if (i % 2 == 0) {
                Shipment s = new DomesticShipment("Test Destination " + i, ShipmentStatus.MENUNGGU_KONFIRMASI,"Sender " + i, "08123456789", "Receiver " + i, "08234567890", null, null);
                Parcel parcel = new Parcel(100, 100, 100, 1000, "Electronics");
                s.addParcel(parcel);
                ShipmentLog log = new ShipmentLog(ShipmentStatus.MENUNGGU_KONFIRMASI, ShipmentStatus.DIPROSES, "Test Log " + i);
                ShipmentLog log2 = new ShipmentLog(ShipmentStatus.DIPROSES, ShipmentStatus.DIKIRIM, "Test Log 2 " + i);
                s.addLog(log);
                s.addLog(log2);
                repo.addShipment(s);
            } else {
                Shipment s2 = new InternationalShipment("Test Destination Intl " + i, ShipmentStatus.MENUNGGU_KONFIRMASI,"Sender Intl " + i, "08123456789", "Receiver Intl " + i, "08234567890", null, null, "123", "134.pdf");
                Parcel parcel = new Parcel(100, 100, 100, 1000, "Electronics");
                s2.addParcel(parcel);
                ShipmentLog log = new ShipmentLog(ShipmentStatus.MENUNGGU_KONFIRMASI, ShipmentStatus.DIPROSES, "Test Log " + i);
                s2.addLog(log);
                ShipmentLog log2 = new ShipmentLog(ShipmentStatus.DIPROSES, ShipmentStatus.DIKIRIM, "Test Log 2 " + i);
                s2.addLog(log2);
                repo.addShipment(s2);
            }
            // international shipment
        }
        // Launch JavaFX
        Application.launch(ShipmentController.class, args);
    }
}