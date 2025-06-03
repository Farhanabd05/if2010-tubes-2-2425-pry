package com.labpro.Logistic;
import com.labpro.Courier.Courier;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Courier.Gender;
import java.time.LocalDate;
public class DomesticShipment extends Shipment {
    private String province;
    private String city;

    // Color constants
    String RESET = "\033[0m";
    String BOLD = "\033[1m";
    String RED = "\033[31m";
    String GREEN = "\033[32m";
    String YELLOW = "\033[33m";
    String BLUE = "\033[34m";
    String MAGENTA = "\033[35m";
    String CYAN = "\033[36m";

    public DomesticShipment(Courier courier, String destination, String sender_name, String sender_phone, String receiver_name, String receiver_phone, String province, String city) {
        super(destination, ShipmentType.DOMESTIC, sender_name, sender_phone, receiver_name, receiver_phone);
    }

    @Override
    public String toString() {
        return BOLD + CYAN + "DomesticShipment{" + RESET +
                "\n  " + YELLOW + "province='" + RESET + GREEN + province + RESET + "'" +
                "\n  " + YELLOW + "city='" + RESET + BLUE + city + RESET + "'" +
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
        DomesticShipment shipment = new DomesticShipment(kurir, "Jakarta", "Alice", "1234567890", "Bob", "9876543210", "DKI Jakarta", "Jakarta Selatan");
        shipment.confirmShipment();
        shipment.updateShipmentToMenungguKurir();
        shipment.setCourier(kurir);
        shipment.markAsDelivered();
        System.out.println(shipment);
    }
}