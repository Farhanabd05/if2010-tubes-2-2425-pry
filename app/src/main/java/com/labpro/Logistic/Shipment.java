package com.labpro.Logistic;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

enum ShipmentStatus {
    MENUNGGU_KONFIRMASI,
    DIPROSES,
    MENUNGGU_KURIR,
    DIKIRIM,
    TIBA_DI_TUJUAN,
    GAGAL
}

enum ShipmentType{
    DOMESTIC,
    INTERNASIONAL
}

class Dimension {
    private double length; // in mm
    private double width; // in mm
    private double height; // in mm

    public Dimension(double length, double width, double height) {
        this.length = length;
        this.width = width;
        this.height = height;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    @Override
    public String toString() {
        return String.format("Dimensions{length=%.2f mm, width=%.2f mm, height=%.2f mm}", length, width, height);
    }
}

enum ParcelStatus {
    REGISTERED,
    ASSIGNED,
    IN_TRANSIT,
    DELIVERED,
    FAILED,
}

class Parcel{
    private static int counter = 0;
    // id parcel (unik, auto increment)
    private int id;
    private Dimension dimension;
    private double weight; // in grams
    private String itemType; // e.g. electronics, clothing, etc.
    private ParcelStatus parcelStatus;
    public Parcel(Dimension dimension, double weight, String itemType) {
        this.id = ++counter;
        this.dimension = dimension;
        this.weight = weight;
        this.itemType = itemType;
        this.parcelStatus = ParcelStatus.REGISTERED;
    }

    // getter
    public int getId() {
        return id;
    }

    public Dimension getDimension() {
        return dimension;
    }

    public double getWeight() {
        return weight;
    }

    public String getItemType() {
        return itemType;
    }

    public ParcelStatus getParcelStatus() {
        return parcelStatus;
    }

    // setter
    public void setParcelStatus(ParcelStatus parcelStatus) {
        if (parcelStatus == null) {
            throw new IllegalArgumentException("Parcel status cannot be null");
        }
        this.parcelStatus = parcelStatus;
    }
    public void setDimension(Dimension dimension) {
        if (dimension == null) {
            throw new IllegalArgumentException("Dimension cannot be null");
        }
        this.dimension = dimension;
    }
    public void setWeight(double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero");
        }
        this.weight = weight;
    }
    public void setItemType(String itemType) {
        if (itemType == null || itemType.isEmpty()) {
            throw new IllegalArgumentException("Item type cannot be null or empty");
        }
        this.itemType = itemType;
    }
    @Override
    public String toString() {
        // ANSI color codes
        String RESET = "\u001B[0m"; String BOLD = "\u001B[1m"; String CYAN = "\u001B[36m";String GREEN = "\u001B[32m"; String YELLOW = "\u001B[33m"; String RED = "\u001B[31m";String BLUE = "\u001B[34m"; String MAGENTA = "\u001B[35m";

        return BOLD + CYAN + "Parcel{" + RESET +
                "\n  " + YELLOW + "id=" + RESET + GREEN + id + RESET +
                "\n  " + YELLOW + "dimension=" + RESET + BLUE + dimension + RESET +
                "\n  " + YELLOW + "weight=" + RESET + MAGENTA + String.format("%.2f g", weight) + RESET +
                "\n  " + YELLOW + "itemType='" + RESET + GREEN + itemType + RESET + "'" +
                "\n  " + YELLOW + "parcelStatus=" + RESET + RED + parcelStatus + RESET +
                "\n" + BOLD + CYAN + '}' + RESET;
    }
}

class ShipmentLog{
    private LocalDateTime timestamp;
    private ShipmentStatus shipmentStatus;
    private String msg;
    // constructor
    public ShipmentLog() {
        this.timestamp = LocalDateTime.now();
        this.shipmentStatus = ShipmentStatus.MENUNGGU_KONFIRMASI; // default status
        this.msg = "Shipment log created"; // default message
    }

    // getter
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }
    public String getMsg() {
        return msg;
    }
    // setter
    public void setShipmentStatus(ShipmentStatus shipmentStatus) {
        if (shipmentStatus == null) {
            throw new IllegalArgumentException("Shipment status cannot be null");
        }
        this.shipmentStatus = shipmentStatus;
    }
    public void setMsg(String msg) {
        if (msg == null || msg.isEmpty()) {
            throw new IllegalArgumentException("Message cannot be null or empty");
        }
        this.msg = msg;
    }
    @Override
    public String toString() {
        // ANSI color codes
        String RESET = "\u001B[0m"; String BOLD = "\u001B[1m"; String CYAN = "\u001B[36m";String GREEN = "\u001B[32m"; String YELLOW = "\u001B[33m"; String RED = "\u001B[31m";

        return BOLD + CYAN + "ShipmentLog{" + RESET +
                "\n  " + YELLOW + "timestamp=" + RESET + CYAN + timestamp + RESET +
                "\n  " + YELLOW + "shipmentStatus=" + RESET + RED + shipmentStatus + RESET +
                "\n  " + YELLOW + "msg='" + RESET + GREEN + msg + RESET + "'" +
                "\n" + BOLD + CYAN + '}' + RESET;
    }
}
public class Shipment {
    private static int counter = 0;
    // id pengirim (unik, auto increment)
    private int id;
    private String courier_name;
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

