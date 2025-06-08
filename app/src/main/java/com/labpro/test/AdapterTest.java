// File: AdapterTest.java
package com.labpro.test;

import com.labpro.Adapter.AdapterToXMLCourier;
import com.labpro.Adapter.AdapterToXMLParcel;
import com.labpro.Adapter.AdapterToXMLShipment;
import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.GenericRepository;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.ShipmentLog;
import com.labpro.Logistic.ShipmentRepository;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Kelas ini melakukan _manual unit testing_ (tanpa JUnit) 
 * untuk memastikan bahwa AdapterToXMLCourier, AdapterToXMLParcel, dan AdapterToXMLShipment
 * dapat menulis dan membaca objek ke/dari file XML dengan benar.
 *
 * Sesuai spesifikasi "Data Store" pada dokumen Spesifikasi Tubes OWCA Logistics,
 * kita wajib memisahkan detail penyimpanan (XML) dengan logika bisnis
 * menggunakan Adapter Pattern.
 *
 * Gunakan -ea (enable assertions) saat menjalankan:
 *    mvn compile && mvn exec:java -Dexec.mainClass="com.labpro.test.AdapterTest" -Dexec.vmOptions="-ea"
 *
 * Jika assertion gagal, JVM akan melempar AssertionError.
 * 
 */
public class AdapterTest {

    public static void main(String[] args) {
        // Jalankan satu per satu agar mudah menelusur apabila terjadi kegagalan.
        testCourierAdapter();
        testParcelAdapter();
        testShipmentAdapter();

        System.out.println("=== Semua pengujian adapter berhasil. ===");
    }

    /**
     * Menguji AdapterToXMLCourier: menulis dan membaca ulang objek Courier.
     */
    private static void testCourierAdapter() {
        System.out.println(">>> Mulai testCourierAdapter");

        // 1. Siapkan repository dan tambahkan beberapa objek Courier contoh
        GenericRepository<Courier> courierRepo = new GenericRepository<>(Courier::getId);
        Courier c1 = new Courier("Agus", Gender.MALE, "08123456789", "/path/to/photo1.jpg", LocalDate.of(1990, 5, 17));
        Courier c2 = new Courier("Budi", Gender.FEMALE, "08987654321", "/path/to/photo2.png", LocalDate.of(1985, 12, 24));
        // Tandai satu courier sebagai dihapus (isDeleted) untuk menguji read_isDeleted
        c2.softDelete();

        courierRepo.add(c1);
        courierRepo.add(c2);

        // 2. Tulis semua Courier ke file XML sementara
        String fileCourierXml = "temp_courier_test.xml";
        AdapterToXMLCourier courierAdapter = new AdapterToXMLCourier();
        courierAdapter.writeAllCourier(courierRepo, fileCourierXml);

        // 3. Baca ulang data Courier dari file XML
        GenericRepository<Courier> loadedCourierRepo = new GenericRepository<>(Courier::getId);
        courierAdapter.readAllCourier(loadedCourierRepo, fileCourierXml);

        // 4. Verifikasi isi map
        // Pastikan jumlah objek sesuai
        assert loadedCourierRepo.size() == 2 : "Jumlah courier yang dibaca harus 2, tapi dapat " + loadedCourierRepo.size();

        // Verifikasi field–field masing–masing Courier
        Courier c1Loaded = loadedCourierRepo.get(c1.getId());
        assert c1Loaded != null : "Courier dengan ID " + c1.getId() + " tidak ditemukan pada hasil baca.";
        assert c1Loaded.getName().equals(c1.getName()) : "Nama courier tidak sama";
        assert c1Loaded.getGender() == c1.getGender() : "Gender courier tidak sama";
        assert c1Loaded.getPhoneNumber().equals(c1.getPhoneNumber()) : "Nomor telepon courier tidak sama";
        assert c1Loaded.getPhotoPath().equals(c1.getPhotoPath()) : "PhotoPath courier tidak sama";
        assert c1Loaded.getBirthDate().equals(c1.getBirthDate()) : "BirthDate courier tidak sama";
        assert c1Loaded.isDeleted() == c1.isDeleted() : "Status isDeleted courier tidak sama";

        Courier c2Loaded = loadedCourierRepo.get(c2.getId());
        assert c2Loaded != null : "Courier dengan ID " + c2.getId() + " tidak ditemukan pada hasil baca.";
        assert c2Loaded.isDeleted() : "Courier yang telah di-soft-delete harus tercatat isDeleted=true";

        // 5. Hapus file sementara
        // deleteFileIfExists(fileCourierXml);

        System.out.println(">>> testCourierAdapter selesai tanpa error.");
    }

