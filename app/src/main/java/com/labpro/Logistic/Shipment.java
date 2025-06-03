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
    private long sender_phone; // 10-15 karakter.
    private String receiver_name; // minimal 3 karakter
    private long receiver_phone; // 10-15 karakter.
    private List<Parcel> parcels;
    private List<ShipmentLog> logs;

    public Shipment(String destination, ShipmentType shipmentType, String sender_name, long sender_phone, String receiver_name, long receiver_phone) {
        if (destination == null || destination.isEmpty()) throw new IllegalArgumentException("Destination cannot be null or empty");
        if (shipmentType == null) throw new IllegalArgumentException("Shipment type cannot be null");
        if (sender_name == null || sender_name.length() < 3) throw new IllegalArgumentException("Sender name must be at least 3 characters long");
        if (String.valueOf(sender_phone).length() < 10 || String.valueOf(sender_phone).length() > 15) throw new IllegalArgumentException("Sender phone must be between 10 and 15 characters long");
        if (receiver_name == null || receiver_name.length() < 3) throw new IllegalArgumentException("Receiver name must be at least 3 characters long");
        if (String.valueOf(receiver_phone).length() < 10 || String.valueOf(receiver_phone).length() > 15) throw new IllegalArgumentException("Receiver phone must be between 10 and 15 characters long");

        this.id = ++counter;
        // generate resi_number dengan format SPX<ID>
        StringBuilder sb = new StringBuilder("SPX");
        sb.append(String.format("%05d", this.id)); // memastikan ID selalu 5 digit
        this.resi_number = sb.toString();
        this.destination = destination;
        this.shipmentType = shipmentType;
        this.shipmentStatus = ShipmentStatus.MENUNGGU_KONFIRMASI;
        this.date_creation = LocalDateTime.now();
        this.date_update = LocalDateTime.now();
        this.sender_name = sender_name;
        this.sender_phone = sender_phone;
        this.receiver_name = receiver_name;
        this.receiver_phone = receiver_phone;
        this.parcels = new ArrayList<>();
        this.logs = new ArrayList<>();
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
    public long getSenderPhone() {
        return sender_phone;
    }
    public String getReceiverName() {
        return receiver_name;
    }
    public long getReceiverPhone() {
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
    //  tambahkan setter
    public void setShipmentStatus(ShipmentStatus s) {
        if (s == null) throw new IllegalArgumentException("Shipment status cannot be null");
        ShipmentStatus old = this.shipmentStatus;
        if (old == s) throw new IllegalArgumentException("Shipment status is already " + shipmentStatus);
        this.date_update = LocalDateTime.now(); 
        ShipmentLog log = new ShipmentLog(old, s, "Shipment status updated from " + old + " to " + s);
        this.logs.add(log); 
        this.shipmentStatus = s;
        for (Parcel parcel : parcels) {
            parcel.updateStatusBasedShipmentStatus(s); // update status parcel sesuai dengan shipment status
        }
    }
    public void setCourier(Courier c) { // ini yg ngeset kurir
        if (c == null) throw new IllegalArgumentException("Courier cannot be null");
        this.courier = c;
        // set status shipment ke DIKIRIM jika belum
        if (this.shipmentStatus == ShipmentStatus.MENUNGGU_KURIR){
            this.shipmentStatus = ShipmentStatus.DIKIRIM;
            this.date_update = LocalDateTime.now(); 
            ShipmentLog log = new ShipmentLog(ShipmentStatus.MENUNGGU_KURIR, ShipmentStatus.DIKIRIM, "Shipment status updated to DIKIRIM due to courier assignment");
            this.logs.add(log);
        }
    }
    // tambahkan method untuk menambahkan parcel
    public void addParcel(Parcel pa) {
        if (pa == null) throw new IllegalArgumentException("Parcel cannot be null");
        // cek apakah parcel sudah ada di shipment
        for (Parcel p : this.parcels) {
            if (p.getId() == pa.getId()) throw new IllegalArgumentException("Parcel with ID " + pa.getId() + " already exists in shipment");
        }
        pa.setParcelStatus(ParcelStatus.ASSIGNED); // set status parcel ke ASSIGNED
        this.parcels.add(pa);
        this.date_update = LocalDateTime.now(); // update date_update
        ShipmentLog log = new ShipmentLog(this.shipmentStatus, this.shipmentStatus, "Parcel added with ID: " + pa.getId() + ", Item Type: " + pa.getItemType());
        this.logs.add(log);
    }
    
    public void removeParcel(Parcel pa) {
        if (pa == null) throw new IllegalArgumentException("Parcel cannot be null");
        if (!this.parcels.remove(pa)) throw new IllegalArgumentException("Parcel not found in shipment");
        // set status parcel ke REGISTERED jika shipment dihapus
        pa.setParcelStatus(ParcelStatus.REGISTERED); // set status parcel ke REGISTERED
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

    // jika shipment parsel di hapus, status parsel kembali ke REGISTERED
    public void setParcelIfShipmentDeleted() {
        if (this.parcels != null) {
            for (Parcel parcel : this.parcels) {
                parcel.setParcelStatus(ParcelStatus.REGISTERED); // set status parcel ke REGISTERED
            }
        }
    }

    // klo courrier_namenya admin, berarti ubah shipmentStatus dari MENUNGGU_KONFIRMASI ke DIPROSES
    public void confirmShipment() {
        if (this.shipmentStatus == ShipmentStatus.MENUNGGU_KONFIRMASI) {
            this.setShipmentStatus(shipmentStatus.DIPROSES); // set status shipment ke DIPROSES
            this.date_update = LocalDateTime.now(); // update date_update
            ShipmentLog log = new ShipmentLog(ShipmentStatus.MENUNGGU_KONFIRMASI, ShipmentStatus.DIPROSES, "Shipment confirmed, status updated to DIPROSES");
            this.logs.add(log);
        } else {
            throw new IllegalArgumentException("Shipment status is not MENUNGGU_KONFIRMASI");
        }
    }

    // prosedur untuk update shipment status dari DIPROSES ke MENUNGGU_KURIR (ini yg ngeset admin), 
    // jadi nanti shipmentnya bakal muncul di halaman kurir untuk diambil
    public void updateShipmentToMenungguKurir() {
        if (this.shipmentStatus == ShipmentStatus.DIPROSES) {
            this.setShipmentStatus(ShipmentStatus.MENUNGGU_KURIR); // set status shipment ke MENUNGGU_KURIR
            this.date_update = LocalDateTime.now(); // update date_update
            ShipmentLog log = new ShipmentLog(ShipmentStatus.DIPROSES, ShipmentStatus.MENUNGGU_KURIR, "Shipment updated to MENUNGGU_KURIR, waiting for courier assignment");
            this.logs.add(log);
        } else {
            throw new IllegalArgumentException("Shipment status is not DIPROSES");
        }
    }

    // prosedur untuk update shipment status dari ketika pengriman dibatalkan (ini yg ngeset kurir))
    public void cancelShipment() {
        if (this.shipmentStatus == ShipmentStatus.MENUNGGU_KURIR || this.shipmentStatus == ShipmentStatus.DIKIRIM ) {
            this.setShipmentStatus(ShipmentStatus.GAGAL); // set status shipment ke GAGAL
            this.date_update = LocalDateTime.now(); // update date_update
            ShipmentLog log = new ShipmentLog(this.shipmentStatus, ShipmentStatus.GAGAL, "Shipment cancelled");
            this.logs.add(log);
            this.setParcelIfShipmentDeleted(); // set status parcel ke REGISTERED
        } else {
            throw new IllegalArgumentException("Shipment status is not MENUNGGU_KONFIRMASI or DIPROSES");
        }
    }

    // prosedur untuk update shipment status dari DIKIRIM ke TIBA_DI_TUJUAN (ini yg ngeset kurir))
    public void markAsDelivered() {
        if (this.shipmentStatus == ShipmentStatus.DIKIRIM) {
            this.setShipmentStatus(ShipmentStatus.TIBA_DI_TUJUAN); // set status shipment ke TIBA_DI_TUJUAN
            this.date_update = LocalDateTime.now(); // update date_update
            ShipmentLog log = new ShipmentLog(ShipmentStatus.DIKIRIM, ShipmentStatus.TIBA_DI_TUJUAN, "Shipment marked as delivered");
            this.logs.add(log);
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
                "\n  " + YELLOW + "courier_name='" + RESET + BLUE + courier.getName() + RESET + "'" +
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

    // buat testing
    public static void main(String[] args) {
        Courier kurir = new Courier("FastCourier", Gender.MALE, 1234567890L, "path/to/photo", LocalDate.of(2023, 10, 25));
        Shipment shipment = new Shipment( "Jakarta", ShipmentType.DOMESTIC, "John Doe", 1234567890L, "Jane Doe", 9876543210L);
        shipment.setCourier(kurir); // set courier
        System.out.println(shipment);

        // Tambahkan parcel
        Dimension dimension1 = new Dimension(300, 200, 100); // in mm
        Parcel parcel1 = new Parcel(dimension1, 1500, "Electronics");
        System.out.println("Adding a parcel:");
        System.out.println(parcel1);
        // Tambahkan parcel ke shipment
        shipment.addParcel(parcel1);
        System.out.println("After adding a parcel:");
        System.out.println(shipment);

        // Tambahkan log
        ShipmentLog log1 = new ShipmentLog(shipment.getShipmentStatus(), ShipmentStatus.MENUNGGU_KURIR, "Shipment is being processed");
        shipment.addLog(log1);
        System.out.println("After adding a log:");
        System.out.println(shipment);

        // print log
        for (ShipmentLog log : shipment.getLogs()) {
            System.out.println(log);
        }
    }
}