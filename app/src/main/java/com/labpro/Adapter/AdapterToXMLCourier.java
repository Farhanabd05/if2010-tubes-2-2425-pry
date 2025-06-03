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
        // Gunakan adapter untuk mengonversi setiap Courier ke XML, lalu tulis ke file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Courier courier : courierRepo.getAll().values()) {
                String xml = this.courierToXML(courier);
                writer.write(xml);
                writer.newLine(); // satu baris untuk setiap courier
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
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    // Konversi XML -> Courier
                    Courier courier = this.XMLToCourier(line.trim());
                    courierRepo.add(courier);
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
        return "<Courier>" +
                "<id>" + courier.getId() + "</id>" +
                "<name>" + courier.getName() + "</name>" +
                "<gender>" + courier.getGender() + "</gender>" +
                "<phoneNumber>" + courier.getPhoneNumber() + "</phoneNumber>" +
                "<photoPath>" + courier.getPhotoPath() + "</photoPath>" +
                "<dateOfBirth>" + courier.getBirthDate() + "</dateOfBirth>" +
                "<isDeleted>" + courier.isDeleted() + "</isDeleted>" +
                "</Courier>";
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