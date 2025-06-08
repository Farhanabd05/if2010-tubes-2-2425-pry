// file: com.labpro.util.BarcodeGenerator.java
package com.labpro.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.nio.file.FileSystems;
import java.nio.file.Path;

public class BarcodeGenerator {

    /**
     * Generate gambar barcode Code 128 dari teks, simpan PNG di filePath.
     * @param text      Teks yang di-encode (misal: itemType)
     * @param filePath  Path lengkap output PNG (misal "barcodes/P001.png")
     * @throws Exception jika gagal generate atau tulis file
     */
    public static void generateCode128BarcodeImage(String text, String filePath) throws Exception {
        int width = 300;
        int height = 100;
        BarcodeFormat format = BarcodeFormat.CODE_128;

        BitMatrix bitMatrix = new MultiFormatWriter()
                .encode(text, format, width, height);

        Path path = FileSystems.getDefault().getPath(filePath);
        // buat direktori kalau perlu
        if (path.getParent() != null) {
            java.nio.file.Files.createDirectories(path.getParent());
        }

        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
    }
}
