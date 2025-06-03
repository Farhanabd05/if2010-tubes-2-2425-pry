package com.labpro.Adapter;
import com.labpro.Logistic.*;
import com.labpro.Courier.*;
import com.labpro.Logistic.enums.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import com.labpro.Admin.*;
public class AdapterToXMLShipment {

    // This class is intended to convert data Shipment to XML format.

    public void writeAllShipment(ShipmentRepository shipmentRepo, String filePath) {
        // This method should implement the logic to write all data from the repository to XML format.
        if (shipmentRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        // Gunakan adapter untuk mengonversi setiap Shipment ke XML, lalu tulis ke file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Shipment shipment : shipmentRepo.getAll().values()) {
                String xml = this.shipmentToXML(shipment);
                writer.write(xml);
                writer.newLine(); // satu baris untuk setiap shipment
            }
            System.out.println("Semua shipment berhasil disimpan ke: " + filePath);
        } catch (IOException e) {
            System.err.println("Gagal menulis file XML untuk shipment: " + e.getMessage());
        }
    }
    public void readAllShipment(ShipmentRepository shipmentRepo, String filePath) {
        if (shipmentRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        shipmentRepo.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    // Konversi XML -> Shipment
                    Shipment shipment = this.XMLToShipment(line.trim());
                    shipmentRepo.add(shipment);
                }
            }
            System.out.println("Semua shipment berhasil dimuat dari: " + filePath);
        } catch (FileNotFoundException e) {
            System.err.println("File XML untuk shipment tidak ditemukan: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Gagal membaca file XML untuk shipment: " + e.getMessage());
        }
    }

    // helper   
    public String shipmentToXML(Shipment shipment) {
        // jika T adalah Shipment, maka konversi ke XML
        StringBuilder sb = new StringBuilder();
        sb.append("<Shipment>")
        .append("<id>").append(shipment.getId()).append("</id>")
        .append("<resiNumber>").append(shipment.getResiNumber()).append("</resiNumber>")
        .append("<destination>").append(shipment.getDestination()).append("</destination>")
        .append("<shipmentStatus>").append(shipment.getShipmentStatus()).append("</shipmentStatus>")
        .append("<senderName>").append(shipment.getSenderName()).append("</senderName>")
        .append("<senderPhone>").append(shipment.getSenderPhone()).append("</senderPhone>")
        .append("<receiverName>").append(shipment.getReceiverName()).append("</receiverName>")
        .append("<receiverPhone>").append(shipment.getReceiverPhone()).append("</receiverPhone>")
        .append("<dateCreation>").append(shipment.getDateCreation()).append("</dateCreation>")
        .append("<dateUpdate>").append(shipment.getDateUpdate()).append("</dateUpdate>")
        .append("<courierId>").append(shipment.getCourier() != null ? shipment.getCourier().getId() : 0).append("</courierId>")
        .append("<parcels>");
        
        for (Parcel parcel : shipment.getParcels()) {
            sb.append("<Parcel><id>").append(parcel.getId()).append("</id></Parcel>");
        }
        
        sb.append("</parcels>")
          .append("<logs>");
        
        for (ShipmentLog log : shipment.getLogs()) {
            sb.append("<ShipmentLog>")
              .append("<oldShipmentStatus>").append(log.getOldShipmentStatus()).append("</oldShipmentStatus>")
              .append("<newShipmentStatus>").append(log.getNewShipmentStatus()).append("</newShipmentStatus>")
              .append("<timestamp>").append(log.getTimestamp()).append("</timestamp>")
              .append("<msg>").append(log.getMsg()).append("</msg>")
              .append("</ShipmentLog>");
        }
        sb.append("</logs>");
        if (shipment instanceof DomesticShipment) {
            sb.append("<shipmentType>DOMESTIC</shipmentType>");
        } else if (shipment instanceof InternationalShipment) {
            sb.append("<shipmentType>INTERNATIONAL</shipmentType>")
              .append("<taxCode>").append(((InternationalShipment) shipment).getTaxCode()).append("</taxCode>")
              .append("<filepath>").append(((InternationalShipment) shipment).getFilepath()).append("</filepath>");
        } else {
            throw new IllegalArgumentException("Unknown shipment type: " + shipment.getClass().getSimpleName());
        }
        sb.append("</Shipment>");

        return sb.toString();
    }

    public Shipment XMLToShipment(String xml) {
        if (xml == null || xml.isEmpty()) {
            throw new IllegalArgumentException("XML string cannot be null or empty");
        }
        
        String type = xml.replaceAll(".*<shipmentType>(.*?)</shipmentType>.*", "$1");
        Shipment shipment = createShipmentByType(type, xml);
        return setupShipmentDependencies(shipment, xml);
    }

    public Shipment createShipmentByType(String type, String xml) {
        // Parse common fields
        int id = Integer.parseInt(xml.replaceAll(".*<id>(\\d+)</id>.*", "$1"));
        String resiNumber = xml.replaceAll(".*<resiNumber>(.*?)</resiNumber>.*", "$1");
        String destination = xml.replaceAll(".*<destination>(.*?)</destination>.*", "$1");
        String status = xml.replaceAll(".*<shipmentStatus>(.*?)</shipmentStatus>.*", "$1");
        String senderName = xml.replaceAll(".*<senderName>(.*?)</senderName>.*", "$1");
        String senderPhone = xml.replaceAll(".*<senderPhone>(.*?)</senderPhone>.*", "$1");
        String receiverName = xml.replaceAll(".*<receiverName>(.*?)</receiverName>.*", "$1");
        String receiverPhone = xml.replaceAll(".*<receiverPhone>(.*?)</receiverPhone>.*", "$1");
        String dateCreation = xml.replaceAll(".*<dateCreation>(.*?)</dateCreation>.*", "$1");
        String dateUpdate = xml.replaceAll(".*<dateUpdate>(.*?)</dateUpdate>.*", "$1");

        switch (type) {
            case "DOMESTIC":
                return new DomesticShipment(
                        id, resiNumber, destination,
                        ShipmentStatus.valueOf(status),
                        LocalDateTime.parse(dateCreation),
                        LocalDateTime.parse(dateUpdate),
                        senderName, senderPhone, receiverName, receiverPhone,
                        null, null, null
                );
            case "INTERNATIONAL":
                String taxCode = xml.replaceAll(".*<taxCode>(.*?)</taxCode>.*", "$1");
                String filepath = xml.replaceAll(".*<filepath>(.*?)</filepath>.*", "$1");
                return new InternationalShipment(
                        id, resiNumber, destination,
                        ShipmentStatus.valueOf(status),
                        LocalDateTime.parse(dateCreation),
                        LocalDateTime.parse(dateUpdate),
                        senderName, senderPhone, receiverName, receiverPhone,
                        null, null, null, taxCode, filepath
                );
            default:
                throw new IllegalArgumentException("Unknown shipment type: " + type);
        }
    }

    public Shipment setupShipmentDependencies(Shipment shipment, String xml) {
        int courierId = Integer.parseInt(xml.replaceAll(".*<courierId>(.*?)</courierId>.*", "$1"));
        List<Integer> parcelIds = new ArrayList<>();
        
        // Perbaiki parsing parcel IDs
        String parcelsSection = xml.replaceAll(".*<parcels>(.*?)</parcels>.*", "$1");
        if (!parcelsSection.isEmpty() && !parcelsSection.equals(xml)) {
            // Split berdasarkan pattern yang lebih akurat
            String[] parcelElements = parcelsSection.split("</Parcel>");
            for (String parcelXml : parcelElements) {
                if (parcelXml.contains("<id>")) {
                    String parcelIdStr = parcelXml.replaceAll(".*<id>(\\d+)</id>.*", "$1");
                    if (!parcelIdStr.equals(parcelXml)) { // Pastikan replacement berhasil
                        parcelIds.add(Integer.parseInt(parcelIdStr));
                    }
                }
            }
        }
        
        // Debug information
        System.out.println("Parsed parcel IDs: " + parcelIds);

        // Set courier
        Admin admin = Admin.getInstance();
        GenericRepository<Courier> courierRepo = admin.getAllCouriers();
        if (courierRepo != null) {
            for (Courier courier : courierRepo.getAll().values()) {
                if (courier.getId() == courierId) {
                    shipment.setCourier(courier);
                    break;
                }
            }
        }

        // Add parcels
        GenericRepository<Parcel> parcelRepo = admin.getAllParcels();
        if (parcelRepo != null && !parcelIds.isEmpty()) {
            for (Integer parcelId : parcelIds) {
                Parcel parcel = parcelRepo.get(parcelId);
                if (parcel != null) {
                    shipment.addParcel(parcel);
                    System.out.println("Added parcel ID: " + parcelId + " to shipment");
                } else {
                    System.err.println("Parcel with ID " + parcelId + " not found in repository");
                }
            }
        }
            
        // Add logs
        for (String logXml : xml.split("<logs>")[1].split("</logs>")[0].split("<ShipmentLog>")) {
            if (!logXml.trim().isEmpty()) {
                ShipmentLog log = new ShipmentLog(
                        LocalDateTime.parse(logXml.replaceAll(".*<timestamp>(.*?)</timestamp>.*", "$1")),
                        ShipmentStatus.valueOf(logXml.replaceAll(".*<oldShipmentStatus>(.*?)</oldShipmentStatus>.*", "$1")),
                        ShipmentStatus.valueOf(logXml.replaceAll(".*<newShipmentStatus>(.*?)</newShipmentStatus>.*", "$1")),
                        logXml.replaceAll(".*<msg>(.*?)</msg>.*", "$1")
                );
                shipment.addLog(log);
            }
        }
        
        return shipment;
    }
}
