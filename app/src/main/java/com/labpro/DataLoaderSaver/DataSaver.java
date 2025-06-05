package com.labpro.DataLoaderSaver;

import com.labpro.Admin.Admin;

public class DataSaver {
        /**
     * Mencoba memuat berkas-berkas XML: couriers.xml, parcels.xml, shipments.xml
     * dari folderPath. 
     *
     * @param folderPath path folder tempat file XML berada (contoh: "data/xml")
     * @return true jika semua file berhasil dimuat, false jika ada error
     */
    public static boolean saveData(String folderPath, String extension) {
    try {
        if (extension == null || extension.isEmpty()) {
            throw new IllegalArgumentException("Extension tidak boleh kosong");
        }
        String courierFile = folderPath + "/couriers." + extension.toLowerCase();
        String parcelFile = folderPath + "/parcels." + extension.toLowerCase();
        String shipmentFile = folderPath + "/shipments." + extension.toLowerCase();

        // panggil method save dari admin
        Admin admin = Admin.getInstance();
        if (extension.equals("XML")) {
            // Jika extension adalah XML, panggil saveAll dari Admin
            admin.saveAllCouriersToXML(courierFile);
            admin.saveAllParcelsToXML(parcelFile);
            admin.saveAllShipmentsToXML(shipmentFile);
        } else if (extension.equals("JSON")) {
            // Jika extension adalah JSON, panggil saveAll dari Admin
            admin.saveAllCouriersToJSON(courierFile);
            admin.saveAllParcelsToJSON(parcelFile);
            admin.saveAllShipmentsToJSON(shipmentFile);
        } else {
            throw new IllegalArgumentException("Unsupported file extension: " + extension);
        }
        System.out.println("semua data berhasil dimuat dari " + folderPath);
        // Kembalikan true jika semua file berhasil dimuat, false jika ada error
        return true;
    } catch (Exception e) {
        // Tangani error jika ada
        System.err.println("Error saveing data: " + e.getMessage());
        return false;
    }
    }
}
