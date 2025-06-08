package com.labpro.Admin;
import com.labpro.Logistic.*;
import com.labpro.Logistic.enums.*;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Adapter.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
/**
 * Kelas Admin menggunakan pola Singleton untuk memastikan hanya ada satu objek Admin
 * yang aktif di seluruh aplikasi. Pola ini dipilih sebagai salah satu implementasi
 * Design Pattern sesuai ketentuan spesifikasi (Minimal 5 design pattern) :contentReference[oaicite:0]{index=0}.
 */
public class Admin {
    // Instance tunggal Admin
    private static Admin instance = null;

    // Contoh atribut (nanti akan diganti dengan Repository/Adapter yang sebenarnya)
    private GenericRepository<Courier> courierRepo;
    private GenericRepository<Parcel> parcelRepo;
    private ShipmentRepository shipmentRepo;
    private AdapterToXMLCourier courierAdapter;
    private AdapterToXMLParcel parcelAdapter;
    private AdapterToXMLShipment shipmentAdapter;
    private AdapterToJSONCourier courierJSONAdapter;
    private AdapterToJSONParcel parcelJSONAdapter;
    private AdapterToJSONShipment shipmentJSONAdapter;
    private String adminNames;
    private String currentPath;
    private String currentExt;
    // Konstruktor private agar tidak dapat diinstansiasi dari luar
    private Admin() {
        // Inisialisasi repository/adapter placeholder
        this.courierRepo = new GenericRepository<Courier>(Courier::getId);
        this.parcelRepo = new GenericRepository<Parcel>(Parcel::getId);
        this.shipmentRepo =  new ShipmentRepository();
        this.courierAdapter = new AdapterToXMLCourier();
        this.parcelAdapter = new AdapterToXMLParcel();
        this.shipmentAdapter = new AdapterToXMLShipment();
        this.courierJSONAdapter = new AdapterToJSONCourier();
        this.parcelJSONAdapter = new AdapterToJSONParcel();
        this.shipmentJSONAdapter = new AdapterToJSONShipment();
        this.adminNames = "admin";
        this.currentPath = "";
        this.currentExt = "";
    }

    public String getCurrentPath() {
        return currentPath;
    }
    public void setCurrentPath(String currentPath) {
        this.currentPath = currentPath;
    }
    public String getCurrentExt() {
        return currentExt;
    }
    public void setCurrentExt(String currentExt) {
        this.currentExt = currentExt;
    }
    public static Admin getAdmin() {
        return instance;
    }
    /**
     * Mengembalikan instance tunggal Admin.
     * Jika belum dibuat, maka dibuat terlebih dahulu.
     *
     * @return Admin instance tunggal
     */
    public static synchronized Admin getInstance() {
        if (instance == null) {
            instance = new Admin();
        }
        return instance;
    }

    public void addCourier(Courier courier) {
        // placeholder: nanti panggil 
        Objects.requireNonNull(courier, "Courier tidak boleh null");
        courierRepo.add(courier);
        System.out.println("Menambahkan kurir: " + courier.getName());
    }
    public void addParcel(Parcel parcel) {
        // placeholder: nanti panggil 
        Objects.requireNonNull(parcel, "Parcel tidak boleh null");
        parcelRepo.add(parcel);
        System.out.println("Menambahkan parcel: " + parcel.getItemType());
    }
    public void addShipment(Shipment shipment) {
        // placeholder: nanti panggil 
        Objects.requireNonNull(shipment, "Shipment tidak boleh null");
        shipmentRepo.add(shipment);
        System.out.println("Menambahkan shipment: " + shipment.getDestination());
    }

    public Courier getCourier(int id) {
        // placeholder: nanti panggil 
        return courierRepo.get(id);
    }
    public Parcel getParcel(int id) {
        // placeholder: nanti panggil 
        return parcelRepo.get(id);
    }
    public Shipment getShipment(int id) {
        // placeholder: nanti panggil 
        return shipmentRepo.get(id);
    }

