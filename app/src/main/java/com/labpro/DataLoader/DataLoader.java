package com.labpro.DataLoader;

import com.labpro.Admin.Admin;

/**
 * DataLoader bertanggung jawab memanggil fungsi-fungsi di Admin untuk
 * memuat (load) semua data dari file XML ke dalam repository.
 */

public class DataLoader {
    /**
     * Mencoba memuat berkas-berkas XML: couriers.xml, parcels.xml, shipments.xml
     * dari folderPath. 
     *
     * @param folderPath path folder tempat file XML berada (contoh: "data/xml")
     * @return true jika semua file berhasil dimuat, false jika ada error
     */
    public static boolean loadData(String folderPath) {
    try {
        String courierFile = folderPath + "/couriers.xml";
        String parcelFile = folderPath + "/parcels.xml";
        String shipmentFile = folderPath + "/shipments.xml";

        // panggil method load dari admin
        Admin admin = Admin.getInstance();
        admin.loadAllCouriersFromXML(courierFile);
        admin.loadAllParcelsFromXML(parcelFile);
        admin.loadAllShipmentsFromXML(shipmentFile);
        System.out.println("semua data berhasil dimuat dari " + folderPath);
        // Kembalikan true jika semua file berhasil dimuat, false jika ada error
        return true;
    } catch (Exception e) {
        // Tangani error jika ada
        System.err.println("Error loading data: " + e.getMessage());
        return false;
    }
    }
}
