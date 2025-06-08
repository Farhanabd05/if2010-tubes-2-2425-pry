package com.labpro.DataLoaderSaver;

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
    public static boolean loadData(String folderPath, String extension) {
    try {
        if (extension == null || extension.isEmpty()) {
            throw new IllegalArgumentException("Extension tidak boleh kosong");
        }
        String courierFile = folderPath + "/couriers." + extension.toLowerCase();
        String parcelFile = folderPath + "/parcels." + extension.toLowerCase();
        String shipmentFile = folderPath + "/shipments." + extension.toLowerCase();

        // panggil method load dari admin
        Admin admin = Admin.getInstance();
        if (extension.equals("XML")) {
            // Jika extension adalah XML, panggil loadAll dari Admin
            admin.loadAllCouriersFromXML(courierFile);
            admin.loadAllParcelsFromXML(parcelFile);
            admin.loadAllShipmentsFromXML(shipmentFile);
        } else if (extension.equals("JSON")) {
            // Jika extension adalah JSON, panggil loadAll dari Admin
            admin.loadAllCouriersFromJSON(courierFile);
            admin.loadAllParcelsFromJSON(parcelFile);
            admin.loadAllShipmentsFromJSON(shipmentFile);
        } else {
            throw new IllegalArgumentException("Unsupported file extension: " + extension);
        }
        // jika courier reponya kosong, coba throw error
        if (admin.getAllCouriers().isEmpty()) {
            throw new IllegalStateException("Tidak ada kurir yang dimuat dari file: " + courierFile);
        }
        if (admin.getAllParcels().isEmpty()) {
            throw new IllegalStateException("Tidak ada paket yang dimuat dari file: " + parcelFile);
        }
        if (admin.getAllShipments().isEmpty()) {
            throw new IllegalStateException("Tidak ada pengiriman yang dimuat dari file: " + shipmentFile);
        }
        System.out.println("semua data berhasil dimuat dari " + folderPath);
        admin.setCurrentPath(folderPath);
        admin.setCurrentExt(extension);
        // Kembalikan true jika semua file berhasil dimuat, false jika ada error
        return true;
    } catch (Exception e) {
        // Tangani error jika ada
        System.err.println("Error loading data: " + e.getMessage());
        return false;
    }
    }

    public static boolean loadData(String folderPath) {
        // Panggil loadData dengan default extension XML
        return loadData(folderPath, "XML");
    }
}
