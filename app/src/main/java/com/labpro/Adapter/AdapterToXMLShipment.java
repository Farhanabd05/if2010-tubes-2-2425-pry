package com.labpro.Adapter;
import com.labpro.Logistic.*;
import com.labpro.Courier.*;
import com.labpro.Logistic.enums.*;
import com.labpro.Logistic.enums.ShipmentType;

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

    public void writeAllShipment(ShipmentRepository shipmentRepo, String filePath) {
        if (shipmentRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // Write XML header
            writer.write("<Shipments>");
            writer.newLine();
            
            // Write each shipment
            for (Shipment shipment : shipmentRepo.getAll().values()) {
                String xml = this.shipmentToXML(shipment);
                writer.write(xml);
                writer.newLine();
            }
            
            writer.write("</Shipments>");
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
            StringBuilder currentShipment = new StringBuilder();
            String line;
            boolean inShipment = false;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                if (line.startsWith("<Shipment>")) {
                    inShipment = true;
                    currentShipment = new StringBuilder();
                    currentShipment.append(line);
                } else if (line.equals("</Shipment>")) {
                    currentShipment.append(line);
                    inShipment = false;
                    
                    // Process complete shipment XML
                    Shipment shipment = this.XMLToShipment(currentShipment.toString());
                    shipmentRepo.add(shipment);
                } else if (inShipment) {
                    currentShipment.append(line);
                }
            }
            System.out.println("Semua shipment berhasil dimuat dari: " + filePath);
        } catch (FileNotFoundException e) {
            System.err.println("File XML untuk shipment tidak ditemukan: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Gagal membaca file XML untuk shipment: " + e.getMessage());
        }
    }

    public String shipmentToXML(Shipment shipment) {
        StringBuilder sb = new StringBuilder();
        String indent = "    ";
        String indent2 = indent + indent;
        String indent3 = indent2 + indent;
        
        sb.append("<Shipment>").append("\n")
          .append(indent).append("<id>").append(shipment.getId()).append("</id>").append("\n")
          .append(indent).append("<resiNumber>").append(shipment.getResiNumber()).append("</resiNumber>").append("\n")
          .append(indent).append("<destination>").append(shipment.getDestination()).append("</destination>").append("\n")
          .append(indent).append("<shipmentStatus>").append(shipment.getShipmentStatus()).append("</shipmentStatus>").append("\n")
          .append(indent).append("<senderName>").append(shipment.getSenderName()).append("</senderName>").append("\n")
          .append(indent).append("<senderPhone>").append(shipment.getSenderPhone()).append("</senderPhone>").append("\n")
          .append(indent).append("<receiverName>").append(shipment.getReceiverName()).append("</receiverName>").append("\n")
          .append(indent).append("<receiverPhone>").append(shipment.getReceiverPhone()).append("</receiverPhone>").append("\n")
          .append(indent).append("<dateCreation>").append(shipment.getDateCreation()).append("</dateCreation>").append("\n")
          .append(indent).append("<dateUpdate>").append(shipment.getDateUpdate()).append("</dateUpdate>").append("\n")
          .append(indent).append("<courierId>").append(shipment.getCourier() != null ? shipment.getCourier().getId() : 0).append("</courierId>").append("\n")
          .append(indent).append("<parcels>").append("\n");
        
        for (Parcel parcel : shipment.getParcels()) {
            sb.append(indent2).append("<Parcel>").append("\n")
              .append(indent3).append("<id>").append(parcel.getId()).append("</id>").append("\n")
              .append(indent2).append("</Parcel>").append("\n");
        }
        
        sb.append(indent).append("</parcels>").append("\n")
          .append(indent).append("<logs>").append("\n");
        
        for (ShipmentLog log : shipment.getLogs()) {
            sb.append(indent2).append("<ShipmentLog>").append("\n")
              .append(indent3).append("<oldShipmentStatus>").append(log.getOldShipmentStatus()).append("</oldShipmentStatus>").append("\n")
              .append(indent3).append("<newShipmentStatus>").append(log.getNewShipmentStatus()).append("</newShipmentStatus>").append("\n")
              .append(indent3).append("<timestamp>").append(log.getTimestamp()).append("</timestamp>").append("\n")
              .append(indent3).append("<msg>").append(log.getMsg()).append("</msg>").append("\n")
              .append(indent2).append("</ShipmentLog>").append("\n");
        }
        
        sb.append(indent).append("</logs>").append("\n");
        
        if (shipment.getShipmentType() == ShipmentType.DOMESTIC) {
            sb.append(indent).append("<shipmentType>DOMESTIC</shipmentType>").append("\n");
        } else if (shipment.getShipmentType() == ShipmentType.INTERNATIONAL) {
            sb.append(indent).append("<shipmentType>INTERNATIONAL</shipmentType>").append("\n")
              .append(indent).append("<taxCode>").append(((InternationalShipment) shipment).getTaxCode()).append("</taxCode>").append("\n")
              .append(indent).append("<filepath>").append(((InternationalShipment) shipment).getFilepath()).append("</filepath>").append("\n");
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
        // Parse common fields - PERBAIKI parsing ID untuk mengambil yang pertama
        String idMatch = xml.split("<parcels>")[0]; // Ambil bagian sebelum <parcels>
        int id = Integer.parseInt(idMatch.replaceAll(".*<id>(\\d+)</id>.*", "$1"));
        
        System.out.println("DEBUG: Parsed ID from XML: " + id); 
        String resiNumber = xml.replaceAll(".*<resiNumber>(.*?)</resiNumber>.*", "$1");
        String destination = xml.replaceAll(".*<destination>(.*?)</destination>.*", "$1");
        String status = xml.replaceAll(".*<shipmentStatus>(.*?)</shipmentStatus>.*", "$1");
        String senderName = xml.replaceAll(".*<senderName>(.*?)</senderName>.*", "$1");
        String senderPhone = xml.replaceAll(".*<senderPhone>(.*?)</senderPhone>.*", "$1");
        String receiverName = xml.replaceAll(".*<receiverName>(.*?)</receiverName>.*", "$1");
        String receiverPhone = xml.replaceAll(".*<receiverPhone>(.*?)</receiverPhone>.*", "$1");
        String dateCreation = xml.replaceAll(".*<dateCreation>(.*?)</dateCreation>.*", "$1");
        String dateUpdate = xml.replaceAll(".*<dateUpdate>(.*?)</dateUpdate>.*", "$1");
        String courierId = xml.replaceAll(".*<courierId>(\\d+)</courierId>.*", "$1");
        switch (type) {
            case "DOMESTIC":
                DomesticShipment shipment = new DomesticShipment(
                    id, resiNumber, destination,
                    ShipmentStatus.valueOf(status),
                    LocalDateTime.parse(dateCreation),
                    LocalDateTime.parse(dateUpdate),
                    senderName, senderPhone, receiverName, receiverPhone,
                    null, null, null
                );

                System.out.println("DEBUG: Shipment ID after creation: " + shipment.getId()); // Tambahkan ini
                return shipment;
            case "INTERNATIONAL":
                String taxCode = xml.replaceAll(".*<taxCode>(.*?)</taxCode>.*", "$1");
                String filepath = xml.replaceAll(".*<filepath>(.*?)</filepath>.*", "$1");

                InternationalShipment internationalShipment = new InternationalShipment(
                        id, resiNumber, destination,
                        ShipmentStatus.valueOf(status),
                        LocalDateTime.parse(dateCreation),
                        LocalDateTime.parse(dateUpdate),
                        senderName, senderPhone, receiverName, receiverPhone,
                        null, null, null, taxCode, filepath
                );

                System.out.println("DEBUG: Shipment ID after creation: " + internationalShipment.getId()); // Tambahkan ini
                return internationalShipment;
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
        System.out.println("DEBUG: Looking for courier ID: " + courierId + " for shipment ID: " + shipment.getId());
        if (courierRepo != null) {
            System.out.println("DEBUG: Available courier IDs: " + 
                courierRepo.getAll().values().stream()
                    .map(c -> c.getId())
                    .collect(java.util.stream.Collectors.toList()));
            
            for (Courier courier : courierRepo.getAll().values()) {
                if (courier.getId() == courierId) {
                    shipment.loadCourier(courier);
                    System.out.println("Set courier ID: " + courierId + " for shipment");
                    break;
                }
            }
        } else {
            System.out.println("DEBUG: Courier repository is null");
        }

        // Add parcels
        GenericRepository<Parcel> parcelRepo = admin.getAllParcels();
        if (parcelRepo != null && !parcelIds.isEmpty()) {
            for (Integer parcelId : parcelIds) {
                Parcel parcel = parcelRepo.get(parcelId);
                if (parcel != null) {
                    shipment.loadParcel(parcel);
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