package com.labpro.Logistic;
import com.labpro.Courier.Courier;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Courier.Gender;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
public class DomesticShipment extends Shipment {
    // Color constants
    String RESET = "\033[0m";
    String BOLD = "\033[1m";
    String RED = "\033[31m";
    String GREEN = "\033[32m";
    String YELLOW = "\033[33m";
    String BLUE = "\033[34m";
    String MAGENTA = "\033[35m";
    String CYAN = "\033[36m";

    public DomesticShipment(String destination, ShipmentStatus shipmentStatus, String sender_name, String sender_phone, String receiver_name, String receiver_phone, List<Parcel> parcels, List<ShipmentLog> logs) {
        super(destination, ShipmentType.DOMESTIC, shipmentStatus, sender_name, sender_phone, receiver_name, receiver_phone, parcels, logs);
    }

    // contructor untuk reading from database
    // semuanya atributnya dipass dari argumen
    public DomesticShipment(int id, String resi_number, String destination, ShipmentStatus shipmentStatus, LocalDateTime date_creation, LocalDateTime date_update, String sender_name, String sender_phone, String receiver_name, String receiver_phone, List<Parcel> parcels, List<ShipmentLog> logs, Courier courier) {
        super(id, resi_number, destination, ShipmentType.DOMESTIC, shipmentStatus, date_creation, date_update, sender_name, sender_phone, receiver_name, receiver_phone, courier, parcels, logs);
    }

    @Override
    public String toString() {
        return BOLD + CYAN + "DomesticShipment{" + RESET +
                "\n  " + YELLOW + "courier_name='" + RESET + BLUE + super.getCourier().getName() + RESET + "'" +
                "\n  " + YELLOW + "destination='" + RESET + GREEN + super.getDestination() + RESET + "'" +
                "\n  " + YELLOW + "shipmentType=" + RESET + BLUE + super.getShipmentType() + RESET +
                "\n  " + YELLOW + "sender_name='" + RESET + GREEN + super.getSenderName() + RESET + "'" +
                "\n  " + YELLOW + "sender_phone=" + RESET + GREEN + super.getSenderPhone() + RESET +
                "\n  " + YELLOW + "receiver_name='" + RESET + BLUE + super.getReceiverName() + RESET + "'" +
                "\n  " + YELLOW + "receiver_phone=" + RESET + BLUE + super.getReceiverPhone() + RESET + "'";
    }
    public static void main(String[] args) {
        Courier kurir = new Courier("LocalCourier", Gender.MALE, "1234567890", "path/to/photo", LocalDate.of(2023, 10, 25));
        DomesticShipment shipment = new DomesticShipment("Jakarta", ShipmentStatus.MENUNGGU_KONFIRMASI, "Alice", "1234567890", "Bob", "9876543210", null, null);
        Parcel parcel = new Parcel(30, 20, 10, 500, "Electronics");
        shipment.addParcel(parcel);
        shipment.updateShipmentToMenungguKurir();
        shipment.setCourier(kurir);
        shipment.markAsDelivered();
        System.out.println(shipment);
    }

    public void updateShipment(DomesticShipment shipment) {
        this.setDestination(shipment.getDestination());
        this.setShipmentStatus(shipment.getShipmentStatus());
        this.setSenderName(shipment.getSenderName());
        this.setSenderPhone(shipment.getSenderPhone());
        this.setReceiverName(shipment.getReceiverName());
        this.setReceiverPhone(shipment.getReceiverPhone());
        this.setParcels(shipment.getParcels());
        this.setLogs(shipment.getLogs());
        this.setDateUpdate(LocalDateTime.now());
    }
}