    /**
     * Menguji AdapterToXMLParcel: menulis dan membaca ulang objek Parcel.
     */
    private static void testParcelAdapter() {
        System.out.println(">>> Mulai testParcelAdapter");

        // 1. Siapkan repository dan tambahkan objek Parcel contoh
        GenericRepository<Parcel> parcelRepo = new GenericRepository<>(Parcel::getId);
        Parcel p1 = new Parcel(1, 150.0, 75.0, 40.0, 300.0, "Dokumen", ParcelStatus.UNREGISTERED, null);
        Parcel p2 = new Parcel(2, 120.0, 60.0, 30.0, 250.0, "Aksesoris", ParcelStatus.UNREGISTERED, null);
        Parcel p3 = new Parcel(3, 200.0, 100.0, 50.0, 500.0, "Barang Pecah Belah", ParcelStatus.UNREGISTERED, null);
        parcelRepo.add(p1);
        parcelRepo.add(p2);
        parcelRepo.add(p3);

        // 2. Tulis semua Parcel ke file XML sementara
        String fileParcelXml = "temp_parcel_test.xml";
        AdapterToXMLParcel parcelAdapter = new AdapterToXMLParcel();
        parcelAdapter.writeAllParcel(parcelRepo, fileParcelXml);

        // 3. Baca ulang data Parcel dari file XML
        GenericRepository<Parcel> loadedParcelRepo = new GenericRepository<>(Parcel::getId);
        parcelAdapter.readAllParcel(loadedParcelRepo, fileParcelXml);

        // 4. Verifikasi isi map
        assert loadedParcelRepo.size() == 2 : "Jumlah parcel yang dibaca harus 2, tapi dapat " + loadedParcelRepo.size();

        Parcel p1Loaded = loadedParcelRepo.get(p1.getId());
        assert p1Loaded != null : "Parcel dengan ID " + p1.getId() + " tidak ditemukan.";
        assert Double.compare(p1Loaded.getLength(), p1.getLength()) == 0 : "Length parcel tidak sama";
        assert Double.compare(p1Loaded.getWidth(), p1.getWidth()) == 0 : "Width parcel tidak sama";
        assert Double.compare(p1Loaded.getHeight(), p1.getHeight()) == 0 : "Height parcel tidak sama";
        assert Double.compare(p1Loaded.getWeight(), p1.getWeight()) == 0 : "Weight parcel tidak sama";
        assert p1Loaded.getItemType().equals(p1.getItemType()) : "ItemType parcel tidak sama";
        assert p1Loaded.getParcelStatus() == p1.getParcelStatus() : "ParcelStatus tidak sama";

        Parcel p2Loaded = loadedParcelRepo.get(p2.getId());
        assert p2Loaded != null : "Parcel dengan ID " + p2.getId() + " tidak ditemukan.";
        assert p2Loaded.getParcelStatus() == p2.getParcelStatus() : "ParcelStatus kedua tidak sama";

        // 5. Hapus file sementara
        // deleteFileIfExists(fileParcelXml);

        System.out.println(">>> testParcelAdapter selesai tanpa error.");
    }