    public void removeCourier(int id) {
        // placeholder: nanti panggil 
        courierRepo.remove(id);
        System.out.println("Menghapus kurir dengan ID: " + id);
    }
    public void removeParcel(int id) {
        // placeholder: nanti panggil 
        parcelRepo.remove(id);
        System.out.println("Menghapus parcel dengan ID: " + id);
    }
    public void removeShipment(int id) {
        Shipment s = shipmentRepo.get(id);
        if (s == null) throw new IllegalArgumentException("Shipment tidak ditemukan");
        s.setParcelIfShipmentDeleted(); // kembalikan status parsel ke UNREGISTERED
        shipmentRepo.remove(id);
        System.out.println("Menghapus shipment dengan ID: " + id);
    }

    public GenericRepository<Courier> getAllCouriers() {
        // placeholder: nanti panggil
        return courierRepo;
    }
    public GenericRepository<Parcel> getAllParcels() {
        // placeholder: nanti panggil 
        return parcelRepo;
    }
    public ShipmentRepository getAllShipments() {
        // placeholder: nanti panggil 
        return shipmentRepo;
    }
    /**
     * Contoh metode placeholder untuk mengupdate kurir.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
    public void updateCourier(Courier courier) {
        // placeholder: nanti panggil 
        Objects.requireNonNull(courier, "Courier tidak boleh null");
        courierRepo.update(courier);
        System.out.println("Mengupdate kurir: " + courier.getName());
    }
    public void updateParcel(Parcel parcel) {
        // placeholder: nanti panggil 
        Objects.requireNonNull(parcel, "Parcel tidak boleh null");
        parcelRepo.update(parcel);
        System.out.println("Mengupdate parcel: " + parcel.getItemType());
    }
    public void updateShipment(Shipment shipment) {
        // placeholder: nanti panggil 
        Objects.requireNonNull(shipment, "Shipment tidak boleh null");
        shipmentRepo.update(shipment);
        System.out.println("Mengupdate shipment: " + shipment.getDestination());
    }
    /**
     * Contoh metode placeholder untuk mencari kurir berdasarkan nama.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
    public List<Shipment> searchShipmentByDestination(String destination) {
        // Gunakan fungsi search dari ShipmentRepository dengan destination sebagai query
        Map<String, String> searchCriteria = new HashMap<>();
        searchCriteria.put("query", destination);
        searchCriteria.put("type", "ALL");
        searchCriteria.put("status", "ALL");
        
        return shipmentRepo.search(searchCriteria).stream()
                .filter(shipment -> shipment.getDestination().toLowerCase().contains(destination.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Shipment> searchShipmentBySenderName(String senderName) {
        // Gunakan fungsi search dari ShipmentRepository dengan sender_name sebagai query
        Map<String, String> searchCriteria = new HashMap<>();
        searchCriteria.put("query", senderName);
        searchCriteria.put("type", "ALL");
        searchCriteria.put("status", "ALL");
        
        return shipmentRepo.search(searchCriteria).stream()
                .filter(shipment -> shipment.getSenderName().toLowerCase().contains(senderName.toLowerCase()))
                .collect(Collectors.toList());
    }
    public List<Shipment> searchShipmentByReceiverName(String receiverName) {
        // Gunakan fungsi search dari ShipmentRepository dengan receiver_name sebagai query
        Map<String, String> searchCriteria = new HashMap<>();
        searchCriteria.put("query", receiverName);
        searchCriteria.put("type", "ALL");
        searchCriteria.put("status", "ALL");
        
        return shipmentRepo.search(searchCriteria).stream()
                .filter(shipment -> shipment.getReceiverName().toLowerCase().contains(receiverName.toLowerCase()))
                .collect(Collectors.toList());
    }
    public List<Shipment> searchShipmentByCourierName(String courierName) {
        // Gunakan fungsi search dari ShipmentRepository dengan courier_name sebagai query
        Map<String, String> searchCriteria = new HashMap<>();
        searchCriteria.put("query", courierName);
        searchCriteria.put("type", "ALL");
        searchCriteria.put("status", "ALL");
        
        return shipmentRepo.search(searchCriteria).stream()
                .filter(shipment -> shipment.getCourier() != null && 
                                    shipment.getCourier().getName().toLowerCase().contains(courierName.toLowerCase()))
                .collect(Collectors.toList());
    }
    public List<Shipment> searchShipmentByStatus(ShipmentStatus status) {
        // Gunakan fungsi search dari ShipmentRepository dengan status sebagai query
        Map<String, String> searchCriteria = new HashMap<>();
        searchCriteria.put("query", "");
        searchCriteria.put("type", "ALL");
        searchCriteria.put("status", status.toString());
        
        return shipmentRepo.search(searchCriteria).stream()
                .filter(shipment -> shipment.getShipmentStatus() == status)
                .collect(Collectors.toList());
    }
    public List<Shipment> searchShipmentByType(ShipmentType type) {
        // Gunakan fungsi search dari ShipmentRepository dengan type sebagai query
        Map<String, String> searchCriteria = new HashMap<>();
        searchCriteria.put("query", "");
        searchCriteria.put("type", type.toString());
        searchCriteria.put("status", "ALL");
        
        return shipmentRepo.search(searchCriteria).stream()
                .filter(shipment -> shipment.getShipmentType() == type)
                .collect(Collectors.toList());
    }

    public int getCourierCount() {
        // placeholder: nanti panggil 
        return courierRepo.getAll().size();
    }
    public int getParcelCount() {
        // placeholder: nanti panggil 
        return parcelRepo.getAll().size();
    }
    public int getShipmentCount() {
        // placeholder: nanti panggil 
        return shipmentRepo.getAll().size();
    }

    public void clearAllCouriers() {
        // placeholder: nanti panggil 
        courierRepo.clear();
        System.out.println("Semua kurir telah dihapus.");
    }
    public void clearAllParcels() {
        // placeholder: nanti panggil 
        parcelRepo.clear();
        System.out.println("Semua parcel telah dihapus.");
    }
    public void clearAllShipments() {
        // placeholder: nanti panggil 
        shipmentRepo.clear();
        System.out.println("Semua shipment telah dihapus.");
    }
/**
     * Contoh metode placeholder untuk memeriksa apakah kurir ada.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
    public boolean containsCourier(int id) {
        // placeholder: nanti panggil 
        return courierRepo.contains(id);
    }
    public boolean containsParcel(int id) {
        // placeholder: nanti panggil 
        return parcelRepo.contains(id);
    }
    public boolean containsShipment(int id) {
        // placeholder: nanti panggil 
        return shipmentRepo.contains(id);
    }
    public boolean authenticate(String username) {
        // periksa apakah username ada di data Admin
        // (spesifikasi: jika tidak ditemukan tampilkan error, jika ditemukan, login sukses)
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Error: Username tidak boleh kosong.");
            return false;
        }
        // Coba login sebagai admin terlebih dahulu
        if (loginAsAdmin(username)) {
            System.out.println("Login sukses sebagai Admin: " + username);
            return true; // jika ditemukan, login sukses
        }

        // Jika bukan admin, coba login sebagai courier
        if (loginAsCourier(username)) {
            System.out.println("Login sukses sebagai Kurir: " + username);
            return true; // jika ditemukan, login sukses
        }
        // Jika tidak ditemukan sebagai admin maupun courier
        System.out.println("Error: Username tidak ditemukan.");
        return false;
    }

    // soft delete kurir jika kurir sudah melakukan pengiriman
    public void softDeleteCourier(int id) {
        // check di shipmentRepo apakah ada shipment yang menggunakan kurir ini
        List<Shipment> shipments = shipmentRepo.getShipmentsByCourierId(id);
        if (shipments.size() > 0) {
            // jika ada, lakukan soft delete
            Courier courier = courierRepo.get(id);
            if (courier != null) {
                courier.softDelete();
                courierRepo.update(courier);
                // untuk semua shipment courier dibuat gagal
                for (Shipment shipment : shipments) {
                    shipment.setShipmentStatus(ShipmentStatus.GAGAL);
                    shipmentRepo.update(shipment);
                }
                System.out.println("Kurir dengan ID " + id + " telah di-soft delete.");
                System.out.println("Kurir ini masih memiliki shipment yang aktif, tidak dapat dihapus secara permanen.");
            } else {
                System.out.println("Courier dengan ID " + id + " tidak ditemukan.");
            }
        } else {
            System.out.println("Tidak ada shipment yang menggunakan kurir dengan ID " + id + ".");
            // delete langsung jika tidak ada shipment
            courierRepo.remove(id);
        }
    }

    public void saveAllCouriersToXML(String filePath) {
        // panggil adapter untuk menyimpan semua kurir ke XML
        courierAdapter.writeAllCourier(courierRepo, filePath);
    }

    public void loadAllCouriersFromXML(String filePath) {
        // panggil adapter untuk memuat semua kurir dari XML
        courierAdapter.readAllCourier(courierRepo, filePath);
    }

    public void saveAllParcelsToXML(String filePath) {
        // panggil adapter untuk menyimpan semua parcel ke XML
        parcelAdapter.writeAllParcel(parcelRepo, filePath);
    }

    public void loadAllParcelsFromXML(String filePath) {
        // panggil adapter untuk memuat semua parcel dari XML
        parcelAdapter.readAllParcel(parcelRepo, filePath);
    }

    public void saveAllShipmentsToXML(String filePath) {
        // panggil adapter untuk menyimpan semua shipment ke XML
        shipmentAdapter.writeAllShipment(shipmentRepo, filePath);
    }

    public void loadAllShipmentsFromXML(String filePath) {
        // panggil adapter untuk memuat semua shipment dari XML
        shipmentAdapter.readAllShipment(shipmentRepo, filePath);
    }

    public void saveAllCouriersToJSON(String filePath) {
        // panggil adapter untuk menyimpan semua kurir ke JSON
        courierJSONAdapter.writeAllCourier(courierRepo, filePath);
    }
    public void loadAllCouriersFromJSON(String filePath) {
        // panggil adapter untuk memuat semua kurir dari JSON
        courierJSONAdapter.readAllCourier(courierRepo, filePath);
    }
    public void saveAllParcelsToJSON(String filePath) {
        // panggil adapter untuk menyimpan semua parcel ke JSON
        parcelJSONAdapter.writeAllParcel(parcelRepo, filePath);
    }
    public void loadAllParcelsFromJSON(String filePath) {
        // panggil adapter untuk memuat semua parcel dari JSON
        parcelJSONAdapter.readAllParcel(parcelRepo, filePath);
    }
    public void saveAllShipmentsToJSON(String filePath) {
        // panggil adapter untuk menyimpan semua shipment ke JSON
        shipmentJSONAdapter.writeAllShipment(shipmentRepo, filePath);
    }
    public void loadAllShipmentsFromJSON(String filePath) {
        // panggil adapter untuk memuat semua shipment dari JSON
        shipmentJSONAdapter.readAllShipment(shipmentRepo, filePath);
    }

    public boolean loginAsCourier(String courierName) {
        // periksa di courierRepo apakah nama ada dan isDeleted == false
        return courierRepo.getAll().values().stream()
            .anyMatch(c -> c.getName().equals(courierName) && !c.isDeleted());
    }
    public boolean loginAsAdmin(String adminName) {
        // misalnya, simpan list<String> adminNames atau panggil AdminRepository
        return this.adminNames.equals(adminName);
    }

    public String getAdminName() {
        // placeholder: nanti panggil 
        return this.adminNames;
    }

    public Courier getCourierByName(String name) {
        if (name == null) return null;

        return courierRepo.getAll()                       // Map<Integer,Courier>
                .values()                       // Collection<Courier>
                .stream()
                .filter(c -> c.getName()
                        .equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /** Cari semua kurir yang *mengandung* kata kunci `namePart` (case-insensitive). */
    public List<Courier> searchCouriersByName(String namePart) {
        if (namePart == null) return Collections.emptyList();
        String key = namePart.toLowerCase();
        return courierRepo.getAll()
                .values()
                .stream()
                .filter(c -> c.getName()
                        .toLowerCase()
                        .contains(key))
                .collect(Collectors.toList());
    }
}