    public Shipment(String courier_name, String destination, ShipmentType shipmentType, String sender_name, long sender_phone, String receiver_name, long receiver_phone) {
        this.id = ++counter;
        // generate resi_number dengan format SPX<ID>
        StringBuilder sb = new StringBuilder("SPX");
        sb.append(String.format("%05d", this.id)); // memastikan ID selalu 5 digit
        this.resi_number = sb.toString();
        this.courier_name = courier_name;
        this.destination = destination;
        this.shipmentType = shipmentType;
        this.shipmentStatus = ShipmentStatus.MENUNGGU_KONFIRMASI;
        this.date_creation = LocalDateTime.now();
        this.date_update = LocalDateTime.now();
        // tambahkan assert bahwa sender name harus terdiri dari minimal 3 karakter
        assert sender_name != null && sender_name.length() >= 3 : "Sender name must be at least 3 characters long";
        this.sender_name = sender_name;
        // tambahkan assert bahwa sender phone harus terdiri dari 10-15 karakter
        assert String.valueOf(sender_phone).length() >= 10 && String.valueOf(sender_phone).length() <= 15 : "Sender phone must be between 10 and 15 characters long";
        this.sender_phone = sender_phone;
        // tambahkan assert bahwa receiver name harus terdiri dari minimal 3 karakter
        assert receiver_name != null && receiver_name.length() >= 3 : "Receiver name must be at least 3 characters long";
        this.receiver_name = receiver_name;
        // tambahkan assert bahwa receiver phone harus terdiri dari 10-15 karakter
        assert String.valueOf(receiver_phone).length() >= 10 && String.valueOf(receiver_phone).length() <= 15 : "Receiver phone must be between 10 and 15 characters long";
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

    public String getCourierName() {
        return courier_name;
    }
    public List<Parcel> getParcels() {
        return parcels;
    }
    public List<ShipmentLog> getLogs() {
        return logs;
    }
    //  tambahkan setter
    public void setShipmentStatus(ShipmentStatus shipmentStatus) {
        if (shipmentStatus == null) {
            throw new IllegalArgumentException("Shipment status cannot be null");
        }
        this.shipmentStatus = shipmentStatus;
    }
    public void setCourierName(String courier_name) {
        if (courier_name == null || courier_name.isEmpty()) {
            throw new IllegalArgumentException("Courier name cannot be null or empty");
        }
        this.courier_name = courier_name;
    }
    // tambahkan method untuk menambahkan parcel
    public void addParcel(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Parcel cannot be null");
        }
        parcel.setParcelStatus(ParcelStatus.ASSIGNED); // set status parcel ke ASSIGNED
        this.parcels.add(parcel);
        this.shipmentStatus = ShipmentStatus.DIPROSES; // update shipment status
        this.date_update = LocalDateTime.now(); // update date_update
        // tambahkan log untuk penambahan parcel
        ShipmentLog log = new ShipmentLog();
        log.setShipmentStatus(this.shipmentStatus);
        log.setMsg("Parcel added with ID: " + parcel.getId() + ", Item Type: " + parcel.getItemType());
        this.logs.add(log);
    }

    // tambahkan method untuk menambahkan log
    public void addLog(ShipmentLog log) {
        if (log == null) {
            throw new IllegalArgumentException("Log cannot be null");
        }
        log.setShipmentStatus(this.shipmentStatus);
        log.setMsg("Log added for shipment ID: " + this.id);
        this.logs.add(log);
        this.date_update = LocalDateTime.now(); 
    }

    @Override
    public String toString() {
        // ANSI color codes
        String RESET = "\u001B[0m";String BOLD = "\u001B[1m";String CYAN = "\u001B[36m";String GREEN = "\u001B[32m";String YELLOW = "\u001B[33m";String BLUE = "\u001B[34m";String MAGENTA = "\u001B[35m";String RED = "\u001B[31m";

        return BOLD + CYAN + "Shipment{" + RESET +
                "\n  " + YELLOW + "id=" + RESET + GREEN + id + RESET +
                "\n  " + YELLOW + "courier_name='" + RESET + BLUE + courier_name + RESET + "'" +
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
        Shipment shipment = new Shipment("jokowi","Jakarta", ShipmentType.DOMESTIC, "John Doe", 1234567890L, "Jane Doe", 9876543210L);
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
        ShipmentLog log1 = new ShipmentLog();
        log1.setShipmentStatus(ShipmentStatus.DIPROSES);
        log1.setMsg("Shipment is being processed");
        shipment.addLog(log1);
        System.out.println("After adding a log:");
        System.out.println(shipment);

        // print log
        for (ShipmentLog log : shipment.getLogs()) {
            System.out.println(log);
        }
    }
}