    /**
     * Menguji AdapterToXMLShipment: menulis dan membaca ulang objek Shipment lengkap dengan
     * daftar Parcel dan ShipmentLog.
     */
    private static void testShipmentAdapter() {
        System.out.println(">>> Mulai testShipmentAdapter");

        // 1. Siapkan repository dan tambahkan objek Shipment contoh
        ShipmentRepository shipmentRepo = new ShipmentRepository();
        // reset couter
        DomesticShipment dummy = new DomesticShipment(
            "temp", ShipmentStatus.MENUNGGU_KONFIRMASI, "temp", "1234578910", "temp", "1234578910", null, null
        );
        dummy.resetCounter(); // Reset ke 0    
        // Buat satu courier untuk dipakai penugasan
        Courier kurir = new Courier("Charlie", Gender.OTHER, "082233445566", "/path/photoC.jpg", LocalDate.of(1992, 3, 10));
        Admin admin = Admin.getInstance();
        admin.addCourier(kurir); // Simpan ke repository admin
        // Buat beberapa parcel untuk shipment
        Parcel parc1 = new Parcel(1, 150.0, 75.0, 40.0, 300.0, "Dokumen", ParcelStatus.UNREGISTERED, null);
        Parcel parc2 = new Parcel(2, 120.0, 60.0, 30.0, 250.0, "Aksesoris", ParcelStatus.UNREGISTERED, null);
        Parcel parc3 = new Parcel(3, 200.0, 100.0, 50.0, 500.0, "Barang Pecah Belah", ParcelStatus.UNREGISTERED, null);
        admin.addParcel(parc1); // Simpan ke repository admin
        admin.addParcel(parc2); // Simpan ke repository admin
        admin.addParcel(parc3); // Simpan ke repository admin
        // Buat objek Shipment
        DomesticShipment s1 = new DomesticShipment(
                1,
                "SPX0001",                        // noResi
                "Jalan Melati No.1, Jakarta",     // tujuan
                ShipmentStatus.MENUNGGU_KONFIRMASI, // status
                LocalDateTime.now(), // dateCreation
                LocalDateTime.now(), // dateUpdate
                "Ani",                             // namaPengirim
                "0811223344",                      // telpPengirim
                "Budi",                            // namaPenerima
                "08999887766",                      // telpPenerima
                null,
                null,                              // logs
                null
        );

        DomesticShipment dummyShipment = new DomesticShipment(
            2,  "SPX0002", "Jalan Melati No.1, Jakarta", ShipmentStatus.MENUNGGU_KONFIRMASI,
            LocalDateTime.now(), LocalDateTime.now(), "Ani", "0811223344", "Budi", "08999887766",
            null, null, null
        );

        // tambahkan parcel
        s1.addParcel(parc1);
        s1.addParcel(parc2);
        // ubah status dan log
        s1.updateShipmentToMenungguKurir(); // pindah status menjadi MENUNGGU_KURIR
        s1.setCourier(kurir);
        s1.markAsDelivered();                // misal langsung “Delivered”
        // Secara otomatis, setiap perpindahan status menambahkan ShipmentLog di dalam s1.getLogs()
        dummyShipment.addParcel(parc3);
        shipmentRepo.add(s1);
        shipmentRepo.add(dummyShipment); // Tambahkan dummy untuk memastikan ada lebih dari satu shipment
        System.out.println("=== ORIGINAL PARCELS DEBUG ===");
        for (Parcel p : s1.getParcels()) {
            System.out.println("Parcel ID: " + p.getId() + ", Type: " + p.getItemType() + 
                            ", Status: " + p.getParcelStatus() + ", Weight: " + p.getWeight());
        }
        System.out.println("===============================");
        // 2. Tulis semua Shipment ke file XML sementara
        String fileShipmentXml = "temp_shipment_test.xml";
        AdapterToXMLShipment shipmentAdapter = new AdapterToXMLShipment();
        shipmentAdapter.writeAllShipment(shipmentRepo, fileShipmentXml);
        try {
            java.nio.file.Files.lines(java.nio.file.Paths.get(fileShipmentXml))
                .forEach(System.out::println);
        } catch (Exception e) {
            System.err.println("Tidak dapat membaca file XML: " + e.getMessage());
        }
        // 3. Baca ulang data Shipment dari file XML
        ShipmentRepository loadedShipmentRepo = new ShipmentRepository();
        shipmentAdapter.readAllShipment(loadedShipmentRepo, fileShipmentXml);
        // Debug: Print informasi tentang apa yang dibaca
        System.out.println("=== DEBUG INFO ===");
        System.out.println("Original shipment ID: " + s1.getId());
        System.out.println("Loaded repository size: " + loadedShipmentRepo.size());
        System.out.println("All loaded shipment IDs: ");
        for (Map.Entry<Integer, Shipment> entry : loadedShipmentRepo.getAll().entrySet()) {
            System.out.println("  ID: " + entry.getKey() + ", Shipment: " + entry.getValue().getResiNumber());
            // coba print parcel yang ada di dalamnya
            List<Parcel> parcels = entry.getValue().getParcels();
            System.out.println("  Parcels: " + parcels.size());
            for (Parcel p : parcels) {
                System.out.println("    Parcel ID: " + p.getId() + ", Type: " + p.getItemType() +
                                   ", Status: " + p.getParcelStatus() + ", Weight: " + p.getWeight());
            }
        }
        System.out.println("==================");
        // 4. Verifikasi isi map
        assert loadedShipmentRepo.size() == 1 : "Jumlah shipment yang dibaca harus 1, tapi dapat " + loadedShipmentRepo.size();

        Integer firstLoadedId = loadedShipmentRepo.getAll().keySet().iterator().next();
        Shipment s1Loaded = loadedShipmentRepo.get(firstLoadedId);
        if (s1Loaded == null) {
            System.err.println("ERROR: Shipment dengan ID " + s1.getId() + " tidak ditemukan!");
            System.err.println("Available IDs: " + loadedShipmentRepo.getAll().keySet());
        }
        assert s1Loaded != null : "Shipment dengan ID " + s1.getId() + " tidak ditemukan.";
        
        // Verifikasi minimal: noResi, tujuan, tipe, namaPengirim, namaPenerima
        assert s1Loaded.getResiNumber().equals(s1.getResiNumber()) : "noResi tidak sama";
        assert s1Loaded.getDestination().equals(s1.getDestination()) : "Tujuan tidak sama";
        assert s1Loaded.getShipmentType() == s1.getShipmentType() : "ShipmentType tidak sama";
        assert s1Loaded.getSenderName().equals(s1.getSenderName()) : "NamaPengirim tidak sama";
        assert s1Loaded.getReceiverName().equals(s1.getReceiverName()) : "NamaPenerima tidak sama";

        // Verifikasi courier. Pastikan objek courier pada s1Loaded memiliki nama yang sama
        assert s1Loaded.getCourier() != null : "Courier pada Shipment loaded tidak boleh null";
        assert s1Loaded.getCourier().getName().equals(kurir.getName()) : "Nama courier tidak sama";

        // Verifikasi list parcel dengan pengecekan ukuran
        List<Parcel> loadedParcels = s1Loaded.getParcels();
        System.out.println("Loaded parcels size: " + loadedParcels.size());
        assert loadedParcels.size() == 2 : "Jumlah parcel dalam shipment harus 2, tapi dapat " + loadedParcels.size();

        // Hanya lakukan verifikasi jika ada parcel
        if (!loadedParcels.isEmpty()) {
            // Ambil masing–masing parcel dan bandingkan beberapa field penting
            Parcel lp1 = loadedParcels.get(0);
            
            // Cari parcel yang cocok dari original shipment
            boolean foundMatching = false;
            for (Parcel originalParcel : s1.getParcels()) {
                if (lp1.getItemType().equals(originalParcel.getItemType())) {
                    assert lp1.getParcelStatus() == originalParcel.getParcelStatus() : 
                        "ParcelStatus parcel tidak sama untuk " + lp1.getItemType();
                    foundMatching = true;
                    break;
                }
            }
            assert foundMatching : "Tidak ditemukan parcel yang cocok";
        } else {
            System.err.println("WARNING: Loaded shipment tidak memiliki parcel!");
        }

        // Verifikasi list log
        List<ShipmentLog> logs = s1Loaded.getLogs();
        assert logs.size() >= 1 : "Seharusnya ada paling tidak satu log akibat perubahan status";

        boolean foundDeliveredLog = logs.stream()
                .anyMatch(log -> log.getNewShipmentStatus() == ShipmentStatus.TIBA_DI_TUJUAN);
        assert foundDeliveredLog : "Log dengan status DELIVERED harus ada di dalam logs";

        // 5. Hapus file sementara
        // deleteFileIfExists(fileShipmentXml);

        System.out.println(">>> testShipmentAdapter selesai tanpa error.");
    }

    /**
     * Hapus file kalau ada.
     */
    private static void deleteFileIfExists(String path) {
        File f = new File(path);
        if (f.exists()) {
            boolean deleted = f.delete();
            assert deleted : "Gagal menghapus file sementara: " + path;
        }
    }
}
