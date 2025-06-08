package com.labpro.util;

import com.labpro.Admin.Admin;
import com.labpro.DataLoaderSaver.DataLoader;
import com.labpro.Logistic.Parcel;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

/**
 * Script untuk generate barcode untuk semua parcel yang ada dalam sistem
 */
public class BarcodeGeneratorScript {
    
    public static void main(String[] args) {
        try {
            // Load data dari XML
            String dataPath = "src/main/resources/data/XML/testdata";
            boolean loaded = DataLoader.loadData(dataPath, "XML");
            
            if (!loaded) {
                System.err.println("Gagal memuat data dari: " + dataPath);
                return;
            }
            
            Admin admin = Admin.getInstance();
            
            // Buat direktori barcode jika belum ada
            String barcodeDir = System.getProperty("user.dir") + File.separator + "test_barcodes";
            File dir = new File(barcodeDir);
            if (!dir.exists()) {
                dir.mkdirs();
                System.out.println("Direktori barcode dibuat: " + barcodeDir);
            }
        
            
            // Generate barcode berdasarkan item type unik
            generateBarcodeByItemType(admin, barcodeDir);
            
            System.out.println("=== Script selesai ===");
            
        } catch (Exception e) {
            System.err.println("Error dalam script: " + e.getMessage());
            e.printStackTrace();
        }
    }
    /**
     * Generate barcode untuk setiap item type yang unik
     */
    private static void generateBarcodeByItemType(Admin admin, String outputDir) {
        System.out.println("\n=== Generating barcode berdasarkan Item Type ===");
        
        // Kumpulkan semua item type yang unik
        Set<String> uniqueItemTypes = new HashSet<>();
        for (Parcel parcel : admin.getAllParcels().getAll().values()) {
            if (parcel.getItemType() != null && !parcel.getItemType().trim().isEmpty()) {
                uniqueItemTypes.add(parcel.getItemType().trim());
            }
        }
        
        System.out.println("Item types yang ditemukan: " + uniqueItemTypes);
        
        // Generate barcode untuk setiap item type
        for (String itemType : uniqueItemTypes) {
            try {
                String fileName = itemType.replaceAll("[^a-zA-Z0-9]", "_") + ".png";
                String outputPath = outputDir + File.separator + fileName;
                
                // Skip jika file sudah ada
                File existingFile = new File(outputPath);
                if (existingFile.exists()) {
                    System.out.println("Barcode untuk '" + itemType + "' sudah ada: " + outputPath);
                    continue;
                }
                
                BarcodeGenerator.generateCode128BarcodeImage(itemType, outputPath);
                System.out.println("✓ Item Type '" + itemType + "' -> " + outputPath);
                
            } catch (Exception e) {
                System.err.println("✗ Gagal generate barcode untuk item type '" + itemType + "': " + e.getMessage());
            }
        }
    }
    
    /**
     * Method untuk membersihkan barcode yang tidak terpakai
     */
    public static void cleanupUnusedBarcodes(String barcodeDir) {
        System.out.println("\n=== Membersihkan barcode yang tidak terpakai ===");
        
        File dir = new File(barcodeDir);
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("Direktori barcode tidak ditemukan: " + barcodeDir);
            return;
        }
        
        Admin admin = Admin.getInstance();
        Set<String> usedPaths = new HashSet<>();
        
        // Kumpulkan semua path barcode yang digunakan
        for (Parcel parcel : admin.getAllParcels().getAll().values()) {
            if (parcel.getBarcodePath() != null) {
                usedPaths.add(new File(parcel.getBarcodePath()).getName());
            }
        }
        
        // Hapus file yang tidak digunakan
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".png"));
        if (files != null) {
            int deletedCount = 0;
            for (File file : files) {
                if (!usedPaths.contains(file.getName())) {
                    if (file.delete()) {
                        System.out.println("✓ Deleted unused barcode: " + file.getName());
                        deletedCount++;
                    }
                }
            }
            System.out.println("Total file yang dihapus: " + deletedCount);
        }
    }
    
    /**
     * Method untuk verifikasi barcode yang sudah ada
     */
    public static void verifyExistingBarcodes() {
        System.out.println("\n=== Verifikasi barcode yang ada ===");
        
        Admin admin = Admin.getInstance();
        int validCount = 0;
        int invalidCount = 0;
        
        for (Parcel parcel : admin.getAllParcels().getAll().values()) {
            if (parcel.getBarcodePath() != null) {
                File file = new File(parcel.getBarcodePath());
                if (file.exists() && file.length() > 0) {
                    validCount++;
                } else {
                    System.out.println("✗ Invalid barcode for Parcel ID " + parcel.getId() + ": " + parcel.getBarcodePath());
                    invalidCount++;
                }
            } else {
                System.out.println("- Parcel ID " + parcel.getId() + " tidak memiliki barcode");
                invalidCount++;
            }
        }
        
        System.out.println("Barcode valid: " + validCount);
        System.out.println("Barcode invalid/missing: " + invalidCount);
    }
}