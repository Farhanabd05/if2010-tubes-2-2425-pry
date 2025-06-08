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
        if (parcelRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Parcel parcel : parcelRepo.getAll().values()) {
                String xml = this.parcelToXML(parcel);
                writer.write(xml);
                writer.newLine(); // Tambahkan newline setelah setiap parcel
            }
            System.out.println("Semua parcel berhasil disimpan ke: " + filePath);
        } catch (IOException e) {
            System.err.println("Gagal menulis file XML untuk parcel: " + e.getMessage());
        }
    }

    public void readAllParcel(GenericRepository<Parcel> parcelRepo, String filePath) {
        if (parcelRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        parcelRepo.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            StringBuilder xmlBuilder = new StringBuilder();
            String line;
            boolean insideParcel = false;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                if (line.equals("<Parcel>")) {
                    insideParcel = true;
                    xmlBuilder = new StringBuilder();
                    xmlBuilder.append(line);
                } else if (line.equals("</Parcel>")) {
                    xmlBuilder.append(line);
                    insideParcel = false;
                    
                    // Konversi XML -> Parcel
                    String completeXml = xmlBuilder.toString();
                    Parcel parcel = this.XMLToParcel(completeXml);
                    parcelRepo.add(parcel);
                } else if (insideParcel) {
                    xmlBuilder.append(line);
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
        StringBuilder sb = new StringBuilder();
        sb.append("<Parcel>\n");
        sb.append("    <id>").append(entity.getId()).append("</id>\n");
        sb.append("    <length>").append(entity.getLength()).append("</length>\n");
        sb.append("    <width>").append(entity.getWidth()).append("</width>\n");
        sb.append("    <height>").append(entity.getHeight()).append("</height>\n");
        sb.append("    <weight>").append(entity.getWeight()).append("</weight>\n");
        sb.append("    <itemType>").append(entity.getItemType()).append("</itemType>\n");
        sb.append("    <status>").append(entity.getParcelStatus()).append("</status>\n");
        sb.append("    <barcodePath>").append(entity.getBarcodePath()).append("</barcodePath>\n");
        sb.append("</Parcel>");
        return sb.toString();
    }

    // 2) Deserialisasi XML -> Parcel, baca tag <barcodePath> dan pakai konstruktor penuh
    public Parcel XMLToParcel(String xml) {
        if (xml == null || xml.isEmpty()) {
            throw new IllegalArgumentException("XML string cannot be null or empty");
        }
        String id          = xml.replaceAll(".*<id>(\\d+)</id>.*", "$1");
        String length      = xml.replaceAll(".*<length>(.*?)</length>.*", "$1");
        String width       = xml.replaceAll(".*<width>(.*?)</width>.*", "$1");
        String height      = xml.replaceAll(".*<height>(.*?)</height>.*", "$1");
        String weight      = xml.replaceAll(".*<weight>(.*?)</weight>.*", "$1");
        String itemType    = xml.replaceAll(".*<itemType>(.*?)</itemType>.*", "$1");
        String status      = xml.replaceAll(".*<status>(.*?)</status>.*", "$1");
        String barcodePath = xml.replaceAll(".*<barcodePath>(.*?)</barcodePath>.*", "$1");

        Parcel p = new Parcel(
            Integer.parseInt(id),
            Double.parseDouble(length),
            Double.parseDouble(width),
            Double.parseDouble(height),
            Double.parseDouble(weight),
            itemType,
            ParcelStatus.valueOf(status),
            barcodePath
        );
        return p;
    }
}