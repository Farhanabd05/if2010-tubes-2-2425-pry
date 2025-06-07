package com.labpro.Logistic;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.ShipmentLog;
public class Shipment {
    private static int counter = 0;
    // id pengirim (unik, auto increment)
    private int id;
    private Courier courier;
    private String resi_number; // fomat bebas, contoh: SPX00001
    private String destination;
    private ShipmentType shipmentType;
    private ShipmentStatus shipmentStatus;
    private LocalDateTime date_creation; //
    private LocalDateTime date_update;
    private String sender_name; // minimal 3 karakter.
    private String sender_phone; // 10-15 karakter.
    private String receiver_name; // minimal 3 karakter
    private String receiver_phone; // 10-15 karakter.
    private List<Parcel> parcels;
    private List<ShipmentLog> logs;

    public Shipment(String destination, ShipmentType shipmentType, ShipmentStatus shipmentStatus, String sender_name, String sender_phone, String receiver_name, String receiver_phone, List<Parcel> parcels, List<ShipmentLog> logs) {
        if (destination == null || destination.isEmpty()) throw new IllegalArgumentException("Destination cannot be null or empty");
        if (shipmentType == null) throw new IllegalArgumentException("Shipment type cannot be null");
        if (shipmentStatus == null) throw new IllegalArgumentException("Shipment status cannot be null");
        if (sender_name == null || sender_name.length() < 3) throw new IllegalArgumentException("Sender name must be at least 3 characters long");
        if (sender_phone == null || !sender_phone.matches("\\d{10,15}")) throw new IllegalArgumentException("Sender phone must be a number between 10 and 15 characters long");
        if (receiver_name == null || receiver_name.length() < 3) throw new IllegalArgumentException("Receiver name must be at least 3 characters long");
        if (receiver_phone == null || !receiver_phone.matches("\\d{10,15}")) throw new IllegalArgumentException("Receiver phone must be a number between 10 and 15 characters long");
        
        this.id = ++counter; // auto increment id
        // generate resi_number dengan format SPX<ID>
        StringBuilder sb = new StringBuilder("SPX");
        sb.append(String.format("%05d", this.id)); // memastikan ID selalu 5 digit
        this.resi_number = sb.toString();
        this.destination = destination;
        this.shipmentType = shipmentType;
        this.date_creation = LocalDateTime.now();
        this.date_update = LocalDateTime.now();
        this.sender_name = sender_name;
        this.sender_phone = sender_phone;
        this.receiver_name = receiver_name;
        this.receiver_phone = receiver_phone;
        this.parcels = parcels != null ? parcels : new ArrayList<>();
        this.logs = logs != null ? logs : new ArrayList<>();
        this.setShipmentStatus(shipmentStatus); // default status
    }
    // contructor untuk reading from database
    // semuanya atributnya dipass dari argumen
    public Shipment(int id, String resi_number, String destination, ShipmentType shipmentType, 
                    ShipmentStatus shipmentStatus, LocalDateTime date_creation, LocalDateTime date_update, 
                    String sender_name, String sender_phone, String receiver_name, String receiver_phone, 
                    Courier courier, List<Parcel> parcels, List<ShipmentLog> logs) {
        if (destination == null || destination.isEmpty()) throw new IllegalArgumentException("Destination cannot be null or empty");
        if (shipmentType == null) throw new IllegalArgumentException("Shipment type cannot be null");
        if (shipmentStatus == null) throw new IllegalArgumentException("Shipment status cannot be null");
        if (sender_name == null || sender_name.length() < 3) throw new IllegalArgumentException("Sender name must be at least 3 characters long");
        if (sender_phone == null || !sender_phone.matches("\\d{10,15}")) throw new IllegalArgumentException("Sender phone must be a number between 10 and 15 characters long");
        if (receiver_name == null || receiver_name.length() < 3) throw new IllegalArgumentException("Receiver name must be at least 3 characters long");
        if (receiver_phone == null || !receiver_phone.matches("\\d{10,15}")) throw new IllegalArgumentException("Receiver phone must be a number between 10 and 15 characters long");
        
        this.id = id;
        this.resi_number = resi_number;
        this.destination = destination;
        this.shipmentType = shipmentType;
        this.shipmentStatus = shipmentStatus;
        this.date_creation = date_creation;
        this.date_update = date_update;
        this.sender_name = sender_name;
        this.sender_phone = sender_phone;
        this.receiver_name = receiver_name;
        this.receiver_phone = receiver_phone;
        this.courier = courier;
        this.parcels = parcels != null ? parcels : new ArrayList<>();
        this.logs = logs != null ? logs : new ArrayList<>();
    }
    // tambahkan getter untuk id, resi_number, destination, shipmentType, shipmentStatus, date_creation, date_update, sender_name, sender_phone, receiver_name, receiver_phone
    public int getId() {
        return id;
    }
    public String getResiNumber() {
        return resi_number;
    }
    public String getDestination() {
        return destination;
    }
    public ShipmentType getShipmentType() {
        return shipmentType;
    }
    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }
    public LocalDateTime getDateCreation() {
        return date_creation;
    }
    public LocalDateTime getDateUpdate() {
        return date_update;
    }
    public String getSenderName() {
        return sender_name;
    }
    public String getSenderPhone() {
        return sender_phone;
    }
    public String getReceiverName() {
        return receiver_name;
    }
    public String getReceiverPhone() {
        return receiver_phone;
    }

    public Courier getCourier() {
        return courier;
    }
    public List<Parcel> getParcels() {
        return parcels;
    }
    public List<ShipmentLog> getLogs() {
        return logs;
    }
    public void resetCounter() {
        counter = 0; // reset counter
    }
    public void setCounter(int c) {
        if (c < 0) throw new IllegalArgumentException("Counter cannot be negative");
        counter = c; // set counter
    }
    //  tambahkan setter
    public void setShipmentStatus(ShipmentStatus s) {
        if (s == null) throw new IllegalArgumentException("Shipment status cannot be null");
        ShipmentStatus old = this.shipmentStatus;
        if (old == s) {
            System.out.println("Shipment status is already " + shipmentStatus);
            return; // jika status sudah sama, tidak perlu diupdate
        }
        this.shipmentStatus = s;
        if (old != null) { // jika shipment status belum di set
            this.date_update = LocalDateTime.now(); 
            ShipmentLog log = new ShipmentLog(old, s, "Shipment status updated from " + old + " to " + s);
            this.logs.add(log); 
            if (parcels != null && !parcels.isEmpty()) { // jika ada parcel
                // update status parcel sesuai dengan shipment status
                for (Parcel parcel : parcels) {
                    parcel.updateStatusBasedShipmentStatus(s); // update status parcel sesuai dengan shipment status
                }
            }
        }
    }

    public void setCourier(Courier c) { // ini yg ngeset kurir
        if (c == null) throw new IllegalArgumentException("Courier cannot be null");
        this.courier = c;
        // set status shipment ke DIKIRIM jika belum
        if (this.shipmentStatus == ShipmentStatus.MENUNGGU_KURIR){
            this.setShipmentStatus(ShipmentStatus.DIKIRIM);
            this.date_update = LocalDateTime.now(); 
        }
    }

    public void loadCourier(Courier c) {
        this.courier = c; // Set courier tanpa update dateUpdate
    }

    public void unsetCourier() {
        this.courier = null; // unset courier
        this.shipmentStatus = ShipmentStatus.MENUNGGU_KONFIRMASI; // set status shipment ke MENUNGGU_KONFIRMASI
        this.date_update = LocalDateTime.now(); // update date_update
    }

    public void setDestination(String destination) {
        if (destination == null || destination.isEmpty()) throw new IllegalArgumentException("Destination cannot be null or empty");
        this.destination = destination;
        this.date_update = LocalDateTime.now(); // update date_update
    }

    public void setSenderName(String sender_name) {
        if (sender_name == null || sender_name.length() < 3) throw new IllegalArgumentException("Sender name must be at least 3 characters long");
        this.sender_name = sender_name;
        this.date_update = LocalDateTime.now(); // update date_update
    }
    public void setSenderPhone(String sender_phone) {
        if (!sender_phone.matches("\\d{10,15}")) throw new IllegalArgumentException("Sender phone must be a number between 10 and 15 characters long");
        this.sender_phone = sender_phone;
        this.date_update = LocalDateTime.now(); // update date_update
    }
    public void setReceiverName(String receiver_name) {
        if (receiver_name == null || receiver_name.length() < 3) throw new IllegalArgumentException("Receiver name must be at least 3 characters long");
        this.receiver_name = receiver_name;
        this.date_update = LocalDateTime.now(); // update date_update
    }
    public void setReceiverPhone(String receiver_phone) {
        if (!receiver_phone.matches("\\d{10,15}")) throw new IllegalArgumentException("Receiver phone must be a number between 10 and 15 characters long");
        this.receiver_phone = receiver_phone;
        this.date_update = LocalDateTime.now(); // update date_update
    }
    public void setDateCreation(LocalDateTime date_creation) {
        if (date_creation == null) throw new IllegalArgumentException("Date creation cannot be null");
        this.date_creation = date_creation;
    }
    public void setDateUpdate(LocalDateTime date_update) {
        if (date_update == null) throw new IllegalArgumentException("Date update cannot be null");
        this.date_update = date_update;
    }
    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID must be greater than zero");
        this.id = id;
    }
    public void setResiNumber(String resi_number) {
        if (resi_number == null || resi_number.isEmpty()) throw new IllegalArgumentException("Resi number cannot be null or empty");
        this.resi_number = resi_number;
    }
    public void setShipmentType(ShipmentType shipmentType) {
        if (shipmentType == null) throw new IllegalArgumentException("Shipment type cannot be null");
        this.shipmentType = shipmentType;
        this.date_update = LocalDateTime.now(); // update date_update
    }
    // tambahkan method untuk menambahkan parcel
    public void addParcel(Parcel pa) {
        if (pa == null) throw new IllegalArgumentException("Parcel cannot be null");
        if (pa.getParcelStatus() != ParcelStatus.UNREGISTERED) throw new IllegalArgumentException("Parcel must be in UNREGISTERED status to be added to shipment");
        // cek apakah parcel sudah ada di shipment
        for (Parcel p : this.parcels) {
            if (p.getId() == pa.getId()) throw new IllegalArgumentException("Parcel with ID " + pa.getId() + " already exists in shipment");
        }
        // Hanya ubah status jika shipment masih kosong dan dalam status yang memungkinkan
        if (this.parcels.isEmpty() && this.shipmentStatus == ShipmentStatus.MENUNGGU_KONFIRMASI){
            this.setShipmentStatus(ShipmentStatus.DIPROSES);
        }
    
        pa.setParcelStatus(ParcelStatus.REGISTERED); // set status parcel ke REGISTERED
        this.parcels.add(pa);
        this.date_update = LocalDateTime.now(); // update date_update
    }
    public void loadParcel(Parcel pa) {
        if (pa == null) throw new IllegalArgumentException("Parcel cannot be null");
        // cek apakah parcel sudah ada di shipment
        for (Parcel p : this.parcels) {
            if (p.getId() == pa.getId()) throw new IllegalArgumentException("Parcel with ID " + pa.getId() + " already exists in shipment");
        }
        this.parcels.add(pa);
    }
    public void removeParcel(Parcel pa) {
        if (pa == null) throw new IllegalArgumentException("Parcel cannot be null");
        if (!this.parcels.remove(pa)) throw new IllegalArgumentException("Parcel not found in shipment");
        // set status parcel ke UNREGISTERED jika shipment dihapus
        pa.setParcelStatus(ParcelStatus.UNREGISTERED); // set status parcel ke UNREGISTERED
        this.date_update = LocalDateTime.now(); // update date_update
        // tambahkan log untuk penghapusan parcel
        ShipmentLog log = new ShipmentLog(this.shipmentStatus, this.shipmentStatus, "Parcel removed with ID: " + pa.getId());
        this.logs.add(log);
    }

    // tambahkan method untuk menambahkan log
    public void addLog(ShipmentLog log) {
        if (log == null) throw new IllegalArgumentException("Log cannot be null");
        this.logs.add(log);
    }

    // jika shipment parsel di hapus, status parsel kembali ke UNREGISTERED
    public void setParcelIfShipmentDeleted() {
        if (this.parcels != null) {
            for (Parcel parcel : this.parcels) {
                parcel.setParcelStatus(ParcelStatus.UNREGISTERED); // set status parcel ke UNREGISTERED
            }
        }
    }

    // prosedur untuk update shipment status dari DIPROSES ke MENUNGGU_KURIR (ini yg ngeset admin), 
    // jadi nanti shipmentnya bakal muncul di halaman kurir untuk diambil
    public void updateShipmentToMenungguKurir() {
        if (this.shipmentStatus == ShipmentStatus.DIPROSES) {
            this.setShipmentStatus(ShipmentStatus.MENUNGGU_KURIR); // set status shipment ke MENUNGGU_KURIR
            this.date_update = LocalDateTime.now(); // update date_update
        } else {
            throw new IllegalArgumentException("Shipment status is not DIPROSES");
        }
    }

    // prosedur untuk update shipment status dari ketika pengriman dibatalkan (ini yg ngeset kurir))
    public void cancelShipment() {
        if (this.shipmentStatus == ShipmentStatus.MENUNGGU_KURIR || this.shipmentStatus == ShipmentStatus.DIKIRIM ) {
            this.setShipmentStatus(ShipmentStatus.GAGAL); // set status shipment ke GAGAL
            this.date_update = LocalDateTime.now(); // update date_update
        } else {
            throw new IllegalArgumentException("Shipment status is not MENUNGGU_KONFIRMASI or DIPROSES");
        }
    }

    // prosedur untuk update shipment status dari DIKIRIM ke TIBA_DI_TUJUAN (ini yg ngeset kurir))
    public void markAsDelivered() {
        if (this.shipmentStatus == ShipmentStatus.DIKIRIM) {
            this.setShipmentStatus(ShipmentStatus.TIBA_DI_TUJUAN); // set status shipment ke TIBA_DI_TUJUAN
            this.date_update = LocalDateTime.now(); // update date_update
        } else {
            throw new IllegalArgumentException("Shipment status is not DIKIRIM");
        }
    }
    @Override
    public String toString() {
        // ANSI color codes
        String RESET = "\u001B[0m";String BOLD = "\u001B[1m";String CYAN = "\u001B[36m";String GREEN = "\u001B[32m";String YELLOW = "\u001B[33m";String BLUE = "\u001B[34m";String MAGENTA = "\u001B[35m";String RED = "\u001B[31m";

        return BOLD + CYAN + "Shipment{" + RESET +
                "\n  " + YELLOW + "id=" + RESET + GREEN + id + RESET +
                "\n  " + YELLOW + "courier_name='" + RESET + BLUE + (courier == null ? "UnREGISTERED" : courier.getName()) + RESET + "'" +
                "\n  " + YELLOW + "resi_number='" + RESET + MAGENTA + resi_number + RESET + "'" +
                "\n  " + YELLOW + "destination='" + RESET + GREEN + destination + RESET + "'" +
                "\n  " + YELLOW + "shipmentType=" + RESET + BLUE + shipmentType + RESET +
                "\n  " + YELLOW + "shipmentStatus=" + RESET + RED + shipmentStatus + RESET +
                "\n  " + YELLOW + "date_creation=" + RESET + CYAN + date_creation + RESET +
                "\n  " + YELLOW + "date_update=" + RESET + CYAN + date_update + RESET +
                "\n  " + YELLOW + "sender_name='" + RESET + GREEN + sender_name + RESET + "'" +
                "\n  " + YELLOW + "sender_phone=" + RESET + GREEN + sender_phone + RESET +
                "\n  " + YELLOW + "receiver_name='" + RESET + BLUE + receiver_name + RESET + "'" +
                "\n  " + YELLOW + "receiver_phone=" + RESET + BLUE + receiver_phone + RESET +
                "\n  " + YELLOW + "parcels=" + RESET + MAGENTA + parcels.size() + " items" + RESET +
                "\n  " + YELLOW + "logs=" + RESET + MAGENTA + logs.size() + " entries" + RESET +
                "\n" + BOLD + CYAN + '}' + RESET;
    }
    public void setLogs(List<ShipmentLog> logs) {
        if (logs == null) throw new IllegalArgumentException("Logs cannot be null");
        this.logs = logs;
    }
    public void setParcels(List<Parcel> parcels) {
        if (parcels == null) throw new IllegalArgumentException("Parcels cannot be null");
        this.parcels = parcels;
    }

    // buat testing
    public static void main(String[] args) {
        Courier kurir = new Courier("FastCourier", Gender.MALE, "1234567890", "path/to/photo", LocalDate.of(2023, 10, 25));
        Shipment shipment = new Shipment("Jakarta", ShipmentType.DOMESTIC, ShipmentStatus.MENUNGGU_KONFIRMASI, "John Doe", "1234567890", "Jane Doe", "9876543210", null, null);
        
        // Tambahkan parcel
        Parcel parcel1 = new Parcel(300, 200, 100, 1500, "Electronics");
        System.out.println("Adding a parcel:");
        System.out.println(parcel1);
        // Tambahkan parcel ke shipment
        shipment.addParcel(parcel1);
        shipment.updateShipmentToMenungguKurir();
        shipment.setCourier(kurir);
        shipment.markAsDelivered();
        System.out.println("After adding a parcel:");
        System.out.println(shipment);
        
        // print log
        for (ShipmentLog log : shipment.getLogs()) {
            System.out.println(log);
        }
    }
}