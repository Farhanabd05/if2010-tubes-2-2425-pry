package com.labpro.Logistic;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Logistic.enums.ShipmentStatus;
import java.time.LocalDate;
import java.util.List;
import java.time.LocalDateTime;
public class InternationalShipment extends Shipment{
    private String taxCode;
    private String filepath; //pdf

    // Color constants
    String RESET = "\033[0m";String BOLD = "\033[1m";String RED = "\033[31m";String GREEN = "\033[32m";String YELLOW = "\033[33m";String BLUE = "\033[34m";String MAGENTA = "\033[35m";String CYAN = "\033[36m";

    public InternationalShipment(String destination, ShipmentStatus shipmentStatus, String sender_name, String sender_phone, String receiver_name, String receiver_phone, List<Parcel> parcels, List<ShipmentLog> logs, String taxCode, String filepath) {
        super(destination, ShipmentType.INTERNATIONAL, shipmentStatus, sender_name, sender_phone, receiver_name, receiver_phone, parcels, logs);
        if (taxCode == null || taxCode.isEmpty()) {
            throw new IllegalArgumentException("Tax code cannot be null or empty");
        }
        this.taxCode = taxCode;
        if (filepath == null || filepath.isEmpty()) {
            throw new IllegalArgumentException("Filepath cannot be null or empty");
        }
        this.filepath = filepath;
    }
    // contructor untuk reading from database
    // semuanya atributnya dipass dari argumen
    public InternationalShipment(int id, String resi_number, String destination, ShipmentStatus shipmentStatus, LocalDateTime date_creation, LocalDateTime date_update, String sender_name, String sender_phone, String receiver_name, String receiver_phone, List<Parcel> parcels, List<ShipmentLog> logs, Courier courier, String taxCode, String filepath) {
        super(id, resi_number, destination, ShipmentType.INTERNATIONAL, shipmentStatus, date_creation, date_update, sender_name, sender_phone, receiver_name, receiver_phone, courier, parcels, logs);
        if (taxCode == null || taxCode.isEmpty()) {
            throw new IllegalArgumentException("Tax code cannot be null or empty");
        }
        this.taxCode = taxCode;
        if (filepath == null || filepath.isEmpty()) {
            throw new IllegalArgumentException("Filepath cannot be null or empty");
        }
        this.filepath = filepath;
    }
    public String getTaxCode() {
        return taxCode;
    }
    public void setTaxCode(String taxCode) {
        if (taxCode == null || taxCode.isEmpty()) {
            throw new IllegalArgumentException("Tax code cannot be null or empty");
        }
        this.taxCode = taxCode;
        this.setDateUpdate(LocalDateTime.now());
    }
    public String getFilepath() {
        return filepath;
    }
    public void setFilepath(String filepath) {
        if (filepath == null || filepath.isEmpty()) {
            throw new IllegalArgumentException("Filepath cannot be null or empty");
        }
        this.filepath = filepath;
        this.setDateUpdate(LocalDateTime.now());
    }
    @Override
    public String toString() {
        return BOLD + CYAN + "InternationalShipment{" + RESET +
                "\n  " + YELLOW + "taxCode='" + RESET + GREEN + taxCode + RESET + "'" +
                "\n  " + YELLOW + "filepath='" + RESET + BLUE + filepath + RESET + "'" +
                "\n  " + YELLOW + "courier_name='" + RESET + BLUE + super.getCourier().getName() + RESET + "'" +
                "\n  " + YELLOW + "destination='" + RESET + GREEN + super.getDestination() + RESET + "'" +
                "\n  " + YELLOW + "shipmentType=" + RESET + BLUE + super.getShipmentType() + RESET +
                "\n  " + YELLOW + "sender_name='" + RESET + GREEN + super.getSenderName() + RESET + "'" +
                "\n  " + YELLOW + "sender_phone=" + RESET + GREEN + super.getSenderPhone() + RESET +
                "\n  " + YELLOW + "receiver_name='" + RESET + BLUE + super.getReceiverName() + RESET + "'" +
                "\n  " + YELLOW + "receiver_phone=" + RESET + BLUE + super.getReceiverPhone() + RESET +
                "\n" + BOLD + CYAN + '}' + RESET;
    } 

    public void updateShipment(InternationalShipment shipment) {
        this.setDestination(shipment.getDestination());
        this.setShipmentStatus(shipment.getShipmentStatus());
        this.setSenderName(shipment.getSenderName());
        this.setSenderPhone(shipment.getSenderPhone());
        this.setReceiverName(shipment.getReceiverName());
        this.setReceiverPhone(shipment.getReceiverPhone());
        this.setParcels(shipment.getParcels());
        this.setLogs(shipment.getLogs());
        this.setDateUpdate(LocalDateTime.now());
        this.setTaxCode(shipment.getTaxCode());
        this.setFilepath(shipment.getFilepath());
    }

    // main
    public static void main(String[] args) {
        Courier kurir = new Courier("FastCourier", Gender.MALE, "1234567890", "path/to/photo", LocalDate.of(2023, 10, 25));
        InternationalShipment shipment = new InternationalShipment("New York", ShipmentStatus.MENUNGGU_KONFIRMASI, "Alice", "1234567890", "Bob", "9876543210", null, null, "TAX12345","/path/to/document.pdf");
        Parcel parcel = new Parcel(40, 30, 20, 1000, "Books");
        shipment.addParcel(parcel);
        shipment.updateShipmentToMenungguKurir();
        shipment.setCourier(kurir);
        shipment.markAsDelivered();
        System.out.println(shipment);
    }
}
