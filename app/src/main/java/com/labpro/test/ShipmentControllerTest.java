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
                Parcel parcel2 = new Parcel(50, 50, 50, 500, "Books");
                Parcel parcel3 = new Parcel(30, 30, 30, 300, "Clothes");
                Parcel parcel4 = new Parcel(20, 20, 20, 200, "Toys");
                Parcel parcel5 = new Parcel(10, 10, 10, 100, "Food");
                Parcel parcel6 = new Parcel(5, 5, 5, 50, "Documents");
                Parcel parcel7 = new Parcel(1, 1, 1, 10, "Miscellaneous");
                Parcel parcel8 = new Parcel(2, 2, 2, 20, "Fragile");
                Parcel parcel9 = new Parcel(3, 3, 3, 30, "Heavy");
                s.addParcel(parcel8);
                s.addParcel(parcel7);
                s.addParcel(parcel6);
                s.addParcel(parcel5);
                s.addParcel(parcel4);
                s.addParcel(parcel3);
                s.addParcel(parcel2);
                s.addParcel(parcel);
                ShipmentLog log = new ShipmentLog(ShipmentStatus.MENUNGGU_KONFIRMASI, ShipmentStatus.DIPROSES, "Test Log " + i);
                ShipmentLog log2 = new ShipmentLog(ShipmentStatus.DIPROSES, ShipmentStatus.DIKIRIM, "Test Log 2 " + i);
                ShipmentLog log3 = new ShipmentLog(ShipmentStatus.DIKIRIM, ShipmentStatus.TIBA_DI_TUJUAN, "Test Log 3 " + i);
                ShipmentLog log4 = new ShipmentLog(ShipmentStatus.TIBA_DI_TUJUAN, ShipmentStatus.DIPROSES, "Test Log 4 " + i);
                ShipmentLog log5 = new ShipmentLog(ShipmentStatus.DIPROSES, ShipmentStatus.TIBA_DI_TUJUAN, "Test Log 5 " + i);
                ShipmentLog log6 = new ShipmentLog(ShipmentStatus.TIBA_DI_TUJUAN, ShipmentStatus.GAGAL, "Test Log 6 " + i);
                ShipmentLog log7 = new ShipmentLog(ShipmentStatus.GAGAL, ShipmentStatus.MENUNGGU_KONFIRMASI, "Test Log 7 " + i);
                ShipmentLog log8 = new ShipmentLog(ShipmentStatus.MENUNGGU_KONFIRMASI, ShipmentStatus.DIPROSES, "Test Log 8 " + i);
                ShipmentLog log9 = new ShipmentLog(ShipmentStatus.DIPROSES, ShipmentStatus.DIKIRIM, "Test Log 9 " + i);
                ShipmentLog log10 = new ShipmentLog(ShipmentStatus.DIKIRIM, ShipmentStatus.TIBA_DI_TUJUAN, "Test Log 10 " + i);
                s.addLog(log10);
                s.addLog(log9);
                s.addLog(log8);
                s.addLog(log7);
                s.addLog(log6);
                s.addLog(log5);
                s.addLog(log3);
                s.addLog(log4);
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