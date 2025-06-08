// file: com.labpro.service.ParcelServiceTest.java
package com.labpro;

import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.util.ParcelService;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class ParcelServiceTest {

    @Test
    void testGenerateAndAttachBarcode() throws Exception {
        Parcel p = new Parcel(
            2,
            10, 5, 2,
            500,
            "Dokumen",
            ParcelStatus.REGISTERED, null
        );

        String tmpDir = System.getProperty("user.dir") + File.separator + "barcodes";
        // Hapus bila sebelumnya ada
        File dir = new File(tmpDir);
        if (!dir.exists()) {
            dir.mkdirs(); // buat direktori jika belum ada
        }
        ParcelService.generateAndAttachBarcode(p, tmpDir);

        assertNotNull(p.getBarcodePath(), "barcodePath harus di-set");
        File f = new File(p.getBarcodePath());
        assertTrue(f.exists(), "File barcode harus ada di " + p.getBarcodePath());

        // Optional: baca property itemType dari hasil scan (fitur scanning nanti)
        // cleanup
        // f.delete();
    }
}
