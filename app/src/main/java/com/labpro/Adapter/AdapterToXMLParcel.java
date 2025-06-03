package com.labpro.Adapter;


import com.labpro.Logistic.Parcel;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import com.labpro.Courier.Courier;
import com.labpro.Logistic.GenericRepository;
import com.labpro.Logistic.enums.ParcelStatus;

public class AdapterToXMLParcel {
    public void writeAllParcel(GenericRepository<Parcel> parcelRepo, String filePath) {
        // This method should implement the logic to write all data from the repository to XML format.
        if (parcelRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        // Gunakan adapter untuk mengonversi setiap Parcel ke XML, lalu tulis ke file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Parcel parcel : parcelRepo.getAll().values()) {
                String xml = this.parcelToXML(parcel);
                writer.write(xml);
                writer.newLine(); // satu baris untuk setiap parcel
            }
            System.out.println("Semua parcel berhasil disimpan ke: " + filePath);
        } catch (IOException e) {
            System.err.println("Gagal menulis file XML untuk parcel: " + e.getMessage());
        }
    }
    public void readAllParcel(GenericRepository<Parcel> parcelRepo, String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    // Konversi XML -> Parcel
                    Parcel parcel = this.XMLToParcel(line.trim());
                    parcelRepo.add(parcel);
                }
            }
            System.out.println("Semua parcel berhasil dimuat dari: " + filePath);
        } catch (FileNotFoundException e) {
            System.err.println("File XML untuk parcel tidak ditemukan: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Gagal membaca file XML untuk parcel: " + e.getMessage());
        }
    }

    // helper
    public String parcelToXML(Parcel entity) {
        // jika T adalah Parcel, maka konversi ke XML
        return      "<Parcel>" +
                    "<id>" + entity.getId() + "</id>" +
                    "<length>" + entity.getLength() + "</length>" +
                    "<width>" + entity.getWidth() + "</width>" +
                    "<height>" + entity.getHeight() + "</height>" +
                    "<weight>" + entity.getWeight() + "</weight>" +
                    "<itemType>" + entity.getItemType() + "</itemType>" +
                    "<status>" + entity.getParcelStatus() + "</status>" +
                    "</Parcel>";
    }

    public Parcel XMLToParcel(String xml) {
        if (xml == null || xml.isEmpty()) {
            throw new IllegalArgumentException("XML string cannot be null or empty");
        }
        String id = xml.replaceAll(".*<id>(\\d+)</id>.*", "$1");
        String length = xml.replaceAll(".*<length>(.*?)</length>.*", "$1");
        String width = xml.replaceAll(".*<width>(.*?)</width>.*", "$1");
        String height = xml.replaceAll(".*<height>(.*?)</height>.*", "$1");
        String weight = xml.replaceAll(".*<weight>(.*?)</weight>.*", "$1");
        String itemType = xml.replaceAll(".*<itemType>(.*?)</itemType>.*", "$1");
        String status = xml.replaceAll(".*<status>(.*?)</status>.*", "$1");

        return new Parcel(
                Integer.parseInt(id),
                Double.parseDouble(length),
                Double.parseDouble(width),
                Double.parseDouble(height),
                Double.parseDouble(weight),
                itemType,
                ParcelStatus.valueOf(status)
        );
    }
}
