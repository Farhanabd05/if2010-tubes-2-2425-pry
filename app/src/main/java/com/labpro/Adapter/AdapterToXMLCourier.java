package com.labpro.Adapter;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.GenericRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class AdapterToXMLCourier {
    public void writeAllCourier(GenericRepository<Courier> courierRepo, String filePath) {
        if (courierRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Courier courier : courierRepo.getAll().values()) {
                String xml = this.courierToXML(courier);
                writer.write(xml);
                writer.newLine(); // Tambahkan newline setelah setiap courier
            }
            System.out.println("Semua kurir berhasil disimpan ke: " + filePath);
        } catch (IOException e) {
            System.err.println("Gagal menulis file XML untuk kurir: " + e.getMessage());
        }
    }

    public void readAllCourier(GenericRepository<Courier> courierRepo, String filePath) {
        if (courierRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        courierRepo.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            StringBuilder xmlBuilder = new StringBuilder();
            String line;
            boolean insideCourier = false;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                if (line.equals("<Courier>")) {
                    insideCourier = true;
                    xmlBuilder = new StringBuilder();
                    xmlBuilder.append(line);
                } else if (line.equals("</Courier>")) {
                    xmlBuilder.append(line);
                    insideCourier = false;
                    
                    // Konversi XML -> Courier
                    String completeXml = xmlBuilder.toString();
                    Courier courier = this.XMLToCourier(completeXml);
                    courierRepo.add(courier);
                } else if (insideCourier) {
                    xmlBuilder.append(line);
                }
            }
            System.out.println("Semua kurir berhasil dimuat dari: " + filePath);
        } catch (FileNotFoundException e) {
            System.err.println("File XML untuk kurir tidak ditemukan: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Gagal membaca file XML untuk kurir: " + e.getMessage());
        }
    }
    
    public String courierToXML(Courier courier) {
        StringBuilder sb = new StringBuilder();
        sb.append("<Courier>\n");
        sb.append("    <id>").append(courier.getId()).append("</id>\n");
        sb.append("    <name>").append(courier.getName()).append("</name>\n");
        sb.append("    <gender>").append(courier.getGender()).append("</gender>\n");
        sb.append("    <phoneNumber>").append(courier.getPhoneNumber()).append("</phoneNumber>\n");
        sb.append("    <photoPath>").append(courier.getPhotoPath()).append("</photoPath>\n");
        sb.append("    <dateOfBirth>").append(courier.getBirthDate()).append("</dateOfBirth>\n");
        sb.append("    <isDeleted>").append(courier.isDeleted()).append("</isDeleted>\n");
        sb.append("</Courier>");
        return sb.toString();
    }

    public Courier XMLToCourier(String xml) {
        if (xml == null || xml.isEmpty()) {
            throw new IllegalArgumentException("XML string cannot be null or empty");
        }
        
        String id = xml.replaceAll(".*<id>(\\d+)</id>.*", "$1");
        String name = xml.replaceAll(".*<name>(.*?)</name>.*", "$1");
        String gender = xml.replaceAll(".*<gender>(.*?)</gender>.*", "$1");
        String phoneNumber = xml.replaceAll(".*<phoneNumber>(.*?)</phoneNumber>.*", "$1");
        String dateOfBirth = xml.replaceAll(".*<dateOfBirth>(.*?)</dateOfBirth>.*", "$1");
        String photoPath = xml.replaceAll(".*<photoPath>(.*?)</photoPath>.*", "$1");
        String isDeleted = xml.replaceAll(".*<isDeleted>(.*?)</isDeleted>.*", "$1");

        Courier courier = new Courier(
                Integer.parseInt(id),
                name,
                Gender.valueOf(gender),
                phoneNumber,
                photoPath,
                LocalDate.parse(dateOfBirth),
                Boolean.parseBoolean(isDeleted)
        );
        return courier;
    }
}