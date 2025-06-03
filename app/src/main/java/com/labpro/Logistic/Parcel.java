package com.labpro.Logistic;

import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Logistic.enums.ShipmentStatus;

public class Parcel {

    private static int counter = 0;
    // id parcel (unik, auto increment)
    private int id;
    private double length; // in mm
    private double width; // in mm
    private double height; // in mm
    private double weight; // in grams
    private String itemType; // e.g. electronics, clothing, etc.
    private ParcelStatus parcelStatus;

    public Parcel(double length, double width, double height, double weight, String itemType) {
        this.id = ++counter;
        this.setLength(length);
        this.setWidth(width);
        this.setHeight(height);
        this.setWeight(weight);
        this.setItemType(itemType);
        this.setParcelStatus(ParcelStatus.REGISTERED);
    }

    public Parcel(int id, double length, double width, double height, double weight, String itemType, ParcelStatus parcelStatus) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be greater than zero");
        }
        this.id = id;
        this.setLength(length);
        this.setWidth(width);
        this.setHeight(height);
        this.setWeight(weight);
        this.setItemType(itemType);
        this.setParcelStatus(parcelStatus);
    }

    // getter
    public int getId() {
        return this.id;
    }

    public double getLength() {
        return this.length;
    }

    public double getWidth() {
        return this.width;
    }

    public double getHeight() {
        return this.height;
    }

    public double getWeight() {
        return this.weight;
    }

    public String getItemType() {
        return this.itemType;
    }

    public ParcelStatus getParcelStatus() {
        return this.parcelStatus;
    }
    public void resetCounter() {
        counter = 0; // reset counter
    }

    // setter
    public void setParcelStatus(ParcelStatus parcelStatus) {
        if (parcelStatus == null) {
            throw new IllegalArgumentException("Parcel status cannot be null");
        }
        this.parcelStatus = parcelStatus;
    }

    public void setLength(double length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be greater than zero");
        }
        this.length = length;
    }
    public void setWidth(double width) {
        if (width <= 0) {
            throw new IllegalArgumentException("Width must be greater than zero");
        }
        this.width = width;
    }
    public void setHeight(double height) {
        if (height <= 0) {
            throw new IllegalArgumentException("Height must be greater than zero");
        }
        this.height = height;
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

    public void updateStatusBasedShipmentStatus(ShipmentStatus shipmentStatus) {
        if (shipmentStatus == null) {
            throw new IllegalArgumentException("Shipment status cannot be null");
        }
        switch (shipmentStatus) {
            case DIPROSES:
                this.parcelStatus = ParcelStatus.ASSIGNED;
                break;
            case DIKIRIM:
                this.parcelStatus = ParcelStatus.IN_TRANSIT;
                break;
            case TIBA_DI_TUJUAN:
                this.parcelStatus = ParcelStatus.DELIVERED;
                break;
            case GAGAL:
                this.parcelStatus = ParcelStatus.FAILED;
                break;
            case MENUNGGU_KURIR:
                // No change in parcel status for MENUNGGU_KURIR
                break;
            case MENUNGGU_KONFIRMASI:
                // No change in parcel status for MENUNGGU_KONFIRMASI
                break;
            default:
                throw new IllegalArgumentException("Unknown shipment status: " + shipmentStatus);
        }
    }

    @Override
    public String toString() {
        // ANSI color codes
        String RESET = "\u001B[0m";
        String BOLD = "\u001B[1m";
        String CYAN = "\u001B[36m";
        String GREEN = "\u001B[32m";
        String YELLOW = "\u001B[33m";
        String RED = "\u001B[31m";
        String BLUE = "\u001B[34m";
        String MAGENTA = "\u001B[35m";

        return BOLD + CYAN + "Parcel{" + RESET +
                "\n  " + YELLOW + "id=" + RESET + GREEN + this.id + RESET +
                "\n  " + YELLOW + "dimension=" + RESET + BLUE + this.length + RESET +
                "mm x " + BLUE + this.width + RESET +
                "mm x " + BLUE + this.height + RESET + "mm" +
                "\n  " + YELLOW + "weight=" + RESET + MAGENTA + String.format("%.2f g", this.weight)
                + RESET +
                "\n  " + YELLOW + "itemType='" + RESET + GREEN + this.itemType + RESET + "'" +
                "\n  " + YELLOW + "parcelStatus=" + RESET + RED + this.parcelStatus + RESET +
                "\n" + BOLD + CYAN + '}' + RESET;
    }

}
