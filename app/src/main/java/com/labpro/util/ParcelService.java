// file: com.labpro.service.ParcelService.java
package com.labpro.util;

import com.labpro.Logistic.Parcel;

public class ParcelService {

    /**
     * Generate barcode berdasar itemType parcel,
     * simpan PNG di folder outputDir dengan nama <parcelId>.png,
     * lalu set path ke parcel.
     */
    public static void generateAndAttachBarcode(Parcel parcel, String outputDir) throws Exception {
        String fileName = parcel.getItemType() + ".png";
        String fullPath = outputDir + java.io.File.separator + fileName;

        // generate barcode image
        BarcodeGenerator.generateCode128BarcodeImage(parcel.getItemType(), fullPath);
        // simpan path ke parcel
        // potong path sehingga ketika beda laptop yang run, dia bisa jalan
        // ambil bagian setelah folder app (skip "app/")
        int appIndex = fullPath.indexOf("app");
        if (appIndex != -1) {
            String relativePath = fullPath.substring(appIndex + 4); // +4 untuk skip "app/"
            parcel.setBarcodePath(relativePath);
        } else {
            // fallback jika tidak ada "app" di path
            parcel.setBarcodePath(fileName);
        }
    }
}
