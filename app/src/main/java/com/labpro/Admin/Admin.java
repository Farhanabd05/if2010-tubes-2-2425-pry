package com.labpro.Admin;
import com.labpro.Logistic.*;
import com.labpro.Logistic.enums.*;

import com.labpro.Courier.Courier;
import java.util.Objects;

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

    // Konstruktor private agar tidak dapat diinstansiasi dari luar
    private Admin() {
        // Inisialisasi repository/adapter placeholder
        this.courierRepo = new GenericRepository<Courier>(Courier::getId);
        this.parcelRepo = new GenericRepository<Parcel>(Parcel::getId);
        this.shipmentRepo =  new ShipmentRepository();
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

    /**
     * Contoh metode placeholder untuk menambah kurir.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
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

    /**
     * Contoh metode placeholder untuk mendapatkan kurir berdasarkan ID.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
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
    /**
     * Contoh metode placeholder untuk menghapus kurir berdasarkan ID.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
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
        // placeholder: nanti panggil 
        shipmentRepo.remove(id);
        System.out.println("Menghapus shipment dengan ID: " + id);
    }
    /**
     * Contoh metode placeholder untuk mendapatkan semua kurir.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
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
    public GenericRepository<Courier> searchCourierByName(String name) {
        // placeholder: nanti panggil 
        GenericRepository<Courier> result = new GenericRepository<>(Courier::getId);
        for (Courier courier : courierRepo.getAll().values()) {
            if (courier.getName().equalsIgnoreCase(name)) {
                result.add(courier);
            }
        }
        return result;
    }
    public GenericRepository<Parcel> searchParcelByItemType(String itemType) {
        // placeholder: nanti panggil 
        GenericRepository<Parcel> result = new GenericRepository<>(Parcel::getId);
        for (Parcel parcel : parcelRepo.getAll().values()) {
            if (parcel.getItemType().equalsIgnoreCase(itemType)) {
                result.add(parcel);
            }
        }
        return result;
    }
    public ShipmentRepository searchShipmentByDestination(String destination) {
        // placeholder: nanti panggil 
        ShipmentRepository result = new ShipmentRepository();
        for (Shipment shipment : shipmentRepo.getAll().values()) {
            if (shipment.getDestination().equalsIgnoreCase(destination)) {
                result.add(shipment);
            }
        }
        return result;
    }

    /**
     * Contoh metode placeholder untuk mendapatkan jumlah kurir.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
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
    /**
     * Contoh metode placeholder untuk membersihkan semua data kurir.
     * Nanti akan diimplementasikan sesuai spesifikasi CRUD Kurir :
     */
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
    ;
    /**
     * Metode main untuk testing Singleton.
     * Pada tahap ini cukup mengetes bahwa getInstance() selalu mengembalikan referensi yang sama.
     */
    public static void main(String[] args) {
        Admin admin1 = Admin.getInstance();
        Admin admin2 = Admin.getInstance();

        System.out.println("admin1 hashCode: " + admin1.hashCode());
        System.out.println("admin2 hashCode: " + admin2.hashCode());
        System.out.println("Kedua instance sama? " + (admin1 == admin2));
    }
}
